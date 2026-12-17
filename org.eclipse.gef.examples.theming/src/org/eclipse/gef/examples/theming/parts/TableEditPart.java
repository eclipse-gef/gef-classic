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

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.stream.Stream;

import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.Image;

import org.eclipse.jface.resource.ColorRegistry;

import org.eclipse.ui.PlatformUI;

import org.eclipse.draw2d.ConnectionAnchor;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.PolylineConnection;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;

import org.eclipse.gef.ConnectionEditPart;
import org.eclipse.gef.GraphicalEditPart;
import org.eclipse.gef.NodeEditPart;
import org.eclipse.gef.Request;
import org.eclipse.gef.editparts.AbstractGraphicalEditPart;

import org.eclipse.gef.examples.theming.figures.ColumnAnchor;
import org.eclipse.gef.examples.theming.figures.TableFigure;
import org.eclipse.gef.examples.theming.model.ForeignKey;
import org.eclipse.gef.examples.theming.model.TableNode;

/** Shows a table and anchors its foreign keys at their columns. */
public class TableEditPart extends AbstractGraphicalEditPart implements NodeEditPart, PropertyChangeListener {

	private static final String COLOR_PREFIX = "org.eclipse.gef.examples.theming."; //$NON-NLS-1$

	private final Font headerFont;
	private final Font badgeFont;
	private final Image tableIcon;

	TableEditPart(Font headerFont, Font badgeFont, Image tableIcon) {
		this.headerFont = headerFont;
		this.badgeFont = badgeFont;
		this.tableIcon = tableIcon;
	}

	@Override
	public TableNode getModel() {
		return (TableNode) super.getModel();
	}

	@Override
	public TableFigure getFigure() {
		return (TableFigure) super.getFigure();
	}

	/** Returns the size the table needs. */
	public Dimension getPreferredSize() {
		return getFigure().getPreferredSize();
	}

	@Override
	public void activate() {
		super.activate();
		getModel().addPropertyChangeListener(this);
	}

	@Override
	public void deactivate() {
		getModel().removePropertyChangeListener(this);
		super.deactivate();
	}

	@Override
	public void propertyChange(PropertyChangeEvent event) {
		refreshVisuals();
	}

	@Override
	protected IFigure createFigure() {
		return new TableFigure(getModel(), headerFont, badgeFont, tableIcon);
	}

	@Override
	protected void refreshVisuals() {
		ColorRegistry colors = PlatformUI.getWorkbench().getThemeManager().getCurrentTheme().getColorRegistry();
		getFigure().setThemeColors(colors.get(COLOR_PREFIX + "tableHeader"), colors.get(COLOR_PREFIX + "primaryKey"), //$NON-NLS-1$ //$NON-NLS-2$
				colors.get(COLOR_PREFIX + "foreignKey")); //$NON-NLS-1$
		// a size of -1 lets the figure use its preferred size
		((GraphicalEditPart) getParent()).setLayoutConstraint(this, getFigure(),
				new Rectangle(getModel().getLocation(), new Dimension(-1, -1)));
	}

	@Override
	protected void fireSelectionChanged() {
		super.fireSelectionChanged();
		int width = getSelected() == SELECTED_NONE ? 1 : 2;
		Stream.concat(getSourceConnections().stream(), getTargetConnections().stream())
				.forEach(part -> ((PolylineConnection) part.getFigure()).setLineWidth(width));
	}

	@Override
	protected List<ForeignKey> getModelSourceConnections() {
		return getModel().getOutgoing();
	}

	@Override
	protected List<ForeignKey> getModelTargetConnections() {
		return getModel().getIncoming();
	}

	@Override
	protected void createEditPolicies() {
		// selection and moving are handled by the layout policy of the diagram
	}

	@Override
	public ConnectionAnchor getSourceConnectionAnchor(ConnectionEditPart connection) {
		return anchor(((ForeignKey) connection.getModel()).column());
	}

	@Override
	public ConnectionAnchor getTargetConnectionAnchor(ConnectionEditPart connection) {
		return anchor(0);
	}

	@Override
	public ConnectionAnchor getSourceConnectionAnchor(Request request) {
		return anchor(0);
	}

	@Override
	public ConnectionAnchor getTargetConnectionAnchor(Request request) {
		return anchor(0);
	}

	private ConnectionAnchor anchor(int column) {
		return new ColumnAnchor(getFigure().getColumn(column));
	}
}
