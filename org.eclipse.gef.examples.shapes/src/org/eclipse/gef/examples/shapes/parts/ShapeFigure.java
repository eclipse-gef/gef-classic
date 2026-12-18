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
 *    Lars Vogel - initial API and implementation
 *******************************************************************************/

package org.eclipse.gef.examples.shapes.parts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;

import org.eclipse.draw2d.ChopboxAnchor;
import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.ConnectionAnchor;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.Shape;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.Rectangle;

/** A rounded card or ellipse with a vertical gradient, a glossy rim and a soft shadow. */
class ShapeFigure extends Shape {

	private static final int SHADOW = 4;
	private static final int ARC = 18;
	private static final int BAND = 2;

	private final boolean elliptical;
	private final String colors;

	/** @param colors the prefix of the color definitions to use */
	ShapeFigure(boolean elliptical, String colors) {
		this.elliptical = elliptical;
		this.colors = colors;
		setAntialias(SWT.ON);
	}

	@Override
	protected void fillShape(Graphics graphics) {
		Rectangle body = getBody();
		int shadow = getShadow();
		graphics.pushState();
		graphics.setBackgroundColor(ColorConstants.black);
		for (int i = shadow; i > 0; i--) {
			graphics.setAlpha(10 + 4 * (SHADOW - i));
			fill(graphics, body.getTranslated(0, i));
		}
		graphics.popState();

		// clipping to rectangles keeps the gradient correct at every zoom level, unlike a clip path
		Color base = ThemeColors.get(colors + "Fill"); //$NON-NLS-1$
		Color top = mix(base, ColorConstants.white, 0.35);
		Color bottom = mix(base, ColorConstants.black, 0.12);
		// only the bands that are visible, as shapes can be very tall
		Rectangle clip = graphics.getClip(new Rectangle());
		int first = body.y + Math.max(0, (clip.y - body.y) / BAND * BAND);
		int last = Math.min(body.bottom(), clip.bottom());
		for (int y = first; y < last; y += BAND) {
			double fraction = (double) (y - body.y) / Math.max(1, body.height - 1);
			graphics.pushState();
			graphics.clipRect(new Rectangle(body.x, y, body.width, BAND));
			graphics.setBackgroundColor(mix(top, bottom, fraction));
			fill(graphics, body);
			graphics.popState();
		}
	}

	@Override
	protected void outlineShape(Graphics graphics) {
		Rectangle body = getBody().resize(-1, -1);
		graphics.pushState();
		graphics.setForegroundColor(ThemeColors.get(colors + "Outline")); //$NON-NLS-1$
		draw(graphics, body);
		// a light rim along the top edge gives the shape some depth
		graphics.clipRect(new Rectangle(body.x, body.y, body.width, body.height / 3));
		graphics.setAlpha(110);
		graphics.setForegroundColor(ColorConstants.white);
		draw(graphics, body.getShrinked(1, 1));
		graphics.popState();
	}

	@Override
	public boolean containsPoint(int x, int y) {
		if (!super.containsPoint(x, y)) {
			return false;
		}
		Rectangle body = getBody();
		if (!elliptical) {
			return body.contains(x, y);
		}
		if (body.isEmpty()) {
			return false;
		}
		double ux = (x - body.x - body.width / 2.0) / (body.width / 2.0);
		double uy = (y - body.y - body.height / 2.0) / (body.height / 2.0);
		return ux * ux + uy * uy <= 1;
	}

	/** Returns an anchor on the outline of the painted body, leaving out the shadow. */
	ConnectionAnchor createAnchor() {
		return new ChopboxAnchor(this) {
			@Override
			protected Rectangle getBox() {
				return getBody();
			}

			@Override
			public Point getLocation(Point reference) {
				return elliptical ? getEllipseLocation(reference) : getCardLocation(reference);
			}

			private Point getCardLocation(Point reference) {
				Rectangle r = getBox().getCopy().resize(-1, -1);
				translateToAbsolute(r);
				Point center = r.getCenter();
				double dx = reference.x - center.x;
				double dy = reference.y - center.y;
				if (dx == 0 && dy == 0) {
					return center;
				}
				double hw = r.width / 2.0;
				double hh = r.height / 2.0;
				double t = Math.min(dx == 0 ? Double.MAX_VALUE : hw / Math.abs(dx),
						dy == 0 ? Double.MAX_VALUE : hh / Math.abs(dy));
				double radius = Math.min(ARC / 2.0, Math.min(hw, hh));
				// a hit in a corner square is moved onto the arc of the rounded corner
				double cx = Math.signum(dx) * (hw - radius);
				double cy = Math.signum(dy) * (hh - radius);
				if (Math.abs(t * dx) > Math.abs(cx) && Math.abs(t * dy) > Math.abs(cy)) {
					double a = dx * dx + dy * dy;
					double b = dx * cx + dy * cy;
					double c = cx * cx + cy * cy - radius * radius;
					t = (b + Math.sqrt(Math.max(0, b * b - a * c))) / a;
				}
				return new Point((int) Math.round(center.x + dx * t), (int) Math.round(center.y + dy * t));
			}

			private Point getEllipseLocation(Point reference) {
				Rectangle r = getBox().getCopy().translate(-1, -1).resize(1, 1);
				translateToAbsolute(r);
				Point center = r.getCenter();
				double dx = reference.x - center.x;
				double dy = reference.y - center.y;
				if (dx == 0 && dy == 0) {
					return center;
				}
				double a = r.width / 2.0;
				double b = r.height / 2.0;
				double t = 1 / Math.sqrt((dx * dx) / (a * a) + (dy * dy) / (b * b));
				return new Point((int) Math.round(center.x + dx * t), (int) Math.round(center.y + dy * t));
			}
		};
	}

	private Rectangle getBody() {
		return getBounds().getCopy().resize(0, -getShadow());
	}

	/** The shadow shrinks on very flat shapes, so that their body stays visible. */
	private int getShadow() {
		return Math.min(SHADOW, getBounds().height / 4);
	}

	private void fill(Graphics graphics, Rectangle r) {
		if (elliptical) {
			graphics.fillOval(r);
		} else {
			graphics.fillRoundRectangle(r, ARC, ARC);
		}
	}

	private void draw(Graphics graphics, Rectangle r) {
		if (elliptical) {
			graphics.drawOval(r);
		} else {
			graphics.drawRoundRectangle(r, ARC, ARC);
		}
	}

	private static Color mix(Color from, Color to, double fraction) {
		return new Color((int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * fraction),
				(int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * fraction),
				(int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * fraction));
	}
}
