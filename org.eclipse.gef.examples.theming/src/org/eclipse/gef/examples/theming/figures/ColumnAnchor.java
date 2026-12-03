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

import org.eclipse.draw2d.AbstractConnectionAnchor;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.Rectangle;

/** Anchors a connection at the left or right end of a column row, whichever faces the other end. */
public class ColumnAnchor extends AbstractConnectionAnchor {

	public ColumnAnchor(IFigure row) {
		super(row);
	}

	@Override
	public Point getLocation(Point reference) {
		Rectangle bounds = getAbsoluteBounds();
		return reference.x < bounds.getCenter().x ? bounds.getLeft() : bounds.getRight();
	}

	@Override
	public Point getReferencePoint() {
		return getAbsoluteBounds().getCenter();
	}

	private Rectangle getAbsoluteBounds() {
		Rectangle bounds = getOwner().getBounds().getCopy();
		getOwner().translateToAbsolute(bounds);
		return bounds;
	}
}
