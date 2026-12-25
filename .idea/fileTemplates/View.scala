#if ((${PACKAGE_NAME} && ${PACKAGE_NAME} != ""))package ${PACKAGE_NAME} #end

import com.raquo.laminar.api.L.*
import scala.scalajs.js.annotation.JSExportTopLevel

@JSExportTopLevel("${VIEW_NAME}View")
object ${VIEW_NAME}View extends View:

  override protected def content = div()
