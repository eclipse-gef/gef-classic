/*******************************************************************************
 * Copyright (c) 2024 Patrick Ziegler and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Patrick Ziegler - initial API and implementation
 *******************************************************************************/

package org.eclipse.gef.ui.palette;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.widgets.Display;

import org.eclipse.draw2d.ColorProvider;
import org.eclipse.draw2d.FigureUtilities;

import org.eclipse.gef.GEFColorProvider;
import org.eclipse.gef.internal.ui.palette.editparts.PinFigure;

/**
 * Default colors used by the {@link PaletteViewer} which are used when painting
 * the palette figures. Clients may extend this class to define their own
 * colors. The color provider can be set via
 * {@link PaletteViewer#setColorProvider(PaletteColorProvider)}.
 *
 * <em>Important</em> This class is still work-in-progress and new methods might
 * be added in the future.
 *
 * @since 3.20
 */
public class PaletteColorProvider extends GEFColorProvider {
	private static final Color HOVER_COLOR_HICONTRAST = new Color(0, 128, 0);
	private static final Color SELECTED_COLOR_HICONTRAST = new Color(128, 0, 128);
	private final Map<Mix, Color> mixedColors = new HashMap<>();

	private record Mix(Color first, Color second, double weight) {
	}

	public static final PaletteColorProvider INSTANCE = new PaletteColorProvider();

	protected PaletteColorProvider() {
		// This class should never be instantiated directly but instead, the singleton
		// should be used. It may however be extended by clients to define their own
		// colors.
	}

	@Override
	public Color getListSelectedBackgroundColor() {
		Display display = Display.getCurrent();
		if (display == null) {
			display = Display.getDefault();
		}
		if (display.getHighContrast()) {
			return SELECTED_COLOR_HICONTRAST;
		}
		return systemColors().getListSelectedBackgroundColor();
	}

	@Override
	public Color getListHoverBackgroundColor() {
		Display display = Display.getCurrent();
		if (display == null) {
			display = Display.getDefault();
		}
		if (display.getHighContrast()) {
			return HOVER_COLOR_HICONTRAST;
		}
		return systemColors().getListHoverBackgroundColor();
	}

	@Override
	public Color getButton() {
		return systemColors().getButton();
	}

	@Override
	public Color getButtonDarker() {
		return systemColors().getButtonDarker();
	}

	@Override
	public Color getButtonDarkest() {
		return systemColors().getButtonDarkest();
	}

	@Override
	public Color getListBackground() {
		return systemColors().getListBackground();
	}

	@Override
	public Color getListForeground() {
		return systemColors().getListForeground();
	}

	@Override
	public Color getTitleForeground() {
		return getListBackground();
	}

	@Override
	public Color getTitleBackground() {
		return getButton();
	}

	/**
	 * @since 3.26
	 */
	public Color getToolbarEditPartBackground() {
		return getButton();
	}

	/**
	 * @since 3.26
	 */
	public Color getGroupEditPartBackground() {
		return getListBackground();
	}

	/**
	 * @since 3.26
	 */
	public Color getSliderPaletteEditPartBackground() {
		return getListBackground();
	}

	/**
	 * @since 3.26
	 */
	public Color getDrawerEditPartBackground() {
		return getListBackground();
	}

	/**
	 * Returns the mix of {@link #getButton()} with {@link #getButtonDarker()} with
	 * weight {@code weight}. This weight must be within the interval [0, 1].
	 *
	 * The mixed color is only calculated once and then cached. It is therefore
	 * recommended to only call this method with constants, to avoid rounding errors
	 * due to floating point arithmetic.
	 *
	 * @throws IllegalArgumentException if {@code weight} is outside the valid
	 *                                  range.
	 */
	public final Color getButtonDarker(double weight) {
		if (weight < 0 || weight > 1) {
			throw new IllegalArgumentException("The weight %f must be within [0, 1]".formatted(weight)); //$NON-NLS-1$
		}
		return mix(getButton(), getButtonDarker(), weight);
	}

	/**
	 * Returns the mix of {@link #getButton()} with {@link #getListBackground()}
	 * with weight {@code weight}. This weight must be within the interval [0, 1].
	 *
	 * The mixed color is only calculated once and then cached. It is therefore
	 * recommended to only call this method with constants, to avoid rounding errors
	 * due to floating point arithmetic.
	 *
	 * @throws IllegalArgumentException if {@code weight} is outside the valid
	 *                                  range.
	 * @since 3.21
	 */
	public final Color getListBackground(double weight) {
		if (weight < 0 || weight > 1) {
			throw new IllegalArgumentException("The weight %f must be within [0, 1]".formatted(weight)); //$NON-NLS-1$
		}
		return mix(getButton(), getListBackground(), weight);
	}

	/**
	 * Returns the foreground color of the {@link PinFigure} when the cursor is over
	 * the button.
	 */
	public final Color getHotspotColor() {
		return mix(getListBackground(), getButtonDarker(), 0.60);
	}

	private Color mix(Color first, Color second, double weight) {
		return mixedColors.computeIfAbsent(new Mix(first, second, weight),
				key -> FigureUtilities.mixColors(first, second, weight));
	}

	private static ColorProvider systemColors() {
		return ColorProvider.SystemColorFactory.getColorProvider();
	}
}
