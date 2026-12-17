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

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.geometry.Rectangle;

/**
 * A tinted group whose name and end sit as pills on its top and bottom edge.
 *
 * @author hudsonr
 */
public class SequentialActivityFigure extends SubgraphFigure {

	private static final MarginBorder MARGIN_BORDER = new MarginBorder(0, 8, 0, 8);

	public SequentialActivityFigure() {
		super(new StartTag(""), new EndTag("")); //$NON-NLS-1$ //$NON-NLS-2$
		setBorder(MARGIN_BORDER);
	}

	@Override
	protected void paintFigure(Graphics graphics) {
		FlowColors colors = FlowColors.get();
		graphics.setAntialias(SWT.ON);
		Rectangle r = getBounds();
		int top = getHeader().getBounds().height / 2;
		int bottom = getFooter().getBounds().height / 2;
		Rectangle body = new Rectangle(r.x, r.y + top, r.width, r.height - top - bottom);
		graphics.setBackgroundColor(isHighlighted() ? colors.dropTarget() : colors.sequenceFill());
		graphics.fillRoundRectangle(body, ARC, ARC);
		paintOutline(graphics, body, colors.sequenceBorder());
	}
}
