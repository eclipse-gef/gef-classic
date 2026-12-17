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

package org.eclipse.gef.examples.theming.figures;

import org.eclipse.swt.graphics.Color;

import org.eclipse.draw2d.ColorProvider;

/** The current system colors, and mixes of them, so that the figures follow a theme switch when they repaint. */
final class Colors {

	private Colors() {
	}

	static Color background() {
		return ColorProvider.SystemColorFactory.getColorProvider().getListBackground();
	}

	static Color foreground() {
		return ColorProvider.SystemColorFactory.getColorProvider().getListForeground();
	}

	/** Returns the color that lies the given fraction of the way from the first color to the second. */
	static Color blend(Color from, Color to, double fraction) {
		return new Color(mix(from.getRed(), to.getRed(), fraction), mix(from.getGreen(), to.getGreen(), fraction),
				mix(from.getBlue(), to.getBlue(), fraction));
	}

	private static int mix(int from, int to, double fraction) {
		return (int) Math.round(from + (to - from) * fraction);
	}
}
