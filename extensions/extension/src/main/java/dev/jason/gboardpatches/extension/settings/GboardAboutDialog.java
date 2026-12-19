package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Full-screen "About GboardSamsung" dialog matching SBrowserX's layout and live GitHub update check.
 */
final class GboardAboutDialog {
    static final String GITHUB_URL = "https://github.com/vortexnode/GboardSamsung";
    static final String TELEGRAM_URL = "https://t.me/vortex_node";
    static final String MORPHE_SOURCE_URL =
            "https://raw.githubusercontent.com/vortexnode/GboardSamsung/main/patches-bundle.json";
    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/vortexnode/GboardSamsung/releases/latest";

    private GboardAboutDialog() {
    }

    static void show(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            GboardChangelogLocales.Ui ui = GboardChangelogLocales.ui(activity);
            Dialog dialog = new Dialog(activity, android.R.style.Theme_NoTitleBar_Fullscreen);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            int bg = nightMode ? 0xFF0B0E14 : 0xFFF2F4F8;
            int cardBgColor = nightMode ? 0xFF161B24 : 0xFFFFFFFF;
            int cardStroke = nightMode ? 0x22FFFFFF : 0x18243348;
            int dividerColor = nightMode ? 0x22FFFFFF : 0x14243348;
            int textPrimary = nightMode ? 0xFFEDF1F7 : 0xFF141820;
            int textSecondary = nightMode ? 0xFF8592A6 : 0xFF4B5565;
            int accentBlue = nightMode ? 0xFF7AB2FF : 0xFF0A66FF;
            int btnCheckBg = nightMode ? 0xFF1F3354 : 0xFFDCE8FF;

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(bg);
            root.setPadding(dp(activity, 18), dp(activity, 18), dp(activity, 18), dp(activity, 24));

            // Top bar with back chevron
            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            TextView back = new TextView(activity);
            back.setText("\u2039");
            back.setTextColor(accentBlue);
            back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 36);
            back.setPadding(dp(activity, 4), 0, dp(activity, 16), 0);
            back.setClickable(true);
            back.setFocusable(true);
            back.setOnClickListener(v -> dialog.dismiss());
            topBar.addView(back);
            root.addView(topBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48)));

            // Centered identity & info block
            LinearLayout center = new LinearLayout(activity);
            center.setOrientation(LinearLayout.VERTICAL);
            center.setGravity(Gravity.CENTER);

            TextView brand = new TextView(activity);
            brand.setText("GboardSamsung");
            brand.setTextColor(accentBlue);
            brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
            brand.setTypeface(Typeface.DEFAULT_BOLD);
            brand.setGravity(Gravity.CENTER);
            center.addView(brand);

            TextView versionTv = new TextView(activity);
            versionTv.setText(String.format(ui.about_version_fmt, GboardWhatsNewSheet.CURRENT_PATCHES_VERSION));
            versionTv.setTextColor(textPrimary);
            versionTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            versionTv.setTypeface(Typeface.DEFAULT_BOLD);
            versionTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vLp.topMargin = dp(activity, 10);
            center.addView(versionTv, vLp);

            TextView statusTv = new TextView(activity);
            statusTv.setText(ui.about_checking);
            statusTv.setTextColor(textSecondary);
            statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            statusTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.topMargin = dp(activity, 8);
            sLp.bottomMargin = dp(activity, 26);
            center.addView(statusTv, sLp);

            // Info card (Base Gboard + Package)
            LinearLayout infoCard = new LinearLayout(activity);
            infoCard.setOrientation(LinearLayout.VERTICAL);
            infoCard.setPadding(dp(activity, 18), dp(activity, 16), dp(activity, 18), dp(activity, 16));
            GradientDrawable icBg = new GradientDrawable();
            icBg.setColor(cardBgColor);
            icBg.setCornerRadius(dp(activity, 18));
            icBg.setStroke(dp(activity, 1), cardStroke);
            infoCard.setBackground(icBg);

            infoCard.addView(buildInfoRow(
                    activity, ui.about_base_label, GboardChangelogLocales.GBOARD_BASE_VERSION,
                    textSecondary, textPrimary, false));

            View div = new View(activity);
            div.setBackgroundColor(dividerColor);
            LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1)));
            divLp.topMargin = dp(activity, 12);
            divLp.bottomMargin = dp(activity, 12);
            infoCard.addView(div, divLp);

            infoCard.addView(buildInfoRow(
                    activity, ui.about_package_label, activity.getPackageName(),
                    textSecondary, textPrimary, true));

            center.addView(infoCard, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            root.addView(center, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // Bottom 4 pill buttons
            final String[] latestReleaseUrl = new String[] {GITHUB_URL + "/releases/latest"};

            LinearLayout buttons = new LinearLayout(activity);
            buttons.setOrientation(LinearLayout.VERTICAL);

            buttons.addView(buildPillButton(
                    activity,
                    ui.about_btn_check,
                    btnCheckBg,
                    Color.TRANSPARENT,
                    accentBlue,
                    () -> checkForUpdates(activity, ui, statusTv, latestReleaseUrl)),
                    pillLp(activity, 10));

            buttons.addView(buildPillButton(
                    activity,
                    "GitHub (vortexnode/GboardSamsung)",
                    nightMode ? 0x227C3AED : 0x167C3AED,
                    nightMode ? 0xAA8B5CF6 : 0x887C3AED,
                    nightMode ? 0xFFC4B5FD : 0xFF6D28D9,
                    () -> openUrl(activity, GITHUB_URL)),
                    pillLp(activity, 10));

            buttons.addView(buildPillButton(
                    activity,
                    "Telegram (@vortex_node)",
                    nightMode ? 0x220284C7 : 0x140284C7,
                    nightMode ? 0xAA38BDF8 : 0x880284C7,
                    nightMode ? 0xFF7DD3FC : 0xFF0369A1,
                    () -> openUrl(activity, TELEGRAM_URL)),
                    pillLp(activity, 10));

            buttons.addView(buildPillButton(
                    activity,
                    ui.about_btn_morphe,
                    nightMode ? 0x22059669 : 0x14059669,
                    nightMode ? 0xAA10B981 : 0x88059669,
                    nightMode ? 0xFF34D399 : 0xFF047857,
                    () -> openUrl(activity, MORPHE_SOURCE_URL)),
                    pillLp(activity, 0));

            root.addView(buttons);
            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(bg));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }

            statusTv.setOnClickListener(v -> openUrl(activity, latestReleaseUrl[0]));
            dialog.show();
            checkForUpdates(activity, ui, statusTv, latestReleaseUrl);
        } catch (Throwable ignored) {
        }
    }

    private static View buildInfoRow(
            Context context,
            String label,
            String value,
            int labelColor,
            int valueColor,
            boolean ellipsizeMiddle) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelTv = new TextView(context);
        labelTv.setText(label);
        labelTv.setTextColor(labelColor);
        labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lLp.rightMargin = dp(context, 12);
        row.addView(labelTv, lLp);

        TextView valueTv = new TextView(context);
        valueTv.setText(value);
        valueTv.setTextColor(valueColor);
        valueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        valueTv.setTypeface(Typeface.DEFAULT_BOLD);
        valueTv.setGravity(Gravity.END);
        valueTv.setSingleLine(true);
        if (ellipsizeMiddle) {
            valueTv.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        }
        row.addView(valueTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        return row;
    }

    private static View buildPillButton(
            Context context,
            String text,
            int fill,
            int stroke,
            int textColor,
            Runnable onClick) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(context, 999));
        if (stroke != Color.TRANSPARENT) {
            bg.setStroke(
                    Math.max(1, Math.round(1.2f * context.getResources().getDisplayMetrics().density)),
                    stroke);
        }
        btn.setBackground(bg);
        btn.setOnClickListener(v -> {
            if (onClick != null) {
                onClick.run();
            }
        });
        return btn;
    }

    private static LinearLayout.LayoutParams pillLp(Context context, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 50));
        lp.bottomMargin = dp(context, bottomDp);
        return lp;
    }

    private static void checkForUpdates(
            Activity activity,
            GboardChangelogLocales.Ui ui,
            TextView statusTv,
            String[] latestReleaseUrl) {
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> statusTv.setText(ui.about_checking));
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(LATEST_RELEASE_API);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "GboardSamsung-App");
                int code = conn.getResponseCode();
                if (code != 200) {
                    main.post(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            statusTv.setText(ui.about_check_failed);
                        }
                    });
                    return;
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }
                JSONObject json = new JSONObject(sb.toString());
                String tag = json.optString("tag_name", "").trim();
                String htmlUrl = json.optString("html_url", "").trim();
                if (!htmlUrl.isEmpty()) {
                    latestReleaseUrl[0] = htmlUrl;
                }
                String cleanTag = tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
                int cmp = GboardWhatsNewSheet.compareVersions(
                        cleanTag, GboardWhatsNewSheet.CURRENT_PATCHES_VERSION);
                main.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    if (!cleanTag.isEmpty() && cmp > 0) {
                        statusTv.setText(String.format(ui.about_update_available_fmt, cleanTag));
                        statusTv.setTextColor(0xFF7AB2FF);
                    } else {
                        statusTv.setText(ui.about_up_to_date);
                    }
                });
            } catch (Throwable ignored) {
                main.post(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        statusTv.setText(ui.about_check_failed);
                    }
                });
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }, "gboard-about-update-check").start();
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
