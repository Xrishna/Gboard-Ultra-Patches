package dev.jason.gboardpatches.extension.frostedglass;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardFrostedGlassPhase1FixTest {
    @Test
    public void suggestionChipsAreTargetedWhileCandidateKeysRemainExcluded() {
        for (String chipTag : new String[]{
                ".bg-chip-item-suggestion",
                ".bg-chip-item-suggestion-widget",
                ".item-ripple.on-surface.bg-chip-item-suggestion",
                ".suggestion-chip-color-red",
                ".candidates",
                ".tab.in-keyboard-header-area"
        }) {
            Assert.assertTrue("Expected chip tag targeted: " + chipTag,
                    GboardFrostedGlassRuntime.targetKinds(chipTag) != 0);
            Assert.assertTrue("Expected isSuggestionChipTag: " + chipTag,
                    GboardFrostedGlassRuntime.isSuggestionChipTag(chipTag));
        }

        for (String candidateKeyTag : new String[]{
                ".keytop.for-candidate-key",
                ".keytop.for-candidate-key.with-popup"
        }) {
            Assert.assertEquals(candidateKeyTag, 0,
                    GboardFrostedGlassRuntime.targetKinds(candidateKeyTag));
        }
    }

    @Test
    public void blurBackendAndSuggestionChipPreferencesSanitizeAndPersist() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = dev.jason.gboardpatches.extension.settings
                .GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();
        GboardFrostedGlassSettings.ensureDefaults(prefs);

        Assert.assertEquals(GboardFrostedGlassSettings.BACKEND_AUTO,
                GboardFrostedGlassSettings.readBlurBackend(prefs));
        Assert.assertTrue(
                GboardFrostedGlassSettings.readSuggestionChipTransparencyEnabled(prefs));

        Assert.assertTrue(GboardFrostedGlassSettings.writeBlurBackend(
                context, GboardFrostedGlassSettings.BACKEND_RENDERNODE));
        Assert.assertEquals(GboardFrostedGlassSettings.BACKEND_RENDERNODE,
                GboardFrostedGlassSettings.readBlurBackend(prefs));

        Assert.assertTrue(GboardFrostedGlassSettings.writeBlurBackend(context, "invalid_mode"));
        Assert.assertEquals(GboardFrostedGlassSettings.BACKEND_AUTO,
                GboardFrostedGlassSettings.readBlurBackend(prefs));

        Assert.assertTrue(GboardFrostedGlassSettings.writeSuggestionChipTransparencyEnabled(
                context, false));
        Assert.assertFalse(
                GboardFrostedGlassSettings.readSuggestionChipTransparencyEnabled(prefs));
    }
}
