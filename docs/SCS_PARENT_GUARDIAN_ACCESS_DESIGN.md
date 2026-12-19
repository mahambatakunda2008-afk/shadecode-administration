# SCS Parent and Guardian Access Design

Status: Proposed engineering design. Not implemented or approved for production.
Date: 2026-12-19

## 1. Purpose

Define a safe parent/guardian experience for Shadecode SCS without exposing a learner's entire account, class roster or private teacher-learner conversations.

This design is a build requirement. It is not a claim that parent access currently works.

## 2. Current system facts

The shared Supabase project already contains `public.platform_user_relationships`:
- `subject_user_id` and `related_user_id`
- `relationship_type`: parent, guardian, teacher, tutor, mentor or caregiver
- `status`: pending, active or revoked
- `created_by`, `approved_by`, timestamps and metadata
- RLS enabled; the inspected SELECT policy allows only the two directly related users to read their relationship row
- Zero rows at the time of the 2026-12-19 audit

The database migration history records `20260911112810_create_platform_relationships`.

The relationship table is generic and has no `institution_id` column. Its subject/related direction, approval semantics and any existing consumers must be confirmed before it is reused for school access. The group-membership role constraint also permits parent/guardian, and the current Administration role selector exposes those roles. The group-assignment RPC checks for a matching active institution membership but does not require an approved learner relationship.

The current institution membership role set includes `parent` and `guardian`, but a role alone does not establish which learner the account represents.

Current SCS gaps:
- No verified parent/guardian SCS screen in the native clients reviewed.
- The current private conversation model is strictly teacher-to-learner.
- Attendance reads are available to institution administrators/staff and assigned teachers/tutors, not parents or learners.
- Announcement delivery snapshots institution/group members, not verified guardian-to-learner links. A parent manually added to a group may therefore receive group announcements without a verified learner link.

## 3. Product decision

**Recommended direction:** do not create a fourth SCS client. Add a role-gated parent/guardian experience to the existing native Shadecode Student application, while keeping the learner experience separate within the same app session/account model.

A parent/guardian account must not be treated as a learner account. The app must resolve the authenticated user's active institution memberships and explicit approved guardian links, then show only the permitted parent surfaces.

Administration remains responsible for institutional setup, membership and guardian-link approval. Teacher remains responsible for teaching workflows and parent communication. Student remains the native learner client and hosts the parent/guardian role experience.

## 4. Relationship and verification model

Before implementing schema changes, inspect the original `create_platform_relationships` migration and identify all existing consumers. Confirm whether `subject_user_id` means learner and `related_user_id` means parent/guardian or vice versa. Do not guess.

Required semantics:
- The learner is the subject of the relationship.
- The parent/guardian is the related user.
- Relationship type is parent or guardian.
- A link begins as pending.
- An authorised school administrator verifies the link and sets it active.
- Revocation immediately removes parent access.
- The school link must be institution-scoped even if the generic relationship record is reusable across products.
- The system must support multiple approved guardians per learner and multiple learners per guardian.
- The system must not expose email, phone, profile, attendance or messages to a proposed guardian before approval.

The institution scope must be explicit. Two implementation options require review:
1. Add an optional institution association to the generic relationship model with backward-compatible constraints and clear semantics; or
2. Add a dedicated institution-guardian link table that references the generic relationship record and binds it to an institution.

Do not choose or deploy either option until existing relationship consumers, migration history and deletion behaviour are understood. Do not store institution-specific authority only in unvalidated JSON metadata.

## 5. Link creation and approval workflow

Recommended lifecycle:
1. Parent/guardian signs into the native app and requests a link using a school-issued invitation or a school-provided learner reference.
2. The request does not reveal whether a learner account exists until the server has safely validated the invitation.
3. Administration sees a pending request and verifies the guardian's authority using the school's agreed process.
4. The school records the approval actor, timestamp and verification method without storing unnecessary identity documents.
5. The link becomes active only after approval and any required parent/guardian consent.
6. The parent sees only the linked learner(s) and only the approved school data.
7. A school administrator can suspend/revoke a link; access is denied immediately.
8. Revocation, learner transfer, account deletion or school offboarding invalidates or re-evaluates the link.

Never use a learner's public username alone as proof of parental authority. Avoid collecting identity documents unless legally necessary and the school has a secure process for handling them.

## 6. Parent-visible information

Initial scope recommendation:
- School-wide announcements addressed to the guardian.
- Class/group announcements for the linked learner, after link approval. Derive recipients from the verified guardian-to-learner link; do not grant general group membership just to deliver notices.
- Published attendance for the linked learner only.
- Teacher-to-parent/guardian communication, scoped to the linked learner and the teacher's authorised institution/group.
- Academic results/progress only when a separate approved results workflow exists.

Explicitly excluded:
- Other learners' names, profiles, attendance or messages.
- Full class rosters.
- Draft or unpublished attendance.
- Private teacher-to-learner conversations.
- Learner's personal study history, private notes, Cortex insights or personal account settings.
- Fee processing or payment collection.

A parent may receive school communications without receiving unrestricted access to the learner's Student account.

## 7. Teacher-to-parent communication

Keep the existing `teacher_learner_conversations` and messages strictly two-party. A guardian must not be silently added as a third reader of a private learner conversation.

Recommended separate teacher-to-guardian thread contract:
- Institution, group and learner context.
- Teacher participant and verified guardian participant.
- Open/resolved/archived state.
- Message history visible only to the teacher and approved guardian.
- Server checks that the teacher is actively assigned to the learner's group and that the guardian link is active for that learner and institution.
- A guardian can reply only while the thread is open.
- Notifications are sent only to the approved guardian and teacher.
- The learner's private teacher conversation remains separate.

Before schema design, decide whether schools need one thread per learner/guardian/teacher or one thread per learner/guardian with multiple authorised teachers. The first option is safer and easier to audit for the initial release.

## 8. Attendance access contract

The current `list_school_attendance` RPC does not authorise parents or learners.

Add a separate read-only parent/learner access path after the relationship model is approved:
- Only published sessions are visible.
- Only the linked learner's own record is returned.
- Parent/guardian must have an active verified link for the same institution.
- Learner may see their own published attendance if product policy allows.
- Draft sessions, internal notes and other learners' records are never returned.
- Cross-institution and cross-learner requests are denied.
- Corrections update the learner's view consistently and preserve any required audit trail.

Do not broaden the existing teacher/admin attendance RPC into a general parent endpoint.

## 9. Security and privacy requirements

- Every parent-facing RPC must derive the caller from `auth.uid()`; never accept a guardian user ID as proof of identity.
- Validate active institution membership, approved relationship, institution scope, learner identity and status on every request.
- Enforce authorization in database functions/RLS, not only in Compose UI.
- Use fixed search paths for privileged functions.
- Revoke direct client writes to relationship approval and attendance records.
- Log link creation, approval, suspension, revocation and access-sensitive changes.
- Ensure access revocation is immediate for future API requests.
- Avoid returning profile fields not required for the specific screen.
- Rate-limit invitation lookup and prevent account/learner enumeration.
- Define consent, retention, export, deletion and school offboarding before real child data is processed.
- Review Zimbabwe Data Protection Act and applicable POTRAZ controller/processor requirements before pilot data is introduced.

## 10. Required tests

Use isolated test infrastructure and synthetic identities only:
1. Pending guardian cannot read learner data.
2. Approved guardian can read only the linked learner's permitted published information.
3. Guardian A cannot access learner B, even if both learners attend the same school.
4. Guardian cannot access group roster or another learner's teacher messages.
5. Teacher can message only a guardian linked to a learner in a group the teacher is authorised to teach.
6. Teacher cannot impersonate or create an approved guardian relationship.
7. Parent/guardian cannot approve their own request.
8. Administrator can approve only within their institution.
9. Revoked/suspended relationship loses access immediately.
10. Learner transfer to another institution does not silently preserve the old school's access.
11. Parent-facing attendance excludes drafts, internal notes and other learners.
12. Parent notifications are delivered only to the intended active guardian.
13. Account deletion and school offboarding follow the agreed retention and deletion policy.

## 11. Open design decisions

These must be resolved before the first migration:
- Confirm direction and semantics of the existing generic relationship table.
- Decide whether institution scope is added to that table or represented by a dedicated link table.
- Define acceptable school verification methods and consent evidence.
- Define guardian authority edge cases, including multiple guardians and custody restrictions.
- Decide whether learners can view their own published attendance.
- Decide whether a parent may message more than one teacher for the same learner.
- Confirm whether parent mode lives in the Student app as recommended.
- Define the exact fields visible to a parent for attendance and announcements.

## 12. Implementation order

1. Inspect the original relationship migration and every consumer.
2. Finalise the relationship/institution scope contract.
3. Write SQL migration and RPC tests in an isolated database.
4. Add Administration pending-link review and approval UI.
5. Add parent-mode navigation and screens in Student.
6. Add guardian-scoped announcement and published-attendance reads.
7. Add separate teacher-guardian conversation UI and RPCs.
8. Run the full positive/negative test matrix.
9. Update the master SCS milestones and technical audit with exact commits and test evidence.

No production schema change, real guardian account or real learner record is authorised by this design document.
