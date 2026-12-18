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
package org.eclipse.gef.examples.shapes.parts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.PolylineConnection;

/** An anti-aliased connection in the themed connection color. */
class ThemedConnection extends PolylineConnection {

	ThemedConnection() {
		setAntialias(SWT.ON);
		setLineWidth(2);
	}

	/** Also used by the decorations to fill themselves. */
	@Override
	public Color getForegroundColor() {
		return ThemeColors.get("connection"); //$NON-NLS-1$
	}

	@Override
	public void paint(Graphics graphics) {
		graphics.setForegroundColor(getForegroundColor());
		graphics.setBackgroundColor(getForegroundColor());
		super.paint(graphics);
	}
}
