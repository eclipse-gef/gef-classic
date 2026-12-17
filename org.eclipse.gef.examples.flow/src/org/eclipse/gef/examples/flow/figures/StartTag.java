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

import org.eclipse.jface.resource.JFaceResources;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.geometry.Rectangle;

/**
 * The name of a sequential activity, as a filled pill above its body.
 *
 * @author hudsonr Created on Jul 21, 2003
 */
public class StartTag extends Label {

	/**
	 * Creates a new StartTag
	 *
	 * @param name the text to display in this StartTag
	 */
	public StartTag(String name) {
		setText(name);
		setBorder(new MarginBorder(4, 12, 4, 12));
		setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
	}

	@Override
	protected void paintFigure(Graphics g) {
		FlowColors colors = FlowColors.get();
		g.setAntialias(SWT.ON);
		Rectangle r = getBounds();
		g.setBackgroundColor(colors.sequenceAccent());
		g.fillRoundRectangle(r, r.height, r.height);
		g.setForegroundColor(colors.onAccent());
		super.paintFigure(g);
	}
}
