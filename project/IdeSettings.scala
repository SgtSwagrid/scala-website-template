import sbt.*
import sbt.Keys.*
import sbtide.Keys.*

/** Configuration for IntelliJ via SBT. */
object IdeSettings extends AutoPlugin:

  override def trigger = allRequirements

  /** Setting key for defining an implicit IDE package prefix. */
  lazy val packagePrefix =
    settingKey[String]("For defining an implicit IDE package prefix.")

  override lazy val buildSettings = Seq(
    packagePrefix := "",

    // Exclude build output and other metadata from IDE indexing and project view.
    ideExcludedDirectories := {

      // Excluded in any subdirectory:
      val recursive = (baseDirectory.value ** "target").get()

      // Excluded at the root level only:
      val rootOnly = Seq(
        // Tools
        file(".metals"),
        file(".bsp"),
        file(".bloop"),
        file(".playwright-mcp"),
        file(".claude/worktrees"),

        // IDEs
        file(".idea"),
        file(".vscode"),
        file(".editorconfig"),

        // Git
        file(".gitignore"),
        file(".gitattributes"),
        file("LICENSE.md"),
      )

      recursive ++ rootOnly
    },
  )

  override lazy val projectSettings = Seq(
    // Apply package prefix to IDE settings for both main and test sources:
    idePackagePrefix := Some(packagePrefix.value).filter(_.nonEmpty),
    ideBasePackages  := Seq(packagePrefix.value).filter(_.nonEmpty),
  )

  override lazy val globalSettings = Seq(
    // Prevent a warning about unused setting keys:
    excludeLintKeys ++= Set(
      packagePrefix,
      idePackagePrefix,
      ideBasePackages,
      ideExcludedDirectories,
    ),
  )
