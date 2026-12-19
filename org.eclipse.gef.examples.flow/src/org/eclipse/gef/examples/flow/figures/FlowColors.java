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
package org.eclipse.gef.examples.flow.figures;

import org.eclipse.swt.graphics.Color;

import org.eclipse.ui.PlatformUI;

import org.eclipse.draw2d.colors.HSL;

/**
 * The colors of the Flow diagram. The diagram background is a theme color that
 * the dark theme overrides, and its lightness selects the light or the dark
 * variant of the other colors.
 */
public final class FlowColors {

	private static final String BACKGROUND = "org.eclipse.gef.examples.flow.background"; //$NON-NLS-1$

	private static final FlowColors LIGHT = new FlowColors(false);
	private static final FlowColors DARK = new FlowColors(true);

	private final boolean dark;
	private final Color text;
	private final Color mutedText;
	private final Color nodeFill;
	private final Color nodeBorder;
	private final Color shadow;
	private final Color selection;
	private final Color sequenceFill;
	private final Color sequenceBorder;
	private final Color sequenceAccent;
	private final Color parallelFill;
	private final Color parallelBorder;
	private final Color parallelAccent;
	private final Color onAccent;
	private final Color connection;
	private final Color dropTarget;

	private FlowColors(boolean dark) {
		this.dark = dark;
		text = pick(0x1F2328, 0xDFE1E5);
		mutedText = pick(0x6E7781, 0x92969F);
		nodeFill = pick(0xFFFFFF, 0x2B2D30);
		nodeBorder = pick(0xD0D7DE, 0x43454A);
		shadow = pick(0x8C959F, 0x000000);
		selection = pick(0x3574F0, 0x548AF7);
		sequenceFill = pick(0xF2F6FF, 0x23293A);
		sequenceBorder = pick(0xBFD1F7, 0x34446B);
		sequenceAccent = pick(0x2F6BE0, 0x3A6FDB);
		parallelFill = pick(0xEFF8F2, 0x1F2A24);
		parallelBorder = pick(0xB4DCC1, 0x2F5A3D);
		parallelAccent = pick(0x1A7F37, 0x238636);
		onAccent = pick(0xFFFFFF, 0xFFFFFF);
		connection = pick(0x7D8590, 0x6F737A);
		dropTarget = pick(0xDCE7FD, 0x2A3A5C);
	}

	/** Returns the colors for the active theme. */
	public static FlowColors get() {
		Color background = background();
		return background != null && HSL.fromColor(background).isDark() ? DARK : LIGHT;
	}

	/**
	 * Returns the diagram background of the active theme, or {@code null} without
	 * a running workbench.
	 */
	public static Color background() {
		if (!PlatformUI.isWorkbenchRunning()) {
			return null;
		}
		return PlatformUI.getWorkbench().getThemeManager().getCurrentTheme().getColorRegistry().get(BACKGROUND);
	}

	private Color pick(int light, int dark) {
		int rgb = this.dark ? dark : light;
		return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
	}

	/** The opacity of the innermost ring of the activity shadows, from 0 to 255. */
	public int shadowAlpha() {
		return dark ? 70 : 35;
	}

	public Color text() {
		return text;
	}

	public Color mutedText() {
		return mutedText;
	}

	public Color nodeFill() {
		return nodeFill;
	}

	public Color nodeBorder() {
		return nodeBorder;
	}

	public Color shadow() {
		return shadow;
	}

	public Color selection() {
		return selection;
	}

	public Color sequenceFill() {
		return sequenceFill;
	}

	public Color sequenceBorder() {
		return sequenceBorder;
	}

	public Color sequenceAccent() {
		return sequenceAccent;
	}

	public Color parallelFill() {
		return parallelFill;
	}

	public Color parallelBorder() {
		return parallelBorder;
	}

	public Color parallelAccent() {
		return parallelAccent;
	}

	public Color onAccent() {
		return onAccent;
	}

	public Color connection() {
		return connection;
	}

	public Color dropTarget() {
		return dropTarget;
	}
}
