package com.jarinfitness.studio;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(16, 13, 11);
    private static final int SURFACE = Color.rgb(33, 24, 19);
    private static final int CREAM = Color.rgb(250, 237, 221);
    private static final int COPPER = Color.rgb(232, 164, 116);
    private static final int MUTED = Color.rgb(207, 185, 168);
    private static final int PICK_FILES = 41;

    private LinearLayout root;
    private WebView web;
    private ProgressBar progress;
    private LinearLayout errorPanel;
    private Destination current;
    private ValueCallback<Uri[]> fileCallback;
    private boolean pageFailed;
    private String phoneLayout;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        phoneLayout = PhoneLayout.load(getAssets());
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        root = vertical();
        root.setBackgroundColor(BACKGROUND);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout()
                        | android.view.WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(root);
        root.requestApplyInsets();
        String screen = state == null ? null : state.getString("screen");
        if (screen == null) showHome();
        else open(Destination.valueOf(screen), state.getBundle("page"));
    }

    private void showHome() {
        disposeWeb();
        current = null;
        root.removeAllViews();

        FrameLayout hero = new FrameLayout(this);
        root.addView(hero, new LinearLayout.LayoutParams(-1, -1));

        ImageView photo = new ImageView(this);
        photo.setImageResource(R.drawable.jarin_hero);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hero.addView(photo, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] { 0xA6100D0B, 0x33100D0B, 0xF5100D0B, BACKGROUND }));
        hero.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        hero.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = vertical();
        content.setPadding(dp(24), dp(20), dp(24), dp(22));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.jarin_icon);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        brand.addView(icon, new LinearLayout.LayoutParams(dp(61), dp(61)));
        LinearLayout lockup = vertical();
        TextView title = label("JARIN", 26, COPPER, true);
        title.setLetterSpacing(.12f);
        lockup.addView(title);
        TextView subtitle = label("FITNESS STUDIO", 11, CREAM, true);
        subtitle.setLetterSpacing(.16f);
        lockup.addView(subtitle);
        LinearLayout.LayoutParams lockupSize = new LinearLayout.LayoutParams(-2, -2);
        lockupSize.leftMargin = dp(8);
        brand.addView(lockup, lockupSize);
        content.addView(brand);
        if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
            brand.setAlpha(0f);
            brand.setTranslationY(dp(7));
            brand.animate().alpha(1f).translationY(0f).setDuration(360).start();
        }

        content.addView(new View(this), new LinearLayout.LayoutParams(1, dp(64), 1));

        TextView location = label("THUCKALAY, TAMIL NADU", 11, COPPER, true);
        location.setLetterSpacing(.17f);
        content.addView(location);

        TextView welcome = label("Glow up.\nLift up.\nLevel up.", 44, CREAM, true);
        welcome.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        android.text.SpannableString headline = new android.text.SpannableString(welcome.getText());
        headline.setSpan(new android.text.style.ForegroundColorSpan(COPPER), 9, 17,
            android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        welcome.setText(headline);
        welcome.setLineSpacing(0, .91f);
        addWithTop(content, welcome, 9);

        Button login = new Button(this, null, android.R.attr.borderlessButtonStyle);
        login.setText("Log in  \u25BE");
        login.setAllCaps(false);
        login.setContentDescription("Log in");
        login.setTextSize(16);
        login.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        login.setTextColor(BACKGROUND);
        login.setBackground(rounded(COPPER));
        login.setMinHeight(dp(54));
        addWithTop(content, login, 19);

        LinearLayout roles = vertical();
        roles.setBackground(rounded(SURFACE));
        roles.setPadding(dp(6), dp(3), dp(6), dp(3));
        for (Destination d : new Destination[] { Destination.MEMBER, Destination.EMPLOYEE, Destination.OWNER }) {
            Button choice = button(d.title, () -> open(d, null));
            choice.setTextColor(CREAM);
            choice.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            choice.setPadding(dp(14), 0, dp(14), 0);
            roles.addView(choice, new LinearLayout.LayoutParams(-1, -2));
        }
        roles.setVisibility(View.GONE);
        addWithTop(content, roles, 6);
        login.setOnClickListener(view -> {
            boolean expanded = roles.getVisibility() == View.GONE;
            login.setText(expanded ? "Log in  \u25B4" : "Log in  \u25BE");
            login.setContentDescription(expanded ? "Log in, expanded" : "Log in");
            roles.setVisibility(expanded ? View.VISIBLE : View.GONE);
            if (expanded) roles.post(() -> scroll.smoothScrollTo(0, content.getHeight()));
        });

        Button visit = button("Explore the gym", () -> open(Destination.WEBSITE, null));
        visit.setBackground(rounded(0xC4211813));
        visit.setTextColor(CREAM);
        addWithTop(content, visit, 8);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void open(Destination destination, Bundle savedPage) {
        disposeWeb();
        root.removeAllViews();
        current = destination;
        pageFailed = false;

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(7), dp(3), dp(7), dp(3));
        toolbar.addView(button("Home", this::showHome));
        TextView title = label(destination.title, 16, CREAM, true);
        title.setMaxLines(1);
        toolbar.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        toolbar.addView(button("Browser", this::openCurrentInBrowser));
        root.addView(toolbar);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setContentDescription("Page loading");
        root.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        FrameLayout page = new FrameLayout(this);
        root.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
        web = new WebView(this);
        web.setBackgroundColor(BACKGROUND);
        page.addView(web, new FrameLayout.LayoutParams(-1, -1));
        setupErrorPanel(page);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setAllowFileAccess(false);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        web.setWebViewClient(pageClient());
        web.setWebChromeClient(browserChrome());
        web.setDownloadListener((url, agent, disposition, mime, length) -> {
            if (Navigation.classify(url) == Navigation.Kind.BLOCK) {
                Toast.makeText(this, "Use Browser to download this file from the portal.",
                    Toast.LENGTH_LONG).show();
            } else {
                openExternal(url);
            }
        });
        if (savedPage == null || web.restoreState(savedPage) == null) web.loadUrl(destination.url);
    }

    private WebViewClient pageClient() {
        return new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) return false;
                String url = request.getUrl().toString();
                return route(url);
            }

            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                if (view != web) return;
                pageFailed = false;
                progress.setVisibility(View.VISIBLE);
                errorPanel.setVisibility(View.GONE);
            }

            @Override public void onPageFinished(WebView view, String url) {
                if (view != web) return;
                if (!pageFailed && phoneLayout != null && Navigation.classify(url) == Navigation.Kind.EMBED) {
                    view.evaluateJavascript(phoneLayout, null);
                }
                progress.setVisibility(View.INVISIBLE);
                if (!pageFailed) errorPanel.setVisibility(View.GONE);
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest request,
                                                   WebResourceError error) {
                if (request.isForMainFrame() && view == web) showError();
            }

            @Override public void onReceivedHttpError(WebView view, WebResourceRequest request,
                                                       WebResourceResponse response) {
                if (request.isForMainFrame() && view == web && response.getStatusCode() >= 500) {
                    showError();
                }
            }
        };
    }

    private WebChromeClient browserChrome() {
        return new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int value) {
                if (view == web) progress.setProgress(value);
            }

            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                                       FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), PICK_FILES);
                    return true;
                } catch (ActivityNotFoundException ignored) {
                    fileCallback.onReceiveValue(null);
                    fileCallback = null;
                    return true;
                }
            }

            @Override public boolean onCreateWindow(WebView view, boolean dialog, boolean userGesture,
                                                     android.os.Message result) {
                if (!userGesture) return false;
                WebView popup = new WebView(MainActivity.this);
                Handler handler = new Handler(Looper.getMainLooper());
                Runnable cleanup = popup::destroy;
                popup.setWebViewClient(new WebViewClient() {
                    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                        String url = r.getUrl().toString();
                        if (Navigation.classify(url) == Navigation.Kind.EMBED && web != null) {
                            web.loadUrl(url);
                        } else {
                            route(url);
                        }
                        handler.removeCallbacks(cleanup);
                        handler.post(cleanup);
                        return true;
                    }
                });
                ((WebView.WebViewTransport) result.obj).setWebView(popup);
                result.sendToTarget();
                // Some site actions create a blank window and later write print content into it.
                handler.postDelayed(cleanup, 3000);
                return true;
            }
        };
    }

    private boolean route(String url) {
        Navigation.Kind kind = Navigation.classify(url);
        if (kind == Navigation.Kind.EXTERNAL) openExternal(url);
        return kind != Navigation.Kind.EMBED;
    }

    private void openCurrentInBrowser() {
        if (current == null) return;
        String url = web == null ? null : web.getUrl();
        openExternal(Navigation.classify(url) == Navigation.Kind.EMBED ? url : current.url);
    }

    private void openExternal(String url) {
        if (Navigation.classify(url) == Navigation.Kind.BLOCK) return;
        Uri uri = Uri.parse(url);
        String action = "tel".equals(uri.getScheme()) ? Intent.ACTION_DIAL : Intent.ACTION_VIEW;
        try {
            startActivity(new Intent(action, uri));
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(this, "No app is available for this link.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_FILES && fileCallback != null) {
            fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
            fileCallback = null;
        }
    }

    private void setupErrorPanel(FrameLayout page) {
        errorPanel = vertical();
        errorPanel.setGravity(Gravity.CENTER);
        errorPanel.setPadding(dp(20), dp(20), dp(20), dp(20));
        errorPanel.setBackgroundColor(BACKGROUND);
        errorPanel.addView(label("Page unavailable", 24, CREAM, true));
        addWithTop(errorPanel, label("Check your connection and try again.", 15, MUTED, false), 8);
        addWithTop(errorPanel, button("Try again", () -> {
            if (web != null) web.reload();
        }), 12);
        errorPanel.setVisibility(View.GONE);
        page.addView(errorPanel, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showError() {
        pageFailed = true;
        progress.setVisibility(View.INVISIBLE);
        errorPanel.setVisibility(View.VISIBLE);
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else if (current != null) showHome();
        else super.onBackPressed();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (current != null && web != null) {
            out.putString("screen", current.name());
            Bundle page = new Bundle();
            web.saveState(page);
            out.putBundle("page", page);
        }
    }

    @Override protected void onDestroy() {
        if (fileCallback != null) fileCallback.onReceiveValue(null);
        disposeWeb();
        super.onDestroy();
    }

    private void disposeWeb() {
        if (web == null) return;
        WebView prior = web;
        web = null;
        if (prior.getParent() instanceof FrameLayout) ((FrameLayout) prior.getParent()).removeView(prior);
        prior.stopLoading();
        prior.destroy();
    }

    private LinearLayout vertical() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    private void addWithTop(LinearLayout parent, View item, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(top);
        parent.addView(item, p);
    }

    private TextView label(String text, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return tv;
    }

    private Button button(String text, Runnable action) {
        Button b = new Button(this, null, android.R.attr.borderlessButtonStyle);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(COPPER);
        b.setMinHeight(dp(48));
        b.setOnClickListener(view -> action.run());
        return b;
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(14));
        d.setColor(color);
        d.setStroke(dp(1), Color.rgb(80, 54, 40));
        return d;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
