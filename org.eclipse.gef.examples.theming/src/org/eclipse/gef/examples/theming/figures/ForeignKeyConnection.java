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

import org.eclipse.swt.SWT;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.PolylineConnection;
import org.eclipse.draw2d.PolylineDecoration;
import org.eclipse.draw2d.geometry.PointList;

/** A line with a crow's foot at the referencing table and a bar at the referenced one. */
public class ForeignKeyConnection extends PolylineConnection {

	public ForeignKeyConnection() {
		setAntialias(SWT.ON);
		setSourceDecoration(decoration(0, 1, -1, 0, 0, -1, -1, 0, -1, 1, -1, -1));
		setTargetDecoration(decoration(-1, 1, -1, -1));
	}

	@Override
	public void paint(Graphics graphics) {
		// mixed on every paint, so that the line follows a theme switch; the decorations inherit it
		graphics.setForegroundColor(Colors.blend(Colors.foreground(), Colors.background(), 0.45));
		super.paint(graphics);
	}

	private static PolylineDecoration decoration(int... template) {
		PolylineDecoration decoration = new PolylineDecoration();
		decoration.setAntialias(SWT.ON);
		decoration.setLineWidthFloat(1.5f);
		decoration.setTemplate(new PointList(template));
		decoration.setScale(9, 6);
		return decoration;
	}
}
