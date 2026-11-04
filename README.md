# LendSafe

A device-handover and privacy tool. Early stage: Stage 0 (Discovery and Feasibility). No product code yet.

- `docs/` : the project documentation set (v0.2). Start with `docs/stage0/STAGE-0-REPORT.md` and `docs/stage0/PROJECT-STATE-SUMMARY.md`.
- `probe/` : a throwaway Android test app that answers open questions on real phones. See `probe/README.md`. It is not product code.
- `.github/workflows/build-probe.yml` : builds the probe APK for free on GitHub Actions.
- `ci-fallback/` : a copy of the workflow in case the `.github` folder does not upload.

Rule for this repository: everything runs on free tools (budget is zero, decision D-022). Nothing is spent without the owner's explicit approval.
