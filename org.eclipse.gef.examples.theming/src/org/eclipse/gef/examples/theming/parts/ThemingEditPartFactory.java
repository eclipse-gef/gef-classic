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

import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.Image;

import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPartFactory;

import org.eclipse.gef.examples.theming.model.ForeignKey;
import org.eclipse.gef.examples.theming.model.SchemaDiagram;
import org.eclipse.gef.examples.theming.model.TableNode;

/** Creates the edit parts of the schema diagram. */
public class ThemingEditPartFactory implements EditPartFactory {

	private final Font headerFont;
	private final Font badgeFont;
	private final Image tableIcon;

	public ThemingEditPartFactory(Font headerFont, Font badgeFont, Image tableIcon) {
		this.headerFont = headerFont;
		this.badgeFont = badgeFont;
		this.tableIcon = tableIcon;
	}

	@Override
	public EditPart createEditPart(EditPart context, Object model) {
		EditPart part = createEditPart(model);
		part.setModel(model);
		return part;
	}

	private EditPart createEditPart(Object model) {
		if (model instanceof SchemaDiagram) {
			return new DiagramEditPart();
		}
		if (model instanceof TableNode) {
			return new TableEditPart(headerFont, badgeFont, tableIcon);
		}
		if (model instanceof ForeignKey) {
			return new ForeignKeyEditPart();
		}
		throw new IllegalArgumentException("Unknown model element: " + model); //$NON-NLS-1$
	}
}
