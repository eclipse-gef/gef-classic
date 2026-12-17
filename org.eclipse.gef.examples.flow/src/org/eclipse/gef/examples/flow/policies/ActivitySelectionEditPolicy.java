/*******************************************************************************
 * Copyright (c) 2003, 2023 IBM Corporation and others.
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
package org.eclipse.gef.examples.flow.policies;

import org.eclipse.gef.editpolicies.NonResizableEditPolicy;

import org.eclipse.gef.examples.flow.figures.SelectableFigure;

/**
 * Lets the activity figures show their selection themselves instead of
 * through handles. Primary selection also shows the focus.
 *
 * @author Daniel Lee
 */
public class ActivitySelectionEditPolicy extends NonResizableEditPolicy {

	private SelectableFigure getSelectable() {
		return (SelectableFigure) getHostFigure();
	}

	@Override
	protected void hideFocus() {
		getSelectable().setFocus(false);
	}

	@Override
	protected void hideSelection() {
		getSelectable().setSelected(false);
		getSelectable().setFocus(false);
	}

	@Override
	protected void showFocus() {
		getSelectable().setFocus(true);
	}

	@Override
	protected void showPrimarySelection() {
		getSelectable().setSelected(true);
		getSelectable().setFocus(true);
	}

	@Override
	protected void showSelection() {
		getSelectable().setSelected(true);
		getSelectable().setFocus(false);
	}
}
