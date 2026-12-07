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

package org.eclipse.gef.internal;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import org.eclipse.swt.widgets.Control;

import org.eclipse.gef.EditPartViewer;

/**
 * Tells the registered viewers about theme changes by setting
 * {@link #THEME_PROPERTY}, so that they don't depend on the workbench.
 */
public final class ThemeService {

	/** The viewer property holding the current theme. */
	public static final String THEME_PROPERTY = "org.eclipse.gef.theme"; //$NON-NLS-1$

	private static final Set<EditPartViewer> VIEWERS = new CopyOnWriteArraySet<>();

	private ThemeService() {
	}

	public static void register(EditPartViewer viewer) {
		VIEWERS.add(viewer);
	}

	public static void unregister(EditPartViewer viewer) {
		VIEWERS.remove(viewer);
	}

	/**
	 * Sets the given theme on all registered viewers.
	 */
	public static void themeChanged(Object theme) {
		for (EditPartViewer viewer : VIEWERS) {
			Control control = viewer.getControl();
			if (control != null && !control.isDisposed()) {
				// the theme engine applies the stylesheets of the new theme after the event
				control.getDisplay().asyncExec(() -> {
					if (!control.isDisposed()) {
						viewer.setProperty(THEME_PROPERTY, theme);
					}
				});
			}
		}
	}
}
