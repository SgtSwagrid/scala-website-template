import org.scalajs.jsenv.nodejs.NodeJSEnv
import org.scalajs.sbtplugin.ScalaJSPlugin
import org.scalajs.sbtplugin.ScalaJSPlugin.autoImport.*
import sbt.*

/**
  * Runs whatever a Scala.js project compiles to JavaScript, as `test` and `run`
  * do, with the Node.js that [[ManagedNode]] downloads, rather than with one on
  * the `PATH`, so that nobody need install one.
  */
object ManagedNodeEnv extends AutoPlugin:

  override def requires = ScalaJSPlugin

  override def trigger = allRequirements

  override lazy val projectSettings = Seq(jsEnv := Def.uncached {
    val node = ManagedNode.nodeExecutable.value.getAbsolutePath
    NodeJSEnv(NodeJSEnv.Config().withExecutable(node))
  })
