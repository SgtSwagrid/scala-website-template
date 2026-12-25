#if ((${PACKAGE_NAME} && ${PACKAGE_NAME} != ""))package ${PACKAGE_NAME} #end

import com.raquo.laminar.api.L.*
import com.raquo.laminar.nodes.ReactiveElement

class ${COMPONENT_NAME}Component:

  def content: ReactiveElement.Base = div()
