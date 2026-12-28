# AGENTS.md

This file provides guidance to [Claude Code](https://claude.com/product/claude-code) when working with code in this repository.
It is not intended for human eyes.

### Maintenance

You (robot or human) have standing permission to update this file without asking.
Add important patterns, gotchas, or context that would help future sessions.
Keep it concise and actionable.

## Project overview

This is a Scala website that provides ...

### Dependencies built from source

Asset Loader, my own library, is not taken from Maven Central but built from source, by reference
(`Dependencies.assetLoader` and `assetLoaderTapir`, each a `ProjectRef` the server `dependsOn`), at
the commit `Dependencies.V.assetLoader` gives: sbt clones it at that commit and builds it with this
build (`project/Sources.scala`, synced from Scala Config). `sbt
-Dsources.SgtSwagrid/asset-loader=../asset-loader` builds a checkout instead. Another library of
mine is added the same way, its commit beside the versions in `V`; where two builds loaded together
depend on one repository, both must name the same commit of it, or sbt refuses to load them
(`Overlapping output directories`). Third-party dependencies stay on Maven Central.

### Deployment

See [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md). After CI passes on `main`, `.github/workflows/deploy.yml`
packs what CI packaged (`deploy/package.sh`) into the image of `deploy/Dockerfile`, pushes it to GHCR and runs
`deploy/compose.yml` (the app alone, behind the server's shared Caddy front door) over SSH on the
server named by the `HOSTNAME` variable; it deploys nothing while `HOSTNAME` is unset, and pull
requests touching packaging only build and try the image. Its other settings are the `DEPLOY_USER`,
`DOMAIN`, `KNOWN_HOSTS` and `MEM_LIMIT` variables and the `DEPLOY_SSH_KEY` secret. The fat JAR
contains its assets, which the server reads from `/assets` on the classpath (`Env.assetsDir`), in
development too, so `app.jar` runs with nothing beside it. They are resources of the server
(`Assets.copyAllTask`), so they are there however it is run, its tests included: with the client
optimised for `sbt prod` and `assemble`, and otherwise unoptimised, beside its sources.
The shared `deploy/Dockerfile` and `deploy/package.sh` still copy the
server's `resource_managed/main/assets` beside the JAR and pass `-Dassets.dir`, neither of which
this server reads. Serve the site from a host of its own, never a sub-path, as every URL is
absolute. Anything the server reads from its environment is supplied through the `ENVIRONMENT`
secret, never baked into the image.

## Instructions

### Compilation and Diagnostics

- When the user asks for help with a compilation or type error, start by running `sbt compile` to see the error for yourself.
  If there are many errors, making it unclear which one the user is referring to, ask them to clarify, and then focus only on that issue.

#### Testing

- After making code changes, always run `sbt compile` to verify that issues are fixed and no new ones are introduced.
- Repeatedly retry upon failure until the build succeeds. If you are unsure how to fix an issue, ask for help or refer to existing code for examples.
- Before trying to fix an error, make sure you first understand it fully.
- You should never report that a feature is complete without testing it first.
- The tests of the client, and of whatever else is compiled to JavaScript, run in a Node.js that sbt downloads from nodejs.org the first time they are run (`project/ManagedNode.scala`, synced from Scala Config), and keeps beside its own cache.
  The `node` on the `PATH` is never used, so none need be installed, but that first run needs the network.

### Code Style

- You must read the [Code Style Guidelines](docs/STYLE_GUIDE.md).

### Pull Requests

When asked to publish the code changes, your task is to open one or more pull requests (PRs) to merge the changes into `main` on GitHub:

- Use `git` to check what has changed as compared to the `main` branch on `origin`.
- If the changes are thematically linked, they can be published as a single PR.
- Otherwise, you'll need to divide the changes into multiple PRs using your own judgement.
- Each PR should have a singular focus, shouldn't break anything, and should be able to be merged independently.
- Ensure that all code is staged, committed and pushed. Ensure no new files are left uncommitted, and no debug code is left in the codebase.
- When creating a PR, ensure that the title and description are clear, informative, and comprehensive.
- All feature/bugfix/etc branch names should be formatted as "feature_<short description>" or "fix_<short description>" or similar.
- All PR titles should be formatted as "[<scope>] <Short summary>", e.g. "[renderer] Fixed colour inversion bug."
- Use the `gh` CLI to do the above.
