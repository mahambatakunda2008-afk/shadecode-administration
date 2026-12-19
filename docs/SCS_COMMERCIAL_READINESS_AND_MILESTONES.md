# Shadecode SCS Commercial Readiness and Delivery Milestones

Last reviewed: 2026-12-19

## Purpose

Prepare Shadecode School Communication System (SCS) for controlled Zimbabwean school pilots without misrepresenting unfinished workflows or diverting the Shadecode Student release.

SCS is a shared communication capability delivered through two native Android clients:
- Shadecode Administration: institution setup, staff/learner enrolment, memberships and roles, groups, school-wide announcements, attendance oversight and institutional administration.
- Shadecode Teacher: assigned classes, learner lists, teacher-to-individual-learner conversations, announcements, attendance, assignments, assessments and results as those workflows become available.
- Shadecode Student remains the separate learner application and receives the learner-side communication experience.

SCS is not a separate fourth client, duplicate database, school-fee payment processor or subscription-tier system.

## Commercial positioning

**Core promise:** dependable, low-friction communication between a school, its teachers and its families.

Initial offer pillars:
1. School announcements and notices.
2. Parent-teacher communication.
3. Attendance recording and communication.
4. Academic results and progress communication.
5. Fee information as school-published communication, not payment processing.

Commercial principles:
- Low-data operation and practical use on modest Android devices.
- Institution-level configuration and access control.
- Clear school ownership and control of institutional information.
- Predictable school-level pricing to be validated with schools, not guessed.
- Guided onboarding and responsive support.
- No promise of a capability until it is implemented, tested and demonstrable.

## Current implementation evidence (repository review, 2026-12-19)

### Administration client
Present in the current source:
- Supabase-backed sign-in/session foundation and institution membership discovery.
- Institution creation workflow.
- Institution member listing and directory search.
- Role assignment and group membership operations.
- Group creation and group-member listing.
- School-wide announcement listing and publishing.

### Teacher client
Present in the current source:
- Supabase-backed sign-in/session foundation and assigned-group discovery.
- Learner listing for authorised groups.
- Attendance loading, draft saving and publishing.
- School announcement loading and publishing.
- Teacher-to-individual-learner conversation creation, conversation listing and message retrieval/reply support in the repository data layer.

### Not yet established as pilot-ready
The following must not be described as completed until verified:
- End-to-end operation using real institution, teacher, learner and parent memberships.
- Full parent-side communication experience and delivery/read-state behaviour.
- End-to-end attendance and announcement visibility in the learner client.
- Academic results/progress communication workflow.
- Push notification delivery and dependable offline draft/sync behaviour.
- Privacy, safeguarding, retention and operational support procedures for a real school.
- Successful Android CI builds and installation/device verification for both clients.

A source-code implementation is not proof of a working production workflow. No school pilot or customer commitment is claimed.

## Delivery milestones

### M0 — Commercial and technical baseline
- [x] Confirm Administration and Teacher as the two school-facing clients.
- [x] Keep SCS as shared capability on the existing Supabase project.
- [x] Define the initial communication-focused commercial offer.
- [x] Record the implementation state and outstanding proof requirements.
- [ ] Review actual database migrations, RPC signatures and RLS policies against both clients.
- [ ] Confirm build status from Android CI for both repositories.

### M1 — Demonstrable school communication workflow
- [ ] Create a controlled test institution with synthetic/test accounts.
- [ ] Verify administrator can create institution, enrol staff/learners and create groups.
- [ ] Verify teacher can see only assigned groups and authorised learners.
- [ ] Verify school-wide and class announcements from publish through learner visibility.
- [ ] Verify teacher-to-individual-learner conversation creation, reply, read state and access boundaries.
- [ ] Verify parent/guardian membership and the intended parent communication path.
- [ ] Verify attendance draft, publish, correction and authorised visibility.
- [ ] Capture a repeatable demonstration script and screenshots/video using test data only.

### M2 — Pilot safety and operational readiness
- [ ] Review RLS and RPC authorization with negative tests (unauthorised users must be denied).
- [ ] Define school data ownership, account lifecycle, consent, retention and deletion procedures.
- [ ] Define support contact, incident handling, backup/recovery and school offboarding.
- [ ] Verify notification behaviour; do not promise push delivery until tested.
- [ ] Verify low-data behaviour and document connectivity requirements.
- [ ] Prepare a limited pilot agreement and school onboarding checklist.

### M3 — First school pilot
- [ ] Qualify 10 prospective schools; do not imply any school has agreed.
- [ ] Conduct discovery conversations about current parent-teacher communication.
- [ ] Demonstrate only verified workflows.
- [ ] Select one school for a controlled 30-day pilot, subject to agreement.
- [ ] Use synthetic data until the school has approved the data-handling arrangements.
- [ ] Measure active staff, parent reach, announcement delivery, response time and support burden.
- [ ] Review results with the school before proposing a paid continuation.

### M4 — Commercial validation
- [ ] Compare fixed school licence, per-learner and hybrid pricing with actual school budgets.
- [ ] Validate willingness to pay and support costs before publishing prices.
- [ ] Document onboarding, training, maintenance and support scope.
- [ ] Convert a successful pilot into a paid agreement only by mutual agreement.

### M5 — Local payments and distribution
- [ ] Compare Paynow and Pesepay merchant onboarding, supported methods, transaction fees, settlement and refund handling.
- [ ] Select one payment gateway only when there is a defined payment use case.
- [ ] Explore telco and school-network partnerships after product reliability is demonstrated.
- [ ] Keep offline-first and low-data improvements independent of any zero-rating agreement.

## Initial prospecting list

These are research candidates only, not qualified leads or confirmed interested schools:
1. Bradford Private School — proposed first discovery candidate.
2. First Choice College Highfield.
3. Gateway High School.

Before outreach, verify each school's current contact details and identify the appropriate decision-maker. Initial contact should request a short discovery conversation, not assume a sale.

## Guardrails

- Do not divert Shadecode Student release work into SCS unless explicitly prioritised.
- Do not introduce payments into SCS as a core product requirement.
- Do not promise zero-rating, push notifications, offline sync, parent workflows or results workflows before verification.
- Do not use real learner data in demonstrations.
- Do not claim a pilot, partnership, customer, build success or production readiness without evidence.
- Keep milestone updates in this document whenever implementation or commercial scope changes.

## Next execution sequence

1. Review database migrations, RPC signatures and RLS policies.
2. Run/inspect Android CI for Administration and Teacher.
3. Create controlled synthetic test accounts and an institution.
4. Verify the complete announcement and teacher-learner communication paths.
5. Close the parent-side and attendance visibility gaps.
6. Prepare the school demonstration only after M1 verification.

## Live Supabase integration review (2026-12-19)

Project `shadecode-student` (`zczdtffwzkctkxwmvalb`) is `ACTIVE_HEALTHY` on PostgreSQL 17.6.

Read-only verification found:
- All current SCS tables inspected have RLS enabled: institution, institution membership, group, group membership, announcement, announcement recipient, attendance session/record, teacher-learner conversation/message tables.
- Direct table policies are restrictive and role-scoped: users see their own memberships; group and institution reads require active membership; announcement reads are recipient-scoped; conversation/message reads are limited to the two participants; recipients can update only their own read state.
- The required school migrations are installed in the project migration history, including announcement notifications, private teacher-learner conversations, institution administration, group roster access, and attendance sessions/records.
- The current SCS tables contain zero rows across institutions, memberships, groups, announcements, attendance and teacher-learner conversations/messages. This confirms that no live school fixture exists yet and explains why end-to-end validation is blocked.
- SCS RPCs are SECURITY DEFINER and executable by authenticated users, but the inspected implementations include explicit `auth.uid()` checks and role/participant validation. Keep these checks under review; the generic Supabase linter warning is not, by itself, proof of an authorization bypass.
- Supabase security checks also report one critical SECURITY DEFINER view, `public.leaderboard_profiles`, plus a leaked-password-protection warning and SECURITY DEFINER RPC warnings. The leaderboard view is outside SCS scope but must be reviewed before declaring the shared project fully security-clean. Do not change it blindly because the Student leaderboard may rely on its current access semantics.
- The newest Administration and Teacher Android CI runs triggered by the documentation updates are queued; successful historical runs exist from 2026-12-16. Do not mark the current commits build-verified until those runs complete.

### Updated readiness decision

The database foundation and RLS coverage for SCS are present. The immediate blocker is not missing schema: it is the absence of controlled test identities and institution/group records, followed by end-to-end workflow verification. Do not create test users or seed records in production without an explicit test-fixture plan and confirmation of the intended accounts.

## Next execution sequence (revised)

1. Prepare a synthetic test-fixture plan that identifies test administrator, teacher, learner and parent/guardian roles without using real student data.
2. Resolve the current Android CI runs and address any failures.
3. Provision an explicitly approved controlled test institution and role memberships.
4. Run positive and negative authorization tests for institution/group roster, announcements, attendance and teacher-learner messaging.
5. Identify the intended parent/guardian workflow and implement/verify it before offering the pilot.
6. Review the critical `leaderboard_profiles` security-definer view separately; do not silently alter Student leaderboard behavior.
7. Prepare the school demonstration only after M1 verification.
