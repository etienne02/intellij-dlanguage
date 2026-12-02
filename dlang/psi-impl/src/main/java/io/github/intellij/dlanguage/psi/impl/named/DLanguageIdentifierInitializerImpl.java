package io.github.intellij.dlanguage.psi.impl.named;

import com.intellij.icons.AllIcons;
import com.intellij.lang.ASTNode;
import com.intellij.navigation.ItemPresentation;
import com.intellij.navigation.ItemPresentationProviders;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.ResolveState;
import com.intellij.psi.scope.PsiScopeProcessor;
import com.intellij.psi.stubs.IStubElementType;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.ui.IconManager;
import com.intellij.ui.icons.RowIcon;
import io.github.intellij.dlanguage.documentation.psi.DlangDocComment;
import io.github.intellij.dlanguage.psi.*;
import io.github.intellij.dlanguage.psi.impl.DNamedStubbedPsiElementBase;
import io.github.intellij.dlanguage.psi.interfaces.DPsiCommentedElement;
import io.github.intellij.dlanguage.psi.named.DLanguageIdentifierInitializer;
import io.github.intellij.dlanguage.psi.types.DType;
import io.github.intellij.dlanguage.resolve.ScopeProcessorImpl;
import io.github.intellij.dlanguage.stubs.DLanguageIdentifierInitializerStub;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.util.List;

import static io.github.intellij.dlanguage.psi.ElementPresentationUtilKt.addVisibility;
import static io.github.intellij.dlanguage.psi.types.DTypesUtilKt.getDtypeWithSuffixes;


public class DLanguageIdentifierInitializerImpl extends
    DNamedStubbedPsiElementBase<DLanguageIdentifierInitializerStub> implements DLanguageIdentifierInitializer {
    public DLanguageIdentifierInitializerImpl(final ASTNode node) {
        super(node);
    }

    public DLanguageIdentifierInitializerImpl(@NotNull final DLanguageIdentifierInitializerStub stub, final IStubElementType nodeType) {
        super(stub, nodeType);
    }

    public void accept(@NotNull final DlangVisitor visitor) {
        visitor.visitDNamedElement(this);visitor.visitDeclarator(this);
    }

    public void accept(@NotNull final PsiElementVisitor visitor) {
        if (visitor instanceof DlangVisitor) accept((DlangVisitor) visitor);
        else super.accept(visitor);
    }

    @Nullable
    public PsiElement getIdentifier() {
        return findChildByType(DlangTypes.ID);
    }

    @Nullable
    public PsiElement getOP_EQ() {
        return findChildByType(DlangTypes.OP_EQ);
    }

    @Nullable
    public DLanguageTemplateParameters getTemplateParameters() {
        return PsiTreeUtil.getChildOfType(this, DLanguageTemplateParameters.class);
    }

    @Nullable
    public DLanguageInitializer getInitializer() {
        return PsiTreeUtil.getChildOfType(this, DLanguageInitializer.class);
    }

    @Nullable
    @Override
    public PsiElement getNameIdentifier() {
        return getIdentifier();
    }

    @Override
    public boolean processDeclarations(@NotNull final PsiScopeProcessor processor, @NotNull final ResolveState state, final PsiElement lastParent, @NotNull final PsiElement place) {
        return ScopeProcessorImpl.INSTANCE.processDeclarations(this,processor, state, lastParent, place);
    }

    @Override
    public ItemPresentation getPresentation() {
        return ItemPresentationProviders.getItemPresentation(this);
    }

    @Override
    public Icon getElementIcon(int flags) {
        IconManager iconManager = IconManager.getInstance();
        RowIcon baseIcon = iconManager.createLayeredIcon(this, getBaseIcon(), 0);
        return addVisibility(this, flags, baseIcon);
    }

    @Override
    protected @NotNull Icon getBaseIcon() {
        return AllIcons.Nodes.Variable;
    }

    @Override
    public boolean isVisibilitySupported() {
        return true;
    }

    @Override
    public List<DlangDocComment> getDocComments() {
        var parent = getParent();
        if (parent instanceof DPsiCommentedElement decl)
            return decl.getDocComments();
        return List.of();
    }

    @Override
    public @NotNull DType getDType() {
        var parent = getParent();
        var basicType = ((DLanguageSpecifiedVariableDeclaration) parent).getBasicType();
        assert basicType != null;
        var type = basicType.getDType();
        return getDtypeWithSuffixes(type, ((DLanguageSpecifiedVariableDeclaration) parent).getTypeSuffixs());
    }
}
