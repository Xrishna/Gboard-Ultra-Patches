package dev.jason.gboardpatches.extension.advancedvoice;

/** Resolves the effective voice backend selected by the Patches settings (non-Rambler). */
public enum GboardVoiceInputMode {
    STANDARD,
    ADVANCED;

    public static GboardVoiceInputMode resolve(boolean enhancedVoiceEnabled,
            String selectedBackend) {
        return enhancedVoiceEnabled ? ADVANCED : STANDARD;
    }
}

