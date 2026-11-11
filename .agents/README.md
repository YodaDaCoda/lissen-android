# Fork notes

## Repository philosophy (project foundation — read first)

This repo is **a series of clean slice patches applied on top of upstream**
(`GrakovNe/lissen-android`):

- Each slice implements its functionality **in full, as one commit, directly on top of upstream
  `main`** (plus earlier slices it depends on). A slice = one feature/fix, reviewable and
  droppable on its own.
- **No merge commits from upstream.** Sync by rebasing the slices onto the new upstream `main`.
- **No stacking fix-up commits.** A follow-up fix to a slice is folded into that slice
  (`git commit --fixup` + `git rebase -i --autosquash`, or amend), not appended.
- Rewriting history to keep this state is acceptable (force-push with lease).
- `.github/workflows/upstream_sync.yml` does the rebase + dev release on a schedule; it fails
  loudly on conflicts rather than guessing — resolve the slice by hand.

### Goal: upstreamable patches

This fork exists as a **patch set on upstream's work, not a divergent product**. The end goal is
that slices are accepted upstream, at which point they drop out of the stack on the next rebase.
So:

- Write each slice as a PR upstream would accept: focused, following upstream's conventions, no
  fork-specific assumptions. Don't couple a slice to fork-only commits.
- **Fork-only slices** are never offered upstream: agent notes/docs, the `dev` build type and
  devenv toolchain, disabling crash reporting, the upstream-sync CI. Everything else is an
  upstream candidate. Keep fork-only changes out of feature slices.
- A slice is extractable if `git cherry-pick <slice>` applies cleanly onto `upstream/main`. If it
  doesn't, it depends on something fork-only (or on another slice) — fix that.
- Prefer upstream's naming and structure over ours when they conflict; diverge only with a reason
  recorded in the relevant doc here.
- Track upstream PRs/issues for slices in the fork's GitHub issues (see `docs/agents/issue-tracker.md`).

### Slice dependencies

Slices are listed in stack order. "Needs" is what a slice cannot be extracted without; the order
matters too where slices edit the same file (`MediaRepository.kt`, `strings.xml`).

| Slice | Needs |
| --- | --- |
| Playback errors in the player | nothing |
| Sleep timer | nothing |
| First-launch wizard | nothing |
| Settings import in the wizard | the wizard; upstream's `SettingsBackup` |
| Auto-cache settings model | the sleep timer (`extensionSecondsFor`, `formatMinutesDuration`) |
| Auto-cache planner | the settings model |
| Auto-cache engine | the planner and settings model |
| Legacy auto-cache cleanup (fork-only) | the engine (`dropConsumedChapters`) |
| Auto-cache settings screens | the engine |
| Auto-cache screen | the engine and the settings screens |
| Play intent | the playback-error slice (`MediaRepository`, `PlayerViewModel`) |
| Book progress bar | nothing |
| Wavy Chapter bar | play intent; material3 1.5.0 (the Compose BOM now ships it) |

### Rebasing onto a new upstream release

Remotes: `origin` = the fork (`YodaDaCoda/lissen-android`), `upstream` = `GrakovNe/lissen-android`.
Use the **`rebase-onto-upstream`** skill (`.agents/skills/rebase-onto-upstream/SKILL.md` (symlinked from `.claude/skills/` so Claude Code finds it)); the
nightly workflow only tracks upstream `main` and just fails when a slice conflicts.

This is a personal fork of [GrakovNe/lissen-android](https://github.com/GrakovNe/lissen-android).
Fork-specific work lives as a stack of slice commits on top of upstream — check
`git status` and `git log upstream/main..main` before assuming what's shipped vs. in progress.

Each doc below covers one feature area: what it does, the non-obvious decisions behind it, and
anything a future change needs to respect. Read the relevant doc before touching that area —
these capture reasoning that isn't visible from the code alone (rejected alternatives, upstream
constraints, bugs already hit once).

- [build-system.md](build-system.md) — `release`/`dev` build types, `-Pminified`/`-PsingleAbi` flags, per-build icon ribbons, devenv/Nix toolchain.
- [auto-cache.md](auto-cache.md) — time-windowed auto-cache for the currently-playing book: storage ceiling, retention window, ownership tracking, the "never auto-delete" constraint it was built around.
- [sleep-timer.md](sleep-timer.md) — sleep timer subsystem: car-mode disable, shake-to-rearm, chime/fade, rearm extension modes.
- [android-auto.md](android-auto.md) — Android Auto status and the sideload "Unknown sources" gotcha.
- [room-migrations.md](room-migrations.md) — migration discipline, and the launch-crash postmortem that established it.
- [onboarding.md](onboarding.md) — the first-launch permissions wizard, which prompts are where and why.
- [localization.md](localization.md) — locale file footprint and the orphaned-string trap.

## Conventions this fork follows

- **Build only when asked, no background Gradle/Kotlin daemons** — see build-system.md "When to build".

- Run `./gradlew` tasks **via `devenv shell --`, online** (see build-system.md "How to run things"). `scripts/` holds `fmt.sh`,
  `check-slices.sh` and the instrumented-test runner; don't invent other wrapper scripts unless asked to standardize.
- New preferences go through `SecurePreferenceStore`; Moshi JSON for structured values (see the
  `getInt`/`getLong`/`getString` + JSON-blob pattern in `DownloadPreferences.kt`).
- Non-trivial branching logic is extracted as a free function in its own file
  (`CalculateRequestedChapters.kt`, `CalculateFilesToDrop.kt`, `PlanAutoCache.kt`) so it's unit-testable without Room/Android mocking — follow this pattern
  rather than burying logic inside a service/ViewModel.
- Room migrations are hand-written raw SQL that must match the `@Entity` annotation exactly,
  verified against the exported schema JSON — see room-migrations.md, this has bitten us once in
  production already. Tables this fork adds do **not** go through Room's version/migrations (that
  counter is upstream's): they live in `ForkSchema`, same file.
