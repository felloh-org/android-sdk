package com.felloh.sdk;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Felloh Payment SDK for Android.
 *
 * <p>Embeds a Felloh payment form inside a WebView within the provided container.
 * Communicates with the hosted payment page via a JavaScript interface.</p>
 *
 * <h3>Usage:</h3>
 * <pre>{@code
 * PaymentOptions options = new PaymentOptions()
 *     .setEnvironment(Environment.SANDBOX);
 *
 * FellohPayments payments = new FellohPayments(container, "pk_live_...", options);
 * payments.setEventListener(new PaymentEventListener() {
 *     @Override
 *     public void onSuccess(TransactionData data) {
 *         // Handle success
 *     }
 * });
 * payments.render("ecommerce-uuid");
 * }</pre>
 */
public class FellohPayments {
    private static final long REFRESH_INTERVAL_MS = 15 * 60 * 1000; // 15 minutes
    private static final String JS_INTERFACE_NAME = "FellohAndroid";

    private final String publicKey;
    private final ViewGroup container;
    private final PaymentOptions options;
    private final Handler handler;

    private WebView webView;
    private PaymentStatus status = PaymentStatus.PRELOAD;
    private TransactionData transactionData = new TransactionData(null);
    private PaymentEventListener eventListener;
    private Runnable refreshRunnable;
    private String currentEcommerceId;

    /**
     * Create a new FellohPayments instance with default options.
     *
     * @param container the ViewGroup to embed the payment form in
     * @param publicKey your publishable API key from the Felloh Dashboard
     * @throws IllegalArgumentException if container or publicKey is null/empty
     */
    public FellohPayments(@NonNull ViewGroup container, @NonNull String publicKey) {
        this(container, publicKey, new PaymentOptions());
    }

    /**
     * Create a new FellohPayments instance.
     *
     * @param container the ViewGroup to embed the payment form in
     * @param publicKey your publishable API key from the Felloh Dashboard
     * @param options   configuration options
     * @throws IllegalArgumentException if container or publicKey is null/empty
     */
    public FellohPayments(@NonNull ViewGroup container, @NonNull String publicKey, @NonNull PaymentOptions options) {
        if (container == null) {
            throw new IllegalArgumentException("Container must not be null");
        }
        if (publicKey == null || publicKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Public key must not be null or empty");
        }
        if (options == null) {
            throw new IllegalArgumentException("Options must not be null");
        }

        this.container = container;
        this.publicKey = publicKey;
        this.options = options;
        this.handler = new Handler(Looper.getMainLooper());
    }

    /**
     * Set the event listener for payment lifecycle events.
     *
     * @param listener the listener to receive events
     */
    public void setEventListener(@Nullable PaymentEventListener listener) {
        this.eventListener = listener;
    }

    /**
     * Render the payment form for the given ecommerce instance.
     *
     * @param ecommerceId the UUID of the ecommerce instance created via the Felloh API
     * @return this instance for chaining
     * @throws IllegalArgumentException if ecommerceId is not a valid UUID
     */
    public FellohPayments render(@NonNull String ecommerceId) {
        if (!UUIDValidator.isValid(ecommerceId)) {
            throw new IllegalArgumentException(
                    "The ecommerce ID provided (" + ecommerceId + ") is not a valid UUID"
            );
        }

        this.currentEcommerceId = ecommerceId;
        this.status = PaymentStatus.PRELOAD;
        this.transactionData = new TransactionData(null);

        createWebView();
        loadPaymentPage(ecommerceId);
        startAutoRefresh(ecommerceId);

        return this;
    }

    /**
     * Manually trigger payment processing.
     * Use this when the built-in pay button is disabled via {@link PaymentDesign#setPayButton(boolean)}.
     */
    public void pay() {
        if (webView == null) {
            return;
        }

        String script = "window.postMessage(JSON.stringify({" +
                "type: 'INITIATE_PAY'," +
                "publicKey: '" + escapeJs(publicKey) + "'" +
                "}), '*');";

        webView.evaluateJavascript(script, null);
    }

    /**
     * Get the current payment status.
     *
     * @return the current status
     */
    @NonNull
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Get the current transaction data.
     *
     * @return the transaction data
     */
    @NonNull
    public TransactionData getTransactionData() {
        return transactionData;
    }

    /**
     * Remove the payment form and clean up resources.
     * Call this when you no longer need the payment form (e.g. in onDestroy).
     */
    public void destroy() {
        stopAutoRefresh();
        if (webView != null) {
            webView.removeJavascriptInterface(JS_INTERFACE_NAME);
            webView.stopLoading();
            webView.destroy();
            container.removeView(webView);
            webView = null;
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void createWebView() {
        if (webView != null) {
            container.removeView(webView);
            webView.destroy();
        }

        webView = new WebView(container.getContext());
        webView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new PaymentBridge(), JS_INTERFACE_NAME);

        container.addView(webView);
    }

    private void loadPaymentPage(String ecommerceId) {
        String baseUrl = options.getEnvironment().getBaseUrl();
        StringBuilder url = new StringBuilder(baseUrl).append(ecommerceId);

        url.append("?platform=android-sdk");

        if (options.isMoto()) {
            url.append("&moto=true");
        }

        PaymentDesign design = options.getDesign();
        if (!design.isPayButton()) {
            url.append("&pay_button=false");
        }
        if (!design.isStoreCard()) {
            url.append("&store_card=false");
        }

        // Load a wrapper page that bridges postMessage to the Android interface
        String html = buildBridgeHtml(url.toString());
        webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null);
    }

    private String buildBridgeHtml(String iframeSrc) {
        return "<!DOCTYPE html>" +
                "<html><head>" +
                "<meta name='viewport' content='width=device-width,initial-scale=1'>" +
                "<style>*{margin:0;padding:0}iframe{width:100%;border:none;height:100vh}</style>" +
                "</head><body>" +
                "<iframe id='felloh-frame' src='" + iframeSrc + "' allow='payment'></iframe>" +
                "<script>" +
                "window.addEventListener('message', function(event) {" +
                "  try {" +
                "    var data = typeof event.data === 'string' ? JSON.parse(event.data) : event.data;" +
                "    if (data && data.type) {" +
                "      " + JS_INTERFACE_NAME + ".onMessage(JSON.stringify(data));" +
                "    }" +
                "  } catch(e) {}" +
                "});" +
                "</script>" +
                "</body></html>";
    }

    private void startAutoRefresh(String ecommerceId) {
        stopAutoRefresh();
        refreshRunnable = () -> {
            if (status == PaymentStatus.PRELOAD || status == PaymentStatus.RENDERED) {
                loadPaymentPage(ecommerceId);
            }
            handler.postDelayed(refreshRunnable, REFRESH_INTERVAL_MS);
        };
        handler.postDelayed(refreshRunnable, REFRESH_INTERVAL_MS);
    }

    private void stopAutoRefresh() {
        if (refreshRunnable != null) {
            handler.removeCallbacks(refreshRunnable);
            refreshRunnable = null;
        }
    }

    private void handleMessage(String type, @Nullable String transactionId) {
        switch (type) {
            case "RENDERED":
                status = PaymentStatus.RENDERED;
                if (eventListener != null) {
                    eventListener.onRender();
                }
                break;
            case "SUCCESS":
                status = PaymentStatus.SUCCESS;
                transactionData = new TransactionData(transactionId);
                if (eventListener != null) {
                    eventListener.onSuccess(transactionData);
                }
                break;
            case "DECLINED":
                status = PaymentStatus.DECLINED;
                transactionData = new TransactionData(transactionId);
                if (eventListener != null) {
                    eventListener.onDecline(transactionData);
                }
                break;
            case "PROCESSING":
                status = PaymentStatus.PROCESSING;
                transactionData = new TransactionData(transactionId);
                if (eventListener != null) {
                    eventListener.onProcessing(transactionData);
                }
                break;
        }
    }

    private String escapeJs(String value) {
        return value.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    /**
     * JavaScript interface that receives messages from the payment iframe.
     */
    private class PaymentBridge {
        @JavascriptInterface
        public void onMessage(String messageJson) {
            handler.post(() -> {
                try {
                    // Simple JSON parsing without external dependency
                    String type = extractJsonValue(messageJson, "type");
                    String transactionId = null;

                    // Check for nested transaction.id
                    int txStart = messageJson.indexOf("\"transaction\"");
                    if (txStart >= 0) {
                        String txSubstring = messageJson.substring(txStart);
                        transactionId = extractJsonValue(txSubstring, "id");
                    }

                    if (type != null) {
                        handleMessage(type, transactionId);
                    }
                } catch (Exception ignored) {
                }
            });
        }

        private String extractJsonValue(String json, String key) {
            String search = "\"" + key + "\"";
            int keyIndex = json.indexOf(search);
            if (keyIndex < 0) return null;

            int colonIndex = json.indexOf(':', keyIndex + search.length());
            if (colonIndex < 0) return null;

            int quoteStart = json.indexOf('"', colonIndex + 1);
            if (quoteStart < 0) return null;

            int quoteEnd = json.indexOf('"', quoteStart + 1);
            if (quoteEnd < 0) return null;

            return json.substring(quoteStart + 1, quoteEnd);
        }
    }
}
