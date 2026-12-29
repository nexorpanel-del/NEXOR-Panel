# NEXOR Panel Admin

Live static admin site source for GitHub Pages and Supabase project `avzhtjepwagxqnfzsmsv`.

## Live links
- Admin website: https://nexorpanel-del.github.io/NEXOR-Panel/
- GitHub repository: https://github.com/nexorpanel-del/NEXOR-Panel
- Supabase dashboard: https://supabase.com/dashboard/project/avzhtjepwagxqnfzsmsv

## Features
- Supabase email/password admin sign-in
- Server-side account creation (username/password/device ID)
- User list, enabled/blocked access, online heartbeat and last-seen timestamp
- Online display expires after 2 minutes without a heartbeat
- Row Level Security and role checks

## Deployed backend
- `nexor-admin`: verified admin-only create-user and enable/disable operations
- `nexor-presence`: verified signed-in user heartbeat; checks linked account, active status, and exact device ID before updating presence
- Both functions are ACTIVE with JWT verification enabled
- Database schema and RLS policies are applied

## First-time admin setup
No admin Auth account has been created yet. To activate the console:
1. In Supabase Dashboard → Authentication → Users, create a user with your own email and a strong password.
2. Open SQL Editor and run this query, replacing the email with the exact email you used:
   ```sql
   update auth.users
   set raw_app_meta_data = coalesce(raw_app_meta_data, '{}'::jsonb) || '{"role":"admin"}'::jsonb
   where email = 'YOUR_ADMIN_EMAIL';
   ```
3. Confirm one row was updated. Sign in at the live admin website with that email and password.
4. Create panel accounts using username, password (8+ characters), and the device ID that the Android client will send.

## Android Java 7 sample
- A programmatic, XML-free example Activity is in `android/NexorPanelLoginActivity.java`.
- Integration notes and the smaller HTTP client example are in `docs/android-java7-integration.md`.
- Add `<uses-permission android:name="android.permission.INTERNET" />` to your app manifest.
- Change the sample package to your app's package, register the Activity, and run networking off the UI thread.
- Sample session token stays in memory; implement secure token storage/refresh for production.
- Account/device status must be checked server-side for every protected API request. A local UI check alone is not access control.

## Deployment
GitHub Actions workflow: `.github/workflows/pages.yml`; GitHub Pages should be set to **GitHub Actions** in Settings → Pages.

Latest checked Pages workflow run: [success](https://github.com/nexorpanel-del/NEXOR-Panel/actions/runs/52589942749).

Only the public publishable key is in frontend/Android sample. Never put Supabase service-role or secret keys in GitHub or Android code.
