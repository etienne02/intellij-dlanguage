package io.github.intellij.dlanguage.psi.references

import com.intellij.codeInsight.completion.CompletionUtilCore
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiQualifiedReference
import com.intellij.psi.PsiReferenceBase
import com.intellij.psi.ResolveState
import com.intellij.util.IncorrectOperationException
import io.github.intellij.dlanguage.codeInsight.forEnumMember
import io.github.intellij.dlanguage.codeInsight.forFunction
import io.github.intellij.dlanguage.codeInsight.forVariable
import io.github.intellij.dlanguage.psi.impl.DElementFactory
import io.github.intellij.dlanguage.psi.interfaces.DNamedElement
import io.github.intellij.dlanguage.psi.interfaces.Expression
import io.github.intellij.dlanguage.psi.named.*
import io.github.intellij.dlanguage.psi.resolve.processor.GenericProcessor
import io.github.intellij.dlanguage.psi.scope.PsiScopesUtil
import io.github.intellij.dlanguage.psi.types.UserDefinedDType
import io.github.intellij.dlanguage.utils.ReferenceExpression

class GenericExpressionElementReference(element: ReferenceExpression,
                                        textRange: TextRange,
                                        private val qualifier: Expression?,
                                        private val referenceName: String
) : PsiReferenceBase<ReferenceExpression>(element, textRange), PsiQualifiedReference {

    override fun resolve(): PsiElement? {
        val processor = GenericProcessor(referenceName, myElement)
        if (isModuleScopeOperator(element)) {
            val containingFile = element.containingFile
            containingFile.processDeclarations(processor, ResolveState.initial(), containingFile, element)
        } else {
            PsiScopesUtil.resolveAndWalk(processor, this, null)
        }
        if (processor.getResult().size == 1) {
            return processor.getResult().first().element as DNamedElement
        }
        return null
    }

    fun isModuleScopeOperator(e: PsiElement): Boolean {
        return e is ReferenceExpression && e.oP_DOT != null && e.expression == null
    }

    override fun getQualifier(): PsiElement? = qualifier

    override fun getReferenceName(): String = referenceName

    @Throws(IncorrectOperationException::class)
    override fun handleElementRename(newElementName: String): PsiElement {
        if (myElement.identifier != null) {
            myElement.identifier!!.replace(
                DElementFactory.createDLanguageIdentifierFromText(
                    myElement.project,
                    newElementName
                )!!
            )
        } else if (myElement.templateInstance != null && myElement.templateInstance!!.identifier != null) {
            myElement.templateInstance!!.identifier!!.replace(
                DElementFactory.createDLanguageIdentifierFromText(
                    myElement.project,
                    newElementName
                )!!
            )
        } else {
            throw IncorrectOperationException()
        }
        return myElement
    }

    override fun getVariants(): Array<out LookupElement> {
        // Intellij adds this text before autocompletion, so always use the parent
        assert(element.identifier!!.text.endsWith(CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED)) { "got ${element.identifier?.text}" }
        // TODO add more complete logic (with visibility filtering to display only accessible results)
        val result = mutableListOf<LookupElement>()
        if (qualifier?.dType is UserDefinedDType) {
            when (val resolved = (qualifier.dType as UserDefinedDType).resolve()) {
                is DLanguageClassDeclaration -> {
                    result += resolved.allFunctions.mapNotNull { forFunction(it) }
                    result += resolved.allFields.mapNotNull { forVariable(it) }
                }
                is DLanguageInterfaceDeclaration -> {
                    result += resolved.allFunctions.mapNotNull { forFunction(it) }.toTypedArray()
                }
                is DLanguageUnionDeclaration -> {
                    result += resolved.functions.mapNotNull { forFunction(it) }
                    result += resolved.fields.mapNotNull { forVariable(it) }
                }
                is DLanguageStructDeclaration -> {
                    result += resolved.functions.mapNotNull { forFunction(it) }
                    result += resolved.fields.mapNotNull { forVariable(it) }
                }

                is DLanguageEnumDeclaration -> {
                    result += resolved.fields.mapNotNull { forEnumMember(it) }.toTypedArray()
                }
            }
        }
        else {
            // TODO local variables & global varialbes & methods
        }
        // TODO add UFCS variants
        return result.toTypedArray()
    }
}
