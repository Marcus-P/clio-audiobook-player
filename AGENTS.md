# AGENTS.md

## Scope

- This file is the root agent contract for the whole repository. `CLAUDE.md` is a symlink to it; keep `AGENTS.md` canonical.
- Keep it short, current, and repo-specific. Do not add task-only prompts, secrets, generic Kotlin/Android advice, or rules already enforced
  by ktlint/lint. These rules also apply to AI-assisted contributions.
- If a rule only applies under one subtree, prefer a nested `AGENTS.md` there instead of growing this file.

## Fork Identity and Working Agreement

- This repository is `Marcus-P/clio-audiobook-player`, a fork of [Clio](https://github.com/mryx007/clio-audiobook-player), itself derived from [Voice](https://github.com/PaulWoitaschek/Voice). Preserve both upstream attributions. Clio is the immediate upstream.
- Keep the fork useful as a free, local Android audiobook player: no required account, Play Store, subscription, license purchase, or online service for core functionality. Prefer the `free` distribution flavor for local installation and GitHub releases.
- The repository owner decides product scope and significant architectural choices. Within an approved task, implement low-risk details independently; inspect existing code and resolve routine uncertainty without unnecessary questions.
- Before a significant or irreversible change (architecture, storage schema/data-loss risk, package identity/signing, permissions, network behavior, licensing, or release strategy), present the decision, viable alternatives, consequences, and recommendation; wait for approval of that part. Continue independent in-scope work when safe. Do not silently expand scope.
- If an initially small task grows disproportionately, finish or stabilize the original task first and record optional follow-ups separately (e.g. backlog/issue draft); the owner decides whether to pursue them. When clarification is necessary, ask one focused question at a time.
- Distinguish inspected facts, hypotheses, proposed decisions, implemented changes, and actual test results. Communicate with the owner in German unless requested otherwise; keep code, commit messages, and shared technical documentation consistent with existing English conventions.
- Record approved durable architectural decisions in the relevant documentation (e.g. ADRs for material changes). Do not treat guesses or temporary task assumptions as permanent requirements.

## Source Of Truth

- Architecture and module boundaries: `ARCHITECTURE.md`. Read it before changing dependencies, DI wiring, navigation, playback,
  scanning, data, or module structure.
- Module inventory: `settings.gradle.kts`.
- Dependency versions and plugin aliases: `gradle/libs.versions.toml`; also check plugin declarations in `settings.gradle.kts` and the Gradle wrapper configuration. Where inherited documentation is stale, verify actual module inventory and wiring before changing it.
- Build conventions: `plugins/src/main/kotlin`.

## Commands

- Assemble the free debug app: `./gradlew :app:assembleFreeDebug`.
- Run all unit tests: `./gradlew voiceUnitTest`.
- Run unit tests for a library module: `./gradlew :<moduleName>:testDebugUnitTest`.
- Run app unit tests: `./gradlew :app:testFreeDebugUnitTest`.
- Create and register a new module: `./scripts/new_module.main.kts :features:<name>`.
- Discover available Gradle tasks with `./gradlew tasks --all` when unsure.
- CI checks: `./gradlew :app:lintFreeDebug` and `./gradlew voiceUnitTest lintKotlin :app:assembleFreeDebug`; locale check: `./scripts/check_locale_config.main.kts` when changing translations.
- Use the repository Gradle wrapper and the JDK toolchain/Android SDK specified by the version catalog and CI setup. Current baseline is minSdk 28 (Android 9); do not raise it without approval.
- Use `--no-scan` for local/agent Gradle invocations; do not publish build scans or upload project data without authorization. Dependency downloads necessary for the build are distinct from telemetry.

## Architecture Rules

- Put user-facing screens and flows in `:features:*`.
- Put reusable services, data contracts, playback, scanning, logging, strings, and shared UI in `:core:*`.
- Keep `:app` and `:navigation` focused on app wiring and navigation integration.
- Do not introduce feature-to-feature dependencies. Feature modules should depend on core modules and infrastructure abstractions.
- Core modules must not depend on feature modules.
- Define project dependencies in Gradle files using version catalog entries; do not add hardcoded dependency versions outside
  `gradle/libs.versions.toml`. Preserve necessary plugin-management declarations in `settings.gradle.kts`.

## Implementation Rules

- Make the smallest change that satisfies the request and fits the existing module boundary.
- Prefer existing project patterns, fakes, stores, dispatchers, DI modules, and UI components over new abstractions.
- Keep functions small and names clear. Avoid comments unless they explain a non-obvious reason, workaround, or side effect.
- Explicitly follow the immediate Clio upstream’s coding style and established naming, architecture, Compose, DI, and testing patterns. Match the surrounding upstream code before introducing a new pattern.
- Follow existing formatting; git hooks may handle formatting locally, but CI runs `lintKotlin`. Do not reformat unrelated files.
- Do not touch signing, release, Fastlane, CI, dependency upgrades, or large generated assets unless the task requires it.

## Privacy, Local Playback, and Compatibility

- Protect offline playback and existing audiobook libraries. No new analytics, tracking, accounts, remote config, cloud dependencies or permissions for the free variant without explicit approval. Optional online cover fetching must remain optional and disableable.
- Preserve the last book, chapter, playback position, bookmarks and settings across app/process restarts and upgrades. A playback change must not silently reset history, skip content or start unwanted audio.
- Handle local M4A/M4B chapters and embedded metadata/cover art; use existing Media3/scanner and storage abstractions. Keep ordinary MP3 playback and multi-file books working. Do not assume every media container uses the same chapter/metadata representation.
- Use Android's existing storage access mechanisms, avoid unnecessarily broad file access; do not transmit audiobook content, titles, filenames, library history or personal data without explicit authorization. For an explicitly enabled cover lookup, send only the metadata needed for that lookup. Use synthetic or clearly redistributable fixtures, never purchased audiobooks or unlicensed covers in the repository or CI artifacts.
- Keep German and English UI strings in the existing localization resources; no hardcoded new user-facing strings. Preserve accessibility, large touch targets, media-button/lock-screen controls and small-screen usability.

## Git, Upstream, and Releases

- Inspect the active branch and working tree; preserve existing owner changes. Make focused, reviewable commits and use a descriptive feature/fix branch for development. Keep main stable; open a PR against this fork when requested or when integrating development changes, and do not merge it without owner authorization.
- Keep changes narrowly scoped so upstream fixes remain easy to merge. Verify `origin` points to this fork and configure/use `upstream` for Clio when needed; never push to Clio or Voice. Do not automatically merge/rebase upstream, rewrite history, force-push, delete branches, create public upstream issues/PRs, or publish tags/releases without approval.
- Package name and signing are deployment decisions: the inherited application ID is `de.clio.audiobook`. An independently distributed fork should use a separately approved unique ID and owner-controlled signing key; review side-by-side installation, update behavior and preservation/migration of existing data before any change. Never request or commit signing credentials, keystores, service configuration or secrets; do not use debug-signed APKs for public releases.
- Prefer reproducible, installable `free` APKs for sideloading; no Google account or Play-only configuration should be required. Do not claim reproducibility or device compatibility without verification.

## Licensing and Distribution (GPLv3)

- The controlling license is [LICENSE.md](LICENSE.md), GNU GPL version 3. Read the actual license and applicable file/dependency notices; do not replace, delete or alter the license text. Keep Clio and Voice copyright notices, attribution, disclaimers, and existing legal notices in the repository and app.
- Changes and new integrated functionality, including AI-assisted code, must be distributable under terms compatible with GPLv3; do not relicense the combined application as proprietary or introduce restrictions on recipients' GPL rights. Preserve any valid per-file license choices. Do not assume all internet-accessible code or assets are reusable.
- Before adding dependencies, copied snippets, assets, fonts, libraries or generated material, identify provenance and relevant license/notice obligations, including required transitive and bundled components. Verify GPLv3 compatibility for the actual use and distribution, not just an SPDX label. If compatibility is unclear, stop that addition and ask the owner; prefer a compatible alternative. Never invent copyright authorship or remove notices.
- For modified distributed versions, clearly identify the fork and changes, give relevant modification dates, and retain required notices (GPLv3 §§4–5). Keep a dated changelog or equivalent prominent modification notice for releases; do not imply endorsement by the upstream projects. Check any branding/trademark rights separately from source-code licensing before independent public distribution.
- Providing a binary to another person, including a free APK or a preinstalled gift device, can trigger GPLv3 distribution obligations. For each APK distributed, ensure recipients can obtain the exact Corresponding Source under GPLv3, including relevant build scripts/configuration and required notices, using an applicable §6 method; distinguish online downloads (§6d) from physical distribution (§6a/b, subject to the actual case). For online releases, place a clear source download/link and license information next to the APK, keep that source available, and identify the exact source tag/commit that produced the APK. A generic link to upstream or an evolving main branch alone is insufficient.
- For private changes that are not conveyed, GPLv3 does not require public release. Recipients of distributed GPL-covered code must retain their GPL freedoms; do not demand an NDA or other restriction that conflicts with those rights. Publishing to the general public is not automatically required just because a copy is shared.
- Before any release, review the actual bundled dependencies/assets, release source and notices, and if necessary GPLv3 §6 Installation Information requirements for User Products. Record unresolved licensing/branding concerns and block distribution until resolved. Never embed purchased audiobook files, unlicensed covers or secrets into a release/source bundle.

## Testing

- Add or update focused tests for changed behavior, especially domain logic, state reducers/view models, persistence, navigation, and bug
  fixes.
- Prefer lightweight in-memory fakes such as `MemoryFeatureFlag` and `MemoryDataStore` when available.
- For Compose view state tests, use Molecule plus Turbine:

  ```kotlin
  backgroundScope.launchMolecule(RecompositionMode.Immediate) {
    viewModel.viewState()
  }.test {
    awaitItem()
  }
  ```

- Run the narrowest meaningful test first. Broaden to `./gradlew voiceUnitTest` when touching shared behavior, cross-module contracts, or
  risky refactors.
- For changes to scanning/playback/persistence, cover affected formats, chapter transitions, resume state, interruptions and upgrade behavior as relevant; test failure modes as well as happy paths. Use a real target device or emulator for UI/media/storage behavior when the change warrants it. CI currently disables instrumentation; do not infer those tests passed from green unit checks.
- If tests cannot be run, state the concrete reason and the command that should be run. Treat critical data/security/licensing risks more conservatively than reversible minor UI changes; document remaining uncertainty rather than expanding every task into exhaustive testing. Never claim an unexecuted test passed.

## Done Criteria

- Relevant tests or build checks have passed, or the reason they were not run is explicit.
- The diff is scoped to the requested behavior and does not rewrite unrelated code.
- New public behavior is covered by tests or clearly justified if not.
- Review the diff for regressions, unrequested changes, privacy, licensing and leaked secrets. For user-facing changes, describe the outcome, actual checks run, unresolved limitations and any decisions made without explicit guidance.
- Instructions in this file stay accurate. Fix stale commands or misleading guidance when found.
