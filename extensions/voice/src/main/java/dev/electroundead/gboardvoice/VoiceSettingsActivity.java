package dev.electroundead.gboardvoice;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.transition.TransitionManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import dev.electroundead.gboardvoice.tts.TtsBridge;
import dev.electroundead.gboardvoice.tts.TtsMiniPlayer;
import dev.electroundead.gboardvoice.tts.TtsSettingsActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class VoiceSettingsActivity extends Activity {
    private static final int REQ_EXPORT_JSON = 201;
    private static final int REQ_IMPORT_JSON = 202;
    private static final int REQ_IMPORT_YDIC = 203;

    private static final String AUTHOR_NAME = "ElectroUndead";
    private static final String URL_GITHUB_PROFILE = "https://github.com/ElectroUndead";
    private static final String URL_GITHUB_REPO = "https://github.com/ElectroUndead/Gboard-ASR";
    private static final String URL_MORPHE_SOURCE =
            "https://raw.githubusercontent.com/ElectroUndead/Gboard-ASR/main/patches-bundle.json";
    private static final String URL_YANDEX_DISK = "https://yadi.sk/d/F2cf7L8TA9C_Pg";
    private static final String URL_BOOSTY = "https://boosty.to/electroundead";
    private static final String URL_4PDA_PROFILE = "https://4pda.to/forum/index.php?showuser=1951052";
    private static final String WALLET_USDT_TON = "UQDvOdTPAoCqlkgJ_7uvL2NOTT27IyiGstilNO92L3RYH7fd";
    private static final String WALLET_USDT_TRC20 = "THdVnJNCgf41F8cgRy8LcVrJN7LiuRBZaC";
    private static final String WALLET_USDT_EVM = "0x953254AF89D7E3bbD9B3a713f44A1148B61fb5f0";
    private static final String WALLET_USDT_SOL = "AQXhSWY4brvFqY4Hv2xwLdGdkWAJBD8f1J6XiPLfyafH";

    private static final String[][] PROVIDERS = {
            {VoiceSettings.PROVIDER_GIGAAM_DEV, "GigaAM"},
            {VoiceSettings.PROVIDER_TINYASR, "TinyASR"},
            {VoiceSettings.PROVIDER_ELEVENLABS, "ElevenLabs Scribe v2"},
            {VoiceSettings.PROVIDER_DEEPGRAM, "Deepgram Nova-3"},
            {VoiceSettings.PROVIDER_GROQ, "Groq Whisper v3 Turbo"},
            {VoiceSettings.PROVIDER_STOCK, "Stock Gboard"}
    };

    private static String providerLabel(String id, String fallback) {
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(id)) {
            return VoiceI18n.tr("GigaAM (офлайн, GGUF)", "GigaAM (offline, GGUF)");
        }
        if (VoiceSettings.PROVIDER_TINYASR.equals(id)) {
            return VoiceI18n.tr("TinyASR (офлайн, ~36 МБ)", "TinyASR (offline, ~36 MB)");
        }
        if (VoiceSettings.PROVIDER_STOCK.equals(id)) {
            return VoiceI18n.tr("Штатный Gboard", "Stock Gboard");
        }
        return fallback;
    }

    // Adaptive Material 3 Expressive DayNight palette (Dynamic Color on Android 12+)
    private boolean isDark;
    private int colorBg;
    private int colorCard;
    private int colorDivider;
    private int colorTextPrimary;
    private int colorTextSecondary;
    private int colorAccent;
    private int colorPrimaryContainer;
    private int colorOnPrimaryContainer;
    private int colorSecondaryContainer;
    private int colorOnSecondaryContainer;
    private int colorTertiaryContainer;
    private int colorOnTertiaryContainer;
    private int colorWarmContainer;
    private int colorOnWarmContainer;
    private int colorOk;
    private int colorWarn;
    private int colorRipple;
    private int colorBtnSecondary;
    private int colorCardElevated;
    private int colorBtnPrimaryBg;
    private int colorBtnDangerBg;

    private static final int TONE_PRIMARY = 0;
    private static final int TONE_SECONDARY = 1;
    private static final int TONE_TERTIARY = 2;
    private static final int TONE_WARM = 3;

    private LinearLayout engineGroupView;
    private TextView topEngineBadgeView;

    private TextView providerValueView;
    private TextView variantValueView;
    private View variantRowView;
    private View variantDividerView;
    private TextView multiLangValueView;
    private View multiLangRowView;
    private View multiLangDividerView;
    private TextView tinyLangValueView;
    private View tinyLangRowView;
    private View tinyLangDividerView;
    private View tinyParaRowView;
    private View tinyParaDividerView;
    private TextView modeValueView;
    private TextView insertTargetValueView;
    private TextView micSensitivityValueView;
    private View modelBoxView;
    private View modelBoxDividerView;
    private View sharedFolderRowView;
    private View sharedFolderDividerView;
    private TextView historySummaryView;
    private TextView ttsSummaryView;
    private TextView panelPresetValueView;
    private TextView panelButtonStyleValueView;
    private TextView panelSpoilerSummaryView;
    private TextView cloudSummaryView;
    private TextView cloudSpoilerSummaryView;
    private TextView ydicSpoilerSummaryView;
    private TextView iosSpoilerSummaryView;
    private TextView modelStatusView;
    private View quickStartCardView;
    private TextView dictStatusView;
    private TextView iosSoundsVolumeValueView;
    private ProgressBar downloadProgress;
    private Button downloadBtn;
    private Button delBtn;
    private final AtomicBoolean downloadCancelled = new AtomicBoolean(false);
    private volatile boolean isDownloading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        initPalette();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(colorBg);
            getWindow().setNavigationBarColor(colorBg);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isDark) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        if (getIntent() != null && getIntent().getBooleanExtra("quick_menu", false)) {
            showQuickMenuDialog();
            return;
        }
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProviderLabel();
        refreshOfflineControlsVisibility();
        refreshVariantLabel();
        refreshMultiLangVisibilityAndLabel();
        refreshTinyLangVisibilityAndLabel();
        refreshModeLabel();
        refreshInsertTargetLabel();
        refreshMicSensitivityLabel();
        refreshHistorySummary();
        refreshTtsSummary();
        refreshPanelPresetLabel();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
        refreshIosSoundsVolumeLabel();
        refreshIosSummary();
    }

    private int resolveSysColor(int resId, int fallback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return getColor(resId);
            } catch (Throwable ignored) {}
        }
        return fallback;
    }

    private void initPalette() {
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        isDark = (night == Configuration.UI_MODE_NIGHT_YES);
        if (isDark) {
            colorBg = resolveSysColor(android.R.color.system_neutral1_900, 0xFF111318);
            colorCard = resolveSysColor(android.R.color.system_neutral1_800, 0xFF1C2028);
            colorCardElevated = resolveSysColor(android.R.color.system_neutral2_800, 0xFF252A34);
            colorDivider = resolveSysColor(android.R.color.system_neutral2_700, 0xFF2E3440);
            colorTextPrimary = resolveSysColor(android.R.color.system_neutral1_50, 0xFFECEFF6);
            colorTextSecondary = resolveSysColor(android.R.color.system_neutral2_200, 0xFFA2ACC0);
            colorAccent = resolveSysColor(android.R.color.system_accent1_200, 0xFFA8C7FA);
            colorPrimaryContainer = resolveSysColor(android.R.color.system_accent1_700, 0xFF213C66);
            colorOnPrimaryContainer = resolveSysColor(android.R.color.system_accent1_100, 0xFFD6E3FF);
            colorSecondaryContainer = resolveSysColor(android.R.color.system_accent2_700, 0xFF2C3B50);
            colorOnSecondaryContainer = resolveSysColor(android.R.color.system_accent2_100, 0xFFDCE4F2);
            colorTertiaryContainer = resolveSysColor(android.R.color.system_accent3_700, 0xFF1B4540);
            colorOnTertiaryContainer = resolveSysColor(android.R.color.system_accent3_100, 0xFFC5F2EA);
            colorWarmContainer = 0xFF4B2435;
            colorOnWarmContainer = 0xFFFFD8E4;
            colorOk = 0xFF5EEAD4;
            colorWarn = 0xFFF28B82;
            colorRipple = 0x26FFFFFF;
            colorBtnSecondary = colorCardElevated;
            colorBtnPrimaryBg = colorPrimaryContainer;
            colorBtnDangerBg = 0xFF4A2029;
        } else {
            colorBg = resolveSysColor(android.R.color.system_neutral2_50, 0xFFF3F5FA);
            colorCard = 0xFFFFFFFF;
            colorCardElevated = resolveSysColor(android.R.color.system_neutral2_100, 0xFFEAEFF7);
            colorDivider = resolveSysColor(android.R.color.system_neutral2_200, 0xFFDCE2EC);
            colorTextPrimary = resolveSysColor(android.R.color.system_neutral1_900, 0xFF191C22);
            colorTextSecondary = resolveSysColor(android.R.color.system_neutral2_600, 0xFF525C6E);
            colorAccent = resolveSysColor(android.R.color.system_accent1_600, 0xFF1A5FD1);
            colorPrimaryContainer = resolveSysColor(android.R.color.system_accent1_100, 0xFFD8E6FF);
            colorOnPrimaryContainer = resolveSysColor(android.R.color.system_accent1_800, 0xFF0A2E6F);
            colorSecondaryContainer = resolveSysColor(android.R.color.system_accent2_100, 0xFFE2E8F5);
            colorOnSecondaryContainer = resolveSysColor(android.R.color.system_accent2_800, 0xFF1D2B42);
            colorTertiaryContainer = resolveSysColor(android.R.color.system_accent3_100, 0xFFD0F0E9);
            colorOnTertiaryContainer = resolveSysColor(android.R.color.system_accent3_800, 0xFF0B3D36);
            colorWarmContainer = 0xFFFFDCE5;
            colorOnWarmContainer = 0xFF6B1130;
            colorOk = 0xFF047857;
            colorWarn = 0xFFD93025;
            colorRipple = 0x1A000000;
            colorBtnSecondary = colorCardElevated;
            colorBtnPrimaryBg = colorPrimaryContainer;
            colorBtnDangerBg = 0xFFFCE8E6;
        }
    }

    private void buildUi() {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(colorBg);
        outer.setFitsSystemWindows(true);

        // Material 3 Expressive Top App Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(10), dp(12), dp(16), dp(10));

        FrameLayout backBtn = new FrameLayout(this);
        backBtn.setBackground(makeRippleBg(colorCard, dp(22)));
        backBtn.setClickable(true);
        backBtn.setFocusable(true);
        backBtn.setOnClickListener(v -> finish());
        View backIcon = VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_BACK, colorTextPrimary);
        FrameLayout.LayoutParams backIconLp = new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER);
        backBtn.addView(backIcon, backIconLp);
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(12), 0, dp(8), 0);
        final boolean hasVoice = VoiceFeatures.hasVoiceCore(this);
        final boolean hasOffline = VoiceFeatures.hasAnyOfflineEngine(this);
        final boolean hasSpacebar = VoiceFeatures.hasSpacebarVoice(this);
        final boolean hasYdic = VoiceFeatures.hasYandexDict(this);
        final boolean hasPerAppLang = VoiceFeatures.hasPerAppLanguage(this);
        final boolean hasIosEmoji = VoiceFeatures.hasIosEmoji(this);
        final boolean hasIosSounds = VoiceFeatures.hasIosSounds(this);
        final boolean hasSamsungSounds = VoiceFeatures.hasSamsungCustomKeySounds(this);

        TextView title = new TextView(this);
        title.setText("Gboard ASR");
        title.setTextColor(colorTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView subtitle = new TextView(this);
        subtitle.setText(VoiceFeatures.buildInstalledModulesSummary(this));
        subtitle.setTextColor(colorTextSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setMaxLines(1);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        titleBox.addView(title);
        titleBox.addView(subtitle);
        topBar.addView(titleBox, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        if (hasVoice) {
            topEngineBadgeView = new TextView(this);
            topEngineBadgeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            topEngineBadgeView.setTypeface(Typeface.DEFAULT_BOLD);
            topEngineBadgeView.setTextColor(colorOnPrimaryContainer);
            topEngineBadgeView.setPadding(dp(10), dp(5), dp(10), dp(5));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(colorPrimaryContainer);
            badgeBg.setCornerRadius(dp(14));
            topEngineBadgeView.setBackground(badgeBg);
            topEngineBadgeView.setOnClickListener(v -> showProviderDialog());
            topBar.addView(topEngineBadgeView);
        }
        outer.addView(topBar);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(2), dp(16), dp(36));
        scroll.addView(root);
        outer.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // === SECTION 1: БЫСТРЫЙ СТАРТ + ДВИЖОК И МОДЕЛИ ===
        if (hasVoice) {
            if (hasOffline) {
                quickStartCardView = buildQuickStartCard();
                root.addView(quickStartCardView);
            }
            root.addView(makeGroupLabel(VoiceI18n.tr("Движок и модели", "Engine & models")));
            LinearLayout engineCard = makeGroupCard();
            engineGroupView = engineCard;

            providerValueView = addMenuRow(engineCard, VoiceSettingsIcons.ICON_ENGINE, TONE_PRIMARY,
                    VoiceI18n.tr("Активный движок", "Active engine"), "", this::showProviderDialog);
            if (hasOffline) {
                variantValueView = addMenuRow(engineCard, VoiceSettingsIcons.ICON_MODEL, TONE_PRIMARY,
                        VoiceI18n.tr("Вариант офлайн-модели", "Offline model variant"), "", this::showVariantDialog);
                variantRowView = engineCard.getChildAt(engineCard.getChildCount() - 1);
                if (VoiceFeatures.hasGigaAmEngine(this)) {
                    multiLangValueView = addMenuRow(engineCard, VoiceSettingsIcons.ICON_LANGUAGE, TONE_TERTIARY,
                            VoiceI18n.tr("Язык GigaAM Multilingual v2", "GigaAM Multilingual v2 language"), "", this::showMultiLangDialog);
                    multiLangRowView = engineCard.getChildAt(engineCard.getChildCount() - 1);
                }
                if (VoiceFeatures.hasTinyAsrEngine(this)) {
                    tinyLangValueView = addMenuRow(engineCard, VoiceSettingsIcons.ICON_LANGUAGE, TONE_TERTIARY,
                            VoiceI18n.tr("Язык TinyASR", "TinyASR language"), "", this::showTinyAsrLangDialog);
                    tinyLangRowView = engineCard.getChildAt(engineCard.getChildCount() - 1);

                    addSwitchRow(
                            engineCard,
                            VoiceSettingsIcons.ICON_SPARKLE,
                            TONE_TERTIARY,
                            VoiceI18n.tr("Авто-абзацы (tinypar, ~0.8 МБ)", "Auto-paragraphs (tinypar, ~0.8 MB)"),
                            VoiceI18n.tr(
                                    "Делит длинную диктовку (>300 симв.) на абзацы. Только «Готово» и «В окно».",
                                    "Splits long dictation (>300 chars) into paragraphs. Done & Window modes only."),
                            VoiceSettings.isTinyAsrAutoParagraphsEnabled(this),
                            checked -> {
                                VoiceSettings.setTinyAsrAutoParagraphsEnabled(this, checked);
                                if (checked && !TinyAsrModelManager.isParaReady(this) && !isDownloading) {
                                    startTinyParaDownload();
                                }
                            });
                    tinyParaRowView = engineCard.getChildAt(engineCard.getChildCount() - 1);
                }

                LinearLayout modelBox = new LinearLayout(this);
                modelBox.setOrientation(LinearLayout.VERTICAL);
                modelBox.setPadding(dp(16), dp(14), dp(16), dp(14));

                modelStatusView = new TextView(this);
                modelStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                modelStatusView.setPadding(0, 0, 0, dp(10));
                modelBox.addView(modelStatusView);

                downloadProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                downloadProgress.setMax(100);
                downloadProgress.setVisibility(View.GONE);
                LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                progLp.bottomMargin = dp(10);
                modelBox.addView(downloadProgress, progLp);

                LinearLayout btnRow = new LinearLayout(this);
                btnRow.setOrientation(LinearLayout.HORIZONTAL);
                downloadBtn = makePillButton(VoiceI18n.tr("Скачать модель", "Download model"), true);
                downloadBtn.setOnClickListener(v -> onDownloadClicked());
                delBtn = makePillButton(VoiceI18n.tr("Удалить", "Delete"), false);
                delBtn.setOnClickListener(v -> {
                    if (isTinyAsrSelected()) {
                        TinyAsrModelManager.deleteAllModels(this);
                    } else {
                        VoiceModelManager.deleteAllModels(this);
                    }
                    refreshModelStatus();
                    Toast.makeText(this, VoiceI18n.tr("Модели удалены", "Models deleted"), Toast.LENGTH_SHORT).show();
                });
                btnRow.addView(downloadBtn, new LinearLayout.LayoutParams(0, dp(42), 1f));
                btnRow.addView(new View(this), new LinearLayout.LayoutParams(dp(8), 1));
                btnRow.addView(delBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(42)));
                modelBox.addView(btnRow);
                addTileToGroup(engineCard, modelBox);
                modelBoxView = modelBox;

                addSwitchRow(
                        engineCard,
                        VoiceSettingsIcons.ICON_FOLDER,
                        TONE_SECONDARY,
                        VoiceI18n.tr("Общая папка /sdcard/GigaAM", "Shared folder /sdcard/GigaAM"),
                        VoiceI18n.tr("Модели и словарь YDIC сохраняются при переустановке Gboard", "Keep models and YDIC dictionary across reinstalls"),
                        VoiceSettings.isUseSharedFolder(this),
                        checked -> {
                            VoiceSettings.setUseSharedFolder(this, checked);
                            TinyAsrModelManager.invalidateFileCache();
                            if (checked && !VoiceModelManager.hasAllFilesAccess()) {
                                requestAllFilesAccess();
                            }
                            refreshModelStatus();
                            refreshDictStatus();
                            dev.electroundead.gboardvoice.yandexdict.GboardYandexDictRuntime.reloadAsync(this);
                        });
                sharedFolderRowView = engineCard.getChildAt(engineCard.getChildCount() - 1);
            }
            applyExpressiveGroupCorners(engineCard);
            root.addView(engineCard);

            // === SECTION 2: ДИКТОВКА И ПАНЕЛЬ ===
            root.addView(makeGroupLabel(VoiceI18n.tr("Диктовка и панель", "Dictation & panel")));
            LinearLayout dictationCard = makeGroupCard();
            modeValueView = addMenuRow(dictationCard, VoiceSettingsIcons.ICON_STREAM, TONE_SECONDARY,
                    VoiceI18n.tr("Режим диктовки", "Dictation mode"), "", this::showDictationModeDialog);
            insertTargetValueView = addMenuRow(dictationCard, VoiceSettingsIcons.ICON_TARGET, TONE_SECONDARY,
                    VoiceI18n.tr("Куда писать в стриме", "Stream output target"), "", this::showInsertTargetDialog);
            micSensitivityValueView = addMenuRow(dictationCard, VoiceSettingsIcons.ICON_MIC, TONE_PRIMARY,
                    VoiceI18n.tr("Чувствительность микрофона", "Microphone sensitivity"), "", this::showMicSensitivityDialog);
            addSwitchRow(
                    dictationCard,
                    VoiceSettingsIcons.ICON_COPY,
                    TONE_SECONDARY,
                    VoiceI18n.tr("Копировать надиктованное в буфер", "Copy dictation to clipboard"),
                    VoiceI18n.tr("Автоматически копировать каждую распознанную фразу", "Automatically copy every recognized phrase"),
                    VoiceSettings.isCopyToClipboard(this),
                    c -> VoiceSettings.setCopyToClipboard(this, c));
            historySummaryView = addMenuRow(dictationCard, VoiceSettingsIcons.ICON_HISTORY, TONE_SECONDARY,
                    VoiceI18n.tr("История диктовок", "Dictation history"), "", this::showHistoryDialog);
            ttsSummaryView = addMenuRow(
                    dictationCard,
                    VoiceSettingsIcons.ICON_VOLUME,
                    TONE_PRIMARY,
                    VoiceI18n.tr("Студия озвучки (TTS)", "TTS Voice Studio"),
                    "",
                    () -> {
                        try {
                            startActivity(new Intent(this, TtsSettingsActivity.class));
                        } catch (Throwable t) {
                            Toast.makeText(this, VoiceI18n.tr("Не удалось открыть Студию TTS", "Failed to open TTS Studio"), Toast.LENGTH_SHORT).show();
                        }
                    });
            applyExpressiveGroupCorners(dictationCard);
            root.addView(dictationCard);

            LinearLayout panelStyleCard = makeGroupCard();
            panelPresetValueView = addMenuRow(panelStyleCard, VoiceSettingsIcons.ICON_PANEL, TONE_TERTIARY,
                    VoiceI18n.tr("Пресет панели", "Panel preset"), "", this::showPanelPresetDialog);
            panelButtonStyleValueView = addMenuRow(panelStyleCard, VoiceSettingsIcons.ICON_SPARKLE, TONE_PRIMARY,
                    VoiceI18n.tr("Вид кнопок панели", "Panel button style"), "", this::showPanelButtonStyleDialog);
            addMenuRow(
                    panelStyleCard,
                    VoiceSettingsIcons.ICON_RESET,
                    TONE_SECONDARY,
                    VoiceI18n.tr("Сбросить панель к стандарту", "Reset panel to default"),
                    VoiceI18n.tr("Вернуть блоки, кнопки и оформление по умолчанию", "Restore default layout, buttons, and theme"),
                    () -> {
                        VoiceSettings.resetPanelConfig(this);
                        refreshPanelPresetLabel();
                        Toast.makeText(this, VoiceI18n.tr("Панель диктовки сброшена к стандарту", "Dictation panel reset to default"), Toast.LENGTH_SHORT).show();
                    });
            applyExpressiveGroupCorners(panelStyleCard);
            panelSpoilerSummaryView = addCollapsibleSection(
                    root,
                    VoiceSettingsIcons.ICON_PANEL,
                    TONE_TERTIARY,
                    VoiceI18n.tr("Оформление панели диктовки", "Dictation panel appearance"),
                    "",
                    panelStyleCard);
        }

        // === SECTION 3: КЛАВИАТУРА И ЯЗЫКИ ===
        if (hasSpacebar || hasPerAppLang) {
            root.addView(makeGroupLabel(VoiceI18n.tr("Клавиатура и управление", "Keyboard & controls")));
            LinearLayout spaceCard = makeGroupCard();
            if (hasSpacebar) {
                addSwitchRow(
                        spaceCard,
                        VoiceSettingsIcons.ICON_SPACEBAR,
                        TONE_PRIMARY,
                        VoiceI18n.tr("Голос по правой части пробела", "Hold right side of spacebar to dictate"),
                        VoiceI18n.tr("Удерживайте правый край пробела, пока говорите", "Hold the right edge of the spacebar while speaking"),
                        VoiceSettings.isSpacebarVoiceEnabled(this),
                        c -> {
                            VoiceSettings.setSpacebarVoiceEnabled(this, c);
                            VoiceSettings.setSpacebarHoldMode(this, true);
                        });
                addSwitchRow(
                        spaceCard,
                        VoiceSettingsIcons.ICON_MIC_OFF,
                        TONE_SECONDARY,
                        VoiceI18n.tr("Скрыть микрофон в шапке", "Hide header microphone button"),
                        VoiceI18n.tr("Убирает штатную кнопку микрофона с верхней панели Gboard", "Removes the stock mic button from Gboard's top strip"),
                        VoiceSettings.isHideHeaderMic(this),
                        c -> VoiceSettings.setHideHeaderMic(this, c));
            }
            if (hasPerAppLang) {
                addMenuRow(
                        spaceCard,
                        VoiceSettingsIcons.ICON_APPS,
                        TONE_TERTIARY,
                        VoiceI18n.tr("Язык клавиатуры по приложениям", "Per-app keyboard language"),
                        VoiceI18n.tr("Автовыбор раскладки Gboard для каждого приложения", "Auto-switch Gboard layout per app"),
                        () -> {
                            try {
                                Intent i = new Intent();
                                i.setClassName(getPackageName(),
                                        "dev.electroundead.gboardvoice.applanguage.AppLanguageActivity");
                                startActivity(i);
                            } catch (Throwable t) {
                                Toast.makeText(this, VoiceI18n.tr("Не удалось открыть экран языков приложений", "Failed to open per-app languages"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }
            applyExpressiveGroupCorners(spaceCard);
            root.addView(spaceCard);
        }

        // === SECTION 4: ОБЛАЧНЫЕ ПРОВАЙДЕРЫ ===
        if (hasVoice) {
            LinearLayout cloudCard = makeGroupCard();
            cloudSummaryView = addMenuRow(
                    cloudCard,
                    VoiceSettingsIcons.ICON_CLOUD,
                    TONE_PRIMARY,
                    VoiceI18n.tr("API-ключи (ElevenLabs, Deepgram, Groq)", "API keys (ElevenLabs, Deepgram, Groq)"),
                    "",
                    this::showCloudKeysDialog);
            addMenuRow(
                    cloudCard,
                    VoiceSettingsIcons.ICON_PING,
                    TONE_TERTIARY,
                    VoiceI18n.tr("Проверить соединение (пинг)", "Test connection (ping)"),
                    VoiceI18n.tr("Тест ключей ElevenLabs, Deepgram и Groq", "Verify ElevenLabs, Deepgram, and Groq keys"),
                    this::testCloudConnections);
            applyExpressiveGroupCorners(cloudCard);
            cloudSpoilerSummaryView = addCollapsibleSection(
                    root,
                    VoiceSettingsIcons.ICON_CLOUD,
                    TONE_PRIMARY,
                    VoiceI18n.tr("Облачные провайдеры", "Cloud providers"),
                    "",
                    cloudCard);
        }

        // === SECTION 5: ВНЕШНИЙ СЛОВАРЬ YDIC ===
        if (hasYdic) {
            LinearLayout extrasCard = makeGroupCard();

            addSwitchRow(
                    extrasCard,
                    VoiceSettingsIcons.ICON_BOOK,
                    TONE_TERTIARY,
                    VoiceI18n.tr("Внешний офлайн-словарь (YDIC)", "External offline dictionary (YDIC)"),
                    VoiceI18n.tr("Подсказки префиксов и следующего слова из файла .ydic", "Prefix and next-word predictions from a .ydic file"),
                    dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isEnabled(this),
                    c -> {
                        dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setEnabled(this, c);
                        refreshDictStatus();
                    });
            addSwitchRow(
                    extrasCard,
                    VoiceSettingsIcons.ICON_EYE_OFF,
                    TONE_SECONDARY,
                    VoiceI18n.tr("Скрывать штатные подсказки Gboard", "Hide stock Gboard suggestions"),
                    VoiceI18n.tr("Убирает стандартную полосу подсказок, пока активен YDIC", "Hides the default suggestion strip while YDIC is active"),
                    dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isHideStockSuggestions(this),
                    c -> dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setHideStockSuggestions(this, c));
            addSwitchRow(
                    extrasCard,
                    VoiceSettingsIcons.ICON_SPARKLE,
                    TONE_PRIMARY,
                    VoiceI18n.tr("Автозамена по пробелу (YDIC)", "Autocorrect on space (YDIC)"),
                    VoiceI18n.tr("Исправлять опечатки по словарю; отмена — клавишей удаления", "Fix typos from dictionary; undo with backspace"),
                    dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isAutocorrectEnabled(this),
                    c -> dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setAutocorrectEnabled(this, c));
            if (!hasOffline) {
                addSwitchRow(
                        extrasCard,
                        VoiceSettingsIcons.ICON_FOLDER,
                        TONE_SECONDARY,
                        VoiceI18n.tr("Общая папка /sdcard/GigaAM", "Shared folder /sdcard/GigaAM"),
                        VoiceI18n.tr("Искать и сохранять файл .ydic в /sdcard/GigaAM", "Load and save .ydic files in /sdcard/GigaAM"),
                        VoiceSettings.isUseSharedFolder(this),
                        checked -> {
                            VoiceSettings.setUseSharedFolder(this, checked);
                            TinyAsrModelManager.invalidateFileCache();
                            if (checked && !VoiceModelManager.hasAllFilesAccess()) {
                                requestAllFilesAccess();
                            }
                            refreshDictStatus();
                            dev.electroundead.gboardvoice.yandexdict.GboardYandexDictRuntime.reloadAsync(this);
                        });
            }

            LinearLayout dictBox = new LinearLayout(this);
            dictBox.setOrientation(LinearLayout.VERTICAL);
            dictBox.setPadding(dp(16), dp(12), dp(16), dp(14));
            dictStatusView = new TextView(this);
            dictStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            dictStatusView.setPadding(0, 0, 0, dp(10));
            dictBox.addView(dictStatusView);

            LinearLayout dRow = new LinearLayout(this);
            dRow.setOrientation(LinearLayout.HORIZONTAL);
            Button pickDictBtn = makePillButton(VoiceI18n.tr("Выбрать .ydic", "Select .ydic"), true);
            pickDictBtn.setOnClickListener(v -> {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                startActivityForResult(i, REQ_IMPORT_YDIC);
            });
            Button delDictBtn = makePillButton(VoiceI18n.tr("Удалить", "Delete"), false);
            delDictBtn.setOnClickListener(v -> {
                boolean ok = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.deleteDict(this);
                refreshDictStatus();
                Toast.makeText(this, ok
                                ? VoiceI18n.tr("Словарь удалён", "Dictionary deleted")
                                : VoiceI18n.tr("Не удалось удалить файл словаря", "Failed to delete dictionary file"),
                        Toast.LENGTH_SHORT).show();
            });
            dRow.addView(pickDictBtn, new LinearLayout.LayoutParams(0, dp(40), 1f));
            dRow.addView(new View(this), new LinearLayout.LayoutParams(dp(8), 1));
            dRow.addView(delDictBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(40)));
            dictBox.addView(dRow);
            addTileToGroup(extrasCard, dictBox);
            applyExpressiveGroupCorners(extrasCard);
            ydicSpoilerSummaryView = addCollapsibleSection(
                    root,
                    VoiceSettingsIcons.ICON_BOOK,
                    TONE_TERTIARY,
                    VoiceI18n.tr("Внешний словарь YDIC", "External YDIC dictionary"),
                    "",
                    extrasCard);
        }

        // === SECTION 6: ОФОРМЛЕНИЕ И ЗВУКИ (iOS) ===
        if (hasIosEmoji || hasIosSounds) {
            LinearLayout iosCard = makeGroupCard();
            if (hasIosEmoji) {
                addSwitchRow(
                        iosCard,
                        VoiceSettingsIcons.ICON_EMOJI,
                        TONE_WARM,
                        VoiceI18n.tr("Эмодзи iOS (Apple Color Emoji)", "iOS Emoji (Apple Color Emoji)"),
                        VoiceI18n.tr("Заменяет системные эмодзи на шрифт Apple Color Emoji", "Replaces system emoji with Apple Color Emoji"),
                        VoiceSettings.isIosEmojiEnabled(this),
                        c -> {
                            VoiceSettings.setIosEmojiEnabled(this, c);
                            dev.electroundead.gboardvoice.iosemoji.GboardIosEmojiRuntime.onPreferenceChanged(c);
                            refreshIosSummary();
                        });
            }
            if (hasIosSounds) {
                if (hasSamsungSounds) {
                    addMenuRow(
                            iosCard,
                            VoiceSettingsIcons.ICON_SOUND,
                            TONE_WARM,
                            VoiceI18n.tr("Звуки клавиш iOS", "iOS key sounds"),
                            VoiceI18n.tr("Набор iOS добавлен в раздел «Кастомные звуки клавиш» GboardSamsung", "iOS pack added to GboardSamsung Custom Key Sounds"),
                            () -> Toast.makeText(this,
                                    VoiceI18n.tr("Выбирайте набор iOS в настройках GboardSamsung -> Кастомные звуки",
                                            "Select the iOS pack in Patches → Custom Key Sounds"),
                                    Toast.LENGTH_SHORT).show());
                } else {
                    addSwitchRow(
                            iosCard,
                            VoiceSettingsIcons.ICON_SOUND,
                            TONE_WARM,
                            VoiceI18n.tr("Звуки клавиш iOS (автономный режим)", "iOS key sounds (standalone)"),
                            VoiceI18n.tr("Воспроизводить звуки клавиш iOS без патчей GboardSamsung", "Play iOS key sounds without GboardSamsung patches"),
                            VoiceSettings.isIosSoundsEnabled(this),
                            c -> {
                                VoiceSettings.setIosSoundsEnabled(this, c);
                                refreshIosSummary();
                            });
                    iosSoundsVolumeValueView = addMenuRow(
                            iosCard,
                            VoiceSettingsIcons.ICON_VOLUME,
                            TONE_SECONDARY,
                            VoiceI18n.tr("Громкость звуков iOS", "iOS sound volume"),
                            "",
                            this::showIosSoundsVolumeDialog);
                    addMenuRow(
                            iosCard,
                            VoiceSettingsIcons.ICON_PLAY,
                            TONE_PRIMARY,
                            VoiceI18n.tr("Проверить звуки iOS", "Preview iOS sounds"),
                            VoiceI18n.tr("Проиграть клавишу, спецклавишу и удаление", "Play regular key, modifier, and delete clicks"),
                            () -> dev.electroundead.gboardvoice.iossounds.GboardIosSoundsRuntime.preview(this));
                }
            }
            applyExpressiveGroupCorners(iosCard);
            iosSpoilerSummaryView = addCollapsibleSection(
                    root,
                    VoiceSettingsIcons.ICON_EMOJI,
                    TONE_WARM,
                    VoiceI18n.tr("Оформление и звуки (iOS)", "iOS emoji & sounds"),
                    "",
                    iosCard);
        }

        // === SECTION 7: РЕЗЕРВНАЯ КОПИЯ ===
        if (hasVoice || hasSpacebar || hasYdic) {
            LinearLayout backupCard = makeGroupCard();
            addMenuRow(
                    backupCard,
                    VoiceSettingsIcons.ICON_EXPORT,
                    TONE_PRIMARY,
                    VoiceI18n.tr("Экспорт настроек (JSON)", "Export settings (JSON)"),
                    VoiceI18n.tr("Сохранить конфигурацию голоса, языков и ключей в файл", "Save voice, language, and key settings to a file"),
                    () -> {
                        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        i.setType("application/json");
                        i.putExtra(Intent.EXTRA_TITLE, "gboard-voice-backup.json");
                        startActivityForResult(i, REQ_EXPORT_JSON);
                    });
            addMenuRow(
                    backupCard,
                    VoiceSettingsIcons.ICON_IMPORT,
                    TONE_TERTIARY,
                    VoiceI18n.tr("Импорт настроек (JSON)", "Import settings (JSON)"),
                    VoiceI18n.tr("Восстановить сохранённую конфигурацию", "Restore a saved configuration"),
                    () -> {
                        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        i.setType("*/*");
                        startActivityForResult(i, REQ_IMPORT_JSON);
                    });
            addMenuRow(
                    backupCard,
                    VoiceSettingsIcons.ICON_RESET,
                    TONE_SECONDARY,
                    VoiceI18n.tr("Сбросить все настройки мода", "Reset all mod settings"),
                    VoiceI18n.tr("Вернуть голос, TTS, панель, YDIC и Gboard Patches к стандарту", "Reset voice, TTS, panel, YDIC, and Gboard Patches to default"),
                    this::showResetAllModSettingsDialog);
            applyExpressiveGroupCorners(backupCard);
            addCollapsibleSection(
                    root,
                    VoiceSettingsIcons.ICON_EXPORT,
                    TONE_PRIMARY,
                    VoiceI18n.tr("Резервная копия и сброс", "Backup & reset"),
                    VoiceI18n.tr("Экспорт/импорт (JSON) и полный сброс настроек мода", "Export/import JSON & full mod settings reset"),
                    backupCard);
        }

        // === SECTION 8: ОБ АВТОРЕ И ПРОЕКТЕ ===
        root.addView(makeGroupLabel(VoiceI18n.tr("О проекте и поддержка", "About & support")));
        root.addView(buildSupportBannerCard());

        LinearLayout authorCard = makeGroupCard();
        addMenuRow(
                authorCard,
                VoiceSettingsIcons.ICON_CODE,
                TONE_SECONDARY,
                VoiceI18n.tr("Автор мода GigaAM / Gboard ASR", "Author of GigaAM / Gboard ASR"),
                AUTHOR_NAME + " \u00b7 github.com/ElectroUndead",
                () -> openExternalUrl(URL_GITHUB_PROFILE));
        addMenuRow(
                authorCard,
                VoiceSettingsIcons.ICON_CODE,
                TONE_PRIMARY,
                VoiceI18n.tr("Репозиторий Gboard ASR", "Gboard ASR repository"),
                "github.com/ElectroUndead/Gboard-ASR",
                () -> openExternalUrl(URL_GITHUB_REPO));
        addMenuRow(
                authorCard,
                VoiceSettingsIcons.ICON_COPY,
                TONE_TERTIARY,
                VoiceI18n.tr("Источник патчей Morphe", "Morphe patch source"),
                VoiceI18n.tr("Нажмите, чтобы скопировать patches-bundle.json", "Tap to copy patches-bundle.json URL"),
                () -> copyToClipboard("Morphe source", URL_MORPHE_SOURCE, VoiceI18n.tr("Ссылка для Morphe скопирована", "Morphe source URL copied")));
        addMenuRow(
                authorCard,
                VoiceSettingsIcons.ICON_DOWNLOAD,
                TONE_PRIMARY,
                VoiceI18n.tr("Актуальные APK (Яндекс.Диск)", "Latest APKs (Yandex Disk)"),
                "yadi.sk/d/F2cf7L8TA9C_Pg",
                () -> openExternalUrl(URL_YANDEX_DISK));
        addMenuRow(
                authorCard,
                VoiceSettingsIcons.ICON_HEART,
                TONE_WARM,
                "Boosty",
                "boosty.to/electroundead",
                () -> openExternalUrl(URL_BOOSTY));
        addMenuRow(
                authorCard,
                VoiceSettingsIcons.ICON_LINK,
                TONE_SECONDARY,
                VoiceI18n.tr("Профиль на 4PDA", "4PDA profile"),
                AUTHOR_NAME + VoiceI18n.tr(" \u00b7 + в репутацию", " \u00b7 +rep"),
                () -> openExternalUrl(URL_4PDA_PROFILE));
        applyExpressiveGroupCorners(authorCard);
        addCollapsibleSection(
                root,
                VoiceSettingsIcons.ICON_CODE,
                TONE_SECONDARY,
                VoiceI18n.tr("Ссылки и о проекте", "Links & about"),
                VoiceI18n.tr("GitHub, Morphe, Яндекс.Диск, Boosty, 4PDA", "GitHub, Morphe, Yandex Disk, Boosty, 4PDA"),
                authorCard);

        setContentView(outer);
        refreshProviderLabel();
        refreshOfflineControlsVisibility();
        refreshVariantLabel();
        refreshMultiLangVisibilityAndLabel();
        refreshTinyLangVisibilityAndLabel();
        refreshModeLabel();
        refreshInsertTargetLabel();
        refreshMicSensitivityLabel();
        refreshHistorySummary();
        refreshTtsSummary();
        refreshPanelPresetLabel();
        refreshCloudSummary();
        refreshModelStatus();
        refreshDictStatus();
        refreshIosSoundsVolumeLabel();
        refreshIosSummary();
    }

    private List<String[]> getAvailableProviders() {
        List<String[]> list = new ArrayList<>();
        for (String[] p : PROVIDERS) {
            if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(p[0]) && !VoiceFeatures.hasGigaAmEngine(this)) {
                continue;
            }
            if (VoiceSettings.PROVIDER_TINYASR.equals(p[0]) && !VoiceFeatures.hasTinyAsrEngine(this)) {
                continue;
            }
            list.add(p);
        }
        return list;
    }

    private boolean isOfflineProviderSelected() {
        String p = VoiceSettings.getProvider(this);
        return (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(p) && VoiceFeatures.hasGigaAmEngine(this))
                || (VoiceSettings.PROVIDER_TINYASR.equals(p) && VoiceFeatures.hasTinyAsrEngine(this));
    }

    private void refreshOfflineControlsVisibility() {
        int vis = isOfflineProviderSelected() ? View.VISIBLE : View.GONE;
        if (variantRowView != null) variantRowView.setVisibility(vis);
        if (variantDividerView != null) variantDividerView.setVisibility(vis);
        if (modelBoxView != null) modelBoxView.setVisibility(vis);
        if (modelBoxDividerView != null) modelBoxDividerView.setVisibility(vis);
        if (sharedFolderRowView != null) sharedFolderRowView.setVisibility(vis);
        if (sharedFolderDividerView != null) sharedFolderDividerView.setVisibility(vis);
        applyExpressiveGroupCorners(engineGroupView);
    }

    private void showIosSoundsVolumeDialog() {
        final int[] presets = {25, 50, 75, 100};
        final String[] labels = {
                VoiceI18n.tr("25% (тихо)", "25% (quiet)"),
                VoiceI18n.tr("50% (по умолчанию)", "50% (default)"),
                VoiceI18n.tr("75% (громко)", "75% (loud)"),
                VoiceI18n.tr("100% (максимум)", "100% (max)")
        };
        int cur = VoiceSettings.getIosSoundsVolume(this);
        int checked = 1;
        for (int i = 0; i < presets.length; i++) {
            if (presets[i] == cur) { checked = i; break; }
        }
        showMorpheChoiceDialog(VoiceI18n.tr("Громкость звуков iOS", "iOS sound volume"), null, labels, checked, which -> {
            VoiceSettings.setIosSoundsVolume(this, presets[which]);
            refreshIosSoundsVolumeLabel();
            dev.electroundead.gboardvoice.iossounds.GboardIosSoundsRuntime.preview(this);
        });
    }

    private void refreshIosSoundsVolumeLabel() {
        if (iosSoundsVolumeValueView == null) return;
        iosSoundsVolumeValueView.setText(VoiceSettings.getIosSoundsVolume(this) + "%");
    }

    private void refreshIosSummary() {
        if (iosSpoilerSummaryView == null) return;
        boolean hasEmoji = VoiceFeatures.hasIosEmoji(this);
        boolean hasSounds = VoiceFeatures.hasIosSounds(this);
        boolean hasSamsungSounds = VoiceFeatures.hasSamsungCustomKeySounds(this);
        StringBuilder sb = new StringBuilder();
        if (hasEmoji) {
            sb.append(VoiceI18n.tr("Эмодзи: ", "Emoji: "))
                    .append(VoiceSettings.isIosEmojiEnabled(this) ? VoiceI18n.tr("вкл", "on") : VoiceI18n.tr("выкл", "off"));
        }
        if (hasSounds) {
            if (sb.length() > 0) sb.append(" \u00b7 ");
            if (hasSamsungSounds) {
                sb.append(VoiceI18n.tr("Звуки iOS в GboardSamsung", "iOS sounds in GboardSamsung"));
            } else {
                sb.append(VoiceI18n.tr("Звуки: ", "Sounds: "))
                        .append(VoiceSettings.isIosSoundsEnabled(this) ? VoiceI18n.tr("вкл", "on") : VoiceI18n.tr("выкл", "off"));
            }
        }
        iosSpoilerSummaryView.setText(sb.toString());
    }

    private boolean isTinyAsrSelected() {
        return VoiceSettings.PROVIDER_TINYASR.equals(VoiceSettings.getProvider(this));
    }

    private boolean isGigaAmMultilingualSelected() {
        return VoiceSettings.PROVIDER_GIGAAM_DEV.equals(VoiceSettings.getProvider(this))
                && VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(this));
    }

    private void showProviderDialog() {
        List<String[]> available = getAvailableProviders();
        String current = VoiceSettings.getProvider(this);
        String[] labels = new String[available.size()];
        int checked = 0;
        for (int i = 0; i < available.size(); i++) {
            labels[i] = providerLabel(available.get(i)[0], available.get(i)[1]);
            if (available.get(i)[0].equals(current)) checked = i;
        }
        showMorpheChoiceDialog(VoiceI18n.tr("Активный движок", "Active engine"), null, labels, checked, which -> {
            VoiceSettings.setProvider(this, available.get(which)[0]);
            refreshProviderLabel();
            refreshOfflineControlsVisibility();
            refreshVariantLabel();
            refreshMultiLangVisibilityAndLabel();
            refreshTinyLangVisibilityAndLabel();
            refreshModeLabel();
            refreshModelStatus();
        });
    }

    private void showVariantDialog() {
        if (isTinyAsrSelected()) {
            showTinyAsrPackDialog();
            return;
        }
        final String[] variantIds = {
                VoiceSettings.VARIANT_DEFAULT,
                VoiceSettings.VARIANT_10K,
                VoiceSettings.VARIANT_MULTI_V2_Q4,
                VoiceSettings.VARIANT_MULTI_V2_Q8
        };
        String[] labels = {
                VoiceI18n.tr("GigaAM-Dev Q8_0 (RU, рекомендуемая, 255 МБ)", "GigaAM-Dev Q8_0 (RU, recommended, 255 MB)"),
                VoiceI18n.tr("GigaAM-Dev 10K Q8_0 (RU, больше IT-терминов, 255 МБ)", "GigaAM-Dev 10K Q8_0 (RU, more IT terms, 255 MB)"),
                VoiceI18n.tr("GigaAM Multilingual v2 Q4_K_M (21 язык, ~445 МБ)", "GigaAM Multilingual v2 Q4_K_M (21 languages, ~445 MB)"),
                VoiceI18n.tr("GigaAM Multilingual v2 Q8_0 (21 язык, макс. точность, ~795 МБ)", "GigaAM Multilingual v2 Q8_0 (21 languages, max accuracy, ~795 MB)")
        };
        String current = VoiceSettings.getModelVariant(this);
        int checked = 0;
        for (int i = 0; i < variantIds.length; i++) {
            if (variantIds[i].equals(current)) {
                checked = i;
                break;
            }
        }
        String variantSubtitle = VoiceI18n.tr(
                "GigaAM-Dev быстрее для русского и живого стриминга. "
                        + "Multilingual v2 знает 21 язык, но тяжелее: для неё удобнее диктовка по «Готово».",
                "GigaAM-Dev is faster for Russian and live streaming. "
                        + "Multilingual v2 supports 21 languages but is heavier: best used with \"Done\" mode.");
        showMorpheChoiceDialog(VoiceI18n.tr("Вариант модели GigaAM", "GigaAM model variant"), variantSubtitle, labels, checked, which -> {
            VoiceSettings.setModelVariant(this, variantIds[which]);
            TranscribeNative.unload();
            refreshVariantLabel();
            refreshMultiLangVisibilityAndLabel();
            refreshModeLabel();
            refreshModelStatus();
        });
    }

    private void showMultiLangDialog() {
        String[][] langs = VoiceModelManager.MULTILINGUAL_LANGUAGES;
        String current = VoiceSettings.getGigaAmMultiLanguage(this);
        String[] labels = new String[langs.length];
        int checked = 0;
        for (int i = 0; i < langs.length; i++) {
            labels[i] = langs[i][1];
            if (langs[i][0].equalsIgnoreCase(current)) checked = i;
        }
        showMorpheChoiceDialog(VoiceI18n.tr("Язык GigaAM Multilingual v2", "GigaAM Multilingual v2 language"), null, labels, checked, which -> {
            VoiceSettings.setGigaAmMultiLanguage(this, langs[which][0]);
            refreshMultiLangVisibilityAndLabel();
        });
    }

    private void refreshMultiLangVisibilityAndLabel() {
        boolean show = isGigaAmMultilingualSelected();
        int vis = show ? View.VISIBLE : View.GONE;
        if (multiLangRowView != null) multiLangRowView.setVisibility(vis);
        if (multiLangDividerView != null) multiLangDividerView.setVisibility(vis);
        if (multiLangValueView != null && show) {
            multiLangValueView.setText(
                    VoiceModelManager.getMultilingualLanguageLabel(VoiceSettings.getGigaAmMultiLanguage(this)));
        }
        applyExpressiveGroupCorners(engineGroupView);
    }

    private void showTinyAsrPackDialog() {
        final java.util.LinkedHashSet<String> selected = new java.util.LinkedHashSet<>(
                TinyAsrModelManager.resolveSelectedLanguages(this));
        if (selected.isEmpty()) selected.add("ru");
        final String[] preferredPackRef = { VoiceSettings.getTinyAsrPack(this) };

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        ScrollView outerScroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        outerScroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int scrollH = Math.min(dp(460), Math.round(getResources().getDisplayMetrics().heightPixels * 0.56f));
        root.addView(outerScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, scrollH));

        TextView sub = new TextView(this);
        sub.setText(VoiceI18n.tr(
                "Выберите готовую связку или отметьте нужные языки. Клавиатура сама докачает нужные пакеты, а TinyLID будет слушать только отмеченные языки.",
                "Pick a preset bundle or check individual languages. Required packs download automatically and TinyLID listens only for selected languages."));
        sub.setTextColor(colorTextSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setPadding(0, 0, 0, dp(8));
        content.addView(sub);

        final TinyAsrModelManager.LanguagePreset[] presets = TinyAsrModelManager.LANGUAGE_PRESETS;
        final TextView[] presetChips = new TextView[presets.length];
        final java.util.List<TinyAsrModelManager.CatalogLanguage> allLangs = TinyAsrModelManager.collectAllCatalogLanguages();
        final TextView[] langCheckBadges = new TextView[allLangs.size()];
        final TextView[] langNameViews = new TextView[allLangs.size()];
        final TextView summaryTv = new TextView(this);
        final Button[] applyBtnRef = new Button[1];
        final Runnable[] langFilterRef = new Runnable[1];

        final Runnable refreshDialogState = () -> {
            java.util.List<String> curList = new ArrayList<>(selected);
            for (int i = 0; i < presets.length; i++) {
                TextView chip = presetChips[i];
                if (chip == null) continue;
                boolean matches = selected.size() == presets[i].languages.length;
                if (matches) {
                    for (String code : presets[i].languages) {
                        if (!selected.contains(code)) {
                            matches = false;
                            break;
                        }
                    }
                }
                if (matches) {
                    String curPref = (preferredPackRef[0] == null || preferredPackRef[0].isEmpty())
                            ? "en-ru-uk" : preferredPackRef[0];
                    if (TinyAsrModelManager.PACK_ID_RU_IT.equals(presets[i].preferredPackId)) {
                        matches = TinyAsrModelManager.PACK_ID_RU_IT.equals(curPref);
                    } else if ("en".equals(presets[i].preferredPackId)) {
                        matches = "en".equals(curPref);
                    } else if ("en-ru-uk".equals(presets[i].preferredPackId)) {
                        matches = !TinyAsrModelManager.PACK_ID_RU_IT.equals(curPref);
                    } else if ("ru-kk".equals(presets[i].preferredPackId)) {
                        matches = "ru-kk".equals(curPref);
                    } else if ("ru-kk-digits".equals(presets[i].preferredPackId)) {
                        matches = "ru-kk-digits".equals(curPref);
                    } else if (presets[i].preferredPackId == null) {
                        // Stock preset: highlighted only while no author pack is the active preference
                        matches = !TinyAsrModelManager.isCustomPackId(curPref);
                    } else {
                        matches = presets[i].preferredPackId.equals(curPref);
                    }
                }
                chip.setTextColor(matches ? colorAccent : colorTextPrimary);
                chip.setBackground(makeRippleBg(matches ? colorBtnPrimaryBg : colorBtnSecondary, dp(14)));
            }
            for (int i = 0; i < allLangs.size(); i++) {
                boolean on = selected.contains(allLangs.get(i).code);
                if (langCheckBadges[i] != null) {
                    langCheckBadges[i].setText(on ? "✓" : "");
                    langCheckBadges[i].setTextColor(on ? colorAccent : colorTextSecondary);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setCornerRadius(dp(6));
                    bg.setColor(on ? colorBtnPrimaryBg : Color.TRANSPARENT);
                    int uncheckedStroke = Color.argb(150,
                            Color.red(colorTextSecondary),
                            Color.green(colorTextSecondary),
                            Color.blue(colorTextSecondary));
                    bg.setStroke(dp(1), on ? colorAccent : uncheckedStroke);
                    langCheckBadges[i].setBackground(bg);
                }
                if (langNameViews[i] != null) {
                    langNameViews[i].setTypeface(null, on ? Typeface.BOLD : Typeface.NORMAL);
                }
            }
            java.util.List<TinyAsrModelManager.ModelPack> req =
                    TinyAsrModelManager.resolveRequiredPacksForLanguages(curList, preferredPackRef[0]);
            java.util.List<String> missingIds = new ArrayList<>();
            StringBuilder reqNames = new StringBuilder();
            for (int i = 0; i < req.size(); i++) {
                TinyAsrModelManager.ModelPack p = req.get(i);
                if (i > 0) reqNames.append(", ");
                reqNames.append(p.id);
                if (!TinyAsrModelManager.isPackDownloaded(this, p.id)) {
                    missingIds.add(p.id);
                }
            }
            boolean needLid = !TinyAsrModelManager.isLidReady(this);
            boolean needRuItUpgrade = false;
            for (TinyAsrModelManager.ModelPack p : req) {
                if (TinyAsrModelManager.PACK_ID_RU_IT.equals(p.id)
                        && TinyAsrModelManager.isRuItFileOutdated(
                        TinyAsrModelManager.resolvePackModelFile(this, p.id),
                        VoiceSettings.getTinyAsrRuitInstalledVersion(this))) {
                    needRuItUpgrade = true;
                    break;
                }
            }
            StringBuilder note = new StringBuilder();
            note.append(VoiceI18n.tr("Выбрано: ", "Selected: ")).append(TinyAsrModelManager.formatLanguagesShort(curList, " + "));
            if (missingIds.isEmpty() && !needLid && !needRuItUpgrade) {
                note.append(VoiceI18n.tr(" • пакеты (", " • packs (")).append(reqNames).append(VoiceI18n.tr(") уже скачаны", ") already downloaded"));
                summaryTv.setTextColor(colorOk);
            } else if (missingIds.isEmpty() && needRuItUpgrade) {
                note.append(VoiceI18n.tr(" • доступно обновление en-ru-uk-it до v2 (~32 МБ)", " • update available for en-ru-uk-it v2 (~32 MB)"));
                summaryTv.setTextColor(colorWarn);
            } else {
                note.append(VoiceI18n.tr(" • докачается: ", " • will download: "));
                if (!missingIds.isEmpty()) {
                    for (int i = 0; i < missingIds.size(); i++) {
                        if (i > 0) note.append(", ");
                        note.append(missingIds.get(i));
                    }
                    note.append(" (~").append(missingIds.size() * 36).append(VoiceI18n.tr(" МБ)", " MB)"));
                } else {
                    note.append(VoiceI18n.tr("TinyLID (~4 МБ)", "TinyLID (~4 MB)"));
                }
                summaryTv.setTextColor(colorWarn);
            }
            if (req.size() > TinyAsrNative.MAX_CACHED_MODELS) {
                note.append(VoiceI18n.tr(
                        "\nВ ОЗУ держатся 2 последних пакета, остальные подгружаются за ~1 с.",
                        "\n2 recent packs stay cached in RAM; others load in ~1 s."));
            }
            summaryTv.setText(note.toString());
            if (applyBtnRef[0] != null) {
                if (!missingIds.isEmpty() || needLid) {
                    applyBtnRef[0].setText(VoiceI18n.tr("Применить и скачать", "Apply & download"));
                } else if (needRuItUpgrade) {
                    applyBtnRef[0].setText(VoiceI18n.tr("Применить и обновить", "Apply & update"));
                } else {
                    applyBtnRef[0].setText(VoiceI18n.tr("Применить", "Apply"));
                }
            }
            if (langFilterRef[0] != null) langFilterRef[0].run();
        };

        // Two groups: stock Telegram packs first (default), then author/community packs
        for (int g = 0; g < 2; g++) {
        final java.util.List<Integer> groupIds = new ArrayList<>();
        for (int pi = 0; pi < presets.length; pi++) {
            if (presets[pi].isAuthor() == (g == 1)) groupIds.add(pi);
        }
        if (groupIds.isEmpty()) continue;
        TextView groupHdr = new TextView(this);
        groupHdr.setText(g == 0
                ? VoiceI18n.tr("Стандартные (Telegram TinyASR)", "Official (Telegram TinyASR)")
                : VoiceI18n.tr("Авторские пакеты (ElectroUndead · alesha-pro)", "Author packs (ElectroUndead · alesha-pro)"));
        groupHdr.setTextColor(g == 0 ? colorTextPrimary : colorAccent);
        groupHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        groupHdr.setTypeface(Typeface.DEFAULT_BOLD);
        groupHdr.setPadding(0, g == 0 ? 0 : dp(6), 0, dp(2));
        content.addView(groupHdr);

        TextView groupHint = new TextView(this);
        groupHint.setText(g == 0
                ? VoiceI18n.tr(
                        "Официальные пакеты по умолчанию — максимально быстрые и стабильные.",
                        "Default official packs — fastest and most stable.")
                : VoiceI18n.tr(
                        "1 файл (~32–36 МБ): выше точность, живая пунктуация и заглавные в обоих языках.",
                        "1 file (~32–36 MB): higher accuracy, punctuation & capitalization in both languages."));
        groupHint.setTextColor(colorTextSecondary);
        groupHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        groupHint.setPadding(0, 0, 0, dp(5));
        content.addView(groupHint);
        for (int i = 0; i < groupIds.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int pos = i + c;
                if (pos < groupIds.size()) {
                    final int idx = groupIds.get(pos);
                    final TinyAsrModelManager.LanguagePreset preset = presets[idx];
                    TextView chip = new TextView(this);
                    String dispLabel = preset.displayLabel();
                    String dispSub = preset.displaySubtitle();
                    android.text.SpannableStringBuilder chipText = new android.text.SpannableStringBuilder(dispLabel);
                    chipText.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, dispLabel.length(),
                            android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    if (dispSub != null && !dispSub.isEmpty()) {
                        int subStart = chipText.length();
                        chipText.append('\n').append(dispSub);
                        chipText.setSpan(new android.text.style.RelativeSizeSpan(0.80f), subStart, chipText.length(),
                                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        chipText.setSpan(new android.text.style.ForegroundColorSpan(colorTextSecondary), subStart, chipText.length(),
                                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    chip.setText(chipText);
                    chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    chip.setGravity(Gravity.CENTER);
                    chip.setPadding(dp(8), dp(6), dp(8), dp(6));
                    chip.setMaxLines(2);
                    chip.setEllipsize(TextUtils.TruncateAt.END);
                    chip.setOnClickListener(v -> {
                        selected.clear();
                        for (String code : preset.languages) selected.add(code);
                        if (preset.preferredPackId != null) {
                            preferredPackRef[0] = preset.preferredPackId;
                        } else {
                            preferredPackRef[0] = "en-ru-uk";
                        }
                        refreshDialogState.run();
                    });
                    presetChips[idx] = chip;
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (c == 0) clp.rightMargin = dp(6);
                    row.addView(chip, clp);
                } else {
                    row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
                }
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(6);
            content.addView(row, rlp);
        }
        }

        TextView langsHdr = new TextView(this);
        langsHdr.setText(VoiceI18n.tr("Отдельные языки (", "Individual languages (") + allLangs.size() + ")");
        langsHdr.setTextColor(colorTextSecondary);
        langsHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        langsHdr.setTypeface(Typeface.DEFAULT_BOLD);
        langsHdr.setPadding(0, dp(6), 0, dp(4));
        content.addView(langsHdr);

        final View[] langRows = new View[allLangs.size()];
        final String[] langKeys = new String[allLangs.size()];
        final String[] regionRef = { "all" };
        final String[][] regionDefs = {
                {"all", VoiceI18n.tr("Все", "All")},
                {"selected", VoiceI18n.tr("Выбрано", "Selected")},
                {"cis", VoiceI18n.tr("СНГ", "CIS")},
                {"europe", VoiceI18n.tr("Европа", "Europe")},
                {"asia", VoiceI18n.tr("Азия", "Asia")},
                {"mideast", VoiceI18n.tr("Бл. Восток", "Middle East")},
                {"other", VoiceI18n.tr("Другие", "Other")}
        };
        final TextView[] regionChips = new TextView[regionDefs.length];

        final EditText searchEt = new EditText(this);
        searchEt.setHint(VoiceI18n.tr("Поиск языка: казахский, kk, ky…", "Search language: Kazakh, kk, ky…"));
        searchEt.setTextColor(colorTextPrimary);
        searchEt.setHintTextColor(colorTextSecondary);
        searchEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        searchEt.setSingleLine(true);
        searchEt.setPadding(dp(14), dp(8), dp(14), dp(8));
        searchEt.setBackground(makeRippleBg(colorBtnSecondary, dp(12)));
        LinearLayout.LayoutParams selp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        selp.bottomMargin = dp(6);
        content.addView(searchEt, selp);

        android.widget.HorizontalScrollView chipScroll = new android.widget.HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int ci = 0; ci < regionDefs.length; ci++) {
            final String regionKey = regionDefs[ci][0];
            TextView rc = new TextView(this);
            rc.setText(regionDefs[ci][1]);
            rc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            rc.setTypeface(Typeface.DEFAULT_BOLD);
            rc.setGravity(Gravity.CENTER);
            rc.setSingleLine(true);
            rc.setPadding(dp(12), dp(6), dp(12), dp(6));
            rc.setOnClickListener(v -> {
                regionRef[0] = regionKey;
                if (langFilterRef[0] != null) langFilterRef[0].run();
            });
            regionChips[ci] = rc;
            LinearLayout.LayoutParams rclp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rclp.rightMargin = dp(6);
            chipRow.addView(rc, rclp);
        }
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams cslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cslp.bottomMargin = dp(4);
        content.addView(chipScroll, cslp);

        langFilterRef[0] = () -> {
            String q = searchEt.getText().toString().trim().toLowerCase(Locale.ROOT);
            String reg = regionRef[0];
            for (int i = 0; i < allLangs.size(); i++) {
                if (langRows[i] == null) continue;
                TinyAsrModelManager.CatalogLanguage it = allLangs.get(i);
                boolean ok;
                if ("all".equals(reg)) {
                    ok = true;
                } else if ("selected".equals(reg)) {
                    ok = selected.contains(it.code);
                } else {
                    ok = reg.equals(TinyAsrModelManager.regionForLanguage(it.code));
                }
                if (ok && !q.isEmpty()) ok = langKeys[i] != null && langKeys[i].contains(q);
                langRows[i].setVisibility(ok ? View.VISIBLE : View.GONE);
            }
            for (int ci = 0; ci < regionDefs.length; ci++) {
                boolean on = regionDefs[ci][0].equals(reg);
                regionChips[ci].setTextColor(on ? colorAccent : colorTextPrimary);
                regionChips[ci].setBackground(makeRippleBg(on ? colorBtnPrimaryBg : colorBtnSecondary, dp(14)));
            }
        };
        searchEt.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (langFilterRef[0] != null) langFilterRef[0].run();
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        LinearLayout langList = new LinearLayout(this);
        langList.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < allLangs.size(); i++) {
            final int idx = i;
            final TinyAsrModelManager.CatalogLanguage item = allLangs.get(i);
            boolean packReady = TinyAsrModelManager.isPackDownloaded(this, item.packId);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(8), dp(4), dp(8));
            row.setBackground(makeRippleBg(Color.TRANSPARENT, dp(10)));

            TextView badge = new TextView(this);
            badge.setGravity(Gravity.CENTER);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(22), dp(22));
            blp.rightMargin = dp(10);
            row.addView(badge, blp);
            langCheckBadges[idx] = badge;

            TextView nameTv = new TextView(this);
            nameTv.setText(item.label);
            nameTv.setTextColor(colorTextPrimary);
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(nameTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            langNameViews[idx] = nameTv;

            TextView statusTag = new TextView(this);
            statusTag.setText(packReady ? VoiceI18n.tr("скачан", "ready") : item.packId);
            statusTag.setTextColor(packReady ? colorOk : colorTextSecondary);
            statusTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            statusTag.setPadding(dp(6), 0, 0, 0);
            row.addView(statusTag);

            row.setOnClickListener(v -> {
                if (selected.contains(item.code)) {
                    if (selected.size() > 1) {
                        selected.remove(item.code);
                    } else {
                        Toast.makeText(this, VoiceI18n.tr("Оставьте хотя бы один язык", "Keep at least one language"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else {
                    selected.add(item.code);
                }
                refreshDialogState.run();
            });
            langRows[idx] = row;
            langKeys[idx] = (item.label + " " + item.code + " " + item.packId).toLowerCase(Locale.ROOT);
            langList.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        content.addView(langList, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        langFilterRef[0].run();

        summaryTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        summaryTv.setPadding(0, dp(8), 0, 0);
        root.addView(summaryTv);

        LinearLayout actions = makeDialogActionsRow();
        Button cancelBtn = makeStyledPill(VoiceI18n.tr("Отмена", "Cancel"), colorBtnSecondary, colorTextPrimary);
        Button applyBtn = makeStyledPill(VoiceI18n.tr("Применить", "Apply"), colorBtnPrimaryBg, colorAccent);
        applyBtnRef[0] = applyBtn;
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = dp(8);
        actions.addView(cancelBtn);
        actions.addView(applyBtn, alp);

        refreshDialogState.run();

        AlertDialog dialog = createMorpheDialog(VoiceI18n.tr("Языки и связки TinyASR", "TinyASR languages & packs"), null, root, actions, true);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        applyBtn.setOnClickListener(v -> {
            java.util.List<String> chosenLangs = new ArrayList<>(selected);
            VoiceSettings.setTinyAsrEnabledLangs(this, chosenLangs);
            java.util.List<TinyAsrModelManager.ModelPack> reqPacks =
                    TinyAsrModelManager.resolveRequiredPacksForLanguages(chosenLangs, preferredPackRef[0]);
            if (!reqPacks.isEmpty()) {
                VoiceSettings.setTinyAsrPack(this, reqPacks.get(0).id);
            }
            String curLang = VoiceSettings.getTinyAsrLanguage(this);
            if (!VoiceSettings.TINYASR_LANG_AUTO_VOICE.equalsIgnoreCase(curLang)
                    && !VoiceSettings.TINYASR_LANG_AUTO_LAYOUT.equalsIgnoreCase(curLang)) {
                boolean stillEnabled = false;
                for (String c : chosenLangs) {
                    if (c.equalsIgnoreCase(curLang)) {
                        stillEnabled = true;
                        break;
                    }
                }
                if (!stillEnabled) {
                    VoiceSettings.setTinyAsrLanguage(this, chosenLangs.size() > 1
                            ? VoiceSettings.TINYASR_LANG_AUTO_VOICE
                            : chosenLangs.get(0));
                }
            } else if (chosenLangs.size() > 1) {
                VoiceSettings.setTinyAsrLanguage(this, VoiceSettings.TINYASR_LANG_AUTO_VOICE);
            }
            dialog.dismiss();
            refreshVariantLabel();
            refreshTinyLangVisibilityAndLabel();
            refreshModelStatus();
            boolean needDownload = !TinyAsrModelManager.isSelectedPackReady(this)
                    || TinyAsrModelManager.isRuItUpdateAvailable(this)
                    || (VoiceSettings.isTinyAsrAutoVoice(this) && !TinyAsrModelManager.isLidReady(this));
            if (needDownload && !isDownloading) {
                onDownloadClicked();
            }
        });
        dialog.show();
    }

    private void showTinyAsrLangDialog() {
        String[][] langOpts = TinyAsrModelManager.collectReadyLanguageOptions(this);
        String current = VoiceSettings.getTinyAsrLanguage(this);
        boolean lidReady = TinyAsrModelManager.isLidReady(this);
        String readySummary = TinyAsrModelManager.formatReadyLanguagesSummary(this);
        String[] codes = new String[langOpts.length + 2];
        String[] labels = new String[langOpts.length + 2];
        codes[0] = VoiceSettings.TINYASR_LANG_AUTO_VOICE;
        labels[0] = lidReady
                ? (VoiceI18n.tr("Авто (по голосу · ", "Auto (by voice · ") + readySummary + ")")
                : VoiceI18n.tr("Авто (по голосу · скачать TinyLID ~3.7 МБ)", "Auto (by voice · download TinyLID ~3.7 MB)");
        codes[1] = VoiceSettings.TINYASR_LANG_AUTO_LAYOUT;
        labels[1] = VoiceI18n.tr("Авто (по раскладке)", "Auto (by layout)");
        int checked = 0;
        if (VoiceSettings.TINYASR_LANG_AUTO_LAYOUT.equalsIgnoreCase(current)) {
            checked = 1;
        }
        for (int i = 0; i < langOpts.length; i++) {
            codes[i + 2] = langOpts[i][0];
            labels[i + 2] = langOpts[i][1];
            if (langOpts[i][0].equalsIgnoreCase(current)) checked = i + 2;
        }
        showMorpheChoiceDialog(
                VoiceI18n.tr("Язык распознавания TinyASR", "TinyASR recognition language"),
                VoiceI18n.tr(
                        "В режиме «по голосу» TinyLID определяет язык среди выбранных языков; «по раскладке» следует за языком клавиатуры.",
                        "\"By voice\" uses TinyLID to detect among selected languages; \"by layout\" follows the active keyboard layout."),
                labels, checked, which -> {
                    String picked = codes[which];
                    VoiceSettings.setTinyAsrLanguage(this, picked);
                    refreshTinyLangVisibilityAndLabel();
                    refreshModelStatus();
                    if (VoiceSettings.TINYASR_LANG_AUTO_VOICE.equals(picked)
                            && !TinyAsrModelManager.isLidReady(this)
                            && !isDownloading) {
                        startTinyLidDownload();
                    }
                });
    }

    private void refreshTinyLangVisibilityAndLabel() {
        boolean show = isTinyAsrSelected();
        int vis = show ? View.VISIBLE : View.GONE;
        if (tinyLangRowView != null) tinyLangRowView.setVisibility(vis);
        if (tinyLangDividerView != null) tinyLangDividerView.setVisibility(vis);
        if (tinyParaRowView != null) tinyParaRowView.setVisibility(vis);
        if (tinyParaDividerView != null) tinyParaDividerView.setVisibility(vis);
        if (tinyLangValueView != null && show) {
            String configured = VoiceSettings.getTinyAsrLanguage(this);
            String mismatchHint = TinyAsrModelManager.buildLayoutMismatchHint(this);
            if (VoiceSettings.TINYASR_LANG_AUTO_VOICE.equalsIgnoreCase(configured)) {
                String base = TinyAsrModelManager.isLidReady(this)
                        ? VoiceI18n.tr("Авто (по голосу · ", "Auto (by voice · ") + TinyAsrModelManager.formatReadyLanguagesSummary(this) + ")"
                        : VoiceI18n.tr("Авто (по голосу · без TinyLID)", "Auto (by voice · no TinyLID)");
                tinyLangValueView.setText(mismatchHint != null ? (base + "\n" + mismatchHint) : base);
            } else if (VoiceSettings.TINYASR_LANG_AUTO_LAYOUT.equalsIgnoreCase(configured)) {
                String curLayout = TinyAsrModelManager.formatCurrentLayoutShort(this);
                if (mismatchHint != null) {
                    tinyLangValueView.setText(VoiceI18n.tr("Авто (по раскладке)\n", "Auto (by layout)\n") + mismatchHint);
                } else if (!curLayout.isEmpty()) {
                    tinyLangValueView.setText(VoiceI18n.tr("Авто (по раскладке · сейчас ", "Auto (by layout · current ") + curLayout + ")");
                } else {
                    tinyLangValueView.setText(VoiceI18n.tr("Авто (по раскладке)", "Auto (by layout)"));
                }
            } else {
                String current = TinyAsrModelManager.resolveEffectiveLanguage(this);
                String[][] opts = TinyAsrModelManager.collectReadyLanguageOptions(this);
                String label = current;
                for (String[] opt : opts) {
                    if (opt[0].equalsIgnoreCase(current)) {
                        label = opt[1];
                        break;
                    }
                }
                tinyLangValueView.setText(label);
            }
        }
        applyExpressiveGroupCorners(engineGroupView);
    }

    private void showCloudKeysDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText elKey = makeDialogSecretInput("ElevenLabs API Key", VoiceSettings.getElevenLabsKey(this));
        EditText dgKey = makeDialogSecretInput("Deepgram API Key", VoiceSettings.getDeepgramKey(this));
        EditText gqKey = makeDialogSecretInput("Groq API Key", VoiceSettings.getGroqKey(this));

        box.addView(makeDialogLabel("ElevenLabs (Scribe v2)"));
        box.addView(elKey);
        box.addView(makeDialogLabel("Deepgram (Nova-3)"));
        box.addView(dgKey);
        box.addView(makeDialogLabel("Groq (Whisper Large v3 Turbo)"));
        box.addView(gqKey);

        LinearLayout actions = makeDialogActionsRow();
        Button cancelBtn = makeStyledPill(VoiceI18n.tr("Отмена", "Cancel"), colorBtnSecondary, colorTextPrimary);
        Button saveBtn = makeStyledPill(VoiceI18n.tr("Сохранить", "Save"), colorBtnPrimaryBg, colorAccent);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.leftMargin = dp(8);
        actions.addView(cancelBtn);
        actions.addView(saveBtn, slp);

        AlertDialog dialog = createMorpheDialog(VoiceI18n.tr("Облачные API-ключи", "Cloud API keys"), null, box, actions, true);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        saveBtn.setOnClickListener(v -> {
            VoiceSettings.setElevenLabsKey(this, elKey.getText().toString().trim());
            VoiceSettings.setDeepgramKey(this, dgKey.getText().toString().trim());
            VoiceSettings.setGroqKey(this, gqKey.getText().toString().trim());
            refreshCloudSummary();
            Toast.makeText(this, VoiceI18n.tr("Ключи сохранены", "API keys saved"), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void refreshProviderLabel() {
        String current = VoiceSettings.getProvider(this);
        if (providerValueView != null) {
            boolean matched = false;
            for (String[] p : PROVIDERS) {
                if (p[0].equals(current)) {
                    providerValueView.setText(providerLabel(p[0], p[1]));
                    matched = true;
                    break;
                }
            }
            if (!matched) providerValueView.setText(current);
        }
        if (topEngineBadgeView != null) {
            if (VoiceSettings.PROVIDER_TINYASR.equals(current)) topEngineBadgeView.setText("TinyASR");
            else if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(current)) topEngineBadgeView.setText("GigaAM");
            else if (VoiceSettings.PROVIDER_ELEVENLABS.equals(current)) topEngineBadgeView.setText("ElevenLabs");
            else if (VoiceSettings.PROVIDER_DEEPGRAM.equals(current)) topEngineBadgeView.setText("Deepgram");
            else if (VoiceSettings.PROVIDER_GROQ.equals(current)) topEngineBadgeView.setText("Groq");
            else topEngineBadgeView.setText("Gboard");
        }
    }

    private void refreshVariantLabel() {
        if (variantValueView == null) return;
        if (isTinyAsrSelected()) {
            String bundle = TinyAsrModelManager.formatSelectedLanguagesBundle(this);
            java.util.List<TinyAsrModelManager.ModelPack> req =
                    TinyAsrModelManager.listRequiredPacksForSelectedLanguages(this);
            StringBuilder packIds = new StringBuilder();
            for (int i = 0; i < req.size(); i++) {
                if (i > 0) packIds.append(", ");
                packIds.append(req.get(i).id);
            }
            variantValueView.setText("TinyASR • " + bundle + " (" + packIds + ")");
            return;
        }
        String variant = VoiceSettings.getModelVariant(this);
        if (VoiceSettings.VARIANT_10K.equals(variant)) {
            variantValueView.setText("GigaAM-Dev 10K Q8_0 (RU)");
        } else if (VoiceSettings.VARIANT_MULTI_V2_Q4.equals(variant)) {
            variantValueView.setText(VoiceI18n.tr("GigaAM Multilingual v2 Q4_K_M (~445 МБ)", "GigaAM Multilingual v2 Q4_K_M (~445 MB)"));
        } else if (VoiceSettings.VARIANT_MULTI_V2_Q8.equals(variant)) {
            variantValueView.setText(VoiceI18n.tr("GigaAM Multilingual v2 Q8_0 (~795 МБ)", "GigaAM Multilingual v2 Q8_0 (~795 MB)"));
        } else {
            variantValueView.setText(VoiceI18n.tr("GigaAM-Dev Q8_0 (RU, рекомендуемая)", "GigaAM-Dev Q8_0 (RU, recommended)"));
        }
    }

    private void showDictationModeDialog() {
        boolean stream = VoiceSettings.isStreamMode(this);
        String provider = VoiceSettings.getProvider(this);
        String subtitle;
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            subtitle = VoiceI18n.tr(
                    "TinyASR быстрее всех в стриминге: текст появляется сразу по ходу речи. "
                            + "По кнопке «Готово» фраза распознаётся целиком после остановки.",
                    "TinyASR is fastest in streaming mode: text appears live as you speak. "
                            + "In \"Done\" mode, the whole phrase is transcribed when you stop.");
        } else if (isGigaAmMultilingualSelected()) {
            subtitle = VoiceI18n.tr(
                    "Модель Multilingual v2 крупная, поэтому в стриминге текст обновляется с задержкой. "
                            + "Для неё удобнее режим «По кнопке «Готово»», а для быстрого стриминга лучше TinyASR или GigaAM-Dev.",
                    "Multilingual v2 is large, so streaming updates lag. "
                            + "\"Done\" mode is more comfortable here; use TinyASR or GigaAM-Dev for fast streaming.");
        } else if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)) {
            subtitle = VoiceI18n.tr(
                    "В стриминге текст появляется по ходу речи. По кнопке «Готово» вся фраза "
                            + "распознаётся целиком после остановки. Для самого быстрого стриминга лучше TinyASR.",
                    "Streaming shows text as you speak. \"Done\" mode transcribes the full phrase after stopping. "
                            + "TinyASR offers the lowest latency for streaming.");
        } else {
            subtitle = VoiceI18n.tr(
                    "Облачные движки распознают запись после нажатия «Пауза» или «Готово». "
                            + "Живой стриминг работает с офлайн-движками (TinyASR и GigaAM).",
                    "Cloud engines transcribe after Pause or Done. Live streaming works with offline engines (TinyASR & GigaAM).");
        }
        String[] labels = {
                VoiceI18n.tr("По кнопке «Готово» (рекомендуется)", "On \"Done\" tap (recommended)"),
                VoiceI18n.tr("Стриминг (текст по ходу речи)", "Streaming (live text as you speak)")
        };
        showMorpheChoiceDialog(VoiceI18n.tr("Режим диктовки", "Dictation mode"), subtitle, labels, stream ? 1 : 0, which -> {
            VoiceSettings.setDictationMode(this, which == 1 ? VoiceSettings.DICTATION_MODE_STREAM : VoiceSettings.DICTATION_MODE_MODAL);
            refreshModeLabel();
        });
    }

    private void refreshModeLabel() {
        if (modeValueView == null) return;
        String provider = VoiceSettings.getProvider(this);
        boolean isOffline = VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                || VoiceSettings.PROVIDER_TINYASR.equals(provider);
        boolean stream = VoiceSettings.isStreamMode(this);
        if (!isOffline) {
            modeValueView.setText(VoiceI18n.tr(
                    "По кнопке «Готово» • облако распознаёт после остановки",
                    "On \"Done\" tap • cloud transcribes after stopping"));
        } else if (!stream) {
            modeValueView.setText(VoiceI18n.tr(
                    "По кнопке «Готово» • распознавание после остановки",
                    "On \"Done\" tap • transcribes after stopping"));
        } else if (isGigaAmMultilingualSelected()) {
            modeValueView.setText(VoiceI18n.tr(
                    "Стриминг • Multilingual v2 крупная, обновления с задержкой",
                    "Streaming • Multilingual v2 is large, updates lag"));
        } else if (isTinyAsrSelected()) {
            modeValueView.setText(VoiceI18n.tr(
                    "Стриминг • быстрый живой набор по ходу речи",
                    "Streaming • fast live text as you speak"));
        } else {
            modeValueView.setText(VoiceI18n.tr(
                    "Стриминг • живое распознавание по ходу речи",
                    "Streaming • live recognition as you speak"));
        }
    }

    private void showInsertTargetDialog() {
        boolean direct = VoiceSettings.isDirectEditorInsert(this);
        String subtitle = VoiceI18n.tr(
                "Действует в режиме «Стрим». По кнопке «Готово» текст всегда вставляется в поле после остановки.",
                "Applies in Streaming mode. In \"Done\" mode, text is always inserted after stopping.");
        String[] labels = {
                VoiceI18n.tr("Сразу в поле набора", "Directly into text field"),
                VoiceI18n.tr("Сначала в модальное окно (вставка по «Готово»)", "Into modal card first (insert on Done)")
        };
        showMorpheChoiceDialog(VoiceI18n.tr("Куда писать в стриме", "Stream output target"), subtitle, labels, direct ? 0 : 1, which -> {
            VoiceSettings.setInsertTarget(this,
                    which == 0 ? VoiceSettings.INSERT_TARGET_EDITOR : VoiceSettings.INSERT_TARGET_MODAL);
            refreshInsertTargetLabel();
        });
    }

    private void refreshInsertTargetLabel() {
        if (insertTargetValueView == null) return;
        boolean direct = VoiceSettings.isDirectEditorInsert(this);
        insertTargetValueView.setText(direct
                ? VoiceI18n.tr("Сразу в поле набора • живой ввод и правка на лету", "Directly into text field • live editing")
                : VoiceI18n.tr("Сначала в модальное окно • вставка в поле по «Готово»", "Modal card first • insert on Done"));
    }

    private void showMicSensitivityDialog() {
        final String[] ids = {
                StreamSpeechGate.SENSITIVITY_HIGH,
                StreamSpeechGate.SENSITIVITY_AUTO,
                StreamSpeechGate.SENSITIVITY_LOW
        };
        String[] labels = {
                VoiceI18n.tr("Высокая (тихий микрофон или шёпот)", "High (quiet mic or whisper)"),
                VoiceI18n.tr("Авто (рекомендуется)", "Auto (recommended)"),
                VoiceI18n.tr("Низкая (для шумных мест)", "Low (noisy environments)")
        };
        String subtitle = VoiceI18n.tr(
                "Регулирует порог запуска стрима и безопасное усиление тихих микрофонов (полезно для TinyASR и GigaAM).",
                "Adjusts stream trigger threshold and safe gain boost for quiet microphones (TinyASR & GigaAM).");
        String cur = VoiceSettings.getMicSensitivity(this);
        int checked = 1;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(cur)) {
                checked = i;
                break;
            }
        }
        showMorpheChoiceDialog(VoiceI18n.tr("Чувствительность микрофона", "Microphone sensitivity"), subtitle, labels, checked, which -> {
            VoiceSettings.setMicSensitivity(this, ids[which]);
            refreshMicSensitivityLabel();
        });
    }

    private void refreshMicSensitivityLabel() {
        if (micSensitivityValueView == null) return;
        String cur = VoiceSettings.getMicSensitivity(this);
        if (StreamSpeechGate.SENSITIVITY_HIGH.equals(cur)) {
            micSensitivityValueView.setText(VoiceI18n.tr("Высокая • усиление для тихих микрофонов и шёпота", "High • boost for quiet mics & whisper"));
        } else if (StreamSpeechGate.SENSITIVITY_LOW.equals(cur)) {
            micSensitivityValueView.setText(VoiceI18n.tr("Низкая • отсекает фоновый шум", "Low • rejects background noise"));
        } else {
            micSensitivityValueView.setText(VoiceI18n.tr("Авто • баланс для большинства телефонов", "Auto • balanced for most phones"));
        }
    }

    private void showPanelPresetDialog() {
        final String[] ids = VoicePanelConfig.PRESET_IDS;
        String[] labels = {
                VoiceI18n.tr("Стандарт (классическая раскладка Gboard ASR)", "Standard (classic Gboard ASR layout)"),
                VoiceI18n.tr("Минимализм (компактная капсула без лишних кнопок)", "Minimal (compact capsule)"),
                VoiceI18n.tr("Редактор (высокая панель: вставка, пунктуация, язык)", "Editor (tall panel: paste, punctuation, language)"),
                VoiceI18n.tr("Одна рука (крупная пауза справа, жидкое стекло)", "One-handed (large pause button, liquid glass)")
        };
        String subtitle = VoiceI18n.tr(
                "Тонкая настройка кнопок, блоков и цветов доступна прямо на панели диктовки по кнопке карандаша или удержанию фона.",
                "Fine-tune buttons, blocks, and colors right on the dictation panel via the pencil icon or long-pressing the background.");
        String cur = VoiceSettings.getPanelConfig(this).presetId;
        int checked = -1;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(cur)) {
                checked = i;
                break;
            }
        }
        showMorpheChoiceDialog(VoiceI18n.tr("Пресет панели диктовки", "Dictation panel preset"), subtitle, labels, checked, which -> {
            VoiceSettings.setPanelConfig(this, VoicePanelConfig.fromPreset(ids[which]));
            refreshPanelPresetLabel();
            Toast.makeText(this, VoiceI18n.tr("Выбран пресет: ", "Preset selected: ") + VoicePanelConfig.getPresetLabel(ids[which]),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void refreshPanelPresetLabel() {
        VoicePanelConfig cfg = VoiceSettings.getPanelConfig(this);
        String summary = cfg.describeSummary();
        if (panelPresetValueView != null) {
            panelPresetValueView.setText(summary);
        }
        if (panelSpoilerSummaryView != null) {
            panelSpoilerSummaryView.setText(summary);
        }
        if (panelButtonStyleValueView != null) {
            String style = cfg != null ? cfg.buttonLabelStyle : VoicePanelConfig.BUTTON_STYLE_AUTO;
            if (VoicePanelConfig.BUTTON_STYLE_ICONS.equals(style)) {
                panelButtonStyleValueView.setText(VoiceI18n.tr("Только иконки • максимум места на клавиатуре", "Icons only • maximum space"));
            } else if (VoicePanelConfig.BUTTON_STYLE_TEXT.equals(style)) {
                panelButtonStyleValueView.setText(VoiceI18n.tr("Всегда текст", "Always text"));
            } else {
                panelButtonStyleValueView.setText(VoiceI18n.tr("Авто (иконки в компактном и одноручном режиме)", "Auto (icons in compact & one-handed modes)"));
            }
        }
    }

    private void showPanelButtonStyleDialog() {
        VoicePanelConfig cfg = VoiceSettings.getPanelConfig(this);
        String cur = cfg != null ? cfg.buttonLabelStyle : VoicePanelConfig.BUTTON_STYLE_AUTO;
        String[] labels = {
                VoiceI18n.tr("Авто (иконки в узком/одноручном режиме)", "Auto (icons in narrow/one-handed mode)"),
                VoiceI18n.tr("Всегда текст", "Always text"),
                VoiceI18n.tr("Только иконки (компактно)", "Icons only (compact)")
        };
        int checked = 0;
        for (int i = 0; i < VoicePanelConfig.BUTTON_STYLE_IDS.length; i++) {
            if (VoicePanelConfig.BUTTON_STYLE_IDS[i].equals(cur)) {
                checked = i;
                break;
            }
        }
        showMorpheChoiceDialog(
                VoiceI18n.tr("Вид кнопок панели", "Panel button style"),
                VoiceI18n.tr("Режим «Только иконки» уменьшает высоту и ширину кнопок — идеально для одной руки",
                        "\"Icons only\" keeps buttons compact — ideal for one-handed use"),
                labels,
                checked,
                which -> {
                    VoicePanelConfig updated = VoiceSettings.getPanelConfig(this);
                    updated.buttonLabelStyle = VoicePanelConfig.BUTTON_STYLE_IDS[which];
                    updated.markCustom();
                    VoiceSettings.setPanelConfig(this, updated);
                    refreshPanelPresetLabel();
                });
    }

    private void refreshHistorySummary() {
        if (historySummaryView == null) return;
        int count = VoiceSettings.getHistory(this).size();
        historySummaryView.setText(count == 0
                ? VoiceI18n.tr("Пока пусто, нажмите, чтобы посмотреть", "Empty — tap to view")
                : VoiceI18n.tr("Сохранено фраз: " + count + " (нажмите, чтобы скопировать)",
                        "Saved phrases: " + count + " (tap to copy)"));
    }

    private void refreshTtsSummary() {
        if (ttsSummaryView == null) return;
        String engLabel = TtsBridge.activeEngineBadgeLabel(this);
        String speedLabel = TtsMiniPlayer.formatSpeedLabel(VoiceSettings.getTtsSpeechRatePercent(this));
        boolean clean = VoiceSettings.isTtsSmartClean(this);
        ttsSummaryView.setText(engLabel + " \u00b7 " + speedLabel + (clean ? VoiceI18n.tr(" \u00b7 очистка", " \u00b7 cleanup") : ""));
    }

    private void showHistoryDialog() {
        List<VoiceSettings.HistoryEntry> items = VoiceSettings.getHistory(this);
        if (items.isEmpty()) {
            showMorpheMessageDialog(
                    VoiceI18n.tr("История диктовок", "Dictation history"),
                    VoiceI18n.tr(
                            "Здесь будут сохраняться последние надиктованные фразы (до 100 шт.), чтобы любую можно было скопировать повторно.",
                            "Recent dictated phrases (up to 100) are stored here so you can copy them again."),
                    VoiceI18n.tr("ОК", "OK"), true);
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
        ScrollView scroll = new ScrollView(this);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox);

        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < items.size(); i++) {
            VoiceSettings.HistoryEntry entry = items.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(11), dp(14), dp(11));
            card.setBackground(makeRippleBg(colorCardElevated, dp(16)));

            if (entry.timestamp > 0) {
                TextView timeTv = new TextView(this);
                timeTv.setText(fmt.format(new Date(entry.timestamp)));
                timeTv.setTextColor(colorAccent);
                timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                timeTv.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(timeTv);
            }

            TextView phraseTv = new TextView(this);
            phraseTv.setText(entry.text);
            phraseTv.setTextColor(colorTextPrimary);
            phraseTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            phraseTv.setPadding(0, entry.timestamp > 0 ? dp(3) : 0, 0, 0);
            card.addView(phraseTv);

            card.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("GigaAM", entry.text));
                        Toast.makeText(this, VoiceI18n.tr("Скопировано в буфер", "Copied to clipboard"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable t) {
                    Toast.makeText(this, VoiceI18n.tr("Ошибка копирования: ", "Copy failed: ") + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
                if (holder[0] != null) holder[0].dismiss();
            });

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.topMargin = dp(8);
            listBox.addView(card, clp);
        }

        // Cap scroll height to ~55% of screen height
        int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.52f);
        LinearLayout scrollWrap = new LinearLayout(this);
        scrollWrap.setOrientation(LinearLayout.VERTICAL);
        scrollWrap.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.min(maxH, dp(items.size() * 78))));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button clearBtn = makeStyledPill(VoiceI18n.tr("Очистить", "Clear"), colorBtnDangerBg, colorWarn);
        View spacer = new View(this);
        Button closeBtn = makeStyledPill(VoiceI18n.tr("Закрыть", "Close"), colorBtnPrimaryBg, colorAccent);

        actions.addView(clearBtn);
        actions.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(closeBtn);

        AlertDialog dialog = createMorpheDialog(
                VoiceI18n.tr("История диктовок", "Dictation history"),
                String.valueOf(items.size()),
                scrollWrap,
                actions,
                true);
        holder[0] = dialog;
        clearBtn.setOnClickListener(v -> {
            VoiceSettings.clearHistory(this);
            refreshHistorySummary();
            Toast.makeText(this, VoiceI18n.tr("История очищена", "History cleared"), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void refreshCloudSummary() {
        int count = 0;
        if (!VoiceSettings.getElevenLabsKey(this).isEmpty()) count++;
        if (!VoiceSettings.getDeepgramKey(this).isEmpty()) count++;
        if (!VoiceSettings.getGroqKey(this).isEmpty()) count++;
        String text = count == 0
                ? VoiceI18n.tr("Ключи не заданы", "No API keys configured")
                : VoiceI18n.tr("Настроено ключей: " + count + " из 3", count + " of 3 keys configured");
        if (cloudSummaryView != null) {
            cloudSummaryView.setText(text);
        }
        if (cloudSpoilerSummaryView != null) {
            cloudSpoilerSummaryView.setText(text);
        }
        refreshModelStatus();
    }

    private void onDownloadClicked() {
        if (isDownloading) {
            downloadCancelled.set(true);
            return;
        }
        final boolean tinyMode = isTinyAsrSelected();
        final boolean ruitUpdate = tinyMode && TinyAsrModelManager.isRuItUpdateAvailable(this);
        if (tinyMode && TinyAsrModelManager.isSelectedPackReady(this) && !ruitUpdate) {
            if (!TinyAsrModelManager.isLidReady(this)) {
                startTinyLidDownload();
            } else {
                refreshModelStatus();
            }
            return;
        }
        if (!tinyMode && VoiceModelManager.resolveActiveModelFile(this) != null) {
            refreshModelStatus();
            return;
        }
        isDownloading = true;
        downloadCancelled.set(false);
        downloadBtn.setEnabled(true);
        downloadBtn.setAlpha(1.0f);
        downloadBtn.setText(VoiceI18n.tr("Отменить", "Cancel"));
        if (delBtn != null) {
            delBtn.setEnabled(false);
            delBtn.setAlpha(0.45f);
        }
        downloadProgress.setVisibility(View.VISIBLE);
        downloadProgress.setIndeterminate(true);
        final String variant = VoiceSettings.getModelVariant(this);
        final java.util.List<TinyAsrModelManager.ModelPack> tinyPacksToDownload;
        if (tinyMode) {
            java.util.List<TinyAsrModelManager.ModelPack> missing =
                    new ArrayList<>(TinyAsrModelManager.listMissingPacksForSelectedLanguages(this));
            if (ruitUpdate) {
                boolean hasRuIt = false;
                for (TinyAsrModelManager.ModelPack p : missing) {
                    if (TinyAsrModelManager.PACK_ID_RU_IT.equals(p.id)) {
                        hasRuIt = true;
                        break;
                    }
                }
                if (!hasRuIt) {
                    missing.add(TinyAsrModelManager.findPack(TinyAsrModelManager.PACK_ID_RU_IT));
                }
            }
            tinyPacksToDownload = missing;
        } else {
            tinyPacksToDownload = java.util.Collections.emptyList();
        }
        new Thread(() -> {
            try {
                File f;
                if (tinyMode) {
                    java.util.List<TinyAsrModelManager.ModelPack> list = tinyPacksToDownload.isEmpty()
                            ? TinyAsrModelManager.listRequiredPacksForSelectedLanguages(this)
                            : tinyPacksToDownload;
                    f = TinyAsrModelManager.downloadPacks(this, list, downloadCancelled,
                            (idx, totalPacks, packId, done, total) -> runOnUiThread(() -> {
                                if (total > 0) {
                                    downloadProgress.setIndeterminate(false);
                                    downloadProgress.setProgress((int) ((done * 100L) / total));
                                    String prefix = totalPacks > 1
                                            ? String.format(VoiceI18n.tr("Пакет %d/%d (%s): ", "Pack %d/%d (%s): "), idx + 1, totalPacks, packId)
                                            : String.format(VoiceI18n.tr("Загрузка %s: ", "Downloading %s: "), packId);
                                    modelStatusView.setText(String.format(VoiceI18n.tr("%s%.1f / %.1f МБ", "%s%.1f / %.1f MB"),
                                            prefix, done / (1024f * 1024f), total / (1024f * 1024f)));
                                }
                            }));
                } else {
                    VoiceModelManager.ProgressListener listener = (done, total) ->
                            runOnUiThread(() -> {
                                if (total > 0) {
                                    downloadProgress.setIndeterminate(false);
                                    downloadProgress.setProgress((int) ((done * 100L) / total));
                                    modelStatusView.setText(String.format(VoiceI18n.tr("Загрузка: %.1f / %.1f МБ", "Downloading: %.1f / %.1f MB"),
                                            done / (1024f * 1024f), total / (1024f * 1024f)));
                                }
                            });
                    f = VoiceModelManager.downloadModel(this, variant, downloadCancelled, listener);
                }
                runOnUiThread(() -> Toast.makeText(this, VoiceI18n.tr("Готово: ", "Done: ") + f.getName(), Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                runOnUiThread(() -> Toast.makeText(this, VoiceI18n.tr("Ошибка: ", "Error: ") + t.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                isDownloading = false;
                runOnUiThread(() -> {
                    downloadBtn.setText(VoiceI18n.tr("Скачать модель", "Download model"));
                    downloadProgress.setVisibility(View.GONE);
                    refreshVariantLabel();
                    refreshTinyLangVisibilityAndLabel();
                    refreshModelStatus();
                });
            }
        }, "gboard-voice-dl").start();
    }

    private void startTinyLidDownload() {
        if (isDownloading) return;
        isDownloading = true;
        downloadCancelled.set(false);
        if (downloadBtn != null) {
            downloadBtn.setEnabled(true);
            downloadBtn.setAlpha(1.0f);
            downloadBtn.setText(VoiceI18n.tr("Отменить", "Cancel"));
        }
        if (delBtn != null) {
            delBtn.setEnabled(false);
            delBtn.setAlpha(0.45f);
        }
        if (downloadProgress != null) {
            downloadProgress.setVisibility(View.VISIBLE);
            downloadProgress.setIndeterminate(true);
        }
        new Thread(() -> {
            try {
                VoiceModelManager.ProgressListener listener = (done, total) ->
                        runOnUiThread(() -> {
                            if (downloadProgress != null && total > 0) {
                                downloadProgress.setIndeterminate(false);
                                downloadProgress.setProgress((int) ((done * 100L) / total));
                            }
                            if (modelStatusView != null && total > 0) {
                                modelStatusView.setText(String.format(VoiceI18n.tr("Загрузка TinyLID: %.1f / %.1f МБ", "Downloading TinyLID: %.1f / %.1f MB"),
                                        done / (1024f * 1024f), total / (1024f * 1024f)));
                            }
                        });
                File f = TinyAsrModelManager.downloadLid(this, downloadCancelled, listener);
                runOnUiThread(() -> Toast.makeText(this, VoiceI18n.tr("TinyLID готов: ", "TinyLID ready: ") + f.getName(), Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                runOnUiThread(() -> Toast.makeText(this, VoiceI18n.tr("Ошибка TinyLID: ", "TinyLID error: ") + t.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                isDownloading = false;
                runOnUiThread(() -> {
                    if (downloadProgress != null) downloadProgress.setVisibility(View.GONE);
                    refreshTinyLangVisibilityAndLabel();
                    refreshModelStatus();
                });
            }
        }, "gboard-tinylid-dl").start();
    }

    private void startTinyParaDownload() {
        if (isDownloading) return;
        isDownloading = true;
        downloadCancelled.set(false);
        if (downloadBtn != null) {
            downloadBtn.setEnabled(true);
            downloadBtn.setAlpha(1.0f);
            downloadBtn.setText(VoiceI18n.tr("Отменить", "Cancel"));
        }
        if (delBtn != null) {
            delBtn.setEnabled(false);
            delBtn.setAlpha(0.45f);
        }
        if (downloadProgress != null) {
            downloadProgress.setVisibility(View.VISIBLE);
            downloadProgress.setIndeterminate(true);
        }
        new Thread(() -> {
            try {
                VoiceModelManager.ProgressListener listener = (done, total) ->
                        runOnUiThread(() -> {
                            if (downloadProgress != null && total > 0) {
                                downloadProgress.setIndeterminate(false);
                                downloadProgress.setProgress((int) ((done * 100L) / total));
                            }
                            if (modelStatusView != null && total > 0) {
                                modelStatusView.setText(String.format(
                                        VoiceI18n.tr("Загрузка tinypar: %.1f / %.1f МБ", "Downloading tinypar: %.1f / %.1f MB"),
                                        done / (1024f * 1024f), total / (1024f * 1024f)));
                            }
                        });
                File f = TinyAsrModelManager.downloadPara(this, downloadCancelled, listener);
                runOnUiThread(() -> Toast.makeText(this,
                        VoiceI18n.tr("Авто-абзацы готовы: ", "Auto-paragraphs ready: ") + f.getName(),
                        Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                VoiceSettings.setTinyAsrAutoParagraphsEnabled(this, false);
                runOnUiThread(() -> Toast.makeText(this,
                        VoiceI18n.tr("Ошибка tinypar: ", "tinypar error: ") + t.getMessage(),
                        Toast.LENGTH_LONG).show());
            } finally {
                isDownloading = false;
                runOnUiThread(() -> {
                    if (downloadProgress != null) downloadProgress.setVisibility(View.GONE);
                    refreshModelStatus();
                });
            }
        }, "gboard-tinypar-dl").start();
    }

    private View buildQuickStartCard() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        wrap.addView(makeGroupLabel(VoiceI18n.tr("Быстрый старт", "Quick start")));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(14), dp(16), dp(16));
        GradientDrawable heroBg = new GradientDrawable();
        heroBg.setColor(colorPrimaryContainer);
        heroBg.setCornerRadius(dp(24));
        body.setBackground(heroBg);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(10));
        View boltIcon = VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_BOLT, colorOnPrimaryContainer);
        LinearLayout.LayoutParams boltLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        boltLp.rightMargin = dp(8);
        header.addView(boltIcon, boltLp);

        TextView desc = new TextView(this);
        desc.setText(VoiceI18n.tr(
                "Настройка в одно нажатие — нужные модели скачаются автоматически",
                "One-tap setup — required models download automatically"));
        desc.setTextColor(colorOnPrimaryContainer);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        header.addView(desc, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(header);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        if (VoiceFeatures.hasTinyAsrEngine(this)) {
            Button tinyQuick = makeStyledPill(
                    VoiceI18n.tr("Лёгкий · ~42 МБ\nTinyASR (RU/EN/UK)", "Light · ~42 MB\nTinyASR (RU/EN/UK)"),
                    colorCard, colorTextPrimary);
            tinyQuick.setAllCaps(false);
            tinyQuick.setSingleLine(false);
            tinyQuick.setMaxLines(2);
            tinyQuick.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tinyQuick.setOnClickListener(v -> {
                if (isDownloading) return;
                VoiceSettings.setProvider(this, VoiceSettings.PROVIDER_TINYASR);
                VoiceSettings.setTinyAsrPack(this, VoiceSettings.TINYASR_PACK_DEFAULT);
                VoiceSettings.setTinyAsrLanguage(this, VoiceSettings.TINYASR_LANG_AUTO_VOICE);
                VoiceSettings.setDictationMode(this, VoiceSettings.DICTATION_MODE_STREAM);
                VoiceSettings.setInsertTarget(this, VoiceSettings.INSERT_TARGET_EDITOR);
                refreshProviderLabel();
                refreshOfflineControlsVisibility();
                refreshVariantLabel();
                refreshTinyLangVisibilityAndLabel();
                refreshModeLabel();
                refreshInsertTargetLabel();
                refreshModelStatus();
                onDownloadClicked();
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, dp(54), 1f);
            if (VoiceFeatures.hasGigaAmEngine(this)) tlp.rightMargin = dp(8);
            btnRow.addView(tinyQuick, tlp);
        }

        if (VoiceFeatures.hasGigaAmEngine(this)) {
            Button gigaQuick = makeStyledPill(
                    VoiceI18n.tr("Точный RU · ~255 МБ\nGigaAM (офлайн)", "Accurate RU · ~255 MB\nGigaAM (offline)"),
                    colorCard, colorTextPrimary);
            gigaQuick.setAllCaps(false);
            gigaQuick.setSingleLine(false);
            gigaQuick.setMaxLines(2);
            gigaQuick.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            gigaQuick.setOnClickListener(v -> {
                if (isDownloading) return;
                VoiceSettings.setProvider(this, VoiceSettings.PROVIDER_GIGAAM_DEV);
                VoiceSettings.setModelVariant(this, VoiceSettings.VARIANT_DEFAULT);
                VoiceSettings.setDictationMode(this, VoiceSettings.DICTATION_MODE_STREAM);
                VoiceSettings.setInsertTarget(this, VoiceSettings.INSERT_TARGET_EDITOR);
                refreshProviderLabel();
                refreshOfflineControlsVisibility();
                refreshVariantLabel();
                refreshMultiLangVisibilityAndLabel();
                refreshModeLabel();
                refreshInsertTargetLabel();
                refreshModelStatus();
                onDownloadClicked();
            });
            btnRow.addView(gigaQuick, new LinearLayout.LayoutParams(0, dp(54), 1f));
        }

        body.addView(btnRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        wrap.addView(body);
        return wrap;
    }

    private void refreshModelStatus() {
        if (quickStartCardView != null) {
            boolean anyOfflineReady = (VoiceFeatures.hasTinyAsrEngine(this) && TinyAsrModelManager.isActiveModelReady(this))
                    || (VoiceFeatures.hasGigaAmEngine(this) && VoiceModelManager.resolveActiveModelFile(this) != null);
            boolean anyCloudReady = !VoiceSettings.getElevenLabsKey(this).isEmpty()
                    || !VoiceSettings.getDeepgramKey(this).isEmpty()
                    || !VoiceSettings.getGroqKey(this).isEmpty();
            quickStartCardView.setVisibility((anyOfflineReady || anyCloudReady) ? View.GONE : View.VISIBLE);
        }
        if (modelStatusView == null) return;
        if (isDownloading) {
            if (downloadBtn != null) {
                downloadBtn.setEnabled(true);
                downloadBtn.setAlpha(1.0f);
                downloadBtn.setText(VoiceI18n.tr("Отменить", "Cancel"));
            }
            if (delBtn != null) {
                delBtn.setEnabled(false);
                delBtn.setAlpha(0.45f);
            }
            return;
        }
        boolean tinyMode = isTinyAsrSelected();
        if (tinyMode) {
            java.util.List<TinyAsrModelManager.ModelPack> reqPacks =
                    TinyAsrModelManager.listRequiredPacksForSelectedLanguages(this);
            java.util.List<TinyAsrModelManager.ModelPack> missingPacks =
                    TinyAsrModelManager.listMissingPacksForSelectedLanguages(this);
            boolean vadReady = TinyAsrModelManager.resolveVadFile(this) != null;
            boolean needLid = !TinyAsrModelManager.isLidReady(this);
            boolean ruitUpdate = TinyAsrModelManager.isRuItUpdateAvailable(this);
            if (vadReady && missingPacks.isEmpty()) {
                long totalBytes = 0L;
                StringBuilder ids = new StringBuilder();
                for (int i = 0; i < reqPacks.size(); i++) {
                    TinyAsrModelManager.ModelPack p = reqPacks.get(i);
                    File pf = TinyAsrModelManager.resolvePackModelFile(this, p.id);
                    if (pf != null) totalBytes += pf.length();
                    if (i > 0) ids.append(", ");
                    ids.append(p.id);
                }
                if (ruitUpdate) {
                    modelStatusView.setText(VoiceI18n.tr(
                            "Доступно обновление TinyASR-RU-IT v2 (~32 МБ)\nУлучшен русский, IT-термины и числа",
                            "TinyASR-RU-IT v2 update available (~32 MB)\nImproved Russian, IT terms, and numbers"));
                    modelStatusView.setTextColor(colorWarn);
                    if (downloadBtn != null) {
                        downloadBtn.setEnabled(true);
                        downloadBtn.setAlpha(1.0f);
                        downloadBtn.setText(VoiceI18n.tr("Обновить до v2 (~32 МБ)", "Update to v2 (~32 MB)"));
                    }
                } else {
                    String lidSuffix = needLid
                            ? VoiceI18n.tr(" • без TinyLID", " • no TinyLID")
                            : VoiceI18n.tr(" • TinyLID готов", " • TinyLID ready");
                    String langs = TinyAsrModelManager.formatReadyLanguagesSummary(this);
                    modelStatusView.setText(String.format(
                            VoiceI18n.tr("Готово: %s (%.0f МБ)%s\nАктивные языки: %s",
                                    "Ready: %s (%.0f MB)%s\nActive languages: %s"),
                            ids, totalBytes / (1024f * 1024f), lidSuffix, langs));
                    modelStatusView.setTextColor(colorOk);
                    if (downloadBtn != null) {
                        if (needLid) {
                            downloadBtn.setEnabled(true);
                            downloadBtn.setAlpha(1.0f);
                            downloadBtn.setText(VoiceI18n.tr("Скачать TinyLID", "Download TinyLID"));
                        } else {
                            downloadBtn.setEnabled(false);
                            downloadBtn.setAlpha(0.5f);
                            downloadBtn.setText(VoiceI18n.tr("Модель скачана", "Model downloaded"));
                        }
                    }
                }
                if (delBtn != null) {
                    delBtn.setEnabled(true);
                    delBtn.setAlpha(1.0f);
                }
            } else {
                java.util.List<TinyAsrModelManager.ModelPack> ready = TinyAsrModelManager.listReadyPacks(this);
                StringBuilder missIds = new StringBuilder();
                for (int i = 0; i < missingPacks.size(); i++) {
                    if (i > 0) missIds.append(", ");
                    missIds.append(missingPacks.get(i).id);
                }
                if (!ready.isEmpty() && !missingPacks.isEmpty()) {
                    modelStatusView.setText(VoiceI18n.tr("Нужно докачать: ", "Missing packs: ") + missIds
                            + VoiceI18n.tr("\nУже активны: ", "\nAlready active: ") + TinyAsrModelManager.formatReadyLanguagesSummary(this));
                    if (downloadBtn != null) {
                        downloadBtn.setText(missingPacks.size() == 1
                                ? (VoiceI18n.tr("Скачать ", "Download ") + missingPacks.get(0).id)
                                : VoiceI18n.tr("Скачать пакеты (" + missingPacks.size() + ")", "Download packs (" + missingPacks.size() + ")"));
                    }
                    if (delBtn != null) {
                        delBtn.setEnabled(true);
                        delBtn.setAlpha(1.0f);
                    }
                } else {
                    String dir = TinyAsrModelManager.resolveTargetDir(this).getAbsolutePath();
                    modelStatusView.setText(VoiceI18n.tr("Не скачана • папка: ", "Not downloaded • folder: ") + dir);
                    if (downloadBtn != null) {
                        downloadBtn.setText(missingPacks.size() > 1
                                ? VoiceI18n.tr("Скачать пакеты (" + missingPacks.size() + ")", "Download packs (" + missingPacks.size() + ")")
                                : VoiceI18n.tr("Скачать модель", "Download model"));
                    }
                    if (delBtn != null) {
                        delBtn.setEnabled(false);
                        delBtn.setAlpha(0.45f);
                    }
                }
                modelStatusView.setTextColor(colorWarn);
                if (downloadBtn != null) {
                    downloadBtn.setEnabled(true);
                    downloadBtn.setAlpha(1.0f);
                }
            }
            return;
        }
        File active = VoiceModelManager.resolveActiveModelFile(this);
        if (active != null) {
            float mb = active.length() / (1024f * 1024f);
            modelStatusView.setText(String.format(VoiceI18n.tr("Установлена: %s (%.0f МБ)\n%s", "Installed: %s (%.0f MB)\n%s"),
                    active.getName(), mb, active.getParent()));
            modelStatusView.setTextColor(colorOk);
            if (downloadBtn != null) {
                downloadBtn.setEnabled(false);
                downloadBtn.setAlpha(0.5f);
                downloadBtn.setText(VoiceI18n.tr("Модель скачана", "Model downloaded"));
            }
            if (delBtn != null) {
                delBtn.setEnabled(true);
                delBtn.setAlpha(1.0f);
            }
        } else {
            String dir = VoiceModelManager.resolveTargetDir(this).getAbsolutePath();
            modelStatusView.setText(VoiceI18n.tr("Не скачана • папка: ", "Not downloaded • folder: ") + dir);
            modelStatusView.setTextColor(colorWarn);
            if (downloadBtn != null) {
                downloadBtn.setEnabled(true);
                downloadBtn.setAlpha(1.0f);
                downloadBtn.setText(VoiceI18n.tr("Скачать модель", "Download model"));
            }
            if (delBtn != null) {
                delBtn.setEnabled(false);
                delBtn.setAlpha(0.45f);
            }
        }
    }

    private void requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Throwable t) {
                startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == REQ_EXPORT_JSON) {
                String json = VoiceSettingsBackup.exportJson(this);
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }
                Toast.makeText(this, VoiceI18n.tr("Настройки экспортированы", "Settings exported"), Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQ_IMPORT_JSON) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                try (InputStream is = getContentResolver().openInputStream(uri)) {
                    byte[] buf = new byte[4096];
                    int r;
                    while ((r = is.read(buf)) > 0) bos.write(buf, 0, r);
                }
                VoiceSettingsBackup.importJson(this, new String(bos.toByteArray(), StandardCharsets.UTF_8));
                Toast.makeText(this, VoiceI18n.tr("Настройки импортированы", "Settings imported"), Toast.LENGTH_SHORT).show();
                recreate();
            } else if (requestCode == REQ_IMPORT_YDIC) {
                File target = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.resolveImportTargetFile(this);
                File parent = target.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                try (InputStream is = getContentResolver().openInputStream(uri);
                     java.io.FileOutputStream fos = new java.io.FileOutputStream(target)) {
                    byte[] buf = new byte[32768];
                    int r;
                    while ((r = is.read(buf)) > 0) fos.write(buf, 0, r);
                }
                dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.setCustomFilePath(this, target.getAbsolutePath());
                refreshDictStatus();
                Toast.makeText(this, VoiceI18n.tr("Словарь загружен (" + (target.length() / (1024 * 1024)) + " МБ)",
                        "Dictionary loaded (" + (target.length() / (1024 * 1024)) + " MB)"), Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            Toast.makeText(this, VoiceI18n.tr("Ошибка: ", "Error: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void refreshDictStatus() {
        File active = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.resolveActiveDictFile(this);
        boolean enabled = dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isEnabled(this);
        if (ydicSpoilerSummaryView != null) {
            if (!enabled) {
                ydicSpoilerSummaryView.setText(VoiceI18n.tr("Выключен", "Disabled"));
            } else if (active != null && active.isFile()) {
                ydicSpoilerSummaryView.setText(VoiceI18n.tr("Активен \u00b7 ", "Active \u00b7 ") + active.getName());
            } else {
                ydicSpoilerSummaryView.setText(VoiceI18n.tr("Активен \u00b7 файл .ydic не выбран", "Active \u00b7 no .ydic file selected"));
            }
        }
        if (dictStatusView == null) return;
        if (active != null && active.isFile()) {
            dictStatusView.setText(String.format(VoiceI18n.tr("Файл: %s (%.1f МБ)\n%s", "File: %s (%.1f MB)\n%s"),
                    active.getName(), active.length() / (1024f * 1024f), active.getParent()));
            dictStatusView.setTextColor(colorOk);
        } else if (dev.electroundead.gboardvoice.yandexdict.GboardYandexDictSettings.isDownloadSuppressed(this)) {
            dictStatusView.setText(VoiceI18n.tr(
                    "Словарь удалён. Чтобы вернуть, выберите файл .ydic кнопкой ниже.",
                    "Dictionary removed. Select a .ydic file below to restore."));
            dictStatusView.setTextColor(colorWarn);
        } else {
            dictStatusView.setText(VoiceI18n.tr(
                    "Файл .ydic не найден (выберите файл или положите в /sdcard/GigaAM/ или /sdcard/Download/)",
                    ".ydic file not found (pick a file or place it in /sdcard/GigaAM/ or /sdcard/Download/)"));
            dictStatusView.setTextColor(colorWarn);
        }
    }

    // === Material 3 Expressive UI builders ===

    private TextView makeGroupLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(colorAccent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tv.setLetterSpacing(0.02f);
        }
        tv.setPadding(dp(12), dp(14), dp(12), dp(6));
        return tv;
    }

    private LinearLayout makeGroupCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        return card;
    }

    private void addTileToGroup(LinearLayout group, View tile) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(2);
        group.addView(tile, lp);
    }

    private void applyExpressiveGroupCorners(LinearLayout group) {
        if (group == null) return;
        List<View> visible = new ArrayList<>();
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) {
                visible.add(child);
            }
        }
        int n = visible.size();
        float outerR = dp(22);
        float innerR = dp(5);
        for (int i = 0; i < n; i++) {
            View v = visible.get(i);
            float topR = (i == 0) ? outerR : innerR;
            float botR = (i == n - 1) ? outerR : innerR;
            float[] radii = {topR, topR, topR, topR, botR, botR, botR, botR};
            v.setBackground(makeRippleRoundedBg(colorCard, radii));
            if (v.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
                lp.bottomMargin = (i == n - 1) ? 0 : dp(2);
                v.setLayoutParams(lp);
            }
        }
    }

    private android.graphics.drawable.Drawable makeRippleRoundedBg(int fillColor, float[] radii) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadii(radii);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadii(radii);
            return new RippleDrawable(ColorStateList.valueOf(colorRipple), content, mask);
        }
        return content;
    }

    private View makeLeadingIconBadge(int iconId, int tone) {
        int bgCol;
        int fgCol;
        if (tone == TONE_TERTIARY) {
            bgCol = colorTertiaryContainer;
            fgCol = colorOnTertiaryContainer;
        } else if (tone == TONE_WARM) {
            bgCol = colorWarmContainer;
            fgCol = colorOnWarmContainer;
        } else if (tone == TONE_SECONDARY) {
            bgCol = colorSecondaryContainer;
            fgCol = colorOnSecondaryContainer;
        } else {
            bgCol = colorPrimaryContainer;
            fgCol = colorOnPrimaryContainer;
        }
        FrameLayout badge = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgCol);
        bg.setCornerRadius(dp(13));
        badge.setBackground(bg);
        View icon = VoiceSettingsIcons.createIcon(this, iconId, fgCol);
        badge.addView(icon, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
        lp.rightMargin = dp(14);
        badge.setLayoutParams(lp);
        return badge;
    }

    private TextView addMenuRow(LinearLayout card, int iconId, int tone, String title, String subtitle, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(10), dp(14), dp(10));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> onClick.run());

        row.addView(makeLeadingIconBadge(iconId, tone));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(t);

        TextView sub = new TextView(this);
        sub.setText(subtitle);
        sub.setTextColor(colorTextSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0, dp(2), 0, 0);
        textCol.addView(sub);

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        View chevron = VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_CHEVRON, colorTextSecondary);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevLp.leftMargin = dp(8);
        row.addView(chevron, chevLp);

        addTileToGroup(card, row);
        return sub;
    }

    private TextView addCollapsibleSection(
            LinearLayout parent, int iconId, int tone, String title, String subtitle, View contentView) {
        float outerR = dp(22);
        float[] headerRadii = {outerR, outerR, outerR, outerR, outerR, outerR, outerR, outerR};

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(14), dp(10));
        header.setBackground(makeRippleRoundedBg(colorCard, headerRadii));
        header.setClickable(true);
        header.setFocusable(true);

        header.addView(makeLeadingIconBadge(iconId, tone));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(t);

        TextView sub = new TextView(this);
        sub.setText(subtitle);
        sub.setTextColor(colorTextSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0, dp(2), 0, 0);
        textCol.addView(sub);

        header.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(this);
        arrow.setText("\u25be");
        arrow.setTextColor(colorTextSecondary);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        arrow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams arrowLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        arrowLp.leftMargin = dp(8);
        header.addView(arrow, arrowLp);

        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headerLp.topMargin = dp(8);
        parent.addView(header, headerLp);

        contentView.setVisibility(View.GONE);
        LinearLayout.LayoutParams contentLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        contentLp.topMargin = dp(4);
        parent.addView(contentView, contentLp);

        final boolean[] expanded = {false};
        header.setOnClickListener(v -> {
            expanded[0] = !expanded[0];
            try {
                TransitionManager.beginDelayedTransition(parent);
            } catch (Throwable ignored) {}
            contentView.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
            arrow.animate().rotation(expanded[0] ? 180f : 0f).setDuration(180L).start();
        });
        return sub;
    }

    private interface BoolCallback {
        void onChanged(boolean checked);
    }

    private void addSwitchRow(LinearLayout card, int iconId, int tone, String title, String subtitle, boolean checked, BoolCallback cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(10), dp(14), dp(10));

        row.addView(makeLeadingIconBadge(iconId, tone));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(colorTextSecondary);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            sub.setMaxLines(1);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setPadding(0, dp(2), 0, 0);
            textCol.addView(sub);
        }

        Switch sw = new Switch(this);
        sw.setChecked(checked);
        styleSwitch(sw);
        sw.setOnCheckedChangeListener((b, isChecked) -> cb.onChanged(isChecked));

        row.setOnClickListener(v -> sw.toggle());

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swLp.leftMargin = dp(10);
        row.addView(sw, swLp);

        addTileToGroup(card, row);
    }

    private void styleSwitch(Switch sw) {
        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setCornerRadius(dp(16));
        trackOn.setColor(colorAccent);
        trackOn.setSize(dp(50), dp(30));

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setCornerRadius(dp(16));
        trackOff.setColor(isDark ? 0xFF2B303B : 0xFFE1E6EF);
        trackOff.setStroke(dp(2), isDark ? 0xFF636D80 : 0xFF8C96A8);
        trackOff.setSize(dp(50), dp(30));

        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, trackOn);
        track.addState(new int[]{}, trackOff);

        GradientDrawable thumbOn = new GradientDrawable();
        thumbOn.setShape(GradientDrawable.OVAL);
        thumbOn.setColor(isDark ? 0xFF0A2E6F : Color.WHITE);
        thumbOn.setSize(dp(24), dp(24));
        thumbOn.setStroke(dp(3), Color.TRANSPARENT);

        GradientDrawable thumbOff = new GradientDrawable();
        thumbOff.setShape(GradientDrawable.OVAL);
        thumbOff.setColor(isDark ? 0xFF9BA5B8 : 0xFF687387);
        thumbOff.setSize(dp(20), dp(20));
        thumbOff.setStroke(dp(5), Color.TRANSPARENT);

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, thumbOn);
        thumb.addState(new int[]{}, thumbOff);

        sw.setTrackDrawable(track);
        sw.setThumbDrawable(thumb);
        sw.setShowText(false);
    }

    private Button makePillButton(String text, boolean primary) {
        return makeStyledPill(text,
                primary ? colorPrimaryContainer : colorBtnSecondary,
                primary ? colorOnPrimaryContainer : colorTextPrimary);
    }

    private Button makeStyledPill(String text, int bgColor, int textColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(textColor);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(makeRippleBg(bgColor, dp(20)));
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(40));
        b.setMinHeight(dp(40));
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            b.setStateListAnimator(null);
        }
        return b;
    }

    private AlertDialog createMorpheDialog(String title, String badge, View content, LinearLayout actionsRow, boolean cancelable) {
        LinearLayout frame = new LinearLayout(this);
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setPadding(dp(20), dp(20), dp(20), dp(18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(26));
        bg.setStroke(dp(1), colorDivider);
        frame.setBackground(bg);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(14));

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextColor(colorTextPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        if (badge != null && !badge.isEmpty()) {
            TextView badgeTv = new TextView(this);
            badgeTv.setText(badge);
            badgeTv.setTextColor(colorAccent);
            badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badgeTv.setTypeface(Typeface.DEFAULT_BOLD);
            badgeTv.setPadding(dp(10), dp(4), dp(10), dp(4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(colorBtnPrimaryBg);
            badgeBg.setCornerRadius(dp(12));
            badgeTv.setBackground(badgeBg);
            header.addView(badgeTv);
        }
        frame.addView(header);

        if (content != null) {
            frame.addView(content, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        if (actionsRow != null) {
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            alp.topMargin = dp(16);
            frame.addView(actionsRow, alp);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(frame)
                .setCancelable(cancelable)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    private LinearLayout makeDialogActionsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        return row;
    }

    private void showMorpheChoiceDialog(String title, String subtitle, String[] labels, int checkedIndex, java.util.function.IntConsumer onPick) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(colorTextSecondary);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            sub.setPadding(0, 0, 0, dp(12));
            content.addView(sub);
        }

        final AlertDialog[] holder = new AlertDialog[1];
        LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean selected = (i == checkedIndex);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(14), dp(13), dp(14), dp(13));
            item.setBackground(makeRippleBg(selected ? colorBtnPrimaryBg : colorCardElevated, dp(16)));

            TextView tv = new TextView(this);
            tv.setText(labels[i]);
            tv.setTextColor(selected ? colorAccent : colorTextPrimary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            item.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(this);
                check.setText("✓");
                check.setTextColor(colorAccent);
                check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                check.setPadding(dp(8), 0, 0, 0);
                item.addView(check);
            }

            item.setOnClickListener(v -> {
                onPick.accept(idx);
                if (holder[0] != null) holder[0].dismiss();
            });
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) ilp.topMargin = dp(8);
            listContainer.addView(item, ilp);
        }

        if (labels.length > 6) {
            ScrollView scroll = new ScrollView(this);
            scroll.addView(listContainer);
            int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.55f);
            content.addView(scroll, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Math.min(maxH, dp(labels.length * 56))));
        } else {
            content.addView(listContainer, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        LinearLayout actions = makeDialogActionsRow();
        Button cancelBtn = makeStyledPill(VoiceI18n.tr("Отмена", "Cancel"), colorBtnSecondary, colorTextPrimary);
        actions.addView(cancelBtn);

        AlertDialog dialog = createMorpheDialog(title, null, content, actions, true);
        holder[0] = dialog;
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private AlertDialog showMorpheMessageDialog(String title, String message, String positiveLabel, boolean cancelable) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(colorTextSecondary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setLineSpacing(dp(3), 1.0f);

        LinearLayout actions = null;
        Button okBtn = null;
        if (positiveLabel != null) {
            actions = makeDialogActionsRow();
            okBtn = makeStyledPill(positiveLabel, colorBtnPrimaryBg, colorAccent);
            actions.addView(okBtn);
        }
        AlertDialog dialog = createMorpheDialog(title, null, tv, actions, cancelable);
        if (okBtn != null) {
            okBtn.setOnClickListener(v -> dialog.dismiss());
        }
        dialog.show();
        return dialog;
    }

    private android.graphics.drawable.Drawable makeRippleBg(int fillColor, int radiusPx) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadius(radiusPx);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(radiusPx);
            return new RippleDrawable(ColorStateList.valueOf(colorRipple),
                    fillColor == Color.TRANSPARENT ? null : content, mask);
        }
        return content;
    }

    private TextView makeDialogLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setPadding(0, dp(10), 0, dp(2));
        return tv;
    }

    private EditText makeDialogSecretInput(String hint, String value) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setText(value);
        et.setSingleLine(true);
        et.setTextColor(colorTextPrimary);
        et.setHintTextColor(colorTextSecondary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCardElevated);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), colorDivider);
        et.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        et.setLayoutParams(lp);
        return et;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private LinearLayout buildSupportBannerCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(makeRippleBg(colorWarmContainer, dp(22)));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> showAuthorSupportDialog());

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(10);
        card.setLayoutParams(cardLp);

        FrameLayout heartBadge = new FrameLayout(this);
        GradientDrawable heartBg = new GradientDrawable();
        heartBg.setColor(colorCard);
        heartBg.setCornerRadius(dp(14));
        heartBadge.setBackground(heartBg);
        heartBadge.addView(
                VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_HEART, colorOnWarmContainer),
                new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        LinearLayout.LayoutParams heartLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        heartLp.rightMargin = dp(14);
        card.addView(heartBadge, heartLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText(VoiceI18n.tr("Поддержать автора", "Support the author"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(colorOnWarmContainer);
        textCol.addView(title);

        TextView sub = new TextView(this);
        sub.setText(VoiceI18n.tr("Boosty, 4PDA и реквизиты USDT", "Boosty, 4PDA & USDT wallets"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTextColor(colorOnWarmContainer);
        sub.setAlpha(0.82f);
        sub.setPadding(0, dp(2), 0, 0);
        textCol.addView(sub);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View chevron = VoiceSettingsIcons.createIcon(this, VoiceSettingsIcons.ICON_CHEVRON, colorOnWarmContainer);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevLp.leftMargin = dp(8);
        card.addView(chevron, chevLp);

        return card;
    }

    private void showAuthorSupportDialog() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView sub = new TextView(this);
        sub.setText(VoiceI18n.tr("Угостить автора (" + AUTHOR_NAME + ") чашечкой кофе",
                "Buy " + AUTHOR_NAME + " a cup of coffee"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(colorTextSecondary);
        sub.setPadding(0, 0, 0, dp(14));
        content.addView(sub);

        // Boosty card
        LinearLayout boostyBtn = makeColoredLinkCard(
                "Boosty (Visa / Mastercard)",
                VoiceI18n.tr("Visa / Mastercard / СБП \u00b7 Разовый донат", "Visa / Mastercard / SBP \u00b7 One-time donation"),
                isDark ? 0xFF28180F : 0xFFFFF3E8,
                0xFFE87B24,
                0xFFF58B33,
                isDark ? 0xFFD4C5B9 : 0xFF6B5A4E,
                () -> openExternalUrl(URL_BOOSTY));
        content.addView(boostyBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 4PDA card
        LinearLayout pdaBtn = makeColoredLinkCard(
                VoiceI18n.tr("4PDA (+ в репутацию)", "4PDA (+rep)"),
                VoiceI18n.tr("Отблагодарить плюсом в репутацию на 4PDA", "Leave a reputation upvote on 4PDA"),
                isDark ? 0xFF122134 : 0xFFEBF4FF,
                0xFF3B82F6,
                isDark ? 0xFF60A5FA : 0xFF1D4ED8,
                isDark ? 0xFFBFD4EE : 0xFF475569,
                () -> openExternalUrl(URL_4PDA_PROFILE));
        LinearLayout.LayoutParams pdaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pdaLp.topMargin = dp(10);
        content.addView(pdaBtn, pdaLp);

        // USDT header
        TextView cryptoHeader = new TextView(this);
        cryptoHeader.setText(VoiceI18n.tr("USDT (нажмите на сеть, чтобы скопировать адрес)", "USDT (tap a network to copy address)"));
        cryptoHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        cryptoHeader.setTypeface(Typeface.DEFAULT_BOLD);
        cryptoHeader.setTextColor(colorTextSecondary);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.topMargin = dp(14);
        chLp.bottomMargin = dp(6);
        content.addView(cryptoHeader, chLp);

        String[][] wallets = new String[][] {
                {"USDT \u00b7 TON", WALLET_USDT_TON},
                {"USDT \u00b7 Tron (TRC20)", WALLET_USDT_TRC20},
                {"USDT \u00b7 ERC20 / BEP20 (BNB)", WALLET_USDT_EVM},
                {"USDT \u00b7 Solana (SOL)", WALLET_USDT_SOL}
        };
        for (int i = 0; i < wallets.length; i++) {
            final String netName = wallets[i][0];
            final String addr = wallets[i][1];
            LinearLayout wRow = new LinearLayout(this);
            wRow.setOrientation(LinearLayout.HORIZONTAL);
            wRow.setGravity(Gravity.CENTER_VERTICAL);
            wRow.setPadding(dp(14), dp(10), dp(14), dp(10));
            GradientDrawable wBg = new GradientDrawable();
            wBg.setColor(isDark ? 0xFF0F2420 : 0xFFECFDF5);
            wBg.setCornerRadius(dp(14));
            wBg.setStroke(dp(1), 0xFF26A17B);
            wRow.setBackground(wBg);
            wRow.setClickable(true);
            wRow.setFocusable(true);
            wRow.setOnClickListener(v -> copyToClipboard(netName, addr, VoiceI18n.tr("Скопировано: ", "Copied: ") + netName));

            LinearLayout wText = new LinearLayout(this);
            wText.setOrientation(LinearLayout.VERTICAL);

            TextView wTitle = new TextView(this);
            wTitle.setText(netName);
            wTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            wTitle.setTypeface(Typeface.DEFAULT_BOLD);
            wTitle.setTextColor(isDark ? 0xFF4ADEB0 : 0xFF0F766E);
            wText.addView(wTitle);

            TextView wAddr = new TextView(this);
            wAddr.setText(addr);
            wAddr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            wAddr.setTypeface(Typeface.MONOSPACE);
            wAddr.setSingleLine(true);
            wAddr.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            wAddr.setTextColor(isDark ? 0xFFC5DDD6 : 0xFF334155);
            LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            waLp.topMargin = dp(2);
            wText.addView(wAddr, waLp);

            wRow.addView(wText, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView copyIcon = new TextView(this);
            copyIcon.setText(VoiceI18n.tr("Копия", "Copy"));
            copyIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            copyIcon.setTypeface(Typeface.DEFAULT_BOLD);
            copyIcon.setTextColor(isDark ? 0xFF4ADEB0 : 0xFF0F766E);
            copyIcon.setPadding(dp(10), 0, 0, 0);
            wRow.addView(copyIcon);

            LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) wLp.topMargin = dp(8);
            content.addView(wRow, wLp);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(content);

        LinearLayout actions = makeDialogActionsRow();
        Button closeBtn = makeStyledPill(VoiceI18n.tr("Закрыть", "Close"), colorBtnSecondary, colorTextPrimary);
        actions.addView(closeBtn);

        AlertDialog dialog = createMorpheDialog(
                VoiceI18n.tr("Поддержать автора \u2615", "Support the author \u2615"), AUTHOR_NAME, scroll, actions, true);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private LinearLayout makeColoredLinkCard(
            String title,
            String subtitle,
            int fillColor,
            int strokeColor,
            int accentColor,
            int subColor,
            Runnable onClick) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), strokeColor);
        box.setBackground(bg);
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> onClick.run());

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(accentColor);
        textCol.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        s.setTextColor(subColor);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(3);
        textCol.addView(s, sLp);

        box.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(this);
        arrow.setText("\u2192");
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        arrow.setTextColor(accentColor);
        arrow.setPadding(dp(10), 0, 0, 0);
        box.addView(arrow);

        return box;
    }

    private void openExternalUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable e) {
            Toast.makeText(this, VoiceI18n.tr("Не удалось открыть ссылку", "Failed to open link"), Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboard(String label, String value, String toastText) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, value));
                Toast.makeText(this, toastText, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private void showResetAllModSettingsDialog() {
        TextView body = new TextView(this);
        body.setText(VoiceI18n.tr(
                "Будут сброшены все настройки Gboard ASR (голос, TTS, панель диктовки, жесты, API-ключи, YDIC, iOS-опции) и настройки Gboard Patches.\n\nСкачанные офлайн-модели (GigaAM, TinyASR, RuVoice, Piper) и словарь YDIC останутся на устройстве.",
                "All Gboard ASR settings (voice, TTS, panel, gestures, API keys, YDIC, iOS options) and Gboard Patches settings will be reset.\n\nDownloaded offline models (GigaAM, TinyASR, RuVoice, Piper) and YDIC dictionaries will be kept."));
        body.setTextColor(colorTextSecondary);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);

        LinearLayout actions = makeDialogActionsRow();
        Button cancelBtn = makeStyledPill(VoiceI18n.tr("Отмена", "Cancel"), colorBtnSecondary, colorTextPrimary);
        Button resetBtn = makeStyledPill(VoiceI18n.tr("Сбросить всё", "Reset all"), colorBtnDangerBg, colorWarn);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.leftMargin = dp(8);
        actions.addView(cancelBtn);
        actions.addView(resetBtn, rlp);

        AlertDialog dlg = createMorpheDialog(VoiceI18n.tr("Сбросить все настройки мода?", "Reset all mod settings?"), null, body, actions, true);
        cancelBtn.setOnClickListener(v -> dlg.dismiss());
        resetBtn.setOnClickListener(v -> {
            dlg.dismiss();
            VoiceSettings.resetAllSettings(this);
            try {
                Class<?> mgr = Class.forName(
                        "dev.jason.gboardpatches.extension.settings.GboardPatchesResetManager",
                        false, getClassLoader());
                mgr.getMethod("resetAllPatchSettings", Context.class).invoke(null, this);
            } catch (Throwable ignored) {
            }
            Toast.makeText(this, VoiceI18n.tr("Все настройки мода сброшены к стандарту", "All mod settings reset to default"), Toast.LENGTH_LONG).show();
            recreate();
        });
        dlg.show();
    }

    private void showQuickMenuDialog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        root.setPadding(pad, dp(12), pad, dp(8));

        TextView modeHeader = new TextView(this);
        modeHeader.setText(VoiceI18n.tr("\u0420\u0435\u0436\u0438\u043c \u0434\u0438\u043a\u0442\u043e\u0432\u043a\u0438", "Dictation mode"));
        modeHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        modeHeader.setTypeface(null, Typeface.BOLD);
        modeHeader.setTextColor(colorTextSecondary);
        root.addView(modeHeader);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mrp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mrp.topMargin = dp(8);
        mrp.bottomMargin = dp(14);
        modeRow.setLayoutParams(mrp);

        Button btnModal = new Button(this);
        Button btnStream = new Button(this);
        btnModal.setText(VoiceI18n.tr("\u041e\u0431\u044b\u0447\u043d\u0430\u044f", "Standard"));
        btnStream.setText(VoiceI18n.tr("\u0421\u0442\u0440\u0438\u043c\u0438\u043d\u0433", "Streaming"));
        btnModal.setAllCaps(false);
        btnStream.setAllCaps(false);
        LinearLayout.LayoutParams bp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bp1.rightMargin = dp(6);
        btnModal.setLayoutParams(bp1);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bp2.leftMargin = dp(6);
        btnStream.setLayoutParams(bp2);

        Runnable styleModes = () -> {
            boolean stream = VoiceSettings.isStreamMode(this);
            GradientDrawable activeBg = new GradientDrawable();
            activeBg.setColor(colorAccent);
            activeBg.setCornerRadius(dp(10));
            GradientDrawable idleBg = new GradientDrawable();
            idleBg.setColor(colorBtnSecondary);
            idleBg.setCornerRadius(dp(10));
            btnStream.setBackground(stream ? activeBg : idleBg);
            btnStream.setTextColor(stream ? Color.WHITE : colorTextPrimary);
            GradientDrawable activeBg2 = new GradientDrawable();
            activeBg2.setColor(colorAccent);
            activeBg2.setCornerRadius(dp(10));
            GradientDrawable idleBg2 = new GradientDrawable();
            idleBg2.setColor(colorBtnSecondary);
            idleBg2.setCornerRadius(dp(10));
            btnModal.setBackground(!stream ? activeBg2 : idleBg2);
            btnModal.setTextColor(!stream ? Color.WHITE : colorTextPrimary);
        };
        styleModes.run();
        btnModal.setOnClickListener(v -> {
            VoiceSettings.setDictationMode(this, VoiceSettings.DICTATION_MODE_MODAL);
            styleModes.run();
            Toast.makeText(this, VoiceI18n.tr("\u0420\u0435\u0436\u0438\u043c: \u043e\u0431\u044b\u0447\u043d\u0430\u044f \u0434\u0438\u043a\u0442\u043e\u0432\u043a\u0430", "Mode: standard"), Toast.LENGTH_SHORT).show();
        });
        btnStream.setOnClickListener(v -> {
            VoiceSettings.setDictationMode(this, VoiceSettings.DICTATION_MODE_STREAM);
            styleModes.run();
            Toast.makeText(this, VoiceI18n.tr("\u0420\u0435\u0436\u0438\u043c: \u0441\u0442\u0440\u0438\u043c\u0438\u043d\u0433", "Mode: streaming"), Toast.LENGTH_SHORT).show();
        });
        modeRow.addView(btnModal);
        modeRow.addView(btnStream);
        root.addView(modeRow);

        TextView provHeader = new TextView(this);
        provHeader.setText(VoiceI18n.tr("\u041f\u0440\u043e\u0432\u0430\u0439\u0434\u0435\u0440 \u0434\u0438\u043a\u0442\u043e\u0432\u043a\u0438", "Dictation provider"));
        provHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        provHeader.setTypeface(null, Typeface.BOLD);
        provHeader.setTextColor(colorTextSecondary);
        root.addView(provHeader);

        final List<String[]> avail = getAvailableProviders();
        final String[] provIds = new String[avail.size()];
        final String[] provNames = new String[avail.size()];
        for (int i = 0; i < avail.size(); i++) {
            provIds[i] = avail.get(i)[0];
            provNames[i] = providerLabel(avail.get(i)[0], avail.get(i)[1]);
        }
        final TextView[] provViews = new TextView[provIds.length];
        Runnable styleProviders = () -> {
            String cur = VoiceSettings.getProvider(this);
            for (int i = 0; i < provIds.length; i++) {
                boolean sel = provIds[i].equals(cur);
                provViews[i].setText((sel ? "\u2713  " : "    ") + provNames[i]);
                provViews[i].setTextColor(sel ? colorAccent : colorTextPrimary);
                provViews[i].setTypeface(null, sel ? Typeface.BOLD : Typeface.NORMAL);
            }
        };
        for (int i = 0; i < provIds.length; i++) {
            final int idx = i;
            TextView tv = new TextView(this);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            tv.setPadding(dp(8), dp(10), dp(8), dp(10));
            tv.setOnClickListener(v -> {
                VoiceSettings.setProvider(this, provIds[idx]);
                styleProviders.run();
                Toast.makeText(this, VoiceI18n.tr("\u041f\u0440\u043e\u0432\u0430\u0439\u0434\u0435\u0440: ", "Provider: ") + provNames[idx], Toast.LENGTH_SHORT).show();
            });
            provViews[i] = tv;
            root.addView(tv);
        }
        styleProviders.run();

        TextView ttsQuickRow = new TextView(this);
        ttsQuickRow.setText(VoiceI18n.tr("    Студия озвучки (TTS)  \u2192", "    TTS Voice Studio  \u2192"));
        ttsQuickRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ttsQuickRow.setTextColor(colorAccent);
        ttsQuickRow.setTypeface(null, Typeface.BOLD);
        ttsQuickRow.setPadding(dp(8), dp(10), dp(8), dp(10));

        TextView patchesQuickRow = new TextView(this);
        patchesQuickRow.setText(VoiceI18n.tr("    Настройки клавиатуры (Gboard Patches)  \u2192", "    Keyboard settings (Gboard Patches)  \u2192"));
        patchesQuickRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        patchesQuickRow.setTextColor(colorAccent);
        patchesQuickRow.setTypeface(null, Typeface.BOLD);
        patchesQuickRow.setPadding(dp(8), dp(10), dp(8), dp(10));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button allBtn = makeStyledPill(VoiceI18n.tr("\u0412\u0441\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438", "All settings"), colorBtnSecondary, colorTextPrimary);
        View spacer = new View(this);
        Button doneBtn = makeStyledPill(VoiceI18n.tr("\u0413\u043e\u0442\u043e\u0432\u043e", "Done"), colorBtnPrimaryBg, colorAccent);
        actions.addView(allBtn);
        actions.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(doneBtn);

        AlertDialog dialog = createMorpheDialog("Gboard ASR", null, root, actions, true);
        dialog.setOnCancelListener(d -> finish());
        ttsQuickRow.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, TtsSettingsActivity.class));
            finish();
        });
        patchesQuickRow.setOnClickListener(v -> {
            dialog.dismiss();
            try {
                Intent pIntent = new Intent();
                pIntent.setClassName(getPackageName(),
                        "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity");
                startActivity(pIntent);
            } catch (Throwable ignored) {
                Toast.makeText(this, VoiceI18n.tr("Gboard Patches недоступны", "Gboard Patches unavailable"), Toast.LENGTH_SHORT).show();
            }
            finish();
        });
        root.addView(ttsQuickRow, root.getChildCount());
        root.addView(patchesQuickRow, root.getChildCount());
        allBtn.setOnClickListener(v -> {
            dialog.dismiss();
            Intent full = new Intent(this, VoiceSettingsActivity.class);
            startActivity(full);
            finish();
        });
        doneBtn.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });
        dialog.show();
    }

    private void testCloudConnections() {
        final String elKey = VoiceSettings.getElevenLabsKey(this);
        final String dgKey = VoiceSettings.getDeepgramKey(this);
        final String gqKey = VoiceSettings.getGroqKey(this);
        if (elKey.isEmpty() && dgKey.isEmpty() && gqKey.isEmpty()) {
            Toast.makeText(this, VoiceI18n.tr(
                    "\u0421\u043d\u0430\u0447\u0430\u043b\u0430 \u0443\u043a\u0430\u0436\u0438\u0442\u0435 \u0445\u043e\u0442\u044f \u0431\u044b \u043e\u0434\u0438\u043d API-\u043a\u043b\u044e\u0447",
                    "Enter at least one API key first"), Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog progress = showMorpheMessageDialog(
                VoiceI18n.tr("\u041f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u0441\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u044f...", "Testing connection..."),
                VoiceI18n.tr(
                        "\u041e\u0442\u043f\u0440\u0430\u0432\u043b\u044f\u0435\u043c \u0442\u0435\u0441\u0442\u043e\u0432\u044b\u0439 \u0437\u0430\u043f\u0440\u043e\u0441 \u043a \u043e\u0431\u043b\u0430\u0447\u043d\u044b\u043c \u043f\u0440\u043e\u0432\u0430\u0439\u0434\u0435\u0440\u0430\u043c...",
                        "Sending test request to cloud providers..."),
                null, false);
        new Thread(() -> {
            float[] pcm = new float[8000];
            for (int i = 0; i < pcm.length; i++) {
                pcm[i] = (float) (0.02 * Math.sin(2.0 * Math.PI * 440.0 * i / 16000.0));
            }
            String lang = VoiceSettings.getLanguage(this);
            StringBuilder sb = new StringBuilder();
            if (elKey.isEmpty()) {
                sb.append(VoiceI18n.tr("- ElevenLabs: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n", "- ElevenLabs: no key\n"));
            } else {
                long t0 = System.currentTimeMillis();
                try {
                    CloudAsrClient.transcribeElevenLabs(elKey, pcm, lang);
                    sb.append("\u2713 ElevenLabs: OK (").append(System.currentTimeMillis() - t0).append(VoiceI18n.tr(" \u043c\u0441)\n", " ms)\n"));
                } catch (Throwable e) {
                    sb.append("\u2717 ElevenLabs: ").append(e.getMessage()).append("\n");
                }
            }
            if (dgKey.isEmpty()) {
                sb.append(VoiceI18n.tr("- Deepgram: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n", "- Deepgram: no key\n"));
            } else {
                long t0 = System.currentTimeMillis();
                try {
                    CloudAsrClient.transcribeDeepgram(dgKey, pcm, lang);
                    sb.append("\u2713 Deepgram: OK (").append(System.currentTimeMillis() - t0).append(VoiceI18n.tr(" \u043c\u0441)\n", " ms)\n"));
                } catch (Throwable e) {
                    sb.append("\u2717 Deepgram: ").append(e.getMessage()).append("\n");
                }
            }
            if (gqKey.isEmpty()) {
                sb.append(VoiceI18n.tr("- Groq Whisper: \u043a\u043b\u044e\u0447 \u043d\u0435 \u0437\u0430\u0434\u0430\u043d\n", "- Groq Whisper: no key\n"));
            } else {
                long t0 = System.currentTimeMillis();
                try {
                    CloudAsrClient.transcribeGroq(gqKey, pcm, lang);
                    sb.append("\u2713 Groq Whisper: OK (").append(System.currentTimeMillis() - t0).append(VoiceI18n.tr(" \u043c\u0441)\n", " ms)\n"));
                } catch (Throwable e) {
                    sb.append("\u2717 Groq Whisper: ").append(e.getMessage()).append("\n");
                }
            }
            String result = sb.toString().trim();
            runOnUiThread(() -> {
                try { progress.dismiss(); } catch (Throwable ignored) {}
                showMorpheMessageDialog(VoiceI18n.tr("\u0420\u0435\u0437\u0443\u043b\u044c\u0442\u0430\u0442 \u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0438", "Connection test result"), result, "OK", true);
            });
        }, "cloud-asr-ping").start();
    }
}