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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.LineBorder;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.ToolbarLayout;
import org.eclipse.draw2d.geometry.Dimension;

import org.eclipse.gef.examples.theming.model.TableNode;

/**
 * A database table with a header and one row per column. Neutral colors come from {@link ColorConstants}, the others
 * from the color definitions of this bundle, so that both ways of theming are visible side by side.
 */
public class TableFigure extends Figure {

	private static final int MINIMUM_WIDTH = 180;

	private final Label header = new Label();
	private final List<ColumnFigure> columns = new ArrayList<>();

	public TableFigure(TableNode table, Font headerFont) {
		setLayoutManager(new ToolbarLayout());
		setBorder(new LineBorder(ColorConstants.lineForeground));
		setOpaque(true);
		setBackgroundColor(ColorConstants.listBackground);
		setForegroundColor(ColorConstants.listForeground);

		header.setText(table.getName());
		header.setFont(headerFont);
		header.setOpaque(true);
		header.setLabelAlignment(PositionConstants.LEFT);
		header.setBorder(new MarginBorder(5, 8, 5, 8));
		add(header);

		table.getColumns().forEach(column -> {
			ColumnFigure figure = new ColumnFigure(column);
			columns.add(figure);
			add(figure);
		});
	}

	/** Returns the row of the column, to anchor connections at. */
	public IFigure getColumn(int index) {
		return columns.get(index);
	}

	public void setThemeColors(Color headerBackground, Color primaryKey, Color foreignKey) {
		header.setBackgroundColor(headerBackground);
		columns.forEach(column -> column.setKeyColors(primaryKey, foreignKey));
		repaint();
	}

	@Override
	public Dimension getPreferredSize(int widthHint, int heightHint) {
		Dimension size = super.getPreferredSize(widthHint, heightHint).getCopy();
		size.width = Math.max(size.width, MINIMUM_WIDTH);
		return size;
	}
}
