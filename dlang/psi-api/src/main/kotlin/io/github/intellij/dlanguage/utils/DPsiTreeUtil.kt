package io.github.intellij.dlanguage.utils

import com.intellij.lang.ASTNode
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.SmartList
import io.github.intellij.dlanguage.psi.DLanguageTemplateMixin
import io.github.intellij.dlanguage.psi.interfaces.DNamedElement
import io.github.intellij.dlanguage.psi.interfaces.Declaration
import io.github.intellij.dlanguage.psi.interfaces.DeclarationsHolder
import io.github.intellij.dlanguage.psi.named.DLanguageClassDeclaration
import io.github.intellij.dlanguage.psi.named.DLanguageStructDeclaration
import io.github.intellij.dlanguage.psi.named.DLanguageTemplateDeclaration
import io.github.intellij.dlanguage.psi.named.DLanguageUnionDeclaration
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Unmodifiable

/**
 * General util class. Provides methods for finding named nodes in the Psi tree.
 */
object DPsiTreeUtil {
    /**
     * Tells whether a node is a definition node based on its context.
     */
    fun definitionNode(node: ASTNode): Boolean {
        val element = node.psi
        return element is Declaration
    }

    @JvmStatic
    fun isNotNullOrEmpty(str: String?): Boolean {
        return (str != null && !str.isEmpty())
    }


    @JvmStatic
    fun isDunitTestFile(psiFile: PsiFile?): Boolean {
        val cds = PsiTreeUtil.findChildrenOfType(psiFile, DLanguageClassDeclaration::class.java)
        for (cd in cds) {
            // if a class contains the UnitTest mixin assume its a valid d-unit test class
            val tmis = PsiTreeUtil.findChildrenOfType(cd, DLanguageTemplateMixin::class.java)
            for (tmi in tmis) {
                if (tmi.text.contains("UnitTest")) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * @param namedElement constructor, or method contained within a class or struct
     * @return the class or struct containing this constructor/method. returns null if not found
     */
    @JvmStatic
    fun getParentClassOrStructOrTemplateOrInterfaceOrUnion(namedElement: PsiElement?): DNamedElement? {
        return PsiTreeUtil.getParentOfType(
            namedElement,
            DLanguageClassDeclaration::class.java,
            DLanguageStructDeclaration::class.java,
            DLanguageTemplateDeclaration::class.java,
            DLanguageUnionDeclaration::class.java
        )
    }

    fun getPrevSiblingOfType(
        child: ASTNode?,
        type: IElementType?
    ): ASTNode? {
        if (child == null) return null
        if (child.elementType === type) {
            return child.treePrev
        }
        return getPrevSiblingOfType(child.treePrev, type)
    }

    fun getPrevSiblingOfType(
        child: ASTNode?,
        type: IElementType,
        excluded: HashSet<IElementType?>?
    ): ASTNode? {
        if (child == null) return null
        if (child.elementType === type) {
            return child
        }
        if (excluded != null && excluded.contains(child.elementType)) {
            return null
        }
        return getPrevSiblingOfType(child.treePrev, type, excluded)
    }


    fun getChildrenDeclarations(element: PsiElement?): @Unmodifiable @NotNull List<Declaration> {
        var element = element?.firstChild
        var result: MutableList<Declaration>? = null
        while (element != null) {
            if (element is Declaration) {
                if (result == null)
                    result = SmartList<Declaration>()
                result.add(element)
            }
            else if (element is DeclarationsHolder) {
                if (result == null)
                    result = SmartList<Declaration>()
                result.addAll(element.declarations)
            }
            element = element.nextSibling
        }
        return result?: listOf()
    }

    /**
     * D file names should be composed of the ASCII characters lower case letters, digits or _ and should also not be a Keyword.
     * @param name a filename to check
     * @return true if filename
     */
    @JvmStatic
    fun isValidDlangFileName(name: String): Boolean {
        return name.matches("[a-zA-Z_0-9]+(\\.di|\\.d)?".toRegex())
    }
}

