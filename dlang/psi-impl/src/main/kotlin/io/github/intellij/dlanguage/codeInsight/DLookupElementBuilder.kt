package io.github.intellij.dlanguage.codeInsight

import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.openapi.util.Iconable
import io.github.intellij.dlanguage.psi.interfaces.VariableDeclaration
import io.github.intellij.dlanguage.psi.named.DLanguageFunctionDeclaration
import io.github.intellij.dlanguage.psi.types.DType
import io.github.intellij.dlanguage.utils.EnumMember

fun forFunction(function: DLanguageFunctionDeclaration): LookupElementBuilder {
    val builder = LookupElementBuilder.create(function, function.name!!)
        .withIcon(function.getIcon(Iconable.ICON_FLAG_VISIBILITY))
        .withPresentableText(function.name!!)
        .withTailText(functionParameters(function))
        .withTypeText(forType(function.returnDType))
    return builder
}

fun forVariable(variable: VariableDeclaration): LookupElementBuilder {
    val builder = LookupElementBuilder.create(variable, variable.name!!)
        .withIcon(variable.getIcon(Iconable.ICON_FLAG_VISIBILITY))
        .withPresentableText(variable.name!!)
        .withTypeText(forType(variable.dType))
    return builder
}


fun forEnumMember(variable: EnumMember): LookupElementBuilder {
    val builder = LookupElementBuilder.create(variable, variable.name!!)
        .withIcon(variable.getIcon(Iconable.ICON_FLAG_VISIBILITY))
        .withPresentableText(variable.name!!)
        .withTypeText(forType(variable.dType))
    return builder
}

private fun functionParameters(function: DLanguageFunctionDeclaration): String {
    val buffer = StringBuffer()
    buffer.append("(")
    function.parameters?.parameters?.forEachIndexed { index, parameter ->
        if (index != 0)
            buffer.append(", ")
        val type = parameter.type?.dType
        if (type != null)
            buffer.append(forType(type))
        if (parameter.name != null) {
            buffer.append(" ")
            buffer.append(parameter.name)
        }
    }
    buffer.append(")")
    return buffer.toString()
}

private fun forType(type: DType): String {
    return type.presentableName()
}
