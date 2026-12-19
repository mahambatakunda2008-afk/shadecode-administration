# Shadecode Administration

A dedicated native Android client for the Shadecode school platform.

## Responsibility
Administration workspace: institution setup, staff and learner enrolment, memberships and roles, academic groups, school-wide announcements, attendance oversight, reporting and institutional settings.

## Shared foundation
- Existing Supabase project: zczdtffwzkctkxwmvalb.
- Shared records: institutions, memberships, groups, announcements and teacher-learner conversations.
- Shadecode Student remains a separate learner application.
- Database RLS and validated RPCs enforce access. Client-side role checks are never the security boundary.
- SCS is the shared communication capability, not a fourth client or duplicate database.
- The canonical SCS commercial-readiness and delivery plan is in [docs/SCS_COMMERCIAL_READINESS_AND_MILESTONES.md](docs/SCS_COMMERCIAL_READINESS_AND_MILESTONES.md).

## Security
Never commit service-role keys, secret API keys, FCM service accounts, signing keys or private credentials. Supply the Supabase publishable key through SUPABASE_PUBLISHABLE_KEY.

## Build
Open the android directory in Android Studio, or run gradle :app:assembleDebug from that directory. Java 17 and Gradle 8.13 are used.

## Status (2026-12-19)

The canonical SCS delivery plan and live technical audit are maintained in [SCS milestones](docs/SCS_COMMERCIAL_READINESS_AND_MILESTONES.md) and [SCS technical audit](docs/SCS_TECHNICAL_AUDIT_2026-12-19.md). Administration and Teacher Android verification passed on 2026-12-19 with debug APK assembly and upload. This is build evidence, not end-to-end pilot readiness.

Implemented in the current source:
- Supabase sign-in/session foundation and institution membership discovery.
- Institution creation.
- Institution member listing, directory search and role assignment.
- Group creation, group-member listing and membership assignment.
- School-wide announcement listing and publishing.

Verification:
- Android verification passed on 2026-12-19 for the latest Administration commit; debug APK assembly and artifact upload succeeded.
- Teacher verification also passed on 2026-12-19; see the master audit for the exact commit and run.
- Student CI passed, but its latest Android App workflow was still running at the audit checkpoint.
- Core SCS tables remain empty. Parent/guardian access and attendance visibility are not yet integrated end to end.
- Do not claim production readiness from a successful assemble job alone.

Next: complete the Student workflow, finish the role/RPC audit, design institution-scoped guardian access, then implement and test the full cross-client workflows in an isolated synthetic environment.
