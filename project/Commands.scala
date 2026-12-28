import org.scalajs.sbtplugin.ScalaJSPlugin.autoImport.*
import sbt.{*, given}
import sbt.Keys.*
import sbtassembly.AssemblyPlugin.autoImport.*
import scala.language.implicitConversions

/** A collection of custom SBT commands. */
object Commands extends AutoPlugin:

  override def trigger = allRequirements

  override lazy val globalSettings = Seq(
    // sbt build : Compile all subprojects (without running anything).
    commands += Command.command("build")(state => "compile" :: state),

    // sbt dev : Run a development server (with hot reloading).
    commands += Command.command("dev")(state => "~server/reStart" :: state),

    // sbt prod : Run a production server.
    commands += Command.command("prod") { state =>
      val full   = optimised(state)
      val server = Subprojects.server / Compile / run
      Project.extract(full).runInputTask(server, "", full)
      state
    },

    // sbt assemble : Build a self-contained fat JAR at target/app.jar.
    commands += Command.command("assemble") { state =>
      val full = optimised(state)
      Project.extract(full).runTask(Subprojects.server / assembly, full)
      state
    },

    // sbt lint : Reformat all code according to project standards.
    commands += Command.command("lint")(state => "scalafmtRepo" :: state),

    // sbt lint-check : Check that all code is formatted according to project standards.
    commands +=
      Command.command("lint-check")(state => "scalafmtCheckRepo" :: state),
  )

  /**
    * The build in `state` with the client optimised, as it is for production
    * alone: the command given it runs its tasks and leaves `state` as it was.
    */
  private def optimised(state: State): State = Project
    .extract(state)
    .appendWithoutSession(
      Seq(Global / scalaJSStage := FullOptStage),
      state,
    )
