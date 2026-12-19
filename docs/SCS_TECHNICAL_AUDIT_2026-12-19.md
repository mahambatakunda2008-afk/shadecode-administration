# SCS Technical Audit — 2026-12-19

## Scope and evidence

This is a read-only audit of the shared Supabase project and the three native repositories. No database rows, accounts, migrations or production settings were changed during this review.

Repositories reviewed:
- Administration: `mahambatakunda2008-afk/shadecode-administration`
- Teacher: `mahambatakunda2008-afk/shadecode-teacher`
- Student: `mahambatakunda2008-afk/shadecode-student`

Shared Supabase project: `zczdtffwzkctkxwmvalb` (`shadecode-student`).

Evidence reviewed:
- Live table definitions, columns, constraints, row counts and RLS state.
- Installed migration history.
- Live RLS policies for the core SCS tables.
- Live definitions and grants for the principal SCS RPCs.
- Supabase security issue report.
- Native repository source files and current GitHub Actions runs.

This audit distinguishes installed schema, source-code presence and verified end-to-end behaviour. They are not interchangeable.

## 1. Current build evidence

| Client | Commit | CI/build result | What is actually verified |
|---|---|---|---|
| Administration | `aaf2427b72e74b71a395cb3b3d377a4709e57211e911d393d5b370056ccd4a24` | Android verification passed | Debug APK assembled and uploaded |
| Teacher | `63c1ab5abe850b0a6ec93743de58b7f0ed43b49e75d43bc6861c18143bb26abe` | Android verification passed | Debug APK assembled and uploaded |
| Student | `e07109d5dfe409d6dc88257b9b22f29f79f03d08` | CI passed; Android App workflow still running at audit time | Unit tests passed; instrumentation-test compilation was in progress |
| Student prior release build | `a51b2abe91d5f0e847992e2a18244517cbb07196` | Android App and emulator smoke test passed | Historical build/emulator evidence for that earlier commit only |

Run references:
- Administration run: https://github.com/mahambatakunda2008-afk/shadecode-administration/actions/runs/50494655701
- Teacher run: https://github.com/mahambatakunda2008-afk/shadecode-teacher/actions/runs/50494089212
- Student run: https://github.com/mahambatakunda2008-afk/shadecode-student/actions/runs/50494092599
- Prior Student emulator smoke test: https://github.com/mahambatakunda2008-afk/shadecode-student/actions/runs/50450618916

A passing assemble job is not a device-install test. Do not call the three-client suite release-ready until the current Student run completes and all required install/smoke checks pass.

## 2. Installed SCS database foundation

The live project contains these core SCS tables, all with RLS enabled:

- `platform_institutions`
- `platform_institution_members`
- `platform_groups`
- `platform_group_members`
- `school_announcements`
- `school_announcement_recipients`
- `school_attendance_sessions`
- `school_attendance_records`
- `teacher_learner_conversations`
- `teacher_learner_messages`

The SCS-specific installed migration history includes:
- `school_announcements_and_teacher_feedback_notifications`
- `sync_announcement_read_state`
- `harden_announcement_read_sync`
- `harden_announcement_function_and_recipient_permissions`
- `teacher_learner_private_conversations`
- `harden_teacher_learner_conversation_access_and_reads`
- `authorized_school_roster_reads`
- `institution_admin_workflows`
- `admin_group_roster_access`
- `self_service_school_institution_setup`
- `serialize_school_institution_creation`
- `school_attendance_sessions_and_records`
- `harden_school_attendance_save`

At the time of the live review, the core SCS institution, membership, group, announcement, attendance and private-conversation tables had zero rows. There is no controlled school fixture and no live SCS workflow has been proven end to end.

## 3. Current role and access model

### Confirmed controls
- Institution and group membership reads are scoped to the authenticated user's own membership rows.
- Group reads require active group membership.
- Announcement reads require a matching recipient row.
- Announcement recipient delivery state is readable by that recipient; read-state updates are restricted to that user's own row.
- Private conversation reads are limited to the teacher and learner participants.
- Private message reads are limited to participants in the parent conversation.
- The principal SCS write/read RPCs are `SECURITY DEFINER`, have a fixed `search_path`, and explicitly check `auth.uid()` plus institution/group role or participant conditions.
- Direct table writes to sensitive announcement/conversation/attendance tables are revoked from ordinary authenticated clients; intended writes go through guarded RPCs.

### Principal SCS RPCs reviewed
- `create_school_institution`
- `create_institution_group`
- `list_authorized_institution_members`
- `list_authorized_institution_groups`
- `list_authorized_group_members`
- `publish_school_announcement`
- `start_teacher_learner_conversation`
- `reply_teacher_learner_conversation`
- `mark_teacher_learner_messages_read`
- `save_school_attendance`
- `list_school_attendance`

This is a source-level authorization review, not a substitute for authenticated positive and negative tests. The RPCs still need adversarial tests using separate synthetic identities.

## 4. Parent and guardian workflow: not yet integrated

The database does contain a generic `platform_user_relationships` table. It has:
- `subject_user_id`
- `related_user_id`
- `relationship_type` values including `parent` and `guardian`
- `status` values `pending`, `active` and `revoked`
- `created_by` and `approved_by`

However, the live table had zero rows. Its only inspected RLS policy permits the two directly related users to read their own relationship row. No current SCS RPC definition inspected references this table, and the three native repositories do not yet expose a verified parent/guardian SCS workflow.

Important access gaps:
- The private teacher-learner conversation model has exactly two participants: teacher and learner. It does not include a parent/guardian participant.
- `list_school_attendance` authorizes institution administrators/staff and teachers/tutors assigned to the group. It does not authorize parents or learners.
- Institution-wide announcements are snapshotted to active institution members. Group announcements are snapshotted to active group members. This does not prove that a parent is linked to the correct learner or should receive learner-specific class information.
- A generic parent/guardian relationship row must not be treated as sufficient authority for a school-specific learner record without institution scope, verification, consent/authority rules and revocation behaviour.

Required design and implementation:
1. Establish how a parent/guardian account is invited and verified.
2. Bind the relationship to the correct institution and learner, with explicit authority and status.
3. Define whether one learner can have multiple parents/guardians and whether one guardian can link multiple learners.
4. Define school approval, parent consent, learner age/consent rules, custody/authority exceptions and revocation.
5. Add narrowly scoped parent read access for approved announcements, attendance and teacher communication. Do not grant general group roster access.
6. Decide whether teacher-parent communication is a separate conversation type or a controlled extension. Do not silently add a third participant to the current two-party conversation model.
7. Add native parent-facing screens and tests only after the data/access contract is reviewed.

No new relationship schema or access policy should be deployed until this design is reviewed and tested in an isolated environment.

## 5. Attendance visibility gap

The current attendance write path validates that a teacher/tutor is assigned to the target group, or that the caller is institution administrator/staff. It requires exactly one record for each active learner in that group and sends in-app attendance notifications to the learner on publication.

The current attendance read RPC returns records to authorised administrators/staff and assigned teachers/tutors. It does not return attendance to the learner or their parent/guardian. The Student app therefore cannot be assumed to display the official school attendance record just because the learner receives an attendance notification.

Required work:
- Decide whether the learner may view their own published attendance.
- Decide which verified parent/guardian may view that learner's published attendance.
- Add read-only, subject-scoped access functions and test cross-learner/cross-institution denial.
- Verify corrections, unpublished drafts, published records and notification updates.
- Keep private teacher notes separate from parent-visible attendance data.

## 6. Security findings requiring review

The live Supabase security issue report returned:
- **Critical:** `public.leaderboard_profiles` is a SECURITY DEFINER view. It is outside SCS scope but shares the same project and must be reviewed without breaking Student leaderboard behaviour.
- **Warning:** leaked-password protection is disabled.
- **Warning:** 26 SECURITY DEFINER functions are executable by authenticated users. This includes SCS RPCs; their explicit authorization checks are positive evidence, but every exposed function must be reviewed for intended callers, parameter validation, safe search path, object ownership and row/tenant boundaries.
- **Warning:** `pg_net` is installed in the public schema.

Do not blindly revoke all SECURITY DEFINER function access or change the leaderboard view. First classify each function as intentionally client-callable, internal-only or obsolete, then test dependencies and authorization. The current linter warnings are review findings, not proof that every function is exploitable.

## 7. Native client source review

### Administration
The native source contains institution creation, member discovery, role assignment, group creation/membership operations, and school-wide announcement publishing/listing. The current workspace exposes People, Groups and Announcements tabs.

### Teacher
The native source contains assigned-group and authorised-learner discovery, announcement publishing/listing, attendance draft/publish operations and teacher-to-learner conversation operations.

### Student
The native source contains a learner announcements screen and a private teacher-message inbox/thread with reply and read-state operations.

These source paths show that important pieces exist. They do not prove integrated sign-in, data delivery, cross-role access, offline operation or a parent workflow.

## 8. Test plan before any pilot

All tests must use a separate/isolated test environment and synthetic accounts. Do not create fixtures in the live shared project without explicit approval of the target environment and exact fixture plan.

Required synthetic identities:
- Institution administrator
- Institution staff member
- Teacher assigned to Group A
- Teacher not assigned to Group A
- Learner A in Group A
- Learner B in Group B or another institution
- Parent/guardian linked to Learner A only
- Unlinked parent/guardian

Required tests:
1. Administrator creates institution and groups; only authorised roles can do so.
2. Institution member cannot inspect another member's private account or other institution.
3. Assigned teacher can read their own group roster; unassigned teacher cannot.
4. Teacher can publish only to permitted groups; learner receives only addressed announcements.
5. School-wide announcement recipient snapshot includes only intended active members.
6. Learner A cannot read Learner B's announcements, messages or attendance.
7. Teacher can start a conversation only with a learner in a shared active group.
8. Non-participant cannot read or reply to a conversation.
9. Parent can see only explicitly approved information for linked learner A; cannot see learner B or other group members.
10. Revoked/suspended parent relationship immediately loses parent access.
11. Teacher can save/publish attendance only for assigned group and exact active roster.
12. Parent/learner read access is limited to published attendance and permitted fields.
13. Read receipts and notifications are idempotent and do not create duplicates.
14. Offline/reconnect tests prove drafts are not lost and retries do not duplicate messages or attendance.
15. Account removal, consent withdrawal and school offboarding preserve the agreed audit and deletion requirements.

## 9. Immediate next actions

1. Wait for the latest Student Android workflow to finish and record its final result.
2. Inspect the remaining SCS SQL contracts, especially institution member assignment, group member assignment and announcement recipient selection.
3. Design the institution-scoped parent/guardian relationship and permission model before coding it.
4. Inventory client API calls against live RPC signatures and return shapes.
5. Prepare an isolated synthetic test environment plan and teardown procedure; do not seed production.
6. Implement missing parent/learner attendance and communication paths only after the authorization model is approved.
7. Run the full positive/negative test matrix, then create the repeatable SCS demonstration.

## 10. Change log

- 2026-12-19: Initial read-only technical audit. Confirmed Administration and Teacher current Android verification passed; latest Student Android workflow remained in progress. Confirmed SCS schema/migrations/RLS are installed, core SCS tables are empty, generic parent/guardian relationship foundation exists but is not integrated into SCS client flows, and parent/learner attendance access is not implemented. No production data or schema changes were made.


## Audit amendment — relationship table verification (2026-12-19)

A follow-up read-only inspection confirmed that `public.platform_user_relationships` also has RLS enabled, has zero rows, and is associated with installed migration `20260911112810_create_platform_relationships`. Its allowed relationship types include parent and guardian; statuses are pending, active and revoked. The only inspected policy permits either directly related user to read that relationship row. This confirms that a generic relationship primitive exists, but does not establish school-specific guardian authority or parent-facing SCS access.

The original migration file was not located in the current Student repository tree during this review. Its original semantics and all consumers must be recovered before reusing or altering the table.

The proposed design is now documented in [SCS_PARENT_GUARDIAN_ACCESS_DESIGN.md](SCS_PARENT_GUARDIAN_ACCESS_DESIGN.md). It explicitly prohibits a production migration until the relationship direction, institution scope, verification/consent process and isolated test strategy are settled.


## Audit amendment — group-role and announcement delivery nuance (2026-12-19)

The live `platform_group_members.membership_role` constraint permits `parent` and `guardian` roles. The Administration workspace's role selector also exposes parent and guardian roles. The guarded `set_institution_group_member` RPC checks that the user has a matching active institution membership, but it does not require an approved learner relationship.

The announcement publisher snapshots institution-wide recipients from all active institution memberships and group recipients from all active group memberships. The Student app reads announcements through the recipient table joined to the announcement row. Consequently, a parent/guardian manually added as an institution or group member may receive those announcements without a verified link to a specific learner. This may be acceptable for general school notices, but it is not a safe substitute for learner-specific parent access and must be considered in the final role model.

The current `list_authorized_school_announcements` RPC authorizes institution administrators/staff for school-wide reads and assigned teachers/tutors for group reads. The Student client instead uses the recipient-scoped table query; its read-state update writes the matching in-app notification, and the database trigger synchronizes announcement read state.

Required guardrail: do not grant parent/guardian group membership simply to create parent visibility. The future parent workflow must derive eligible class announcements from the verified institution-guardian-to-learner link and avoid granting roster or general group privileges.


## Audit amendment — onboarding and attendance corrections (2026-12-19)

### Existing-account-only member onboarding

The Administration People screen explicitly offers “Add an existing Shadecode account”. It searches the existing Auth user directory and then calls `set_institution_member`. There is no invite-by-email or account-provisioning flow in the reviewed Administration source.

Implication: a school cannot currently onboard a staff member, teacher, parent or learner who has not already created a Shadecode account. The product needs a secure invitation/activation path or a clearly documented account-creation prerequisite before a real school can be onboarded. Never expose the Supabase service-role key in the Android client; invitation creation must use a trusted server-side path with authorisation and abuse controls.

### Parent/guardian group membership

The database permits parent/guardian group roles. The Administration UI filters active members to include parent and guardian and allows them to be added to a selected group. The server validates matching institution membership but does not validate a guardian-to-learner link. Do not use this capability as a shortcut for parent visibility. Parent-facing class announcements must be derived from approved guardian links, not unrestricted class membership.

### Attendance correction semantics

The current `save_school_attendance` RPC updates existing attendance records on conflict. When `p_publish=false` is used against an already-published session, the function preserves the session's published status while still updating its records. It does not create a correction audit event or send a correction notification in that path.

Before pilot use, decide and implement explicit correction semantics:
- distinguish an unpublished draft from an edit to a published record;
- record who changed each published attendance item, when and why;
- decide whether corrections require re-publication or an explicit correction action;
- notify only the affected learner and approved guardian when policy requires it;
- preserve the original value in an auditable history where appropriate;
- ensure parents never see internal notes or unpublished drafts.
