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

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;

import org.eclipse.draw2d.BorderLayout;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.FigureUtilities;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.Rectangle;

import org.eclipse.gef.examples.theming.model.Column;

/** A row of a table: the key badge, the name and the type of a column. */
class ColumnFigure extends Figure {

	private final Badge badge;

	ColumnFigure(Column column, Font badgeFont) {
		badge = new Badge(column.key(), badgeFont);

		Label name = new Label(column.name());
		name.setLabelAlignment(PositionConstants.LEFT);
		Label type = new Label(column.type()) {
			@Override
			protected void paintFigure(Graphics graphics) {
				graphics.setForegroundColor(Colors.blend(Colors.foreground(), Colors.background(), 0.45));
				super.paintFigure(graphics);
			}
		};
		type.setBorder(new MarginBorder(0, 16, 0, 0));

		BorderLayout layout = new BorderLayout();
		layout.setHorizontalSpacing(8);
		setLayoutManager(layout);
		setBorder(new MarginBorder(3, 10, 3, 12));
		add(badge, BorderLayout.LEFT);
		add(name, BorderLayout.CENTER);
		add(type, BorderLayout.RIGHT);
	}

	void setKeyColors(Color primary, Color foreign) {
		badge.setForegroundColor(badge.key == Column.Key.PRIMARY ? primary : foreign);
	}

	/** A pill with PK or FK in the color of the key, empty for other columns. */
	private static final class Badge extends Figure {

		private static final Dimension SIZE = new Dimension(26, 16);

		private final Column.Key key;
		private final String text;

		Badge(Column.Key key, Font font) {
			this.key = key;
			text = switch (key) {
			case PRIMARY -> "PK"; //$NON-NLS-1$
			case FOREIGN -> "FK"; //$NON-NLS-1$
			case NONE -> ""; //$NON-NLS-1$
			};
			setFont(font);
			setPreferredSize(SIZE);
		}

		@Override
		protected void paintFigure(Graphics graphics) {
			if (text.isEmpty()) {
				return;
			}
			graphics.setAntialias(SWT.ON);
			Rectangle pill = new Rectangle(getBounds().x, getBounds().getCenter().y - SIZE.height / 2,
					SIZE.width, SIZE.height);
			Color color = getForegroundColor();
			graphics.setBackgroundColor(Colors.blend(Colors.background(), color, 0.18));
			graphics.fillRoundRectangle(pill, SIZE.height, SIZE.height);
			graphics.setForegroundColor(Colors.blend(Colors.background(), color, 0.6));
			graphics.drawRoundRectangle(pill.getResized(-1, -1), SIZE.height, SIZE.height);

			Dimension textSize = FigureUtilities.getTextExtents(text, getFont());
			Point center = pill.getCenter();
			graphics.setForegroundColor(color);
			graphics.drawText(text, center.x - textSize.width / 2, center.y - textSize.height / 2);
		}
	}
}
