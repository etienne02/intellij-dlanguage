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
import io.github.intellij.dlanguage.psi.DLanguageInitializer;
import io.github.intellij.dlanguage.psi.DLanguageTemplateParameters;
import io.github.intellij.dlanguage.psi.DlangTypes;
import io.github.intellij.dlanguage.psi.DlangVisitor;
import io.github.intellij.dlanguage.psi.impl.DNamedStubbedPsiElementBase;
import io.github.intellij.dlanguage.psi.interfaces.DPsiCommentedElement;
import io.github.intellij.dlanguage.psi.named.DLanguageAutoAssignment;
import io.github.intellij.dlanguage.psi.types.DType;
import io.github.intellij.dlanguage.psi.types.DUnknownType;
import io.github.intellij.dlanguage.resolve.ScopeProcessorImpl;
import io.github.intellij.dlanguage.stubs.DLanguageAutoAssignmentStub;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.util.List;

import static io.github.intellij.dlanguage.psi.ElementPresentationUtilKt.addVisibility;

public class DLanguageAutoAssignmentImpl extends
    DNamedStubbedPsiElementBase<DLanguageAutoAssignmentStub> implements DLanguageAutoAssignment {

    public DLanguageAutoAssignmentImpl(final DLanguageAutoAssignmentStub stub, final IStubElementType type) {
        super(stub, type);
    }

    public DLanguageAutoAssignmentImpl(final ASTNode node) {
        super(node);
    }

    public void accept(@NotNull final DlangVisitor visitor) {
        visitor.visitDNamedElement(this);
        visitor.visitAutoDeclarationPart(this);
    }

    public void accept(@NotNull final PsiElementVisitor visitor) {
        if (visitor instanceof DlangVisitor) accept((DlangVisitor) visitor);
        else super.accept(visitor);
    }

    @Override
    @Nullable
    public PsiElement getIdentifier() {
        return findChildByType(DlangTypes.ID);
    }

    @Override
    @Nullable
    public DLanguageInitializer getInitializer() {
        return PsiTreeUtil.getChildOfType(this, DLanguageInitializer.class);
    }

    @Override
    @Nullable
    public DLanguageTemplateParameters getTemplateParameters() {
        return PsiTreeUtil.getChildOfType(this, DLanguageTemplateParameters.class);
    }

    @Nullable
    @Override
    public PsiElement getOP_EQ() {
        return findChildByType(DlangTypes.OP_EQ);
    }

    @Nullable
    public PsiElement getNameIdentifier() {
        return getIdentifier();
    }

    public boolean processDeclarations(@NotNull final PsiScopeProcessor processor, @NotNull final ResolveState state, final PsiElement lastParent, @NotNull final PsiElement place) {
        return ScopeProcessorImpl.INSTANCE.processDeclarations(this, processor, state, lastParent, place);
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

    @NotNull
    public DType getDType() {
        var initializer = getInitializer();
        // add get type of initializer ?
        if (initializer != null) {
            var expr = initializer.getExpression();
            if (expr != null) {
                var type = expr.getDType();
                return type == null ? new DUnknownType() : type;
            }

        }
        return new DUnknownType();
    }

}
