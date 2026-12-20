package dev.jason.gboardpatches.extension.fastaccessbar;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/**
 * Samsung One UI-style per-app picker for Gboard's top Emoji Fast-Access Bar (#61).
 */
public final class GboardFastAccessBarSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private final Context context;

    public GboardFastAccessBarSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return GboardFastAccessBarSettings.localized(
                context,
                "Панель эмодзи сверху",
                "Top emoji fast-access bar");
    }

    @Override
    public String getEntrySummary() {
        return GboardFastAccessBarSettings.buildSummary(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BOLT;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host != null && host.getContext() != null ? host.getContext() : context;
        String title = getEntryTitle();
        String badge = "EMOJI BAR";
        String summary = GboardFastAccessBarSettings.localized(
                ctx,
                "Выберите, в каких приложениях показывать верхнюю панель быстрого доступа к эмодзи. Штатный переключатель Gboard (Эмодзи, стикеры и GIF -> Панель быстрого доступа) должен быть включён.",
                "Choose which apps display the top emoji fast-access bar. Gboard's own switch (Emoji, stickers & GIFs -> Fast access bar) must be enabled.");

        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.CustomViewRow(AppPickerView::new));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(null, rows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                null);
    }

    private static final class AppEntry {
        final String packageName;
        final String label;
        final boolean isSystem;
        final Drawable icon;

        AppEntry(String packageName, String label, boolean isSystem, Drawable icon) {
            this.packageName = packageName;
            this.label = label;
            this.isSystem = isSystem;
            this.icon = icon;
        }
    }

    private static final class AppPickerView extends LinearLayout {
        private final GboardPatchesSettingsContract.FeatureHost host;
        private final boolean dark;
        private final int cardBg;
        private final int cardStroke;
        private final int pillBg;
        private final int accent;
        private final int accentSoft;
        private final int textPrimary;
        private final int textSecondary;
        private final int rippleColor;

        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private final List<AppEntry> allApps = new ArrayList<AppEntry>();
        private final Map<String, View> unused = new HashMap<String, View>();

        private TextView tabAllExcept;
        private TextView tabOnlySelected;
        private TextView statusLabel;
        private TextView chipSystem;
        private TextView chipClear;
        private TextView applyBtn;
        private EditText searchInput;
        private View clearSearchBtn;
        private ProgressBar loadingBar;
        private TextView emptyLabel;
        private LinearLayout listContainer;

        private String query = "";
        private boolean dirty = false;
        private boolean loaded = false;

        AppPickerView(GboardPatchesSettingsContract.FeatureHost host) {
            super(host.getContext());
            this.host = host;
            Context ctx = getContext();
            int nightMask = ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            this.dark = nightMask == Configuration.UI_MODE_NIGHT_YES;

            this.cardBg = dark ? Color.parseColor("#1D1F24") : Color.parseColor("#FFFFFF");
            this.cardStroke = dark ? Color.parseColor("#2E323B") : Color.parseColor("#E6EAF2");
            this.pillBg = dark ? Color.parseColor("#262A32") : Color.parseColor("#EEF2F8");
            this.accent = dark ? Color.parseColor("#8AB4F8") : Color.parseColor("#1A73E8");
            this.accentSoft = dark ? Color.parseColor("#263A59") : Color.parseColor("#E3EEFD");
            this.textPrimary = dark ? Color.parseColor("#F1F3F6") : Color.parseColor("#1A1C20");
            this.textSecondary = dark ? Color.parseColor("#9AA3B2") : Color.parseColor("#5F6775");
            this.rippleColor = dark ? Color.parseColor("#33FFFFFF") : Color.parseColor("#1A000000");

            setOrientation(VERTICAL);
            setLayoutParams(new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            setPadding(0, dp(4), 0, dp(16));

            buildModeCard(ctx);
            buildApplyBanner(ctx);
            buildSearchAndChips(ctx);
            buildListArea(ctx);
            updateModeUi();
            loadAppsAsync();
        }

        private void buildModeCard(Context ctx) {
            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(VERTICAL);
            card.setPadding(dp(14), dp(14), dp(14), dp(14));
            card.setBackground(rounded(cardBg, cardStroke, dp(18)));
            LayoutParams cardLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(10);
            addView(card, cardLp);

            LinearLayout tabs = new LinearLayout(ctx);
            tabs.setOrientation(HORIZONTAL);
            tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
            tabs.setBackground(rounded(pillBg, 0, dp(14)));
            card.addView(tabs, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            tabAllExcept = makeTab(ctx, GboardFastAccessBarSettings.localized(
                    ctx, "Все, кроме", "All except"));
            tabAllExcept.setOnClickListener(v -> {
                if (!GboardFastAccessBarSettings.MODE_ALL_EXCEPT.equals(
                        GboardFastAccessBarSettings.getMode(ctx))) {
                    GboardFastAccessBarSettings.setMode(ctx, GboardFastAccessBarSettings.MODE_ALL_EXCEPT);
                    markDirty();
                    updateModeUi();
                    renderList();
                }
            });
            tabs.addView(tabAllExcept, new LayoutParams(0, dp(38), 1f));

            tabOnlySelected = makeTab(ctx, GboardFastAccessBarSettings.localized(
                    ctx, "Только выбранные", "Only selected"));
            tabOnlySelected.setOnClickListener(v -> {
                if (!GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(
                        GboardFastAccessBarSettings.getMode(ctx))) {
                    GboardFastAccessBarSettings.setMode(ctx, GboardFastAccessBarSettings.MODE_ONLY_SELECTED);
                    markDirty();
                    updateModeUi();
                    renderList();
                }
            });
            tabs.addView(tabOnlySelected, new LayoutParams(0, dp(38), 1f));

            statusLabel = new TextView(ctx);
            statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            statusLabel.setTextColor(textSecondary);
            LayoutParams stLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            stLp.topMargin = dp(10);
            stLp.leftMargin = dp(4);
            stLp.rightMargin = dp(4);
            card.addView(statusLabel, stLp);
        }

        private void buildApplyBanner(Context ctx) {
            applyBtn = new TextView(ctx);
            applyBtn.setText(GboardFastAccessBarSettings.localized(
                    ctx, "Применить изменения (перезапустить Gboard)", "Apply changes (restart Gboard)"));
            applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
            applyBtn.setTextColor(dark ? Color.parseColor("#0F172A") : Color.WHITE);
            applyBtn.setGravity(Gravity.CENTER);
            applyBtn.setPadding(dp(16), dp(11), dp(16), dp(11));
            applyBtn.setBackground(ripple(rounded(accent, 0, dp(16)), rippleColor));
            applyBtn.setVisibility(View.GONE);
            applyBtn.setOnClickListener(v -> {
                dirty = false;
                applyBtn.setVisibility(View.GONE);
                GboardPatchesSettingsContract.requestTargetRestart(host);
            });
            LayoutParams lp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(10);
            addView(applyBtn, lp);
        }

        private void buildSearchAndChips(Context ctx) {
            LinearLayout searchRow = new LinearLayout(ctx);
            searchRow.setOrientation(HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            searchRow.setPadding(dp(14), dp(2), dp(8), dp(2));
            searchRow.setBackground(rounded(cardBg, cardStroke, dp(22)));
            LayoutParams sLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
            sLp.bottomMargin = dp(8);
            addView(searchRow, sLp);

            ImageView icon = new ImageView(ctx);
            icon.setImageResource(android.R.drawable.ic_menu_search);
            icon.setColorFilter(textSecondary);
            LayoutParams icLp = new LayoutParams(dp(20), dp(20));
            icLp.rightMargin = dp(8);
            searchRow.addView(icon, icLp);

            searchInput = new EditText(ctx);
            searchInput.setBackground(null);
            searchInput.setSingleLine(true);
            searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            searchInput.setTextColor(textPrimary);
            searchInput.setHintTextColor(textSecondary);
            searchInput.setHint(GboardFastAccessBarSettings.localized(
                    ctx, "Поиск приложения или пакета", "Search app or package"));
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    query = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                    clearSearchBtn.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                    renderList();
                }
            });
            searchRow.addView(searchInput, new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

            TextView xBtn = new TextView(ctx);
            xBtn.setText("×");
            xBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            xBtn.setTextColor(textSecondary);
            xBtn.setGravity(Gravity.CENTER);
            xBtn.setVisibility(View.GONE);
            xBtn.setOnClickListener(v -> searchInput.setText(""));
            clearSearchBtn = xBtn;
            searchRow.addView(xBtn, new LayoutParams(dp(34), dp(34)));

            LinearLayout chips = new LinearLayout(ctx);
            chips.setOrientation(HORIZONTAL);
            chips.setGravity(Gravity.CENTER_VERTICAL);
            LayoutParams cLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.bottomMargin = dp(10);
            addView(chips, cLp);

            chipSystem = makeChip(ctx, GboardFastAccessBarSettings.localized(
                    ctx, "Системные", "System apps"));
            chipSystem.setOnClickListener(v -> {
                boolean next = !GboardFastAccessBarSettings.isShowSystemApps(ctx);
                GboardFastAccessBarSettings.setShowSystemApps(ctx, next);
                updateChipsUi();
                renderList();
            });
            LayoutParams sysLp = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
            sysLp.rightMargin = dp(8);
            chips.addView(chipSystem, sysLp);

            chipClear = makeChip(ctx, GboardFastAccessBarSettings.localized(
                    ctx, "Сбросить список", "Reset list"));
            chipClear.setOnClickListener(v -> {
                String mode = GboardFastAccessBarSettings.getMode(ctx);
                if (GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(mode)) {
                    GboardFastAccessBarSettings.setAllowedPackages(ctx, Collections.emptySet());
                } else {
                    GboardFastAccessBarSettings.setExcludedPackages(ctx, Collections.emptySet());
                }
                markDirty();
                updateModeUi();
                renderList();
            });
            chips.addView(chipClear, new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

            updateChipsUi();
        }

        private void buildListArea(Context ctx) {
            FrameLayout loadingWrap = new FrameLayout(ctx);
            loadingBar = new ProgressBar(ctx);
            FrameLayout.LayoutParams pbLp = new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER);
            pbLp.topMargin = dp(20);
            pbLp.bottomMargin = dp(20);
            loadingWrap.addView(loadingBar, pbLp);
            addView(loadingWrap, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            emptyLabel = new TextView(ctx);
            emptyLabel.setText(GboardFastAccessBarSettings.localized(
                    ctx, "Приложения не найдены", "No apps found"));
            emptyLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            emptyLabel.setTextColor(textSecondary);
            emptyLabel.setGravity(Gravity.CENTER);
            emptyLabel.setPadding(dp(16), dp(24), dp(16), dp(24));
            emptyLabel.setVisibility(View.GONE);
            addView(emptyLabel, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            listContainer = new LinearLayout(ctx);
            listContainer.setOrientation(VERTICAL);
            addView(listContainer, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        private void markDirty() {
            dirty = true;
            if (applyBtn != null) {
                applyBtn.setVisibility(View.VISIBLE);
            }
        }

        private void updateModeUi() {
            Context ctx = getContext();
            boolean onlySelected = GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(
                    GboardFastAccessBarSettings.getMode(ctx));

            styleTab(tabAllExcept, !onlySelected);
            styleTab(tabOnlySelected, onlySelected);

            if (onlySelected) {
                int count = GboardFastAccessBarSettings.getAllowedPackages(ctx).size();
                statusLabel.setText(count == 0
                        ? GboardFastAccessBarSettings.localized(
                                ctx,
                                "Панель эмодзи скрыта везде. Включите нужные приложения ниже.",
                                "Emoji bar is hidden everywhere. Turn on apps below.")
                        : GboardFastAccessBarSettings.localized(
                                ctx,
                                "Панель эмодзи включена в " + count + " прил.",
                                "Emoji bar is enabled in " + count + " apps."));
            } else {
                int excluded = GboardFastAccessBarSettings.getExcludedPackages(ctx).size();
                statusLabel.setText(excluded == 0
                        ? GboardFastAccessBarSettings.localized(
                                ctx,
                                "Панель эмодзи работает во всех приложениях. Отключите лишние ниже.",
                                "Emoji bar is shown in all apps. Turn off specific apps below.")
                        : GboardFastAccessBarSettings.localized(
                                ctx,
                                "Работает везде, кроме " + excluded + " прил.",
                                "Shown in all apps except " + excluded + "."));
            }
        }

        private void updateChipsUi() {
            Context ctx = getContext();
            boolean showSys = GboardFastAccessBarSettings.isShowSystemApps(ctx);
            chipSystem.setBackground(ripple(
                    rounded(showSys ? accentSoft : cardBg, showSys ? accent : cardStroke, dp(17)),
                    rippleColor));
            chipSystem.setTextColor(showSys ? accent : textSecondary);
            chipSystem.setTypeface(showSys ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);

            chipClear.setBackground(ripple(rounded(cardBg, cardStroke, dp(17)), rippleColor));
            chipClear.setTextColor(textSecondary);
        }

        private void loadAppsAsync() {
            final Context appCtx = getContext().getApplicationContext() != null
                    ? getContext().getApplicationContext()
                    : getContext();
            LOADER.execute(() -> {
                List<AppEntry> result = new ArrayList<AppEntry>();
                try {
                    PackageManager pm = appCtx.getPackageManager();
                    Set<String> launcherPackages = new HashSet<String>();
                    Intent mainIntent = new Intent(Intent.ACTION_MAIN);
                    mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
                    List<ResolveInfo> launchers = pm.queryIntentActivities(mainIntent, 0);
                    if (launchers != null) {
                        for (ResolveInfo ri : launchers) {
                            if (ri != null && ri.activityInfo != null
                                    && !TextUtils.isEmpty(ri.activityInfo.packageName)) {
                                launcherPackages.add(ri.activityInfo.packageName);
                            }
                        }
                    }

                    List<ApplicationInfo> installed = pm.getInstalledApplications(0);
                    Set<String> seen = new HashSet<String>();
                    String selfPkg = appCtx.getPackageName();
                    if (installed != null) {
                        for (ApplicationInfo info : installed) {
                            if (info == null || TextUtils.isEmpty(info.packageName)
                                    || info.packageName.equals(selfPkg)
                                    || !seen.add(info.packageName)) {
                                continue;
                            }
                            boolean hasLauncher = launcherPackages.contains(info.packageName);
                            boolean isSystem = (info.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                                    && (info.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                                    && !hasLauncher;
                            CharSequence rawLabel = info.loadLabel(pm);
                            String label = rawLabel != null && rawLabel.length() > 0
                                    ? rawLabel.toString()
                                    : info.packageName;
                            Drawable icon = null;
                            try {
                                icon = info.loadIcon(pm);
                            } catch (Throwable ignored) {
                            }
                            result.add(new AppEntry(info.packageName, label, isSystem, icon));
                        }
                    }
                    Collator collator = Collator.getInstance(Locale.getDefault());
                    Collections.sort(result, new Comparator<AppEntry>() {
                        @Override
                        public int compare(AppEntry a, AppEntry b) {
                            int c = collator.compare(a.label, b.label);
                            return c != 0 ? c : a.packageName.compareTo(b.packageName);
                        }
                    });
                } catch (Throwable ignored) {
                }

                mainHandler.post(() -> {
                    allApps.clear();
                    allApps.addAll(result);
                    loaded = true;
                    loadingBar.setVisibility(View.GONE);
                    renderList();
                });
            });
        }

        private void renderList() {
            if (!loaded) {
                return;
            }
            Context ctx = getContext();
            boolean showSystem = GboardFastAccessBarSettings.isShowSystemApps(ctx);
            boolean onlySelected = GboardFastAccessBarSettings.MODE_ONLY_SELECTED.equals(
                    GboardFastAccessBarSettings.getMode(ctx));
            Set<String> overrides = onlySelected
                    ? GboardFastAccessBarSettings.getAllowedPackages(ctx)
                    : GboardFastAccessBarSettings.getExcludedPackages(ctx);

            List<AppEntry> pinned = new ArrayList<AppEntry>();
            List<AppEntry> others = new ArrayList<AppEntry>();
            for (AppEntry entry : allApps) {
                boolean isOverridden = overrides.contains(entry.packageName);
                if (entry.isSystem && !showSystem && !isOverridden) {
                    continue;
                }
                if (!query.isEmpty()) {
                    String l = entry.label.toLowerCase(Locale.ROOT);
                    String p = entry.packageName.toLowerCase(Locale.ROOT);
                    if (!l.contains(query) && !p.contains(query)) {
                        continue;
                    }
                }
                if (isOverridden) {
                    pinned.add(entry);
                } else {
                    others.add(entry);
                }
            }

            listContainer.removeAllViews();
            if (pinned.isEmpty() && others.isEmpty()) {
                emptyLabel.setVisibility(View.VISIBLE);
                return;
            }
            emptyLabel.setVisibility(View.GONE);

            for (AppEntry entry : pinned) {
                listContainer.addView(createAppRow(ctx, entry, onlySelected));
            }
            for (AppEntry entry : others) {
                listContainer.addView(createAppRow(ctx, entry, onlySelected));
            }
        }

        private View createAppRow(Context ctx, AppEntry entry, boolean onlySelected) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setBackground(ripple(rounded(cardBg, cardStroke, dp(18)), rippleColor));

            LayoutParams rLp = new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rLp.bottomMargin = dp(6);
            row.setLayoutParams(rLp);

            ImageView iconView = new ImageView(ctx);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (entry.icon != null) {
                iconView.setImageDrawable(entry.icon);
            } else {
                iconView.setImageResource(android.R.drawable.sym_def_app_icon);
            }
            LayoutParams icLp = new LayoutParams(dp(40), dp(40));
            icLp.rightMargin = dp(12);
            row.addView(iconView, icLp);

            LinearLayout texts = new LinearLayout(ctx);
            texts.setOrientation(VERTICAL);
            row.addView(texts, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView title = new TextView(ctx);
            title.setText(entry.label);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            title.setTextColor(textPrimary);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            title.setMaxLines(1);
            title.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(title);

            TextView pkg = new TextView(ctx);
            pkg.setText(entry.packageName);
            pkg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            pkg.setTextColor(textSecondary);
            pkg.setMaxLines(1);
            pkg.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(pkg);

            Switch toggle = new Switch(ctx);
            boolean enabled = GboardFastAccessBarSettings.isAppEnabled(ctx, entry.packageName);
            toggle.setChecked(enabled);
            toggle.setClickable(false);
            toggle.setFocusable(false);
            styleSwitch(toggle);
            LayoutParams swLp = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            swLp.leftMargin = dp(8);
            row.addView(toggle, swLp);

            row.setOnClickListener(v -> {
                boolean next = !toggle.isChecked();
                toggle.setChecked(next);
                GboardFastAccessBarSettings.setAppEnabled(ctx, entry.packageName, next);
                markDirty();
                updateModeUi();
            });

            return row;
        }

        private void styleSwitch(Switch s) {
            try {
                int[][] states = new int[][] {
                        new int[] { android.R.attr.state_checked },
                        new int[] {}
                };
                int[] thumbColors = new int[] {
                        Color.WHITE,
                        dark ? Color.parseColor("#CBD5E1") : Color.WHITE
                };
                int[] trackColors = new int[] {
                        accent,
                        dark ? Color.parseColor("#3E434E") : Color.parseColor("#CFD6E3")
                };
                s.setThumbTintList(new ColorStateList(states, thumbColors));
                s.setTrackTintList(new ColorStateList(states, trackColors));
            } catch (Throwable ignored) {
            }
        }

        private TextView makeTab(Context ctx, String text) {
            TextView tv = new TextView(ctx);
            tv.setText(text);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(1);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            return tv;
        }

        private void styleTab(TextView tv, boolean active) {
            if (active) {
                tv.setBackground(rounded(cardBg, 0, dp(11)));
                tv.setTextColor(accent);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                tv.setBackground(null);
                tv.setTextColor(textSecondary);
                tv.setTypeface(Typeface.DEFAULT);
            }
        }

        private TextView makeChip(Context ctx, String text) {
            TextView tv = new TextView(ctx);
            tv.setText(text);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(14), 0, dp(14), 0);
            return tv;
        }

        private GradientDrawable rounded(int fill, int stroke, int radiusPx) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(fill);
            gd.setCornerRadius(radiusPx);
            if (stroke != 0) {
                gd.setStroke(Math.max(1, dp(1)), stroke);
            }
            return gd;
        }

        private Drawable ripple(Drawable content, int color) {
            return new RippleDrawable(ColorStateList.valueOf(color), content, null);
        }

        private int dp(int value) {
            return Math.round(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
        }
    }
}
