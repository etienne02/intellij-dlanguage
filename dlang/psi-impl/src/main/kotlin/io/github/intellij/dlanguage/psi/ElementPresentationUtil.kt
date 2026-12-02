package io.github.intellij.dlanguage.psi

import com.intellij.icons.AllIcons
import com.intellij.openapi.util.Iconable
import com.intellij.ui.icons.RowIcon
import com.intellij.util.BitUtil
import io.github.intellij.dlanguage.psi.interfaces.DNamedElement
import io.github.intellij.dlanguage.resolve.processors.parameters.DAttributesFinder
import javax.swing.Icon


fun addVisibility(element: DNamedElement, flags: Int, baseIcon: RowIcon): Icon {
    if (BitUtil.isSet(flags, Iconable.ICON_FLAG_VISIBILITY)) {
            // TODO properly support for visibility
            val visibilityIcon = when (element.visibility()) {
                DAttributesFinder.Visibility.PUBLIC -> AllIcons.Nodes.Public
                DAttributesFinder.Visibility.PRIVATE -> AllIcons.Nodes.Private
                DAttributesFinder.Visibility.PROTECTED -> AllIcons.Nodes.Protected
                DAttributesFinder.Visibility.LOCAL, null -> null
            };

            if (visibilityIcon != null)
                   baseIcon.setIcon(visibilityIcon, 1);
        }
    return baseIcon;
}
