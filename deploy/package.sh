#!/usr/bin/env bash
set -euo pipefail

# =================================================================================================
# Packages the production server as target/app.jar: the fat JAR, which holds the static assets it
# serves, for the Dockerfile to copy into the image as it is. CI runs this on main, from the
# build it has just tested, so that the Deploy workflow need not build anything again.
#
# It asks an sbt server for the build, so run it where one is running to reuse what that server
# has built, or anywhere else to start one.
# =================================================================================================

sbt --client assemble
