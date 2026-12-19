/*******************************************************************************
 * Copyright (c) 2003, 2024 IBM Corporation and others.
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

import org.eclipse.jface.resource.JFaceResources;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.geometry.Rectangle;

/**
 * A tinted group between a fork bar, which carries its name, and a join bar.
 * The footer only reserves the space of the join bar and paints no text.
 *
 * @author hudsonr
 */
public class ParallelActivityFigure extends SubgraphFigure {

	private static final int JOIN_BAR = 8;

	public ParallelActivityFigure() {
		super(new BarLabel(true), new BarLabel(false));
	}

	@Override
	protected void paintFigure(Graphics g) {
		FlowColors colors = FlowColors.get();
		g.setAntialias(SWT.ON);
		Rectangle r = getBounds();
		g.setBackgroundColor(isHighlighted() ? colors.dropTarget() : colors.parallelFill());
		g.fillRoundRectangle(r, ARC, ARC);

		g.setBackgroundColor(colors.parallelAccent());
		int top = getHeader().getBounds().height;
		g.fillRoundRectangle(new Rectangle(r.x, r.y, r.width, top), ARC, ARC);
		g.fillRoundRectangle(new Rectangle(r.x + 10, r.bottom() - JOIN_BAR, r.width - 20, JOIN_BAR), JOIN_BAR,
				JOIN_BAR);
		paintOutline(g, r, colors.parallelBorder());
	}

	/** The name on the fork bar, or the invisible end on the join bar. */
	private static class BarLabel extends Label {

		private final boolean fork;

		BarLabel(boolean fork) {
			this.fork = fork;
			setBorder(new MarginBorder(5, 12, 5, 12));
			setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
		}

		@Override
		protected void paintFigure(Graphics graphics) {
			if (fork) {
				graphics.setForegroundColor(FlowColors.get().onAccent());
				super.paintFigure(graphics);
			}
		}
	}
}
