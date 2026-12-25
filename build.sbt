import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin
import scala.language.implicitConversions

ThisBuild / name         := "project-name"
ThisBuild / organization := "com.alecdorrington"
ThisBuild / version      := "0.1.1-SNAPSHOT"

lazy val server = Subprojects.server
lazy val client = Subprojects.client
lazy val common = Subprojects.common

lazy val `scala-website-template`: Project = project
  .in(file("."))
  .enablePlugins(ScalaUnidocPlugin)
  .aggregate(
    server,
    client,
    Subprojects.commonJvm,
    Subprojects.commonJs,
  )
  .settings(
    Compile / run / skip := true,
    run                  := (server / Compile / run).evaluated,
    // sbt already names the project to Scaladoc, after its artifact, so that
    // name is replaced: an option given twice is warned of.
    ScalaUnidoc / unidoc / scalacOptions ~= { options =>
      val (before, after) = options.span(_ != "-project")
      before ++ Seq("-project", "Scala Website Template") ++ after.drop(2)
    },
  )
