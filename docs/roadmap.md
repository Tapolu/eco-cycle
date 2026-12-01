# Eco-Cycle Roadmap

Eco-Cycle is an early Android prototype. The phases below describe the path to a dependable release.

## Done in prototype

- Compose app shell and five-tab navigation.
- Local create/edit/delete for waste entries and pickup schedules.
- Editable profile fields and weekly target.
- Basic summary screens and documentation.
- Public MIT repository, CI build, and downloadable prototype APK release.
- Structured Room storage for waste records and pickup schedules, with account-scoped local queries and import from old preferences.
- Supabase email/password registration and sign-in flow, encrypted local session storage, refresh, and sign-out are implemented in source.

## Next phases

1. Configure an Eco-Cycle Supabase project and verify registration, email confirmation, sign-in, refresh, and sign-out on a device.
2. Complete password reset deep links and account recovery.
3. Add account-scoped backend sync for schedules and waste records, with Row Level Security.
4. Add privacy controls, export/backup, error/empty states, and accessibility checks.
5. Complete device checks and publish a configured APK release with checksums and notes.

Do not describe a phase as complete until its acceptance checks have been run and recorded.
