/*******************************************************************************
 * Copyright (c) 2026 Patrick Ziegler and others.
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

package org.eclipse.gef.internal.ui.palette.editparts;

import org.eclipse.swt.graphics.Image;

import org.eclipse.draw2d.IFigure;

import org.eclipse.gef.ui.palette.editparts.IPinnableEditPart;

/**
 * Base interface for the root figure shown in a pinnable palette editparts.
 *
 * @see IPinnableEditPart
 */
public interface IPinnableFigure extends IFigure {
	/**
	 * Updates the {@code pinned} icon of this figure.
	 *
	 * @param icon The icon.
	 */
	public void setPinnedIcon(Image icon);

	/**
	 * Updates the {@code unpinned} icon of this figure.
	 *
	 * @param icon The icon.
	 */
	public void setUnpinnedIcon(Image icon);
}
