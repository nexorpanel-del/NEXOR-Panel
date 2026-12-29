# NEXOR Android / Java 7 client integration

Supabase project URL: `https://avzhtjepwagxqnfzsmsv.supabase.co`
Public publishable key: `sb_publishable_T1-Uh474q3pUBIYExjLRtQ_jwzt7fyW`

The account login uses email `username@nexor.local` and the password created in the admin website. The device ID must match the one saved for that username in the admin panel. Use the Android ID (stable for the app/device combination in normal circumstances), not a mutable random ID.

## Java 7-compatible example

Call this from a background thread / AsyncTask, not directly on the UI thread. Add `org.json` (built into Android) and use HttpURLConnection.

```java
import android.content.Context;
import android.provider.Settings;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class NexorPanelClient {
    private static final String BASE = "https://avzhtjepwagxqnfzsmsv.supabase.co";
    private static final String KEY = "sb_publishable_T1-Uh474q3pUBIYExjLRtQ_jwzt7fyW";

    private static JSONObject request(String endpoint, String method, String token, JSONObject body) throws Exception {
        URL url = new URL(BASE + endpoint);
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("apikey", KEY);
        c.setRequestProperty("Content-Type", "application/json");
        if (token != null) c.setRequestProperty("Authorization", "Bearer " + token);
        if (body != null) {
            c.setDoOutput(true);
            OutputStream os = c.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.close();
        }
        InputStream is = c.getResponseCode() >= 400 ? c.getErrorStream() : c.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int n;
        while ((n = is.read(buffer)) != -1) out.write(buffer, 0, n);
        is.close();
        c.disconnect();
        return new JSONObject(new String(out.toByteArray(), "UTF-8"));
    }

    public static JSONObject loginAndHeartbeat(Context context, String username, String password) throws Exception {
        JSONObject login = new JSONObject();
        login.put("email", username + "@nexor.local");
        login.put("password", password);
        JSONObject auth = request("/auth/v1/token?grant_type=password", "POST", null, login);
        String token = auth.getString("access_token");
        String deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        JSONObject ping = new JSONObject();
        ping.put("device_id", deviceId);
        ping.put("online", true);
        JSONObject result = request("/functions/v1/nexor-presence", "POST", token, ping);
        result.put("access_token", token);
        result.put("device_id", deviceId);
        return result;
    }

    public static void sendOffline(String accessToken, String deviceId) throws Exception {
        JSONObject ping = new JSONObject();
        ping.put("device_id", deviceId);
        ping.put("online", false);
        request("/functions/v1/nexor-presence", "POST", accessToken, ping);
    }
}
```

After successful login, call `/functions/v1/nexor-presence` every 30-45 seconds while the app is in use, using the returned access token. Call `sendOffline` on normal logout/exit. The dashboard considers a user online only if the last heartbeat is newer than 2 minutes, so force-killed apps eventually show offline too.

## Admin account bootstrap
1. Create a manager user in Supabase Dashboard → Authentication → Users.
2. In SQL Editor, replace the email below and run:

```sql
update auth.users
set raw_app_meta_data = coalesce(raw_app_meta_data, '{}'::jsonb) || '{"role":"admin"}'::jsonb
where email = 'admin@example.com';
```

3. Sign into the NEXOR website using that email/password. Do not assign admin role from the public website or expose a service-role key.

The Java example is an integration starter; add error handling, token refresh, secure token storage, and a background heartbeat strategy appropriate for your app before shipping.