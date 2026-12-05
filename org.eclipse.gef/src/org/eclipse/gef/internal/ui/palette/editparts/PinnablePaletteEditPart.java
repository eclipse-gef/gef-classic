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

import org.eclipse.gef.editparts.AbstractGraphicalEditPart;
import org.eclipse.gef.internal.InternalImages;
import org.eclipse.gef.palette.PaletteEntry;
import org.eclipse.gef.ui.palette.editparts.IPinnableEditPart;
import org.eclipse.gef.ui.palette.editparts.PaletteEditPart;

/**
 * Base class for a pinnable editpart. This class will automatically set the
 * "pinned" and "unpinned" icon for its figure.
 */
public abstract class PinnablePaletteEditPart extends PaletteEditPart implements IPinnableEditPart {
	private Image pinnedIcon;
	private Image unpinnedIcon;

	public PinnablePaletteEditPart(PaletteEntry model) {
		super(model);
	}

	/**
	 * @see AbstractGraphicalEditPart#addNotify()
	 */
	@Override
	public void addNotify() {
		super.addNotify();
		pinnedIcon = getViewer().getResourceManager().create(InternalImages.DESC_PINNED);
		unpinnedIcon = getViewer().getResourceManager().create(InternalImages.DESC_UNPINNED);
		getFigure().setPinnedIcon(pinnedIcon);
		getFigure().setUnpinnedIcon(unpinnedIcon);
	}

	/**
	 * @see AbstractGraphicalEditPart#removeNotify()
	 */
	@Override
	public void removeNotify() {
		if (pinnedIcon != null) {
			getViewer().getResourceManager().destroy(InternalImages.DESC_PINNED);
			pinnedIcon = null;
		}
		if (unpinnedIcon != null) {
			getViewer().getResourceManager().destroy(InternalImages.DESC_UNPINNED);
			unpinnedIcon = null;
		}
		super.removeNotify();
	}

	/**
	 * @see AbstractGraphicalEditPart#getFigure()
	 */
	@Override
	public IPinnableFigure getFigure() {
		return (IPinnableFigure) super.getFigure();
	}
}
