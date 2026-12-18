/*******************************************************************************
 * Copyright (c) 2026 Lars Vogel and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Lars Vogel - initial API and implementation
 *******************************************************************************/
package org.eclipse.gef.examples.shapes.parts;

import org.eclipse.swt.graphics.Color;

import org.eclipse.ui.PlatformUI;

/** The colors of this example as defined by the current workbench theme. */
final class ThemeColors {

	private static final String PREFIX = "org.eclipse.gef.examples.shapes."; //$NON-NLS-1$

	private ThemeColors() {
	}

	static Color get(String name) {
		return PlatformUI.getWorkbench().getThemeManager().getCurrentTheme().getColorRegistry().get(PREFIX + name);
	}
}
