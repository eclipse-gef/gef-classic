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

package org.eclipse.gef.examples.theming.parts;

import org.eclipse.draw2d.IFigure;

import org.eclipse.gef.editparts.AbstractConnectionEditPart;

import org.eclipse.gef.examples.theming.figures.ForeignKeyConnection;

/** Shows a foreign key. It is not selectable, as it cannot be edited. */
class ForeignKeyEditPart extends AbstractConnectionEditPart {

	@Override
	protected IFigure createFigure() {
		return new ForeignKeyConnection();
	}

	@Override
	public boolean isSelectable() {
		return false;
	}

	@Override
	protected void createEditPolicies() {
		// nothing to edit
	}
}
