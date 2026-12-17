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

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.Image;

import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.ToolbarLayout;
import org.eclipse.draw2d.backgrounds.shadows.RectangleDropShadowBorder;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Insets;
import org.eclipse.draw2d.geometry.Rectangle;

import org.eclipse.gef.examples.theming.model.TableNode;

/**
 * A database table as a card with a header and one row per column. Neutral colors are the current system colors, the
 * others come from the color definitions of this bundle, so that both ways of theming are visible side by side.
 */
public class TableFigure extends Figure {

	private static final int MINIMUM_WIDTH = 200;
	private static final int ARC = 12;
	private static final int SHADOW = 6;
	private static final int HALO = 3;

	private final Label header = new Label();
	private final List<ColumnFigure> columns = new ArrayList<>();
	private Color headerBackground = Colors.background();

	public TableFigure(TableNode table, Font headerFont, Font badgeFont, Image tableIcon) {
		ToolbarLayout layout = new ToolbarLayout();
		layout.setStretchMinorAxis(true);
		setLayoutManager(layout);
		RectangleDropShadowBorder shadow = new RectangleDropShadowBorder(ARC);
		// the insets keep the shadow inside the bounds, so that it is repainted when the table moves
		shadow.setInsets(new Insets(HALO, HALO, HALO + SHADOW, HALO + SHADOW));
		setBorder(shadow);

		header.setText(table.getName());
		header.setIcon(tableIcon);
		header.setIconTextGap(6);
		header.setFont(headerFont);
		header.setLabelAlignment(PositionConstants.LEFT);
		header.setBorder(new MarginBorder(7, 10, 7, 10));
		add(header);

		Figure body = new Figure();
		ToolbarLayout bodyLayout = new ToolbarLayout();
		bodyLayout.setStretchMinorAxis(true);
		body.setLayoutManager(bodyLayout);
		body.setBorder(new MarginBorder(4, 0, 6, 0));
		table.getColumns().forEach(column -> {
			ColumnFigure figure = new ColumnFigure(column, badgeFont);
			columns.add(figure);
			body.add(figure);
		});
		add(body);
	}

	/** Returns the row of the column, to anchor connections at. */
	public IFigure getColumn(int index) {
		return columns.get(index);
	}

	public void setThemeColors(Color headerBackground, Color primaryKey, Color foreignKey) {
		this.headerBackground = headerBackground;
		setForegroundColor(Colors.foreground());
		columns.forEach(column -> column.setKeyColors(primaryKey, foreignKey));
		repaint();
	}

	@Override
	protected void paintFigure(Graphics graphics) {
		graphics.setAntialias(SWT.ON);
		Rectangle card = getClientArea().getCopy();
		Color background = Colors.background();
		Color foreground = Colors.foreground();
		super.paintFigure(graphics);

		graphics.setBackgroundColor(background);
		graphics.fillRoundRectangle(card, ARC, ARC);

		Rectangle headerArea = header.getBounds();
		graphics.pushState();
		graphics.clipRect(headerArea);
		graphics.setBackgroundColor(headerBackground);
		graphics.fillRoundRectangle(card, ARC, ARC);
		graphics.popState();

		graphics.setForegroundColor(Colors.blend(headerBackground, foreground, 0.25));
		graphics.drawLine(card.x, headerArea.bottom() - 1, card.right() - 1, headerArea.bottom() - 1);

		graphics.setForegroundColor(Colors.blend(background, foreground, 0.3));
		graphics.drawRoundRectangle(card.getResized(-1, -1), ARC, ARC);
	}

	@Override
	public Dimension getPreferredSize(int widthHint, int heightHint) {
		Dimension size = super.getPreferredSize(widthHint, heightHint).getCopy();
		size.width = Math.max(size.width, MINIMUM_WIDTH);
		return size;
	}
}
