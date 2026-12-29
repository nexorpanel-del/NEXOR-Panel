# NEXOR Panel Admin

Live static admin site source for GitHub Pages and Supabase project `avzhtjepwagxqnfzsmsv`.

## Features
- Supabase email/password admin sign-in
- Server-side account creation (username/password/device ID)
- User list, enabled/blocked access, online heartbeat and last-seen timestamp
- Online display expires after 2 minutes without a heartbeat
- Row Level Security and role checks

## Deployed Edge Functions
- `nexor-admin`: verified admin-only create-user and enable/disable operations
- `nexor-presence`: verified signed-in user heartbeat; checks linked account, active status, and exact device ID before updating presence

## Setup
1. SQL schema is in `supabase/schema.sql` and is already applied to the connected Supabase project.
2. Both Edge Functions have been deployed to the connected project with JWT verification enabled.
3. Create an admin user in Supabase Authentication and set app metadata role using the SQL in `docs/android-java7-integration.md`.
4. GitHub Pages: Settings → Pages → GitHub Actions. Workflow is `.github/workflows/pages.yml`.
5. Java 7 Android integration example is in `docs/android-java7-integration.md`.

Only the public publishable key is in the frontend. Never place service_role/secret keys in GitHub or Android code.