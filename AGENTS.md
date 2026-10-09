# Agent guide

## Agent skills

### Issue tracker

Issues live in GitHub Issues on the `origin` fork (`gh` CLI). See `docs/agents/issue-tracker.md`.

### Domain docs

Single-context: one root `GLOSSARY.md` + `docs/adr/`. See `docs/agents/domain.md`.

### Fork rules

This repo is a patch set on upstream, not a free-standing product: read `.agents/README.md` (slice and history rules, slice dependencies) before committing or rebasing.

### Emulator

To run or check the app on the emulator, see "Running on the emulator" in `.agents/build-system.md`.
