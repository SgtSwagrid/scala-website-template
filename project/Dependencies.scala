import sbt.*
import sbt.Keys.*

/**
  * External library dependencies. Some are used by none of the code here: they
  * are what a site started from this template is expected to want.
  */
object Dependencies:

  /** The version to use for each dependency. */
  object V:

    val tapir           = "1.14.5"
    val slf4j           = "2.0.20"
    val logback         = "1.6.10"
    val fs2             = "3.16.0"
    val scalajs         = "2.8.1"
    val laminar         = "17.2.1"
    val circe           = "0.14.17"
    val cats            = "2.13.0"
    val catsEffect      = "3.7.1"
    val munitCatsEffect = "2.2.1"

    // My own libraries, each built from source at this commit of its repository
    // (see `Sources`).
    val assetLoader = "44ed234588e6ed1639794dfdc6ac78f2929fdf49"

  /**
    * Core Tapir dependencies for defining API endpoints. Cross-compiled for
    * both JVM and Scala.js; safe to use in the common cross-project.
    */
  lazy val tapirCommon = libraryDependencies ++= Seq(
    "com.softwaremill.sttp.tapir" %% "tapir-core"       % V.tapir,
    "com.softwaremill.sttp.tapir" %% "tapir-json-circe" % V.tapir,
  )

  /**
    * Server-side Tapir dependencies that require JVM capabilities. Must not be
    * added to the common cross-project as they have no Scala.js artifacts.
    */
  lazy val tapirServer = libraryDependencies ++= Seq(
    "com.softwaremill.sttp.tapir" %% "tapir-netty-server-cats"  % V.tapir,
    "com.softwaremill.sttp.tapir" %% "tapir-prometheus-metrics" % V.tapir,
    "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui-bundle"  % V.tapir,
    // For testing endpoints without starting a server:
    "com.softwaremill.sttp.tapir" %% "tapir-sttp-stub-server" % V.tapir % Test,
  )

  /**
    * Asset Loader, for serving static assets. It is my own library, so it is
    * built from source, at the commit given in `V`.
    */
  lazy val assetLoader: ProjectRef = Sources.project(
    "SgtSwagrid/asset-loader",
    V.assetLoader,
    "asset-loader",
  )

  /** Asset Loader's endpoints for Tapir. */
  lazy val assetLoaderTapir: ProjectRef = Sources.project(
    "SgtSwagrid/asset-loader",
    V.assetLoader,
    "asset-loader-tapir",
  )

  /** Library dependencies for logging. */
  lazy val logging = libraryDependencies ++= Seq(
    "org.slf4j"      % "slf4j-api"       % V.slf4j,
    "ch.qos.logback" % "logback-classic" % V.logback,
  )

  /** Library dependencies associated with FS2, for stream processing. */
  lazy val fs2 = libraryDependencies ++= Seq("co.fs2" %% "fs2-core" % V.fs2)

  /** Library dependencies associated with Scala.js, for JS interop. */
  lazy val scalajs = libraryDependencies ++=
    Seq("org.scala-js" %% "scalajs-dom" % V.scalajs)

  /** Library dependencies associated with Laminar, for client-side rendering. */
  lazy val laminar = libraryDependencies ++= Seq(
    "com.raquo" %% "laminar"   % V.laminar,
    "com.raquo" %% "airstream" % V.laminar,
  )

  /** Library dependencies associated with Circe, for JSON parsing. */
  lazy val circe = libraryDependencies ++= Seq(
    "io.circe" %% "circe-core"    % V.circe,
    "io.circe" %% "circe-generic" % V.circe,
    "io.circe" %% "circe-parser"  % V.circe,
  )

  /** Library dependencies associated with cats, for FP abstractions. */
  lazy val cats = libraryDependencies ++= Seq(
    "org.typelevel" %% "cats-kernel" % V.cats,
    "org.typelevel" %% "cats-core"   % V.cats,
    "org.typelevel" %% "cats-effect" % V.catsEffect,
  )

  /** Library dependencies for testing with MUnit and Cats Effect. */
  lazy val munitCatsEffect = libraryDependencies ++=
    Seq("org.typelevel" %% "munit-cats-effect" % V.munitCatsEffect % Test)
