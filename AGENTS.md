# Instructions for all contributors and AI coding agents — Personal Life OS

This file is the repository's collaboration entrypoint. Applies to any change. Read the actual current branch and user-approved scope before taking action. This doc is not permission for code changes or deployment.

## Mandatory preflight
- Read [MDR.md](MDR.md), [baseline](docs/mdr/BASELINE.md), [workstreams](docs/mdr/WORKSTREAMS.md), the **live** [ledger on coord/mdr](https://github.com/asisskpggame-create/ap/blob/coord/mdr/docs/mdr/WORK_LEDGER.md), and relevant architecture/release docs.
- If working from main before docs are merged, read AGENTS/MDR from coord/mdr. If the branch/ledger cannot be read or changed safely, STOP and ask the project coordinator. Do not silently use a stale local copy.
- Check main SHA, open PRs, in-progress claims, and dependencies; acquire an exclusive claim by fast-forward compare-and-swap on coord/mdr before editing. The ledger, not the chat, is the source of truth for active ownership.
- Use one task ID and feature branch per bounded PR. No direct writes to main/master/tags; no force push, no unreviewed deployment. Current workflow may publish an APK on main push. Human approval and release gates required.
- Finance is FROZEN. No modification to accounting, transaction, debt, budget, bank SMS, financial screen, finance data or finance behavior without a new explicit owner decision. Shared file edits require Coordinator and financial regression checks; never touch just because a different function is nearby.
- Work only in allowed write scope; read adjacent files for contracts. Expand scope only with an updated mutually exclusive claim and dependency review. New files are subject to the same claim rules.
- Use small commits with Task ID, e.g. feat(CAL-01): ...; keep generated/cache/binary artifacts out.
- No secrets or real user data in this public repo or test fixtures. Use synthetic data. Never copy secrets from repo/config to docs or chat.
- Preserve data/schema compatibility. No destructive migration, arbitrary reset, hard-coded dates/demo data presented as real, or fake security claims. No new dependency/service without rationale and approval.
- Never mark an unexecuted test PASS. Record command / environment / result / limitations; separate static review, CI, and device tests.
- Before completing, update live ledger with reviewed commit and PR URL, changed files, validation evidence, unresolved risks, handoff and next recommended task. Re-check main/other PR changes right before merge; rerun affected tests.
- If GitHub access denies a write or the coordination lease fails, report precisely and stop rather than bypassing coordination.

See WORKSTREAMS for allowed and restricted paths, WORK_LEDGER for the claim protocol, and RELEASE_GATES for review criteria.
