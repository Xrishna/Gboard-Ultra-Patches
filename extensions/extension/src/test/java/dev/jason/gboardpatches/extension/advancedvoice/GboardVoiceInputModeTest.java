package dev.jason.gboardpatches.extension.advancedvoice;

import org.junit.Assert;
import org.junit.Test;

public final class GboardVoiceInputModeTest {
    @Test
    public void masterOffAlwaysSelectsStandard() {
        Assert.assertEquals(GboardVoiceInputMode.STANDARD,
                GboardVoiceInputMode.resolve(false, GboardAdvancedVoiceSettings.BACKEND_ADVANCED));
        Assert.assertEquals(GboardVoiceInputMode.STANDARD,
                GboardVoiceInputMode.resolve(false, "unknown"));
    }

    @Test
    public void enabledMasterSelectsAdvancedAndDefaultsSafely() {
        Assert.assertEquals(GboardVoiceInputMode.ADVANCED,
                GboardVoiceInputMode.resolve(true, GboardAdvancedVoiceSettings.BACKEND_ADVANCED));
        Assert.assertEquals(GboardVoiceInputMode.ADVANCED,
                GboardVoiceInputMode.resolve(true, "unknown"));
        Assert.assertEquals(GboardVoiceInputMode.ADVANCED,
                GboardVoiceInputMode.resolve(true, null));
    }
}
