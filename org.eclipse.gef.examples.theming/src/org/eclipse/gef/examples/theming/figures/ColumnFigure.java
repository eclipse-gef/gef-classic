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

import org.eclipse.swt.graphics.Color;

import org.eclipse.draw2d.BorderLayout;
import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.geometry.Dimension;

import org.eclipse.gef.examples.theming.model.Column;

/** A row of a table: the key marker, the name and the type of a column. */
class ColumnFigure extends Figure {

	private static final int MARKER_WIDTH = 18;

	private final Column.Key key;
	private final Label marker = new Label();

	ColumnFigure(Column column) {
		key = column.key();
		marker.setText(switch (key) {
		case PRIMARY -> "PK"; //$NON-NLS-1$
		case FOREIGN -> "FK"; //$NON-NLS-1$
		case NONE -> ""; //$NON-NLS-1$
		});
		marker.setPreferredSize(new Dimension(MARKER_WIDTH, -1));
		marker.setLabelAlignment(PositionConstants.LEFT);

		Label name = new Label(column.name());
		name.setLabelAlignment(PositionConstants.LEFT);
		Label type = new Label(column.type());
		type.setForegroundColor(ColorConstants.buttonDarker);
		type.setBorder(new MarginBorder(0, 16, 0, 0));

		BorderLayout layout = new BorderLayout();
		layout.setHorizontalSpacing(8);
		setLayoutManager(layout);
		setBorder(new MarginBorder(2, 8, 2, 8));
		add(marker, BorderLayout.LEFT);
		add(name, BorderLayout.CENTER);
		add(type, BorderLayout.RIGHT);
	}

	void setKeyColors(Color primary, Color foreign) {
		marker.setForegroundColor(key == Column.Key.PRIMARY ? primary : foreign);
	}
}
