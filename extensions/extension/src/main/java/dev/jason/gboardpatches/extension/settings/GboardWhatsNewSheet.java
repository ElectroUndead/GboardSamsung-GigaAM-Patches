package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Displays the SBrowserX-styled "What's New" dialog backed by GboardChangelogLocales:
 * rounded dark/light container, blue version pill badge, color-tinted bordered cards,
 * verbatim "From the author" card, and sticky blue OK button (no blocking checkbox,
 * no embedded history accordion).
 */
final class GboardWhatsNewSheet {
    static final String CURRENT_PATCHES_VERSION = GboardChangelogLocales.CURRENT_VERSION;

    static final class ReleaseEntry {
        final String version;
        final int summaryResId;
        final int[] itemResIds;
        final boolean hasV419Previews;

        ReleaseEntry(String version, int summaryResId, int[] itemResIds, boolean hasV419Previews) {
            this.version = version;
            this.summaryResId = summaryResId;
            this.itemResIds = itemResIds;
            this.hasV419Previews = hasV419Previews;
        }
    }

    // Preserved for unit-test compatibility (GboardV418UnitTest, GboardV420UnitTest).
    private static final List<ReleaseEntry> RELEASES = Collections.unmodifiableList(Arrays.asList(
            new ReleaseEntry("4.26.0", 0, new int[0], false),
            new ReleaseEntry("4.25.1", 0, new int[0], false),
            new ReleaseEntry("4.25.0", 0, new int[0], false),
            new ReleaseEntry("4.24.0", 0, new int[0], false),
            new ReleaseEntry("4.23.0", 0, new int[0], false),
            new ReleaseEntry("4.22.0", 0, new int[0], false),
            new ReleaseEntry("4.21.0", 0, new int[0], false),
            new ReleaseEntry("4.20.0", 0, new int[0], false),
            new ReleaseEntry("4.19.0", 0, new int[0], true),
            new ReleaseEntry("4.18.0", 0, new int[0], false)
    ));

    private GboardWhatsNewSheet() {
    }

    static boolean shouldShowForVersion(String lastSeenVersion) {
        return !CURRENT_PATCHES_VERSION.equals(lastSeenVersion);
    }

    static int compareVersions(String a, String b) {
        int[] pa = parseSemver(a);
        int[] pb = parseSemver(b);
        for (int i = 0; i < 3; i++) {
            if (pa[i] != pb[i]) {
                return Integer.compare(pa[i], pb[i]);
            }
        }
        return 0;
    }

    private static int[] parseSemver(String raw) {
        int[] out = new int[] {0, 0, 0};
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        String clean = raw.trim();
        if (clean.startsWith("v") || clean.startsWith("V")) {
            clean = clean.substring(1);
        }
        int dash = clean.indexOf('-');
        if (dash >= 0) {
            clean = clean.substring(0, dash);
        }
        String[] parts = clean.split("\\.");
        for (int i = 0; i < Math.min(3, parts.length); i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    static List<ReleaseEntry> resolveReleasesToDisplay(String lastSeenVersion) {
        if (lastSeenVersion == null || lastSeenVersion.trim().isEmpty()) {
            return Collections.singletonList(RELEASES.get(0));
        }
        List<ReleaseEntry> missed = new ArrayList<>();
        for (ReleaseEntry entry : RELEASES) {
            if (compareVersions(entry.version, lastSeenVersion) > 0) {
                missed.add(entry);
            }
        }
        if (missed.isEmpty()) {
            return Collections.singletonList(RELEASES.get(0));
        }
        return missed;
    }

    static void maybeShow(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!GboardPatchesSettings.isUserUnlocked(activity)) {
            return;
        }
        String lastSeen = GboardPatchesSettings.getLastSeenWhatsNewVersion(activity);
        if (!shouldShowForVersion(lastSeen)) {
            return;
        }
        GboardPatchesSettings.setLastSeenWhatsNewVersion(activity, CURRENT_PATCHES_VERSION);
        show(activity, nightMode);
    }

    public static void show(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            GboardChangelogLocales.Ui ui = GboardChangelogLocales.ui(activity);
            GboardChangelogLocales.CurrentRelease release =
                    GboardChangelogLocales.currentRelease(activity);

            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int outerSurface = nightMode ? 0xFF171A21 : 0xFFF8F9FC;
            int outerStroke = nightMode ? 0x26FFFFFF : 0x1A000000;
            int textPrimary = nightMode ? 0xFFF1F3F4 : 0xFF191C20;
            int textBody = nightMode ? 0xFFE2E6EC : 0xFF2C2F36;
            int badgeBgColor = 0xFF2B6EF2;
            int okBtnColor = nightMode ? 0xFF4B8BF5 : 0xFF0381FE;

            FrameLayout root = new FrameLayout(activity);
            int padH = dp(activity, 16);
            int padV = dp(activity, 22);
            root.setPadding(padH, padV, padH, padV);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 18);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(outerSurface);
            cardBg.setCornerRadius(dp(activity, 28));
            cardBg.setStroke(dp(activity, 1), outerStroke);
            card.setBackground(cardBg);

            // Header: title + blue version badge pill
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.bottomMargin = dp(activity, 14);

            TextView titleView = new TextView(activity);
            titleView.setText(ui.whats_new_dialog_title);
            titleView.setTextColor(textPrimary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = dp(activity, 10);
            header.addView(titleView, titleLp);

            TextView badge = new TextView(activity);
            badge.setText("v" + CURRENT_PATCHES_VERSION);
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(badgeBgColor);
            badgeBg.setCornerRadius(dp(activity, 999));
            badge.setBackground(badgeBg);
            header.addView(badge);
            card.addView(header, headerLp);

            // Scrollable tinted cards
            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout cardsColumn = new LinearLayout(activity);
            cardsColumn.setOrientation(LinearLayout.VERTICAL);

            if (release.highlights != null && !release.highlights.isEmpty()) {
                cardsColumn.addView(buildTextCard(
                        activity,
                        ui.section_highlights,
                        release.highlights,
                        nightMode ? 0xFFF87171 : 0xFFDC2626,
                        nightMode ? 0x24F87171 : 0x14DC2626,
                        nightMode ? 0x99F87171 : 0x77DC2626,
                        textBody),
                        cardMarginLp(activity, 12));
            }

            if (release.features != null && release.features.length > 0) {
                cardsColumn.addView(buildBulletsCard(
                        activity,
                        ui.section_features,
                        release.features,
                        nightMode ? 0xFF34D399 : 0xFF059669,
                        nightMode ? 0x2210B981 : 0x14059669,
                        nightMode ? 0x9910B981 : 0x77059669,
                        textBody),
                        cardMarginLp(activity, 12));
            }

            if (release.fixes != null && release.fixes.length > 0) {
                cardsColumn.addView(buildBulletsCard(
                        activity,
                        ui.section_fixes,
                        release.fixes,
                        nightMode ? 0xFF60A5FA : 0xFF0381FE,
                        nightMode ? 0x223B82F6 : 0x140381FE,
                        nightMode ? 0x993B82F6 : 0x770381FE,
                        textBody),
                        cardMarginLp(activity, 12));
            }

            if (release.issues != null && release.issues.length > 0) {
                cardsColumn.addView(buildBulletsCard(
                        activity,
                        ui.section_issues,
                        release.issues,
                        nightMode ? 0xFF2DD4BF : 0xFF0D9488,
                        nightMode ? 0x2214B8A6 : 0x140D9488,
                        nightMode ? 0x9914B8A6 : 0x770D9488,
                        textBody),
                        cardMarginLp(activity, 12));
            }

            if (release.authorNote != null && !release.authorNote.isEmpty()) {
                cardsColumn.addView(buildTextCard(
                        activity,
                        ui.section_author,
                        release.authorNote,
                        nightMode ? 0xFFC084FC : 0xFF7C3AED,
                        nightMode ? 0x24A855F7 : 0x147C3AED,
                        nightMode ? 0x99A855F7 : 0x777C3AED,
                        textBody),
                        cardMarginLp(activity, 0));
            }

            scroll.addView(cardsColumn);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            card.addView(scroll, scrollLp);

            // Sticky blue OK button
            Button okBtn = new Button(activity);
            okBtn.setAllCaps(false);
            okBtn.setText(ui.ok);
            okBtn.setTextColor(Color.WHITE);
            okBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            okBtn.setTypeface(Typeface.DEFAULT_BOLD);
            okBtn.setStateListAnimator(null);
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setColor(okBtnColor);
            btnBg.setCornerRadius(dp(activity, 999));
            okBtn.setBackground(btnBg);
            okBtn.setOnClickListener(v -> dialog.dismiss());

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48));
            btnLp.topMargin = dp(activity, 14);
            card.addView(okBtn, btnLp);

            root.addView(card, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                int width = Math.min(dm.widthPixels, dp(activity, 480));
                int maxHeight = Math.round(dm.heightPixels * 0.82f);
                window.setLayout(width, maxHeight);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(nightMode ? 0.68f : 0.45f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    window.getAttributes().setBlurBehindRadius(dp(activity, 20));
                }
            }

            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    private static View buildTextCard(
            Context context,
            String sectionTitle,
            String bodyText,
            int accent,
            int fill,
            int stroke,
            int bodyColor) {
        LinearLayout box = makeCardBox(context, fill, stroke);
        box.addView(makeSectionTitle(context, sectionTitle, accent));
        TextView body = new TextView(context);
        body.setText(bodyText);
        body.setTextColor(bodyColor);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        body.setLineSpacing(dp(context, 3), 1.08f);
        box.addView(body);
        return box;
    }

    private static View buildBulletsCard(
            Context context,
            String sectionTitle,
            String[] items,
            int accent,
            int fill,
            int stroke,
            int bodyColor) {
        LinearLayout box = makeCardBox(context, fill, stroke);
        box.addView(makeSectionTitle(context, sectionTitle, accent));
        for (int i = 0; i < items.length; i++) {
            TextView tv = new TextView(context);
            tv.setText("\u2022 " + items[i]);
            tv.setTextColor(bodyColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            tv.setLineSpacing(dp(context, 3), 1.08f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < items.length - 1) {
                lp.bottomMargin = dp(context, 10);
            }
            box.addView(tv, lp);
        }
        return box;
    }

    private static LinearLayout makeCardBox(Context context, int fill, int stroke) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(context, 18));
        bg.setStroke(
                Math.max(1, Math.round(1.2f * context.getResources().getDisplayMetrics().density)),
                stroke);
        box.setBackground(bg);
        return box;
    }

    private static TextView makeSectionTitle(Context context, String title, int color) {
        TextView tv = new TextView(context);
        tv.setText(title);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(context, 8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static LinearLayout.LayoutParams cardMarginLp(Context context, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(context, bottomDp);
        return lp;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
