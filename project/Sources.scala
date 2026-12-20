import java.util.Properties
import sbt.*
import sbt.Keys.*
import sbt.internal.util.MessageOnlyException
import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin
import sbtunidoc.ScalaUnidocPlugin.autoImport.*
import scala.sys.process.Process

/**
  * Dependencies on other repositories of mine, built from their source at a
  * pinned commit rather than taken from a published artefact, so that a change
  * to one can be used by the next without releasing a version.
  *
  * A project depends on a project of another repository's build by reference,
  * `.dependsOn(Sources.project("SgtSwagrid/megalingual", "megalingualJS"))`,
  * and sbt clones the repository at the pinned commit and builds what is needed
  * of it with the project's own build.
  *
  * The commits are pinned in `project/sources.properties`, a line each:
  * {{{
  * SgtSwagrid/megalingual = 4f0c1d2e3b4a59687766554433221100ffeeddcc
  * }}}
  * Only the file of the build which sbt was started in is read, and it pins
  * every repository built from source: its own, and those which the builds it
  * includes depend on in turn, whose own files are not read. So each repository
  * is built at one commit, however many depend on it. A commit is always given
  * in full, never as a branch or a tag, which could come to name another.
  *
  * A repository may be pinned to a directory instead, relative to the build, as
  * `SgtSwagrid/megalingual = file:../megalingual` to try out changes to a
  * checkout beside this one before they are pushed.
  *
  * `sbt bumpSources` pins every repository to the newest commit of its default
  * branch.
  *
  * A library published while it depends on another by reference depends, as
  * published, on the version which the pinned commit builds, so a release is
  * refused unless each such commit is that of a release itself.
  */
object Sources extends AutoPlugin:

  override def trigger = allRequirements

  /** The file which pins each repository, in the build's `project` directory. */
  private val pinned = "sources.properties"

  /** The prefix of a pin to a directory rather than to a commit. */
  private val directory = "file:"

  private val commit = "[0-9a-f]{40}".r

  lazy val bumpSources = taskKey[Unit](
    "Pins every repository built from source to the newest commit of its default branch.",
  )

  /**
    * The project `id` of the build of `repository`, given as `owner/name` on
    * GitHub, at the commit it is pinned to.
    */
  def project(repository: String, id: String): ProjectRef =
    ProjectRef(build(repository), id)

  /** The build of `repository`, at the commit or directory it is pinned to. */
  def build(repository: String): URI =
    Option(pins.getProperty(repository)).map(_.trim) match
      case Some(path) if path.startsWith(directory) =>
        (base / path.stripPrefix(directory)).getCanonicalFile.toURI
      case Some(pin) if commit.matches(pin) => remote(repository, pin)
      case Some(pin)                        => throw MessageOnlyException(
          s"$repository is pinned to '$pin' in $pinFile, which is neither " +
            s"a full commit id nor a directory ('$directory...').",
        )
      case None => throw MessageOnlyException(
          s"$repository is built from source, but $pinFile pins it to no " +
            s"commit. Add a line '$repository = <commit>'.",
        )

  /**
    * The base of the build which sbt was started in, which is the working
    * directory, whichever build this is compiled for.
    */
  private def base: File = file(sys.props("user.dir"))

  private def pinFile: File = base / "project" / pinned

  private def pins: Properties =
    val properties = Properties()
    if pinFile.exists then IO.load(properties, pinFile)
    properties

  private def remote(repository: String, pin: String): URI =
    uri(s"https://github.com/$repository.git#$pin")

  /** The newest commit of the default branch of `repository`. */
  private def newest(repository: String): String = Process(Seq(
    "git",
    "ls-remote",
    remote(repository, "").toString.stripSuffix("#"),
    "HEAD",
  )).!!.takeWhile(!_.isWhitespace)

  override lazy val buildSettings = Seq(bumpSources := Def.uncached {
    val log = streams.value.log
    if !pinFile.exists then log.info(s"$pinFile pins no repositories.")
    else
      val lines = IO
        .readLines(pinFile)
        .map: line =>
          line.split("=", 2).map(_.trim) match
            case Array(repository, pin) if commit.matches(pin) =>
              val found = newest(repository)
              if found != pin then log.info(s"$repository: $pin -> $found")
              s"$repository = $found"
            case _ => line
      IO.writeLines(pinFile, lines)
      log.info(s"Reload the build to use the commits now in $pinFile.")
  })

  override lazy val projectSettings = Seq(makePom := Def.uncached {
    val module     = described(projectID.value)
    val unreleased = projectDependencies.value.filterNot(released)
    if released(projectID.value) && unreleased.nonEmpty then
      val found = unreleased.map(described).mkString(", ")
      throw MessageOnlyException(
        s"$module cannot be released, as it depends on what is no release: " +
          s"$found. Pin each in $pinFile to the commit of a release.",
      )
    makePom.value
  })

  /** Whether the version of `module` is a release, built at its tag. */
  private def released(module: ModuleID): Boolean =
    !module.revision.contains("+") && !module.revision.endsWith("-SNAPSHOT")

  private def described(module: ModuleID): String =
    s"${ module.name } ${ module.revision }"

/**
  * Keeps the builds included by reference from elsewhere out of a build's
  * Scaladoc, which would otherwise document every project of every one of them.
  * A build kept beneath this one's own directory is still documented, and a
  * project which chooses what it documents itself is unaffected.
  */
object SourcesUnidoc extends AutoPlugin:

  override def requires = ScalaUnidocPlugin

  override def trigger = allRequirements

  override lazy val projectSettings = Seq(
    ScalaUnidoc / unidoc / unidocProjectFilter := {
      val base = (ThisBuild / baseDirectory).value.getCanonicalFile.toPath
      val own  = loadedBuild
        .value
        .allProjectRefs
        .map(_._1)
        .filter: project =>
          project.build.getScheme == "file" &&
          IO.toFile(project.build).getCanonicalFile.toPath.startsWith(base)
      inProjects(own*)
    },
  )
