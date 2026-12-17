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
import org.eclipse.draw2d.geometry.Rectangle;

/**
 * The end of a sequential activity, as an outlined pill below its body.
 *
 * @author hudsonr Created on Jul 21, 2003
 */
public class EndTag extends Label {

	/**
	 * Creates a new EndTag
	 *
	 * @param name the text to display in this EndTag
	 */
	public EndTag(String name) {
		setText(name);
		setBorder(new MarginBorder(3, 10, 3, 10));
	}

	@Override
	protected void paintFigure(Graphics g) {
		FlowColors colors = FlowColors.get();
		g.setAntialias(SWT.ON);
		Rectangle r = getBounds().getResized(-1, -1);
		g.setBackgroundColor(colors.nodeFill());
		g.fillRoundRectangle(r, r.height, r.height);
		g.setForegroundColor(colors.sequenceBorder());
		g.drawRoundRectangle(r, r.height, r.height);
		g.setForegroundColor(colors.mutedText());
		super.paintFigure(g);
	}
}
