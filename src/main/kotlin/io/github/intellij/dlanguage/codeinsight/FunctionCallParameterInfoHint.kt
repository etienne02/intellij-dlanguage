package io.github.intellij.dlanguage.codeinsight

import com.intellij.lang.parameterInfo.*
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil.findChildrenOfType
import com.intellij.psi.util.PsiTreeUtil.getParentOfType
import io.github.intellij.dlanguage.psi.DLanguageFunctionCallExpression
import io.github.intellij.dlanguage.psi.DLanguagePostfixExpression
import io.github.intellij.dlanguage.psi.DLanguageReferenceExpression
import io.github.intellij.dlanguage.psi.interfaces.TemplateParameter
import io.github.intellij.dlanguage.psi.named.DLanguageFunctionDeclaration
import io.github.intellij.dlanguage.utils.*

private fun removeParentheses(parameterText: String): String {
    var text = parameterText
    if (text.first() == '(')
        text = text.drop(1)
    if (text.last() == ')')
        text = text.dropLast(1)
    return text
}


class FunctionCallParameterInfoHint : ParameterInfoHandler<Parameters, Parameter> {
    override fun updateParameterInfo(parameterOwner: Parameters, context: UpdateParameterInfoContext) {
    }

    override fun showParameterInfo(functionCallExpression: Parameters, context: CreateParameterInfoContext) {
        val reference = (functionCallExpression.expression as? DLanguageReferenceExpression)?.reference ?: return
        val definitions = listOf(reference.resolve()) // TODO multi resolve
        // The following code may not clear.
        // Struct construction can be syntactically identical to function calling.
        // In the special case of struct construction we want too find parameters
        // from struct constructors.
        context.itemsToShow = definitions.flatMap { declaration: PsiElement? ->
            when (declaration) {
                is StructDeclaration -> {
                    val structConstructors =
                        declaration.structBody?.declarations.orEmpty().filterIsInstance<Constructor>()
                    val finalValue =
                        structConstructors.map { Pair(it.templateParameters, it.parameters) }.toMutableList()
                    finalValue.add(Pair(null, null))
                    finalValue
                }

                is FunctionDeclaration -> {
                    listOf(Pair(declaration.templateParameters, declaration.parameters))
                }

                else
                    -> emptyList()
            }
        }.toTypedArray()
        context.showHint(functionCallExpression, 0, this)
    }

    override fun updateUI(p: Parameters, context: ParameterInfoUIContext) {
        // TODO display context only for the scope (template parameter if we are in template parameter
        // and parameter if we are in parameter
        // Need change in parsing
        val text = if (p.first != null) {
            p.first!!.text.plus(" ! ") + p.second.text
        } else if (p.second.parameters.isNotEmpty()) {
            removeParentheses(p.second.text)
        } else {
            "<no parameters>"
        }
        context.setupRawUIComponentPresentation(text)
    }

    override fun findElementForUpdatingParameterInfo(context: UpdateParameterInfoContext): FunctionCallExpression? {
        return ParameterInfoUtils.findParentOfType(context.file, context.offset, DLanguageFunctionCallExpression::class.java)
    }

    override fun findElementForParameterInfo(context: CreateParameterInfoContext): FunctionCallExpression? {
        val element = ParameterInfoUtils.findParentOfType(
            context.file,
            context.offset,
            DLanguageFunctionCallExpression::class.java
        ) ?: return null

        val resolved = element.expression?.reference?.resolve()?: return null
        if (resolved !is DLanguageFunctionDeclaration) {
            return null
        }
        val templateParameters = resolved.templateParameters
        val parameters = resolved.parameters
        context.itemsToShow = arrayOf(Pair(templateParameters, parameters))
        return element
    }
}

class FunctionCallTemplateParameterInfoHint : ParameterInfoHandler<TemplateParameters, TemplateParameter> {
    override fun updateParameterInfo(parameterOwner: FunctionCallExpression, context: UpdateParameterInfoContext) {
    }

    override fun showParameterInfo(functionCallExpression: FunctionCallExpression, context: CreateParameterInfoContext) {
        val reference = (functionCallExpression.expression as? DLanguageReferenceExpression)?.reference?: return
        val definitions = listOf(reference.resolve()) // TODO multi resolve
        // The following code may not clear.
        // Struct construction can be syntactically identical to function calling.
        // In the special case of struct construction we want too find parameters
        // from struct constructors.
        context.itemsToShow = definitions.flatMap { declaration: PsiElement? ->
            when (declaration) {
                is StructDeclaration -> {
                    val structConstructors =
                        declaration.structBody?.declarations.orEmpty().filterIsInstance<Constructor>()
                    val finalValue = structConstructors.map { Pair(it.templateParameters, it.parameters) }.toMutableList()
                    finalValue.add(Pair(null, null))
                    finalValue
                }
                is FunctionDeclaration -> {
                    listOf(Pair(declaration.templateParameters, declaration.parameters))
                }
                else
                    -> emptyList()
            }
        }.toTypedArray()
        context.showHint(functionCallExpression, 0, this)
    }

    override fun updateUI(p: Pair<TemplateParameters?, Parameters>, context: ParameterInfoUIContext) {
        // TODO display context only for the scope (template parameter if we are in template parameter
        // and parameter if we are in parameter
        // Need change in parsing
        val text = if (p.first != null) {
            p.first!!.text.plus(" ! ") + p.second.text
        } else if (p.second.parameters.isNotEmpty()) {
            removeParentheses(p.second.text)
        } else {
            "<no parameters>"
        }
        context.setupRawUIComponentPresentation(text)
    }

    override fun findElementForUpdatingParameterInfo(context: UpdateParameterInfoContext): FunctionCallExpression? {
        return ParameterInfoUtils.findParentOfType(context.file, context.offset, DLanguageFunctionCallExpression::class.java)
    }

    override fun findElementForParameterInfo(context: CreateParameterInfoContext): FunctionCallExpression? {
        val element = ParameterInfoUtils.findParentOfType(
            context.file,
            context.offset,
            DLanguageFunctionCallExpression::class.java
        ) ?: return null

        val resolved = element.expression?.reference?.resolve()?: return null
        if (resolved !is DLanguageFunctionDeclaration) {
            return null
        }
        val templateParameters = resolved.templateParameters
        val parameters = resolved.parameters
        context.itemsToShow = arrayOf(Pair(templateParameters, parameters))
        return element
    }
}


class PostfixExpressionParameterInfoHint : ParameterInfoHandler<DLanguagePostfixExpression, Pair<TemplateParameters?, Parameters>> {
    override fun updateParameterInfo(parameterOwner: DLanguagePostfixExpression, context: UpdateParameterInfoContext) {
    }

    override fun showParameterInfo(postfixExpression: DLanguagePostfixExpression, context: CreateParameterInfoContext) {
        val reference = postfixExpression.reference?: return
        val resolved = reference.resolve()
        if (resolved !is ClassDeclaration || resolved !is StructDeclaration) {
            return
        }
        val constructors = resolved.structBody?.declarations.orEmpty().filterIsInstance<Constructor>()
        context.itemsToShow = constructors.flatMap { findChildrenOfType(it, Parameters::class.java) }.filterNotNull().toTypedArray()
        context.showHint(postfixExpression, 0, this)
    }

    override fun updateUI(p: Pair<TemplateParameters?, Parameters>, context: ParameterInfoUIContext) {
        // TODO same as for Functions
        val text = if (p.first != null) {
            p.first!!.text.plus(" ! ") + p.second.text
        } else if (p.second.parameters.isNotEmpty()) {
            removeParentheses(p.second.text)
        } else {
            "<no parameters>"
        }
        context.setupRawUIComponentPresentation(text)
    }

    override fun findElementForUpdatingParameterInfo(context: UpdateParameterInfoContext): DLanguagePostfixExpression? {
        return ParameterInfoUtils.findParentOfType(context.file, context.offset, DLanguagePostfixExpression::class.java)
    }

    override fun findElementForParameterInfo(context: CreateParameterInfoContext): DLanguagePostfixExpression? {
        val element = ParameterInfoUtils.findParentOfType(
            context.file,
            context.offset,
            DLanguagePostfixExpression::class.java
        ) ?: return null

        val resolved = element.expression?.reference?.resolve()?: return null
        if (resolved !is DLanguageFunctionDeclaration) {
            return null
        }
        val templateParameters = resolved.templateParameters
        val parameters = resolved.parameters
        context.itemsToShow = arrayOf(Pair(templateParameters, parameters))
        return element
    }
}

class ConstructorParameterInfo : ParameterInfoHandler<NewExpression, Parameters> {
    override fun updateParameterInfo(parameterOwner: NewExpression, context: UpdateParameterInfoContext) {

    }

    override fun showParameterInfo(newExpression: NewExpression, context: CreateParameterInfoContext) {
        val reference = newExpression.type?.basicType?.qualifiedIdentifier?.reference ?: return
        val resolved = reference.resolve()
        if (resolved !is ClassDeclaration || resolved !is StructDeclaration) {
            return
        }
        val constructors = resolved.structBody?.declarations.orEmpty().filterIsInstance<Constructor>()
        context.itemsToShow = constructors.flatMap { findChildrenOfType(it, Parameters::class.java) }.filterNotNull().toTypedArray()
        context.showHint(newExpression, 0, this)
    }

    override fun updateUI(p: Parameters, context: ParameterInfoUIContext) {
        context.setupRawUIComponentPresentation(removeParentheses(p.text))
    }

    override fun findElementForUpdatingParameterInfo(context: UpdateParameterInfoContext): NewExpression? {
        return findNewExpressionFromCursor(context)
    }

    override fun findElementForParameterInfo(context: CreateParameterInfoContext): NewExpression? {
        return findNewExpressionFromCursor(context)
    }

    private fun findNewExpressionFromCursor(context: ParameterInfoContext): NewExpression? {
        val listStart = context.offset
        val file = context.file
        val element = file.findElementAt(listStart)
        val newExpression = getParentOfType(element, NewExpression::class.java)
        return newExpression
    }
}


class TemplateParameterInfo : ParameterInfoHandler<TemplateInstance, TemplateParameters> {
    override fun updateParameterInfo(parameterOwner: TemplateInstance, context: UpdateParameterInfoContext) {

    }

    override fun showParameterInfo(templateExpression: TemplateInstance, context: CreateParameterInfoContext) {
        val reference = templateExpression.reference ?: return
        val resolved = reference.resolve()
        if (resolved !is TemplateDeclaration) {
            return
        }
        context.itemsToShow = arrayOf(resolved.templateParameters)

        context.showHint(templateExpression, 0, this)
    }

    override fun updateUI(p: TemplateParameters, context: ParameterInfoUIContext) {
        context.setupRawUIComponentPresentation(removeParentheses(p.text))
    }

    override fun findElementForUpdatingParameterInfo(context: UpdateParameterInfoContext): TemplateInstance? {
        return findTemplateInstanceFromCursor(context)
    }

    override fun findElementForParameterInfo(context: CreateParameterInfoContext): TemplateInstance? {
        return findTemplateInstanceFromCursor(context)
    }

    private fun findTemplateInstanceFromCursor(context: ParameterInfoContext): TemplateInstance? {
        val listStart = context.offset
        val file = context.file
        val element = file.findElementAt(listStart)
        val newExpression = getParentOfType(element, TemplateInstance::class.java)
        return newExpression
    }
}
