package io.github.intellij.dlanguage.psi.ext

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import io.github.intellij.dlanguage.psi.DLanguageTypeofExpression
import io.github.intellij.dlanguage.psi.types.DType
import io.github.intellij.dlanguage.psi.types.DUnknownType

abstract class DLanguageTypeofExpressionImplMixin(node: ASTNode) : ASTWrapperPsiElement(node),
    DLanguageTypeofExpression {
    override fun getDType(): DType? {
        if (kW_RETURN != null) {
            return DUnknownType() // TODO need to return the type of the enclosing function
        }
        // TODO deal with ValueSeq (need to return a TypeSeq)
        // TODO deal with @property function calls
        // see the special cases
        return expression?.dType?: DUnknownType()
    }
}
