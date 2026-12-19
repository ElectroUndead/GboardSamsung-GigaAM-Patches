package dev.electroundead.gboardvoice;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class VoiceHistoryOverlay {
    private static final String TAG_BTN = "gigaam_history_quick_btn";
    private static final String TAG_PANEL = "gigaam_history_quick_panel";

    private VoiceHistoryOverlay() {}

    public static void attachToInputView(InputMethodService ims) {
        if (ims == null) return;
        Dialog dlg = ims.getWindow();
        if (dlg == null) return;
        Window win = dlg.getWindow();
        if (win == null) return;
        View decor = win.getDecorView();
        if (!(decor instanceof ViewGroup)) return;

        ViewGroup root = (ViewGroup) decor;
        boolean enabled = VoiceSettings.isShowHistoryButton(ims);

        View existingBtn = root.findViewWithTag(TAG_BTN);
        if (!enabled) {
            if (existingBtn != null && existingBtn.getParent() instanceof ViewGroup) {
                ((ViewGroup) existingBtn.getParent()).removeView(existingBtn);
            }
            dismissPanel(ims);
            return;
        }
        if (existingBtn != null) {
            existingBtn.setVisibility(View.VISIBLE);
            return;
        }

        // Prefer attaching directly into Gboard's header / access-points bar if found
        ViewGroup headerBar = findHeaderBar(root);
        TextView btn = buildQuickButton(ims);
        if (headerBar instanceof LinearLayout) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ims, 34), dp(ims, 34));
            lp.gravity = Gravity.CENTER_VERTICAL;
            lp.setMargins(dp(ims, 2), 0, dp(ims, 2), 0);
            headerBar.addView(btn, lp);
        } else {
            FrameLayout host = findBestFrameHost(root);
            if (host == null) return;
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(ims, 34), dp(ims, 34));
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(ims, 6);
            lp.rightMargin = dp(ims, 48);
            host.addView(btn, lp);
        }
    }

    public static void dismissPanel(InputMethodService ims) {
        if (ims == null) return;
        Dialog dlg = ims.getWindow();
        if (dlg == null || dlg.getWindow() == null) return;
        View decor = dlg.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        View panel = decor.findViewWithTag(TAG_PANEL);
        if (panel != null && panel.getParent() instanceof ViewGroup) {
            ((ViewGroup) panel.getParent()).removeView(panel);
        }
    }

    private static TextView buildQuickButton(InputMethodService ims) {
        boolean dark = isDark(ims);
        TextView btn = new TextView(ims);
        btn.setTag(TAG_BTN);
        btn.setText("\uD83D\uDD52");
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        btn.setGravity(Gravity.CENTER);
        btn.setContentDescription("История диктовок");
        btn.setClickable(true);
        btn.setFocusable(false);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(dark ? 0x33FFFFFF : 0x18000000);
        btn.setBackground(bg);

        btn.setOnClickListener(v -> togglePanel(ims));
        return btn;
    }

    private static void togglePanel(InputMethodService ims) {
        Dialog dlg = ims.getWindow();
        if (dlg == null || dlg.getWindow() == null) return;
        View decor = dlg.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;

        View existing = decor.findViewWithTag(TAG_PANEL);
        if (existing != null) {
            dismissPanel(ims);
            return;
        }

        FrameLayout host = findBestFrameHost((ViewGroup) decor);
        if (host == null) return;

        boolean dark = isDark(ims);
        int bgColor = dark ? 0xF51A1C1E : 0xF5F6F7F9;
        int cardColor = dark ? 0xFF25282C : 0xFFFFFFFF;
        int textPrimary = dark ? 0xFFF2F4F7 : 0xFF14161A;
        int textSecondary = dark ? 0xFF9EA4B0 : 0xFF667085;
        int accent = dark ? 0xFF5EA3FF : 0xFF0B6BFF;

        LinearLayout panel = new LinearLayout(ims);
        panel.setTag(TAG_PANEL);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(bgColor);
        panel.setClickable(true);
        panel.setPadding(dp(ims, 12), dp(ims, 8), dp(ims, 12), dp(ims, 10));

        // Top bar
        LinearLayout top = new LinearLayout(ims);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(ims, 4), dp(ims, 2), dp(ims, 2), dp(ims, 8));

        TextView title = new TextView(ims);
        title.setText("История диктовок");
        title.setTextColor(textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        List<VoiceSettings.HistoryEntry> items = VoiceSettings.getHistory(ims);
        if (!items.isEmpty()) {
            TextView clearBtn = new TextView(ims);
            clearBtn.setText("Очистить");
            clearBtn.setTextColor(accent);
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            clearBtn.setPadding(dp(ims, 10), dp(ims, 4), dp(ims, 10), dp(ims, 4));
            clearBtn.setOnClickListener(v -> {
                VoiceSettings.clearHistory(ims);
                Toast.makeText(ims, "История очищена", Toast.LENGTH_SHORT).show();
                dismissPanel(ims);
            });
            top.addView(clearBtn);
        }

        TextView closeBtn = new TextView(ims);
        closeBtn.setText("\u2715");
        closeBtn.setTextColor(textSecondary);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        closeBtn.setPadding(dp(ims, 10), dp(ims, 4), dp(ims, 6), dp(ims, 4));
        closeBtn.setOnClickListener(v -> dismissPanel(ims));
        top.addView(closeBtn);
        panel.addView(top);

        // Scrollable list
        ScrollView scroll = new ScrollView(ims);
        scroll.setFillViewport(true);
        LinearLayout list = new LinearLayout(ims);
        list.setOrientation(LinearLayout.VERTICAL);

        if (items.isEmpty()) {
            TextView empty = new TextView(ims);
            empty.setText("Пока пусто — здесь появятся все надиктованные фразы. Нажмите на любую, чтобы вставить в чат или скопировать.");
            empty.setTextColor(textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(ims, 16), dp(ims, 28), dp(ims, 16), dp(ims, 28));
            list.addView(empty);
        } else {
            SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
            for (VoiceSettings.HistoryEntry entry : items) {
                LinearLayout row = new LinearLayout(ims);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(ims, 12), dp(ims, 9), dp(ims, 8), dp(ims, 9));
                GradientDrawable rowBg = new GradientDrawable();
                rowBg.setColor(cardColor);
                rowBg.setCornerRadius(dp(ims, 12));
                row.setBackground(rowBg);

                LinearLayout textCol = new LinearLayout(ims);
                textCol.setOrientation(LinearLayout.VERTICAL);

                if (entry.timestamp > 0) {
                    TextView ts = new TextView(ims);
                    ts.setText(fmt.format(new Date(entry.timestamp)));
                    ts.setTextColor(textSecondary);
                    ts.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                    textCol.addView(ts);
                }

                TextView body = new TextView(ims);
                body.setText(entry.text);
                body.setTextColor(textPrimary);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                body.setMaxLines(3);
                textCol.addView(body);

                textCol.setOnClickListener(v -> {
                    insertIntoEditor(ims, entry.text);
                    dismissPanel(ims);
                });
                row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView copyBtn = new TextView(ims);
                copyBtn.setText("Копир.");
                copyBtn.setTextColor(accent);
                copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
                copyBtn.setPadding(dp(ims, 10), dp(ims, 6), dp(ims, 8), dp(ims, 6));
                copyBtn.setOnClickListener(v -> copyToClipboard(ims, entry.text));
                row.addView(copyBtn);

                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowLp.bottomMargin = dp(ims, 6);
                list.addView(row, rowLp);
            }
        }

        scroll.addView(list);
        panel.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        host.addView(panel, panelLp);
    }

    private static void insertIntoEditor(InputMethodService ims, String text) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic != null) {
                CharSequence before = ic.getTextBeforeCursor(2, 0);
                String out = text;
                if (before != null && before.length() > 0) {
                    char last = before.charAt(before.length() - 1);
                    if (!Character.isWhitespace(last) && last != '(' && last != '[' && last != '"') {
                        out = " " + out;
                    }
                }
                ic.commitText(out, 1);
            }
            if (VoiceSettings.isCopyToClipboard(ims)) {
                copyToClipboard(ims, text);
            }
        } catch (Throwable ignored) {}
    }

    private static void copyToClipboard(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("GigaAM", text));
                Toast.makeText(ctx, "Скопировано в буфер", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {}
    }

    private static ViewGroup findHeaderBar(ViewGroup root) {
        if (root == null) return null;
        String name = resolveIdName(root);
        if (name != null && (name.equals("access_points_bar")
                || name.equals("keyboard_header_view_holder")
                || name.contains("access_points_bar"))) {
            return root;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof ViewGroup) {
                ViewGroup found = findHeaderBar((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static FrameLayout findBestFrameHost(ViewGroup root) {
        if (root == null) return null;
        View inputArea = root.findViewById(android.R.id.inputArea);
        if (inputArea instanceof FrameLayout) {
            return (FrameLayout) inputArea;
        }
        if (root instanceof FrameLayout) {
            return (FrameLayout) root;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof FrameLayout) {
                return (FrameLayout) child;
            }
        }
        return null;
    }

    private static String resolveIdName(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return null;
        try {
            return view.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isDark(Context ctx) {
        int mode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
