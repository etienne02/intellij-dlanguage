package io.github.intellij.dlanguage.psi.interfaces;

import com.intellij.psi.PsiElement;
import io.github.intellij.dlanguage.utils.DPsiTreeUtil;

import java.util.List;

public interface DeclarationsHolder extends PsiElement {

    default List<Declaration> getDeclarations() {
        return DPsiTreeUtil.INSTANCE.getChildrenDeclarations(this);
    }
}
