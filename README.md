<div align="center">
  <h1>🌐 Scala Website Template</h1>
  <p>A reusable template for full stack websites in Scala.</p>
</div>

<br><br>

> "Give me six hours to chop down a tree and I will spend the first four sharpening the axe." — Abraham Lincoln.

<br>

## ❗ Disclaimer

This template is opinionated, with many pre-made decisions about which tooling, code style, and workflow to use.
If you don't like that, don't use a template.

### Rationale

The primary goal of this template is to provide a starting point for people who want to build a full stack website in Scala,
but don't want to spend time setting up the build config and picking out libraries.
The reference point for decisions made herein are my own projects and preferences.

### Platform support

Furthermore, this template was originally tested on Windows 11, and CI builds and tests it on Ubuntu for every pull request and every push to `main`.
Other operating systems will likely work, but don't be surprised if platform-specific adjustments are necessary.
In case you find yourself having to make adjustments, please consider contributing those adjustments back to the template.

## 📋 What's included?

1. Everything from [Scala Website Config](https://github.com/SgtSwagrid/scala-website-config), including reasonable [Scalafmt](https://scalameta.org/scalafmt/) settings, CI pipelines for build integrity, and some IDE config.
2. A collection of common libraries that work well together (see [Dependencies](#-dependencies)).
3. Example build configuration and setup instructions. In particular, this demonstrates how to serve compiled Scala code to the client as a static JavaScript file.

## 🔨 How to use this template

### 1. Create your repository

Click '[**Use this template**](https://github.com/new?template_name=scala-website-template&template_owner=SgtSwagrid)' on GitHub, and follow the instructions to create a new repository for your website.
All files herein will be copied as-is.

### 2. Make it your own

- In [build.sbt](./build.sbt), set the `name`, `organization`, and `version` fields, rename the root project (`` `scala-website-template` ``) to match `name`, and replace `"Scala Website Template"` with your website's title.
- In [Subprojects.scala](./project/Subprojects.scala), set `projectRoot` to your base package. It also names the server's main class, so if you change it, rename the `package` of every source file to match.
- In [CoreService.scala](./server/src/main/scala/services/CoreService.scala), set the index page's `pageTitle`, which the browser shows in its tab.
- In [AGENTS.md](./AGENTS.md), complete the project overview ("This is a Scala website that provides ...").
- In this README, delete everything above the line below, and fill in the title, description, badge URLs and clone commands of what remains.

### 3. Add repository secrets

The workflows read these secrets, which can be added from the GitHub web interface by navigating as follows from your repository's page:

> **Settings → Secrets and variables → Actions**

- `GH_TOKEN` - a [personal access token](https://github.com/settings/personal-access-tokens) with read and write access to Contents, Pull requests, Administration, and Workflows in this repository. The Import Rulesets workflow uses it to apply [.github/rulesets](./.github/rulesets) and [.github/settings.json](./.github/settings.json) (its first run, before the secret exists, fails, so run it once from the **Actions** tab after adding it), and CI uses it so that a commit fixing the formatting starts CI again.
- `CLAUDE_CODE_OAUTH_TOKEN` (optional) - the output of `claude setup-token`, so that mentioning `@claude` in an issue or pull request starts [Claude Code](https://code.claude.com/docs/en/overview).
- The variables and secrets for automatic deployment (optional) are listed in [DEPLOYMENT.md](./docs/DEPLOYMENT.md).

### Done!

Thereafter, the template should work out-of-the-box, and you can start building your website immediately.
If you haven't already, you may also want to read the documentation on [Laminar](https://laminar.dev/).

## 👮‍♂️ License

The included MIT license should be considered only as part of the template, and is not binding.
This repository is hereby released to the public domain, to be used freely.
In particular, and contra [LICENSE.md](LICENSE.md), you may remove the license text from copies.

## 🤝 Contributing

[CONTRIBUTING.md](CONTRIBUTING.md) is also part of the template, and does not _necessarily_ apply to contributions to the template itself.
The most important thing to know is that many of the configuration files are automatically synced from [Scala Website Config](https://github.com/SgtSwagrid/scala-website-config) (and, through it, from [Scala Config](https://github.com/SgtSwagrid/scala-config)), and should be updated there rather than here.

## 👁️ See also

- Check out [Scala Library Template](https://github.com/SgtSwagrid/scala-library-template) for a similar template to quickly start a new Scala library.
- This project is configured by [Scala Website Config](https://github.com/SgtSwagrid/scala-website-config).

<br/><br/><br/><br/>
<h3 align="center">⬆️ Delete • Keep ⬇️</h3>
<br/><br/><br/><br/>

<div align="center">

  <h1>✨ My Website</h1>
  <p>A very cool website that does something great.</p>

  <!-- Update the following URLS to show live build status in your README. -->
  <span>
    <a href="https://github.com/SgtSwagrid/scala-website-template/actions/workflows/build-integrity.yml"><img src="https://github.com/SgtSwagrid/scala-website-template/actions/workflows/build-integrity.yml/badge.svg" alt="Build status" /></a>
    <a href="https://alecdorrington.com/scala-website-template"><img src="https://img.shields.io/badge/docs-latest-blue.svg" alt="Documentation" /></a>
  </span>

</div>

## 🚧 Requirements

In order to locally run or work on this project, you'll need to have the following installed:

- **[Scala 3](https://www.scala-lang.org/)*** - a [functional](https://en.wikipedia.org/wiki/Functional_programming) programming language on the [JVM](https://en.wikipedia.org/wiki/Java_virtual_machine).
- **[sbt](https://www.scala-sbt.org/)** - the preeminent build tool of the Scala ecosystem (configured in [build.sbt](./build.sbt)). Any recent installation will do, as it fetches the version that [build.properties](./project/build.properties) names.
- **[JDK 21](https://www.oracle.com/java/technologies/downloads/)** - a runtime environment for the JVM. This is the version CI builds and tests with, and so the one recommended.
- **[Git](https://git-scm.com/)** - for version control.
- **[Node.js](https://nodejs.org/)** - runs the tests of the *client*, which are compiled to JavaScript (only needed for `sbt test`).

*Installing Scala separately isn't strictly required, as the correct version (currently [3.10.1](https://www.scala-lang.org/download/3.10.1.html)) will be fetched by sbt in the build process.
However, it may still be helpful for testing.

## ⬇️ Installation

### Clone the repository
```bash
git clone https://github.com/SgtSwagrid/scala-website-template.git
cd scala-website-template
```

## 💻 Local development

The following commands are defined in [Commands.scala](./project/Commands.scala):

### Run a local development server
```bash
sbt dev
```
- Hot-reload is enabled by default, meaning the server and client will automatically restart when code changes are detected.
- The local website will be available at [localhost:8080](http://localhost:8080).

### Compile all subprojects
```bash
sbt build
```
- This is not necessary for running a development server, as builds are automatic.

### Format all code according to style rules
```bash
sbt lint
```
- If using IntelliJ, it is advised to instead enable [reformat-on-save](https://www.jetbrains.com/help/idea/reformat-and-rearrange-code.html#reformat-on-save).
- CI checks the formatting of every pull request too, and where it is off, commits a fix to the pull request's branch, which is then built in place of the unformatted code.
- Alternatively use `sbt lint-check` to check for violations _without_ automatically fixing them.

## 🚀 Deployment

Every push to `main` that passes CI is built into a Docker image and deployed to a server of your own, behind [Caddy](https://caddyserver.com/) for HTTPS.
See [DEPLOYMENT.md](./docs/DEPLOYMENT.md) to set one up. Until then, the workflow skips deployment.

## ⚙️ Environment variables

The following environment variables can be set to configure your local instance:

- `HOST` - the [address](https://en.wikipedia.org/wiki/Hostname) on which the development server listens for requests (default: `localhost`).
- `PORT` - the [port](https://en.wikipedia.org/wiki/Port_(computer_networking)) on which the development server listens for requests (default: `8080`).

## 🔑 Repository secrets

The workflows read the following GitHub [repository secret](https://docs.github.com/en/actions/how-tos/write-workflows/choose-what-workflows-do/use-secrets), which is not needed to run or work on the project locally:

- `GH_TOKEN` - a [personal access token (PAT)](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens) from GitHub, which CI and the Import Rulesets and Export Rulesets workflows use. Click [here](https://github.com/settings/personal-access-tokens) to create a new PAT (only allow access to this repository, with read and write access to Contents, Pull requests, Administration, and Workflows).

## 🛠️ Recommended tooling

While it isn't mandatory, use of the following tooling is advised:

- **[IntelliJ IDEA](https://www.jetbrains.com/idea/)** - the main IDE for Scala development.
- **[Claude Code](https://code.claude.com/docs/en/overview)** - an AI agent for automating tasks (optional).

Shared configuration for the above is checked into the repository for a seamless experience.

## 🏗️ Architecture

The codebase is partitioned into three subprojects, all written in [Scala](https://www.scala-lang.org/) but compiled in different ways.
Their build configurations can be found in [Subprojects.scala](./project/Subprojects.scala).

- **[server](./server)** - the backend, on the JVM.
- **[client](./client)** - the frontend, compiled to JavaScript and run in the browser.
- **[common](./common)** - code shared by the server and the client, compiled for both.

## 📋 Dependencies

The following open-source libraries are used. You do not need to install these manually, as they are managed by sbt.
Dependencies are defined in [Dependencies.scala](./project/Dependencies.scala).

- **[scalafmt](https://scalameta.org/scalafmt/)** - a code formatter to ensure a consistent style (configured by [.scalafmt.conf](./.scalafmt.conf)).
- **[Tapir 1.14](https://tapir.softwaremill.com/en/latest/)** - a layer to define and implement HTTP APIs.
- **[Netty](https://netty.io/)** - an asynchronous web server for the JVM (integrated with Tapir, among other [options](https://tapir.softwaremill.com/en/latest/server/overview.html)).
- **[Swagger](https://swagger.io/)** - a UI for exploring and testing server endpoints (integrated with Tapir, at [localhost:8080/docs](http://localhost:8080/docs) during development).
- **[Prometheus](https://prometheus.io/)** - for metrics and performance monitoring (integrated with Tapir, served at `/metrics`).
- **[asset-loader](https://github.com/SgtSwagrid/asset-loader)** - for serving static assets.
- **[Scala.js](https://www.scala-js.org/)** - the official Scala-to-JS transpiler.
- **[Laminar 17](https://laminar.dev/)** - a library for building reactive web-based user interfaces (and extended by [laminext](https://github.com/tulz-app/laminext)).
- **[Airstream](https://github.com/raquo/airstream)** - a [functional reactive programming](https://en.wikipedia.org/wiki/Functional_reactive_programming) library (required by Laminar).
- **[Circe](https://circe.io/circe/)** - automatic serialisation/deserialisation to/from [JSON](https://www.json.org/json-en.html) (for client-server communication).
- **[Cats](https://typelevel.org/cats/)** - provides abstractions for functional programming (alongside [Cats Effect 3](https://typelevel.org/cats-effect/) and others).

## 👁️ See also

- This website was made using [Scala Website Template](https://github.com/SgtSwagrid/scala-website-template).
