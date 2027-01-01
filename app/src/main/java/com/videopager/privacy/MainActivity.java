package com.videopager.privacy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "video_pager_settings";
    private static final String PREF_LANGUAGE = "language";
    private static final String PREF_ALLOWED = "allow_video_calls";
    private static final String LANGUAGE_AUTO = "auto";
    private static final String STATE_SETTINGS_VISIBLE = "settings_visible";
    private boolean settingsVisible;

    @Override
    protected void attachBaseContext(Context base) {
        String language = base.getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString(PREF_LANGUAGE, LANGUAGE_AUTO);
        if (!LANGUAGE_AUTO.equals(language)) {
            Locale locale = Locale.forLanguageTag(language);
            Configuration configuration = new Configuration(base.getResources().getConfiguration());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                configuration.setLocale(locale);
            } else {
                configuration.locale = locale;
            }
            base = base.createConfigurationContext(configuration);
        }
        super.attachBaseContext(base);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            settingsVisible = savedInstanceState.getBoolean(STATE_SETTINGS_VISIBLE, false);
        }
        getWindow().setStatusBarColor(getColor(R.color.background));
        getWindow().setNavigationBarColor(getColor(R.color.background));
        showScreen();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(STATE_SETTINGS_VISIBLE, settingsVisible);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (settingsVisible) {
            settingsVisible = false;
            showScreen();
        } else {
            super.onBackPressed();
        }
    }

    private void showScreen() {
        setContentView(settingsVisible ? buildSettingsScreen() : buildHomeScreen());
    }

    private View buildHomeScreen() {
        LinearLayout page = pageLayout();
        page.addView(topBar(false));
        addSpace(page, 28);

        LinearLayout hero = cardLayout();
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(24), dp(28), dp(24), dp(26));
        LogoView logo = new LogoView(this);
        hero.addView(logo, new LinearLayout.LayoutParams(dp(88), dp(88)));
        addSpace(hero, 22);
        hero.addView(label(getString(R.string.eyebrow), 11, R.color.green, true, Gravity.CENTER));
        addSpace(hero, 11);
        hero.addView(label(getString(R.string.home_title), 16, R.color.text_secondary, false, Gravity.CENTER));
        addSpace(hero, 10);

        boolean allowed = getPreferences().getBoolean(PREF_ALLOWED, false);
        TextView status = label(getString(allowed ? R.string.on_title : R.string.off_title),
                25, allowed ? R.color.green : R.color.text_primary, true, Gravity.CENTER);
        status.setLineSpacing(dp(2), 1f);
        hero.addView(status);
        addSpace(hero, 9);
        hero.addView(label(getString(allowed ? R.string.on_description : R.string.off_description),
                14, R.color.text_secondary, false, Gravity.CENTER));
        addSpace(hero, 25);

        LinearLayout toggleRow = new LinearLayout(this);
        toggleRow.setGravity(Gravity.CENTER_VERTICAL);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        toggleRow.setPadding(dp(16), dp(12), dp(12), dp(12));
        toggleRow.setBackground(background(R.color.surface_elevated, R.color.outline, 18));
        LinearLayout toggleText = new LinearLayout(this);
        toggleText.setOrientation(LinearLayout.VERTICAL);
        toggleText.addView(label(getString(R.string.switch_label), 16, R.color.text_primary, true, Gravity.START));
        addSpace(toggleText, 4);
        toggleText.addView(label(getString(R.string.available_setting), 12, R.color.text_secondary, false, Gravity.START));
        toggleRow.addView(toggleText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Switch toggle = new Switch(this);
        toggle.setTextOn(getString(R.string.state_on));
        toggle.setTextOff(getString(R.string.state_off));
        toggle.setShowText(true);
        toggle.setTextSize(12);
        toggle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        toggle.setChecked(allowed);
        toggle.setContentDescription(getString(R.string.switch_label));
        toggle.setOnCheckedChangeListener((CompoundButton button, boolean isChecked) -> {
            getPreferences().edit().putBoolean(PREF_ALLOWED, isChecked).apply();
            showScreen();
        });
        toggleRow.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(56)));
        hero.addView(toggleRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addSpace(hero, 14);
        hero.addView(label(getString(R.string.preference_saved), 12, R.color.text_secondary, false, Gravity.CENTER));
        page.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addSpace(page, 16);
        page.addView(noticeCard());
        addSpace(page, 16);
        Button privacyButton = secondaryButton(getString(R.string.privacy_button));
        privacyButton.setOnClickListener(view -> showPrivacyDialog());
        page.addView(privacyButton, matchWrap());
        return wrapInScroll(page);
    }

    private View buildSettingsScreen() {
        LinearLayout page = pageLayout();
        page.addView(topBar(true));
        addSpace(page, 26);
        page.addView(label(getString(R.string.settings_title), 28, R.color.text_primary, true, Gravity.START));
        addSpace(page, 20);

        LinearLayout languageCard = cardLayout();
        languageCard.setPadding(dp(20), dp(20), dp(20), dp(18));
        languageCard.addView(label(getString(R.string.language_title), 16, R.color.text_primary, true, Gravity.START));
        addSpace(languageCard, 6);
        TextView currentLanguage = label(getCurrentLanguageName(), 14, R.color.text_secondary, false, Gravity.START);
        languageCard.addView(currentLanguage);
        addSpace(languageCard, 18);
        Button chooseLanguage = secondaryButton(getString(R.string.language_picker_title));
        chooseLanguage.setOnClickListener(view -> showLanguagePicker());
        languageCard.addView(chooseLanguage, matchWrap());
        page.addView(languageCard, matchWrap());

        addSpace(page, 14);
        LinearLayout privacyCard = cardLayout();
        privacyCard.setPadding(dp(20), dp(20), dp(20), dp(20));
        privacyCard.addView(label(getString(R.string.privacy_title), 16, R.color.text_primary, true, Gravity.START));
        addSpace(privacyCard, 8);
        privacyCard.addView(label(getString(R.string.whatsapp_notice), 14, R.color.text_secondary, false, Gravity.START));
        addSpace(privacyCard, 16);
        Button privacyButton = secondaryButton(getString(R.string.privacy_button));
        privacyButton.setOnClickListener(view -> showPrivacyDialog());
        privacyCard.addView(privacyButton, matchWrap());
        page.addView(privacyCard, matchWrap());
        return wrapInScroll(page);
    }

    private View topBar(boolean showBack) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        LogoView logo = new LogoView(this);
        bar.addView(logo, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, 0, 0);
        brand.addView(label(getString(R.string.brand), 12, R.color.text_primary, true, Gravity.START));
        brand.addView(label(getString(R.string.brand_suffix), 10, R.color.green, true, Gravity.START));
        bar.addView(brand, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button action = secondaryButton(showBack ? getString(R.string.back) : getString(R.string.settings));
        action.setMinHeight(dp(42));
        action.setPadding(dp(14), 0, dp(14), 0);
        action.setOnClickListener(view -> {
            settingsVisible = !settingsVisible;
            showScreen();
        });
        bar.addView(action, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)));
        return bar;
    }

    private View noticeCard() {
        LinearLayout notice = new LinearLayout(this);
        notice.setOrientation(LinearLayout.VERTICAL);
        notice.setPadding(dp(18), dp(16), dp(18), dp(16));
        notice.setBackground(background(R.color.green_dark, R.color.outline, 16));
        notice.addView(label(getString(R.string.whatsapp_notice_title), 14, R.color.green, true, Gravity.START));
        addSpace(notice, 6);
        notice.addView(label(getString(R.string.whatsapp_notice), 13, R.color.text_secondary, false, Gravity.START));
        return notice;
    }

    private void showLanguagePicker() {
        String[] languages = {
                getString(R.string.auto_language_name),
                getString(R.string.language_english),
                getString(R.string.language_turkish),
                getString(R.string.language_french),
                getString(R.string.language_portuguese)
        };
        String[] codes = {LANGUAGE_AUTO, "en", "tr", "fr", "pt"};
        String current = getPreferences().getString(PREF_LANGUAGE, LANGUAGE_AUTO);
        int selected = 0;
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(current)) {
                selected = i;
                break;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.language_picker_title)
                .setSingleChoiceItems(languages, selected, (dialog, which) -> {
                    getPreferences().edit().putString(PREF_LANGUAGE, codes[which]).apply();
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showPrivacyDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.privacy_title)
                .setMessage(R.string.privacy_dialog)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private String getCurrentLanguageName() {
        String language = getPreferences().getString(PREF_LANGUAGE, LANGUAGE_AUTO);
        if (LANGUAGE_AUTO.equals(language)) return getString(R.string.auto_language_name);
        switch (language) {
            case "tr": return getString(R.string.language_turkish);
            case "fr": return getString(R.string.language_french);
            case "pt": return getString(R.string.language_portuguese);
            default: return getString(R.string.language_english);
        }
    }

    private android.content.SharedPreferences getPreferences() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private LinearLayout pageLayout() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(16), dp(22), dp(26));
        return page;
    }

    private LinearLayout cardLayout() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(background(R.color.surface, R.color.outline, 22));
        return card;
    }

    private ScrollView wrapInScroll(View content) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private TextView label(String text, int size, int color, boolean bold, int gravity) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(getColor(color));
        view.setGravity(gravity);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(getColor(R.color.text_primary));
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setMinHeight(dp(48));
        button.setBackground(background(R.color.surface_elevated, R.color.outline, 14));
        return button;
    }

    private GradientDrawable background(int fillColor, int strokeColor, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(getColor(fillColor));
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), getColor(strokeColor));
        return drawable;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        Space space = new Space(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(heightDp)));
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class LogoView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        LogoView(Context context) {
            super(context);
            setContentDescription(getString(R.string.app_name));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float size = Math.min(getWidth(), getHeight());
            float left = (getWidth() - size) / 2f;
            float top = (getHeight() - size) / 2f;
            canvas.save();
            canvas.translate(left, top);
            canvas.scale(size / 100f, size / 100f);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(getColor(R.color.green_dark));
            canvas.drawCircle(50, 50, 49, paint);

            path.reset();
            path.moveTo(50, 9);
            path.lineTo(82, 21);
            path.lineTo(82, 47);
            path.cubicTo(82, 68, 69, 83, 50, 93);
            path.cubicTo(31, 83, 18, 68, 18, 47);
            path.lineTo(18, 21);
            path.close();
            paint.setColor(getColor(R.color.green));
            canvas.drawPath(path, paint);

            RectF camera = new RectF(31, 38, 63, 62);
            paint.setColor(getColor(R.color.background));
            canvas.drawRoundRect(camera, 5, 5, paint);
            path.reset();
            path.moveTo(63, 44);
            path.lineTo(77, 36);
            path.quadTo(81, 34, 81, 39);
            path.lineTo(81, 61);
            path.quadTo(81, 66, 77, 64);
            path.lineTo(63, 56);
            path.close();
            canvas.drawPath(path, paint);
            canvas.restore();
        }
    }
}
