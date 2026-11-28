package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

import org.junit.Assert.assertEquals
import org.junit.Test

class RuntimeAbiVerifierTest {
    @Test
    fun `reports a missing runtime method through the ABI verification seam`() {
        val inventory = RuntimeArtifactInventory { _, _ -> emptyList() }

        val mismatches = RuntimeAbiVerifier.verify(
            calls = listOf(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT),
            inventory = inventory,
        )

        assertEquals(
            listOf(
                RuntimeAbiMismatch.MissingMethod(
                    RuntimeAbi(
                        owner = "Ldev/jason/gboardpatches/extension/clipboard/GboardClipboardRuntime;",
                        name = "shouldDisableAutoSplit",
                        parameters = emptyList(),
                        returnType = "Z",
                        isStatic = true,
                    )
                )
            ),
            mismatches,
        )
    }

    @Test
    fun `reports a runtime method with the wrong descriptor`() {
        val inventory = RuntimeArtifactInventory { owner, name ->
            listOf(
                RuntimeArtifactMethod(
                    owner = owner,
                    name = name,
                    descriptor = "()V",
                    isStatic = true,
                )
            )
        }

        val mismatches = RuntimeAbiVerifier.verify(
            calls = listOf(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT),
            inventory = inventory,
        )

        assertEquals(
            listOf(
                RuntimeAbiMismatch.WrongDescriptor(
                    expected = RuntimeAbiCatalog.abi(
                        RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT
                    ),
                    actualDescriptors = listOf("()V"),
                )
            ),
            mismatches,
        )
    }

    @Test
    fun `reports a runtime method with the wrong static access`() {
        val expected = RuntimeAbiCatalog.abi(
            RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT
        )
        val inventory = RuntimeArtifactInventory { owner, name ->
            listOf(
                RuntimeArtifactMethod(
                    owner = owner,
                    name = name,
                    descriptor = expected.descriptor,
                    isStatic = false,
                )
            )
        }

        val mismatches = RuntimeAbiVerifier.verify(
            calls = listOf(RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_DISABLE_AUTO_SPLIT),
            inventory = inventory,
        )

        assertEquals(
            listOf(
                RuntimeAbiMismatch.WrongStaticAccess(
                    expected = expected,
                    actualIsStatic = false,
                )
            ),
            mismatches,
        )
    }
}
