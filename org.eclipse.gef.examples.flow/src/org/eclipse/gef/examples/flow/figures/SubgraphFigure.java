/*******************************************************************************
 * Copyright (c) 2003, 2024 IBM Corporation and others.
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
package org.eclipse.gef.examples.flow.figures;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;

import org.eclipse.draw2d.Container;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;

import org.eclipse.gef.examples.flow.parts.DummyLayout;

/**
 *
 * @author hudsonr Created on Jul 23, 2003
 */
public class SubgraphFigure extends Figure implements SelectableFigure {

	protected static final int ARC = 16;

	IFigure contents;
	IFigure footer;
	IFigure header;
	private boolean selected;
	private boolean hasFocus;
	private boolean highlighted;

	public SubgraphFigure(IFigure header, IFigure footer) {
		contents = new Container(new DummyLayout());
		this.header = header;
		this.footer = footer;
		add(contents);
		add(this.header);
		add(this.footer);
	}

	public IFigure getContents() {
		return contents;
	}

	public IFigure getFooter() {
		return footer;
	}

	public IFigure getHeader() {
		return header;
	}

	/**
	 * @see org.eclipse.draw2d.Figure#getPreferredSize(int, int)
	 */
	@Override
	public Dimension getPreferredSize(int wHint, int hHint) {
		Dimension dim = new Dimension();
		dim.width = Math.max(getHeader().getPreferredSize().width, getFooter().getPreferredSize().width);
		dim.width += getInsets().getWidth();
		dim.height = 50;
		return dim;
	}

	@Override
	public void setBounds(Rectangle rect) {
		super.setBounds(rect);
		rect = Rectangle.SINGLETON;
		getClientArea(rect);
		contents.setBounds(rect);
		Dimension size = footer.getPreferredSize();
		footer.setLocation(rect.getBottomLeft().translate(0, -size.height));
		footer.setSize(size);

		size = header.getPreferredSize();
		header.setSize(size);
		header.setLocation(rect.getLocation());
	}

	@Override
	public void setSelected(boolean selected) {
		this.selected = selected;
		repaint();
	}

	@Override
	public void setFocus(boolean focus) {
		hasFocus = focus;
		repaint();
	}

	/**
	 * Marks this figure as the target of a drop.
	 */
	public void setHighlighted(boolean highlighted) {
		this.highlighted = highlighted;
		repaint();
	}

	protected boolean isHighlighted() {
		return highlighted;
	}

	/**
	 * Draws the outline of the given body: dashed when it only has the keyboard
	 * focus, thin for a secondary and thick for the primary selection.
	 */
	protected void paintOutline(Graphics graphics, Rectangle body, Color color) {
		if (hasFocus && !selected) {
			graphics.setLineWidth(2);
			graphics.setLineStyle(SWT.LINE_DASH);
			graphics.setForegroundColor(FlowColors.get().selection());
			graphics.drawRoundRectangle(body.getShrinked(1, 1).resize(1, 1), ARC - 2, ARC - 2);
			graphics.setLineStyle(SWT.LINE_SOLID);
		} else if (selected && !hasFocus) {
			graphics.setLineWidth(1);
			graphics.setForegroundColor(FlowColors.get().selection());
			graphics.drawRoundRectangle(body.getResized(-1, -1), ARC, ARC);
		} else if (selected) {
			graphics.setLineWidth(2);
			graphics.setForegroundColor(FlowColors.get().selection());
			graphics.drawRoundRectangle(body.getShrinked(1, 1).resize(1, 1), ARC - 2, ARC - 2);
		} else {
			graphics.setLineWidth(1);
			graphics.setForegroundColor(color);
			graphics.drawRoundRectangle(body.getResized(-1, -1), ARC, ARC);
		}
	}
}
