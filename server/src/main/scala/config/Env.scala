package com.alecdorrington.server
package config

import java.net.URI
import java.nio.file.{FileSystemNotFoundException, FileSystems, Path, Paths}
import java.util.Map as JavaMap

/**
  * The application environment, populated from JVM system properties and
  * environment variables alike.
  */
object Env:

  /** The name of the application. */
  val NAME: String = jvm("app.name").getOrElse("app")

  /** The version of the application. */
  val VERSION: String = jvm("app.version").getOrElse("unknown")

  /**
    * The root directory from which static assets are served, found on the
    * classpath, so that a packaged JAR needs nothing beside it.
    */
  val ASSETS_DIR: Path = Option(getClass.getResource("/assets"))
    .map(assets => located(assets.toURI))
    .getOrElse(sys.error("No `/assets` directory on the classpath."))

  /** Whether the server is running in development mode. */
  val DEV_MODE: Boolean = jvm("dev.mode")
    .flatMap(_.toBooleanOption)
    .getOrElse(false)

  /** The host the server binds to. */
  val HOST: String = env("HOST").getOrElse("localhost")

  /** The port the server listens on. */
  val PORT: Int = env("PORT").flatMap(_.toIntOption).getOrElse(8080)

  /**
    * Locates a classpath resource as a path, opening the file system of the JAR
    * holding it unless it is already open.
    */
  private def located(resource: URI): Path =
    try Paths.get(resource)
    catch
      case _: FileSystemNotFoundException =>
        FileSystems.newFileSystem(resource, JavaMap.of[String, Any]())
        Paths.get(resource)

  /**
    * Retrieves the value of a JVM system property, if it exists and is
    * non-empty.
    */
  private def jvm(name: String): Option[String] =
    Option(System.getProperty(name)).filter(_.nonEmpty)

  /**
    * Retrieves the value of an environment variable, if it exists and is
    * non-empty.
    */
  private def env(name: String): Option[String] = sys
    .env
    .get(name)
    .filter(_.nonEmpty)
