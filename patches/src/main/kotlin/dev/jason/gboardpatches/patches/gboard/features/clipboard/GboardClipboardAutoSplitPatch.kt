package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

private val AUTO_SPLIT_DESCRIPTOR =
    RuntimeAbiCatalog.abi(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT).reference
private val CLIP_HANDLED_DESCRIPTOR =
    RuntimeAbiCatalog.abi(RuntimeCallId.CLIPBOARD_RUNTIME_ON_CLIP_ITEMS_HANDLED).reference
private val SUPPRESS_DISMISS_DESCRIPTOR =
    RuntimeAbiCatalog.abi(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_SUPPRESS_AUTO_PASTE_DISMISS).reference

internal val gboardClipboardAutoSplitPatch = bytecodePatch(
    description = "Prevents entity auto-splitting of copied clipboard text and preserves proactive paste chips.",
) {
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        GboardVersionBindings.clipboardAutoSplit.resolve(this).applyAutoSplitGuard()
        GboardVersionBindings.clipboardHandleItems.resolve(this).applyClipHandledObserver()
        GboardVersionBindings.clipboardDismissSuggestion.resolve(this).applyProactiveDismissGuard()
    }
}

internal fun MutableMethod.applyAutoSplitGuard() {
    applyVerified(
        VerifiedTransformationPlan(
            targetName = GboardVersionBindings.clipboardAutoSplit.reference,
            classify = { method ->
                val instructions = method.implementation?.instructions
                    ?: error("No instructions in $definingClass->$name")
                when (instructions.count { it.isMethodReference(AUTO_SPLIT_DESCRIPTOR) }) {
                    0 -> VerifiedTransformationState.STOCK
                    1 -> VerifiedTransformationState.PATCHED
                    else -> VerifiedTransformationState.MALFORMED
                }
            },
            mutate = { method ->
                val instructions = method.implementation!!.instructions
                val continueTarget = instructions[0]
                method.addInstructionsWithLabels(
                    0,
                    """
                        ${RuntimeCallEmitter.invoke(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT, "")}
                        move-result v0
                        if-eqz v0, :clipboard_continue_split
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("clipboard_continue_split", continueTarget),
                )
                method
            },
        ),
    )
}

internal fun MutableMethod.applyClipHandledObserver() {
    applyVerified(
        VerifiedTransformationPlan(
            targetName = GboardVersionBindings.clipboardHandleItems.reference,
            classify = { method ->
                val instructions = method.implementation?.instructions
                    ?: error("No instructions in $definingClass->$name")
                when (instructions.count { it.isMethodReference(CLIP_HANDLED_DESCRIPTOR) }) {
                    0 -> VerifiedTransformationState.STOCK
                    1 -> VerifiedTransformationState.PATCHED
                    else -> VerifiedTransformationState.MALFORMED
                }
            },
            mutate = { method ->
                method.addInstructions(
                    0,
                    RuntimeCallEmitter.invoke(
                        RuntimeCallId.CLIPBOARD_RUNTIME_ON_CLIP_ITEMS_HANDLED,
                        "p0 .. p1",
                    ),
                )
                method
            },
        ),
    )
}

internal fun MutableMethod.applyProactiveDismissGuard() {
    applyVerified(
        VerifiedTransformationPlan(
            targetName = GboardVersionBindings.clipboardDismissSuggestion.reference,
            classify = { method ->
                val instructions = method.implementation?.instructions
                    ?: error("No instructions in $definingClass->$name")
                when (instructions.count { it.isMethodReference(SUPPRESS_DISMISS_DESCRIPTOR) }) {
                    0 -> VerifiedTransformationState.STOCK
                    1 -> VerifiedTransformationState.PATCHED
                    else -> VerifiedTransformationState.MALFORMED
                }
            },
            mutate = { method ->
                val instructions = method.implementation!!.instructions
                val continueTarget = instructions[0]
                method.addInstructionsWithLabels(
                    0,
                    """
                        ${RuntimeCallEmitter.invoke(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_SUPPRESS_AUTO_PASTE_DISMISS, "p1")}
                        move-result v0
                        if-eqz v0, :clipboard_allow_dismiss
                        return-void
                    """.trimIndent(),
                    ExternalLabel("clipboard_allow_dismiss", continueTarget),
                )
                method
            },
        ),
    )
}
