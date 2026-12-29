/*
 * NEXOR Panel - Java 7 compatible sample Activity
 * Programmatic UI; no layout XML required.
 *
 * Add INTERNET permission to AndroidManifest.xml.
 * Replace package declaration with your app package and register this Activity.
 * Use this as a starter integration, not as a substitute for server-side checks.
 */
package com.nexor.panel;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class NexorPanelLoginActivity extends Activity {
    private static final String BASE = "https://avzhtjepwagxqnfzsmsv.supabase.co";
    private static final String KEY = "sb_publishable_T1-Uh474q3pUBIYExjLRtQ_jwzt7fyW";
    private static final String PREFS = "nexor_panel_session";
    private EditText usernameInput, passwordInput;
    private TextView statusView;
    private Button loginButton, logoutButton;
    private String accessToken = "";
    private String deviceId = "";
    private Handler handler = new Handler();
    private Runnable heartbeatRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        buildUi();
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        accessToken = prefs.getString("token", "");
        if (accessToken.length() > 0) {
            setStatus("ذخیره‌شده؛ در حال بررسی دسترسی...");
            sendHeartbeat(true);
        }
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 44, 36, 36);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFF080D18);

        TextView title = new TextView(this);
        title.setText("N E X O R   P A N E L");
        title.setTextColor(0xFF58B8FF);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        usernameInput = new EditText(this);
        usernameInput.setSingleLine(true);
        usernameInput.setHint("نام کاربری");
        usernameInput.setTextColor(0xFFFFFFFF);
        usernameInput.setHintTextColor(0xFF8C9AAF);
        root.addView(usernameInput, fieldParams());

        passwordInput = new EditText(this);
        passwordInput.setSingleLine(true);
        passwordInput.setHint("رمز عبور");
        passwordInput.setInputType(129);
        passwordInput.setTextColor(0xFFFFFFFF);
        passwordInput.setHintTextColor(0xFF8C9AAF);
        root.addView(passwordInput, fieldParams());

        loginButton = new Button(this);
        loginButton.setText("ورود و بررسی دستگاه");
        root.addView(loginButton, fieldParams());
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String username = usernameInput.getText().toString().trim();
                final String password = passwordInput.getText().toString();
                if (username.length() < 3 || password.length() < 1) {
                    setStatus("نام کاربری و رمز عبور را وارد کنید.");
                    return;
                }
                loginButton.setEnabled(false);
                setStatus("در حال ورود...");
                new LoginTask(username, password).execute();
            }
        });

        statusView = new TextView(this);
        statusView.setTextColor(0xFFE0E9F5);
        statusView.setTextSize(15);
        statusView.setGravity(Gravity.CENTER);
        root.addView(statusView, fieldParams());

        logoutButton = new Button(this);
        logoutButton.setText("خروج از حساب");
        root.addView(logoutButton, fieldParams());
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                stopHeartbeat();
                if (accessToken.length() > 0) new OfflineTask(accessToken, deviceId).execute();
                accessToken = "";
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("token").apply();
                setStatus("از حساب خارج شدید.");
            }
        });

        TextView device = new TextView(this);
        device.setText("Device ID: " + deviceId);
        device.setTextColor(0xFF8293AA);
        device.setTextSize(11);
        device.setGravity(Gravity.CENTER);
        root.addView(device, fieldParams());
        setContentView(root);
    }

    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 18;
        return p;
    }

    private void setStatus(final String text) {
        runOnUiThread(new Runnable() {
            @Override public void run() { statusView.setText(text); }
        });
    }

    private JSONObject request(String endpoint, String method, String token, JSONObject body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE + endpoint).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("apikey", KEY);
        c.setRequestProperty("Content-Type", "application/json");
        if (token != null && token.length() > 0) c.setRequestProperty("Authorization", "Bearer " + token);
        if (body != null) {
            c.setDoOutput(true);
            OutputStream os = c.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.close();
        }
        int code = c.getResponseCode();
        InputStream is = code >= 400 ? c.getErrorStream() : c.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int n;
        while ((n = is.read(buffer)) != -1) out.write(buffer, 0, n);
        is.close();
        c.disconnect();
        JSONObject result = new JSONObject(new String(out.toByteArray(), "UTF-8"));
        if (code >= 400) throw new Exception(result.optString("msg", result.optString("error_description", result.optString("error", "خطای سرور " + code))));
        return result;
    }

    private JSONObject heartbeat(String token, boolean online) throws Exception {
        JSONObject body = new JSONObject();
        body.put("device_id", deviceId);
        body.put("online", online);
        return request("/functions/v1/nexor-presence", "POST", token, body);
    }

    private void startHeartbeat() {
        stopHeartbeat();
        heartbeatRunnable = new Runnable() {
            @Override public void run() {
                if (accessToken.length() > 0) new HeartbeatTask(accessToken).execute();
                handler.postDelayed(this, 40000);
            }
        };
        handler.postDelayed(heartbeatRunnable, 40000);
    }

    private void stopHeartbeat() {
        if (heartbeatRunnable != null) handler.removeCallbacks(heartbeatRunnable);
        heartbeatRunnable = null;
    }

    private class LoginTask extends android.os.AsyncTask<Void, Void, String> {
        private String username, password, token;
        LoginTask(String u, String p) { username = u; password = p; }
        @Override protected String doInBackground(Void... v) {
            try {
                JSONObject body = new JSONObject();
                body.put("email", username + "@nexor.local");
                body.put("password", password);
                JSONObject auth = request("/auth/v1/token?grant_type=password", "POST", null, body);
                token = auth.getString("access_token");
                heartbeat(token, true);
                return "OK";
            } catch (Exception e) { return e.getMessage(); }
        }
        @Override protected void onPostExecute(String result) {
            loginButton.setEnabled(true);
            if ("OK".equals(result)) {
                accessToken = token;
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("token", token).apply();
                passwordInput.setText("");
                setStatus("ورود موفق؛ دستگاه تأیید شد.");
                startHeartbeat();
            } else {
                accessToken = "";
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("token").apply();
                setStatus("ورود ناموفق: " + result);
            }
        }
    }

    private class HeartbeatTask extends android.os.AsyncTask<Void, Void, String> {
        private String token;
        HeartbeatTask(String t) { token = t; }
        @Override protected String doInBackground(Void... v) {
            try { heartbeat(token, true); return "OK"; }
            catch (Exception e) { return e.getMessage(); }
        }
        @Override protected void onPostExecute(String result) {
            if (!"OK".equals(result)) {
                stopHeartbeat();
                accessToken = "";
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("token").apply();
                setStatus("اتصال/دسترسی رد شد: " + result);
            } else {
                setStatus("متصل و فعال • بررسی دوره‌ای انجام می‌شود.");
            }
        }
    }

    private class OfflineTask extends android.os.AsyncTask<Void, Void, Void> {
        private String token, id;
        OfflineTask(String t, String d) { token = t; id = d; }
        @Override protected Void doInBackground(Void... v) {
            try {
                JSONObject body = new JSONObject();
                body.put("device_id", id);
                body.put("online", false);
                request("/functions/v1/nexor-presence", "POST", token, body);
            } catch (Exception ignored) { }
            return null;
        }
    }

    @Override protected void onDestroy() {
        stopHeartbeat();
        super.onDestroy();
    }
}
