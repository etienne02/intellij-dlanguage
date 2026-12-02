package io.github.intellij.dlanguage.utils

fun getImportText(chain: IdentifierChain): String {
    chain.identifier?: return ""
    var text = chain.identifier!!.text
    if (chain.identifierChain != null)
        text = getImportText(chain.identifierChain!!) + "." + text
    return text
}

