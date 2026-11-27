package com.nexsus.dlc.overlay;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private WebView webView;
    private WindowManager.LayoutParams params;
    private final Rect menuRect = new Rect(0, 0, 1080, 1920);
    private final Rect fpsRect = new Rect(0, 0, 200, 80);

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        int layoutFlag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;

        webView = new WebView(this) {
            @Override
            public boolean onTouchEvent(MotionEvent event) {
                float x = event.getX();
                float y = event.getY();
                if (!menuRect.contains((int) x, (int) y) && !fpsRect.contains((int) x, (int) y)) {
                    return false;
                }
                return super.onTouchEvent(event);
            }
        };

        webView.setBackgroundColor(Color.TRANSPARENT);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void updateTouchRegions(int mx, int my, int mw, int mh, int fx, int fy, int fw, int fh) {
                float density = getResources().getDisplayMetrics().density;
                synchronized (menuRect) {
                    menuRect.set(
                            (int) (mx * density),
                            (int) (my * density),
                            (int) ((mx + mw) * density),
                            (int) ((my + mh) * density)
                    );
                }
                synchronized (fpsRect) {
                    fpsRect.set(
                            (int) (fx * density),
                            (int) (fy * density),
                            (int) ((fx + fw) * density),
                            (int) ((fy + fh) * density)
                    );
                }
            }
        }, "AndroidOverlay");

        webView.loadUrl("file:///android_asset/index.html");
        windowManager.addView(webView, params);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (webView != null && windowManager != null) {
            windowManager.removeView(webView);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
