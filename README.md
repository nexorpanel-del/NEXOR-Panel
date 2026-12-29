# NEXOR Panel Admin
Static admin dashboard for GitHub Pages + Supabase project `avzhtjepwagxqnfzsmsv`.

## Included
- Admin email/password login (Supabase Auth)
- Account creation via a server-side Edge Function
- Device ID registry, enabled/disabled access, online status and last-seen fields
- RLS protects the user table

## Setup
1. Run `supabase/schema.sql` in Supabase SQL Editor.
2. Deploy `supabase/functions/nexor-admin/index.ts` as Edge Function `nexor-admin` with JWT verification enabled.
3. Create an admin account in Supabase Auth and set its app metadata role to `admin` through a trusted admin method. Never set admin role from the public website.
4. GitHub Pages: Settings → Pages → GitHub Actions.
5. The frontend uses a public publishable key only. Never put service_role/secret keys in GitHub or browser code.

Online/last-seen values are database fields; the Java client heartbeat is not wired yet, so those values stay empty until the app reports presence. Admin user creation requires the Edge Function to be deployed.