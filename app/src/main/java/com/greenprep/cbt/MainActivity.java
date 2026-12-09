
package com.greenprep.cbt;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.graphics.Color;
import android.util.Log;

import com.google.android.libraries.ads.mobile.sdk.MobileAds;
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig;
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize;
import com.google.android.libraries.ads.mobile.sdk.banner.AdView;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd;
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest;
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;

public class MainActivity extends Activity {

    private static final String TAG = "GreenPrep";

    private static final String WEBSITE =
        "https://greenperp2.pythonanywhere.com/";

    // Your real AdMob App ID
    private static final String APP_ID =
        "ca-app-pub-9048759632874570~1758711204";

    // Google's official test banner ID
    private static final String TEST_BANNER_ID =
        "ca-app-pub-3940256099942544/9214589741";

    private WebView webView;
    private ProgressBar progressBar;
    private AdView adView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.WHITE);

        // Progress bar
        progressBar = new ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        );

        progressBar.setMax(100);
        progressBar.setProgressTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(25, 135, 84)
            )
        );

        layout.addView(
            progressBar,
            new LinearLayout.LayoutParams(-1, 6)
        );

        // Website WebView
        webView = new WebView(this);

        layout.addView(
            webView,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient() {
    @Override
    public boolean shouldOverrideUrlLoading(
            WebView view,
            android.webkit.WebResourceRequest request) {

        String url = request.getUrl().toString();

        if (url.startsWith("mailto:")) {
            try {
                android.content.Intent intent =
                    new android.content.Intent(
                        android.content.Intent.ACTION_SENDTO,
                        android.net.Uri.parse(url)
                    );

                startActivity(intent);
            } catch (Exception e) {
                android.widget.Toast.makeText(
                    MainActivity.this,
                    "No email app found",
                    android.widget.Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        }

        return false;
    }
});

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(
                WebView view, int progress
            ) {
                progressBar.setProgress(progress);

                progressBar.setVisibility(
                    progress == 100
                        ? View.GONE
                        : View.VISIBLE
                );
            }
        });

        webView.loadUrl(WEBSITE);

        // Banner ad view at the bottom
        adView = new AdView(this);

        layout.addView(
            adView,
            new LinearLayout.LayoutParams(
                -1,
                -2
            )
        );

        setContentView(layout);

        // Initialize Google Mobile Ads on background thread
        new Thread(() -> {

            MobileAds.initialize(
                this,
                new InitializationConfig.Builder(APP_ID).build(),
                initializationStatus -> {

                    runOnUiThread(() -> loadBannerAd());

                }
            );

        }).start();
    }

    private void loadBannerAd() {

        int screenWidthDp = (int) (
            getResources().getDisplayMetrics().widthPixels /
            getResources().getDisplayMetrics().density
        );

        AdSize adSize =
            AdSize.getLargeAnchoredAdaptiveBannerAdSize(
                this,
                screenWidthDp
            );

        BannerAdRequest adRequest =
            new BannerAdRequest.Builder(
                TEST_BANNER_ID,
                adSize
            ).build();

        adView.loadAd(
            adRequest,
            new AdLoadCallback<BannerAd>() {

                @Override
                public void onAdLoaded(BannerAd bannerAd) {
                    Log.d(TAG, "Test banner loaded successfully");
                }

                @Override
                public void onAdFailedToLoad(LoadAdError error) {
                    Log.e(TAG, "Banner failed: " + error);
                }
            }
        );
    }

    @Override
    protected void onDestroy() {

        if (adView != null) {
            adView.destroy();
        }

        if (webView != null) {
            webView.destroy();
        }

        super.onDestroy();
    }

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
