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
- [x] Confirm current Android CI build status for Administration and Teacher (2026-12-19); see the Build-first execution checkpoint below.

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
- Latest Administration and Teacher Android verification runs completed successfully on 2026-12-19, including debug APK assembly and upload. The latest Student CI check passed, while its Android App workflow was still in progress at the 2026-12-19 audit checkpoint. See `docs/SCS_TECHNICAL_AUDIT_2026-12-19.md` for exact commits and run links.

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

## Bootstrapped school sales and institutional visibility (2026-12-19)

### Founding-school pilot terms
- Offer a time-limited, no-cost pilot only after the end-to-end demo is verified.
- Define the pilot duration, included modules, onboarding/training, support hours, school responsibilities, data ownership, export, deletion/return, incident reporting and review date in a written agreement.
- No automatic paid rollover, hidden renewal, artificial data lock-in or withholding of school data. A paid continuation requires explicit written approval before the pilot ends.
- Start with one school; expand toward three to five only when support capacity and reliability justify it.
- Do not migrate real learner/parent records until lawful basis, parent/guardian consent where required, school authority, processor/controller roles and security controls have been agreed.

### School buying process
- Map the actual decision-makers for each school. Depending on school type, these may include the head, proprietor/trust/board, bursar, school development committee (SDC) or other parent governance structure.
- Treat bursars as important operational stakeholders, not assume they are the sole buyer.
- Validate the school's procurement and approval process directly. Do not assume every SDC can approve a technology levy or that a per-learner levy is automatically permitted.
- First sales conversation is discovery: understand current communication channels, pain points, connectivity, safeguarding requirements, budget cycle and approval route.
- Do not position SCS as a fee-collection or accounting platform. Fee information may be communicated, but fee processing/reconciliation is outside the current SCS offer.

### Pilot-to-paid conversion
- Review measured outcomes with the school before the pilot ends.
- Discuss fixed school licence, per-learner or hybrid pricing only after discovering the school's budget and willingness to pay.
- A paid agreement starts only after an explicit purchase decision and signed terms. The school can export its records and exit without penalty beyond agreed outstanding obligations.

### Formalisation, tax and data protection
- Shadecode is not yet incorporated. Do not claim it is a registered company, tax-cleared vendor or licensed data controller.
- A Tax Clearance Certificate (ITF263) is issued by ZIMRA when the taxpayer's tax position and obligations are satisfactory. ZIMRA states that lack of valid clearance can result in 30% withholding tax on qualifying payments; this does not prove that every private or mission school is legally prohibited from contracting an unregistered vendor.
- Government supplier registration is a separate process. The Ministry of Finance vendor-number guidance lists incorporation and tax-clearance documents and an annual registration process for entities supplying government. Confirm current fees and requirements before applying.
- Before collecting or processing learner data, determine the applicable controller/processor registration and licensing obligations with POTRAZ. The Cyber and Data Protection Act and 2024 regulations require appropriate safeguards and written processor arrangements; children's information has additional parent/guardian consent and impact-assessment safeguards.
- Formalisation is a commercial-readiness workstream, not a reason to misstate legal requirements or incur costs before a suitable contract opportunity exists. Obtain Zimbabwean legal/accounting guidance before registration and procurement commitments.

### Institutional visibility and partnership pipeline
Prioritise opportunities that provide direct product validation, school access, mentorship or credible funding. Treat visibility as a means to adoption, not an end in itself.

1. POTRAZ AI for Impact Challenge / Innovation Drive: the 2026 AI4I call advertised possible post-challenge incubation funding of up to USD 80,000. The published 2026 intake is closed by the time of this review. The reported eligibility includes teams of 2–5 and applicants aged 18+; verify official terms and founder eligibility for any future intake. Do not budget against a grant before selection and signed award terms.
2. Eight2Five / Old Mutual: the 2026 Value Creation Challenge application deadline was 3 May 2026 and is closed. Its published FAQ says unregistered startups may apply, provided they have a prototype/MVP, and describes eligibility as Zimbabwean citizens aged 18–40. Monitor the next intake; registration is not necessarily a prerequisite for applying.
3. BOOST / Enactus Zimbabwe: relevant for youth entrepreneurship, university teams, mentorship and partnerships. Review the current opportunity listings and partnership route; participation is not guaranteed funding.
4. University innovation ecosystems: investigate HIT technology transfer/commercialisation, MSU and GZU innovation support. Confirm actual programme intake, eligibility, location and whether the university will support an external founder.
5. Education networks and NGOs: investigate Higherlife Foundation and relevant school-head associations for a specific, evidence-backed Student or SCS use case. Do not imply endorsement or access to their beneficiary schools without an agreement.
6. Telcos and connectivity partners: defer zero-rating or bundled data requests until usage evidence, low-data measurements and a credible school/user distribution channel exist.

### Immediate partnership/application preparation
- [ ] Create a concise institutional profile describing Shadecode, its founders/team, products, current legal status and contact details.
- [ ] Prepare a two-minute live product demonstration and a short evidence pack with verified screenshots, build status and test results.
- [ ] Prepare a one-page SCS pilot proposal with transparent no-cost scope and exit/data-export terms.
- [ ] Prepare a separate Shadecode Student impact brief: offline use, syllabus coverage, learner outcomes and measured data footprint.
- [ ] Maintain a calendar of future POTRAZ, Eight2Five, BOOST/Enactus and university opportunities; check age, team-size, registration and geographic requirements before applying.
- [ ] Do not pay application, membership or registration fees unless the opportunity and cost are verified and explicitly approved.

## Revised commercial execution order

1. Complete M1 technical demonstration and security tests.
2. Prepare pilot agreement and discovery script.
3. Identify one warm school introduction and validate its buying/approval process.
4. Run one controlled pilot, with school consent and synthetic data until data safeguards are approved.
5. Gather measured outcomes and seek permission for a case study.
6. Formalise Shadecode and tax/vendor compliance when the first credible procurement path justifies it.
7. Pursue institutional programmes in parallel where eligibility and deadlines fit; do not pause product delivery waiting for grants.


## Build-first execution checkpoint (2026-12-19)

### Priority decision

Product construction and verification take priority over all external commercial activity. This section supersedes any earlier wording that suggests parallel prospecting, applications, institutional outreach or partnership work during the build phase.

Until the build exit criteria below are met:
- Do not contact schools, accelerators, universities, NGOs, telcos, funders or prospective partners.
- Do not submit applications, request introductions, prepare sales campaigns or spend time chasing grants.
- Do not treat the prospect list or partnership pipeline above as active work. It is parked reference material only.
- Continue engineering, testing, security review, documentation and release preparation.
- Do not claim pilot readiness, production readiness or partner interest.

### Current CI evidence

Verified against GitHub Actions on 2026-12-19:
- Administration commit `aaf2427b72e74b71a395cb3b3d377a4709e57211e911d393d5b370056ccd4a24`: Android verification completed successfully. The `assemble` job passed debug APK assembly and artifact upload.
- Teacher commit `63c1ab5abe850b0a6ec93743de58b7f0ed43b49e75d43bc6861c18143bb26abe`: Android verification completed successfully. The `assemble` job passed debug APK assembly and artifact upload.
- Student commit `e07109d5dfe409d6dc88257b9b22f29f79f03d08`: CI completed successfully. Android App workflow was still running at the time of this checkpoint; Android unit tests had passed and instrumentation-test compilation was in progress.
- Earlier Student commit `a51b2abe91d5f0e847992e2a18244517cbb07196`: Android App build and Android emulator smoke test completed successfully. This is historical evidence for that commit, not proof that the latest Student commit has completed its build.

### Build exit criteria

External outreach remains parked until all of the following are true:
1. Administration and Teacher installable builds pass from their current source revisions.
2. Student's current Android workflow completes, including instrumentation compilation, APK/AAB packaging and the configured emulator smoke test; any failure is fixed and rerun.
3. The SCS test-fixture design is documented and uses synthetic identities only. No production records or real learner data are to be created as test fixtures.
4. The database contract is mapped: tables, RPC signatures, role checks, RLS read/write policies, notification triggers and client call sites.
5. Positive and negative role-boundary tests pass for institution membership, groups, announcements, attendance and private conversations.
6. Parent/guardian access is explicitly designed and implemented. Do not infer that a learner account or teacher-learner conversation is a parent workflow.
7. Announcement, attendance and private-message paths are verified end to end across the relevant native clients.
8. Offline/poor-network behaviour, local draft handling, retry/sync behaviour and low-data expectations are tested and documented.
9. Child-data protection, consent, data ownership, retention/deletion, backup/recovery, incident handling and offboarding controls are reviewed before any real school data is accepted.
10. A repeatable demonstrator can be installed and run from a clean setup, with test data, a scripted walkthrough and evidence of the test results.

### Engineering work order

**B0 — Build and repository baseline**
- [x] Confirm Administration Android verification on the latest documentation commit.
- [x] Confirm Teacher Android verification on the latest documentation commit.
- [ ] Confirm Student Android workflow completion on the latest documentation commit.
- [ ] Record exact artifact names, package IDs, version codes and checksums for all three clients.
- [ ] Confirm clean-install and upgrade paths for each client.

**B1 — Contract and security audit**
- [ ] Inventory every SCS table, migration, RPC, trigger, policy and relevant client call site.
- [ ] Produce a role/action matrix for administrator, teacher, learner and parent/guardian.
- [ ] Verify that all privileged RPCs validate `auth.uid()`, institution membership, active status, role and group membership as applicable.
- [ ] Test denial cases, including cross-institution reads, unassigned-group access, non-participant conversation access and unauthorised writes.
- [ ] Review the shared-project `leaderboard_profiles` SECURITY DEFINER view separately; do not change its semantics without checking Student dependencies.

**B2 — Synthetic integration environment**
- [ ] Document whether a separate Supabase project or isolated test environment is available and affordable.
- [ ] Define synthetic administrator, teacher, learner and parent/guardian identities, with no real names, phone numbers or school records.
- [ ] Define deterministic fixture creation and teardown scripts, including safe reruns and cleanup.
- [ ] Obtain explicit approval of the target environment and fixture plan before creating accounts or records.
- [ ] Never seed synthetic records into the live shared project merely because it is convenient.

**B3 — End-to-end workflows**
- [ ] Administrator creates an institution, staff and learner memberships, groups and group assignments.
- [ ] Teacher sees only assigned groups and authorised learners.
- [ ] Administrator and teacher publish announcements according to their permitted scope.
- [ ] Learner receives and reads the correct announcement; unrelated learners cannot access it.
- [ ] Teacher starts a private conversation; learner replies; both sides see correct read state.
- [ ] Parent/guardian can access only the linked learner's approved notices, attendance and communication, subject to the agreed consent and authority model.
- [ ] Teacher records, publishes and corrects attendance; authorised parent/guardian and learner visibility is verified.
- [ ] Notifications, retries, offline drafts and reconnection are tested without duplicate or lost messages.

**B4 — Release and demonstration**
- [ ] Resolve all critical/high defects and document accepted lower-severity limitations.
- [ ] Run clean build, automated tests, emulator smoke tests and installation checks.
- [ ] Produce a repeatable demo script and capture evidence using synthetic data only.
- [ ] Update all three repositories' milestone/status documents to match the verified state.
- [ ] Only after the build exit criteria pass, revisit the parked school and institutional pipeline.

### Documentation rule

Every implementation session must update the relevant repository milestone record with:
- Date and exact commit SHA.
- What changed and why.
- Tests executed and their actual results.
- Build/artifact status.
- Known defects, blockers and security implications.
- Next concrete engineering task.

Never mark a checkbox complete based only on code presence or an intended action. Mark it complete only when evidence exists. This build-first decision remains in force until explicitly changed.


## Read-only technical audit checkpoint (2026-12-19)

The detailed audit is recorded in [SCS_TECHNICAL_AUDIT_2026-12-19.md](SCS_TECHNICAL_AUDIT_2026-12-19.md).

Newly confirmed:
- The core SCS schema and 13 SCS migrations are installed; all inspected SCS tables have RLS enabled.
- The live core SCS institution, membership, group, announcement, attendance and private-conversation tables are empty. No end-to-end school workflow is proven.
- A generic `platform_user_relationships` table already supports relationship types `parent` and `guardian`, with pending/active/revoked states. It currently has zero rows and only direct-party read access was found. No inspected SCS RPC integrates it into parent-facing workflows.
- Parent/guardian access is not implemented for official attendance reads. The current attendance read RPC authorizes administrators/staff and assigned teachers/tutors only.
- Current Student native SCS surfaces are learner announcements and teacher-message inbox/thread. No parent-specific SCS screen or workflow was found in the reviewed native source.
- Administration and Teacher current Android verification passed on 2026-12-19. Student's current Android App workflow remained in progress at the audit checkpoint.

Do not create a duplicate parent relationship table. First assess whether the existing generic relationship model can be safely extended with institution scope, verification, consent/authority, and revocation semantics. Do not deploy changes to the live shared database until an isolated test target and approved fixture plan exist.

The build-first decision remains active. External outreach, funding applications and partnership work remain parked until the technical exit criteria are met.


### Parent/guardian design reference

The proposed secure parent/guardian access model is documented in [SCS_PARENT_GUARDIAN_ACCESS_DESIGN.md](SCS_PARENT_GUARDIAN_ACCESS_DESIGN.md). This is a design proposal, not an implemented feature. It reuses the existing generic relationship foundation only after its original semantics and consumers are recovered. No production migration or real learner/guardian data is authorised by the design.


### Additional integration blockers from source-level review

The technical audit also confirmed:
- Administration can add only existing Shadecode accounts. A secure invitation/activation path is still needed for schools to onboard users who do not already have accounts.
- Parent/guardian roles are selectable for institution and group membership, but group membership is not proof of a verified relationship to a learner. Do not use group membership as a parent-access shortcut.
- Saving attendance with `p_publish=false` can update records belonging to an already-published session while preserving its published status. The current RPC does not create a correction audit event or correction notification for that path.

Add these to the M1/M2 build backlog:
- [ ] Design and implement secure school invitations/account activation without exposing service-role credentials in native clients.
- [ ] Replace generic parent group assignment with approved, learner-scoped guardian access.
- [ ] Define explicit attendance correction, audit-history and notification semantics.
