import sbt.*
import sbt.Keys.*

/** External library dependencies. */
object Dependencies:

  /** The version to use for each dependency. */
  object V:

    val tapir           = "1.14.5"
    val slf4j           = "2.0.20"
    val logback         = "1.6.10"
    val fs2             = "3.16.0"
    val scalajs         = "2.8.1"
    val laminar         = "17.0.0"
    val laminext        = "0.17.0"
    val circe           = "0.14.17"
    val cats            = "2.13.0"
    val catsEffect      = "3.7.1"
    val catsMtl         = "1.7.0"
    val catsCollections = "0.9.10"
    val munit           = "1.0.3"
    val munitCatsEffect = "2.2.1"

    // My own libraries, each built from source at this commit of its repository
    // (see `Sources`).
    val assetLoader = "738259ebd64386452f4c6efcf041aa36ddbcd243"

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
    "com.softwaremill.sttp.tapir" %% "tapir-sttp-client4"       % V.tapir,
    "com.softwaremill.sttp.tapir" %% "tapir-prometheus-metrics" % V.tapir,
    "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui-bundle"  % V.tapir,
    "com.softwaremill.sttp.tapir" %% "tapir-sttp-stub-server"   % V.tapir % Test,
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
  lazy val fs2 = libraryDependencies ++= Seq(
    "co.fs2" %% "fs2-core" % V.fs2,
    "co.fs2" %% "fs2-io"   % V.fs2,
  )

  /** Library dependencies associated with Scala.js, for JS interop. */
  lazy val scalajs = libraryDependencies ++=
    Seq("org.scala-js" %% "scalajs-dom" % V.scalajs)

  /** Library dependencies associated with Laminar, for client-side rendering. */
  lazy val laminar = libraryDependencies ++= Seq(
    "com.raquo"   %% "laminar"         % V.laminar,
    "com.raquo"   %% "airstream"       % V.laminar,
    "io.laminext" %% "core"            % V.laminext,
    "io.laminext" %% "fetch"           % V.laminext,
    "io.laminext" %% "fetch-circe"     % V.laminext,
    "io.laminext" %% "websocket"       % V.laminext,
    "io.laminext" %% "websocket-circe" % V.laminext,
  )

  /** Library dependencies associated with Circe, for JSON parsing. */
  lazy val circe = libraryDependencies ++= Seq(
    "io.circe" %% "circe-core"    % V.circe,
    "io.circe" %% "circe-generic" % V.circe,
    "io.circe" %% "circe-parser"  % V.circe,
  )

  /** Library dependencies associated with cats, for FP abstractions. */
  lazy val cats = libraryDependencies ++= Seq(
    "org.typelevel" %% "cats-kernel"           % V.cats,
    "org.typelevel" %% "cats-core"             % V.cats,
    "org.typelevel" %% "algebra"               % V.cats,
    "org.typelevel" %% "cats-effect"           % V.catsEffect,
    "org.typelevel" %% "cats-mtl"              % V.catsMtl,
    "org.typelevel" %% "cats-collections-core" % V.catsCollections,
  )

  /** Library dependencies for testing with MUnit and Cats Effect. */
  lazy val munitCatsEffect = libraryDependencies ++=
    Seq("org.typelevel" %% "munit-cats-effect" % V.munitCatsEffect % Test)
