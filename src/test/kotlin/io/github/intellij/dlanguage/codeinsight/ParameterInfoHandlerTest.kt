package io.github.intellij.dlanguage.codeinsight

import io.github.intellij.dlanguage.utils.FunctionCallExpression
import io.github.intellij.dlanguage.utils.Parameters
import io.github.intellij.dlanguage.utils.TemplateParameters
import org.junit.Test

class ParameterInfoHandlerTest : ParameterInfoTestCase<FunctionCallExpression, Pair<TemplateParameters?, Parameters>>(FunctionCallParameterInfoHint()) {

    @Test
    fun `test function no args`() = checkByText("""
        void foo() {}
        void main() { foo(<caret>); }
    """.trimIndent(),"<no parameters>", 0)

    @Test
    fun `test function no args with caret before arguments`() = checkByText("""
        void foo() {}
        void main() { foo<caret>(); }
    """.trimIndent(),"<no parameters>", -1)

    @Test
    fun `test function one argument`() = checkByText("""
        void foo(int i) {}
        void main() { foo(<caret>); }
    """.trimIndent(), "int i", 0)

    @Test
    fun `test struct initializer call`() = checkByText("""
        struct A { int i; }
        void main() { A(<caret>); }
    """.trimIndent(), "int i", 0)
}
