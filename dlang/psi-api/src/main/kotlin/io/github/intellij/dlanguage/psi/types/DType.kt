package io.github.intellij.dlanguage.psi.types

interface DType {
    fun presentableName(): String = this.toString()
}
