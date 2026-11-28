package dev.jason.gboardpatches.extension.clipboard;

import android.content.SharedPreferences;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.InputConnection;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import dev.jason.gboardpatches.extension.clipboard.runtime.GboardClipboardRuntime;
import dev.jason.gboardpatches.extension.clipboard.settings.GboardClipboardSettings;
import dev.jason.gboardpatches.extension.clipboardcontentlimit.GboardClipboardContentLimitRuntime;
import dev.jason.gboardpatches.extension.clipboardcontentlimit.GboardClipboardContentLimitSettings;
import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;

@RunWith(RobolectricTestRunner.class)
public final class GboardClipboardPhase1FixTest {
    @Test
    public void autoSplitAndProactivePasteChipSettingsDefaultOnAndGuardTransientDismissal() {
        SharedPreferences prefs = GboardClipboardSettings.preferences(
                RuntimeEnvironment.getApplication());
        prefs.edit().clear().commit();
        GboardClipboardSettings.ensureDefaults(prefs);

        Assert.assertTrue(GboardClipboardSettings.readClipboardDisableAutoSplit(prefs));
        Assert.assertTrue(GboardClipboardSettings.readClipboardPreserveAutoPasteChip(prefs));

        prefs.edit()
                .putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_DISABLE_AUTO_SPLIT, false)
                .putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_PRESERVE_AUTO_PASTE_CHIP, false)
                .commit();
        Assert.assertFalse(GboardClipboardSettings.readClipboardDisableAutoSplit(prefs));
        Assert.assertFalse(GboardClipboardSettings.readClipboardPreserveAutoPasteChip(prefs));

        // Direct guard behavior: reason 7 is transient proactive bar layout reset;
        // reason 0..6 / 8+ remain user/timeout dismissals when chip arrive window isn't active.
        Assert.assertFalse(GboardClipboardRuntime.shouldSuppressAutoPasteDismiss(1));
        Assert.assertFalse(GboardClipboardRuntime.shouldSuppressAutoPasteDismiss(5));
        // Simulating a fresh clip ingestion immediately protects against reason == 7.
        prefs.edit()
                .putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_PRESERVE_AUTO_PASTE_CHIP, true)
                .commit();
        GboardClipboardRuntime.onClipItemsHandled(new Object(), new Object());
        Assert.assertTrue(GboardClipboardRuntime.shouldSuppressAutoPasteDismiss(7));
        Assert.assertFalse(GboardClipboardRuntime.shouldSuppressAutoPasteDismiss(2));
    }

    @Test
    public void characterLimitOverIntMaxIsClampedToPreventNegativeIntOverflow() throws Exception {
        SharedPreferences prefs = GboardClipboardContentLimitSettings.preferences(
                RuntimeEnvironment.getApplication());
        prefs.edit().clear().commit();
        GboardClipboardContentLimitSettings.writeEnabled(prefs, true);
        GboardClipboardContentLimitSettings.writeMaxCharacters(prefs, 3_000_000_000L);

        Method applyMethod = GboardClipboardContentLimitRuntime.class.getDeclaredMethod(
                "applyOverriddenFlagValue",
                String.class,
                Object.class,
                SharedPreferences.class);
        applyMethod.setAccessible(true);
        Object clamped = applyMethod.invoke(
                null,
                "text_clip_item_char_limit",
                Long.valueOf(20_000L),
                prefs);

        Assert.assertEquals(Long.valueOf(Integer.MAX_VALUE), clamped);
        Assert.assertTrue(((Long) clamped).intValue() > 0);
    }

    @Test
    public void selectAllBeforeCopyFallsBackViaExtractedTextWhenGetSelectedTextIsEmptyAsync() {
        List<String> calls = new ArrayList<>();
        ExtractedText extracted = new ExtractedText();
        extracted.text = "Hello WebView";
        extracted.selectionStart = 0;
        extracted.selectionEnd = 0;

        InputConnection connection = (InputConnection) Proxy.newProxyInstance(
                InputConnection.class.getClassLoader(),
                new Class<?>[]{InputConnection.class},
                (proxy, method, args) -> {
                    calls.add(method.getName());
                    switch (method.getName()) {
                        case "getSelectedText":
                            return "";
                        case "performContextMenuAction":
                            calls.add("menu:" + args[0]);
                            return Boolean.TRUE;
                        case "getExtractedText":
                            return extracted;
                        case "setSelection":
                            calls.add("sel:" + args[0] + "," + args[1]);
                            return Boolean.TRUE;
                        default:
                            return null;
                    }
                });

        boolean ok = GboardEditorActions.perform(
                connection, android.R.id.copy, true, () -> true);
        Assert.assertTrue(ok);
        Assert.assertTrue(calls.contains("menu:" + android.R.id.selectAll));
        Assert.assertTrue(calls.contains("sel:0," + extracted.text.length()));
        Assert.assertTrue(calls.contains("menu:" + android.R.id.copy));
    }
}
