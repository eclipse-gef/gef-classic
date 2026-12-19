/*******************************************************************************
 * Copyright (c) 2003, 2010 IBM Corporation and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 *******************************************************************************/
package org.eclipse.gef.examples.flow.figures;

import org.eclipse.swt.SWT;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.backgrounds.shadows.RectangleDropShadowBorder;
import org.eclipse.draw2d.geometry.Insets;
import org.eclipse.draw2d.geometry.Rectangle;

/**
 * A rounded card for SimpleActivities. Selection is shown by an accent outline,
 * primary selection by an additional halo.
 *
 * @author Daniel Lee
 */
public class SimpleActivityLabel extends Label implements SelectableFigure {

	/** The space around the card for the shadow and the focus halo. */
	public static final int HALO = 5;
	private static final int ARC = 12;
	private static final int FOCUS_RING = 3;
	private static final int FOCUS_ALPHA = 70;

	private final RectangleDropShadowBorder shadow = new RectangleDropShadowBorder(ARC);
	private boolean selected;
	private boolean hasFocus;

	public SimpleActivityLabel() {
		setBorder(new MarginBorder(HALO + 7, HALO + 10, HALO + 7, HALO + 14));
		// the shadow surrounds the card and stays inside the bounds, so that it is repainted on moves
		shadow.setInsets(new Insets(HALO));
		shadow.setHaloSize(2);
		shadow.setDropShadowSize(HALO - 1);
		setIconTextGap(8);
		setLabelAlignment(PositionConstants.LEFT);
	}

	@Override
	protected void paintFigure(Graphics graphics) {
		FlowColors colors = FlowColors.get();
		graphics.setAntialias(SWT.ON);
		Rectangle card = getBounds().getShrinked(HALO, HALO);

		if (hasFocus) {
			graphics.setAlpha(FOCUS_ALPHA);
			graphics.setBackgroundColor(colors.selection());
			graphics.fillRoundRectangle(card.getExpanded(FOCUS_RING, FOCUS_RING), ARC + 2 * FOCUS_RING,
					ARC + 2 * FOCUS_RING);
		} else {
			shadow.setShadowColor(colors.shadow());
			shadow.setShadowAlpha(colors.shadowAlpha());
			shadow.paintBackground(this, graphics, NO_INSETS);
		}
		graphics.setAlpha(255);
		graphics.setBackgroundColor(colors.nodeFill());
		graphics.fillRoundRectangle(card, ARC, ARC);

		if (selected) {
			graphics.setLineWidth(2);
			graphics.setForegroundColor(colors.selection());
			graphics.drawRoundRectangle(card.getShrinked(1, 1).resize(1, 1), ARC - 2, ARC - 2);
		} else {
			graphics.setLineWidth(1);
			graphics.setForegroundColor(colors.nodeBorder());
			graphics.drawRoundRectangle(card.getResized(-1, -1), ARC, ARC);
		}

		graphics.setForegroundColor(colors.text());
		super.paintFigure(graphics);
	}

	@Override
	public void setSelected(boolean b) {
		selected = b;
		repaint();
	}

	@Override
	public void setFocus(boolean b) {
		hasFocus = b;
		repaint();
	}
}
