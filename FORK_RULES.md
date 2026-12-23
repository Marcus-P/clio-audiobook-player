# Fork rules — Marcus-P/clio-audiobook-player

These owner instructions apply only to work in this fork. The immediate upstream is
[mryx007/clio-audiobook-player](https://github.com/mryx007/clio-audiobook-player),
itself derived from Voice. Upstream's unmodified [AGENTS.md](AGENTS.md) is the
canonical repository contract. Read it and the referenced architecture and other
upstream contribution instructions before making changes. These fork rules do not
replace, relax, or prescribe changes to upstream rules.

## Collaboration and contribution

- Respect upstream architecture, code style, naming, formatting, build and setup
  instructions, testing practices, existing functionality, and maintainer decisions.
  Add only the requested functionality and preserve existing behavior. Prefer existing
  patterns and module boundaries; do not refactor or change unrelated code.
- Make the review diff as small and understandable as possible. Separate personal
  preferences, fork coordination documents, CI, packaging, branding and release
  changes from upstream contributions. Do not send this file or the fork-only
  instruction loader to upstream.
- Keep upstream's AGENTS.md and other contributor instructions byte-for-byte unchanged.
  If they appear stale or improvements could facilitate collaboration, offer a separate,
  respectful suggestion to the maintainer only after owner approval. Do not impose
  policies or modify the maintainer's rules as part of a feature.
- Work on focused branches in the fork. For an upstream candidate, start from the
  actual upstream base, include only necessary feature code, tests, and attributable
  dependency notices, and inspect both the net diff and commit history against upstream.
  Do not open an upstream PR or issue, merge, rewrite history, publish a release or
  change signing/application identity without the owner's explicit approval.
- The owner decides product scope and significant architecture, storage, permissions,
  networking, dependencies with material risk, licensing and release choices. Handle
  routine implementation autonomously within the approved scope. Explain options and
  consequences when approval is required; do not enlarge scope unasked.
- Distinguish facts, assumptions, proposed changes, implemented changes and completed
  verification. Communicate with the owner in German and use upstream conventions
  for source code, shared technical documentation and commit messages.
- If the task grows disproportionately, stabilize the requested work and record
  optional follow-ups for the owner's decision. Do not silently add requirements.

## Local product preferences

- Keep core playback free and usable offline without an account, license purchase,
  subscription or online service. Prefer the existing free flavor for local tests.
- Preserve playback state, chapters, covers, bookmarks, settings and file organization;
  cover existing supported formats and avoid data loss. Preserve existing optional
  functions; do not remove or alter analytics, networking, cover fetching, or other
  inherited features without approval. No new unnecessary permissions or transmission
  of personal data. Keep small-screen accessibility and German/English localization.
- For agent/local Gradle invocations, avoid transmitting build scans (`--no-scan`).
  Do not alter upstream CI or development procedures to impose this local preference.
- For shared changes and upstream proposals, run relevant full builds, unit tests,
  lint and behavior/regression checks, including real device or emulator checks where
  meaningful. If unavailable, explicitly document the blocker and keep the contribution
  in draft; do not claim readiness or submit upstream without the owner's approval.
  Keep fixtures synthetic or clearly licensed, never purchased audiobooks or covers.

## Licenses, names and distribution

- Clio currently uses GNU GPLv3; retain the exact upstream license text, attribution,
  author notices and disclaimers. Check the actual license and contribution terms
  for each project and dependency; do not assume public repositories are unrestricted.
- New code must be compatible with the project's license. Before introducing or
  distributing third-party code, libraries, dependencies, fonts, assets, snippets,
  sample PDFs or generated material, inspect the exact version, its actual license
  and provenance, transitive components, bundled resources and applicable notices.
  Retain the required original copyright and license texts. If rights or compatibility
  are uncertain, pause that addition/publication and consult the owner.
- Treat copyright, patents, trademarks, trade names, logos, reserved font names,
  branding and wording as separate questions. Use neutral descriptive feature names,
  not third-party branded names or imitations of proprietary interfaces. Refer to
  actual upstream or third-party names only for accurate attribution and description.
  Do not imply endorsement or claim authorship or rights not verified. Do not copy
  proprietary code, assets, texts or visual designs.
- For any modified binary distribution, verify the applicable GPLv3 notices and
  Corresponding Source obligations (including build scripts and the exact source
  revision); identify modifications and provide source by an applicable license
  mechanism. Check separately any branding, signing, packaging and installation
  information obligations. Retain all third-party notices, including separate licenses
  for bundled resources. Do not distribute or submit an upstream contribution while
  material legal, security or technical uncertainties remain unresolved.
- Do not publish APKs, tags, releases or upstream submissions without the owner's
  approval. No new public product name, logo, package ID or signing key without
  separate approval and appropriate rights review.
