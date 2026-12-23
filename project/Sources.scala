import sbt.*
import sbt.Keys.*
import sbt.internal.util.MessageOnlyException
import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin
import sbtunidoc.ScalaUnidocPlugin.autoImport.*

/**
  * Dependencies on other repositories of mine, built from their source at a
  * given commit rather than taken from a published artefact, so that a change
  * to one can be used by the next without releasing a version.
  *
  * A project depends on a project of another repository's build by reference,
  * {{{
  * .dependsOn(Sources.project("SgtSwagrid/megalingual", V.megalingual, "megalingualJS"))
  * }}}
  * and sbt clones the repository at that commit and builds what is needed of it
  * with the project's own build. The commit is written where the versions of
  * the build's other dependencies are, and always in full, never as a branch or
  * a tag, which could come to name another.
  *
  * Every build names the commits of its own dependencies, and nothing overrides
  * them. Where two builds loaded together depend on one repository, both must
  * name the same commit of it: sbt otherwise refuses to load them, for their
  * overlapping output directories. So the commit of a repository which a
  * dependency also depends on is moved in the dependency first.
  *
  * A repository is built from a directory instead wherever the system property
  * `sources.<owner>/<name>` names one, whichever build depends on it, as
  * `sbt -Dsources.SgtSwagrid/megalingual=../megalingual` to try out changes to
  * a checkout before they are pushed.
  *
  * A library published while it depends on another by reference depends, as
  * published, on the version which that commit builds, so a release is refused
  * unless each such commit is that of a release itself.
  */
object Sources extends AutoPlugin:

  override def trigger = allRequirements

  /**
    * The project `id` of the build of `repository`, given as `owner/name` on
    * GitHub, at the given commit.
    */
  def project
    (
      repository: String,
      commit: String,
      id: String,
    )
    : ProjectRef = ProjectRef(build(repository, commit), id)

  /**
    * The build of `repository` at the given commit, or the directory which the
    * system property `sources.<repository>` names in its place.
    */
  def build(repository: String, commit: String): URI =
    sys.props.get(s"sources.$repository") match
      case Some(directory) => file(directory).getCanonicalFile.toURI
      case None            => uri(s"https://github.com/$repository.git#$commit")

  override lazy val projectSettings = Seq(makePom := Def.uncached {
    val module     = described(projectID.value)
    val unreleased = projectDependencies.value.filterNot(released)
    if released(projectID.value) && unreleased.nonEmpty then
      val found = unreleased.map(described).mkString(", ")
      throw MessageOnlyException(
        s"$module cannot be released, as it depends on what is no release: " +
          s"$found. Build each from the commit of a release.",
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
