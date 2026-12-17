/*******************************************************************************
 * Copyright (c) 2003, 2025 IBM Corporation and others.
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
package org.eclipse.gef.examples.flow.parts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;

import org.eclipse.draw2d.AbsoluteBendpoint;
import org.eclipse.draw2d.BendpointConnectionRouter;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.PolygonDecoration;
import org.eclipse.draw2d.PolylineConnection;
import org.eclipse.draw2d.graph.CompoundDirectedGraph;
import org.eclipse.draw2d.graph.Edge;
import org.eclipse.draw2d.graph.Node;
import org.eclipse.draw2d.graph.NodeList;

import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPolicy;
import org.eclipse.gef.editparts.AbstractConnectionEditPart;
import org.eclipse.gef.editparts.AbstractGraphicalEditPart;
import org.eclipse.gef.editpolicies.ConnectionEndpointEditPolicy;

import org.eclipse.gef.examples.flow.figures.FlowColors;
import org.eclipse.gef.examples.flow.policies.TransitionEditPolicy;

/**
 * @author hudsonr Created on Jul 16, 2003
 */
public class TransitionPart extends AbstractConnectionEditPart {

	private static final float LINE_WIDTH = 1.5f;
	private static final float SELECTED_LINE_WIDTH = 2.5f;

	protected void applyGraphResults(CompoundDirectedGraph graph, Map<AbstractGraphicalEditPart, Object> map) {
		Edge e = (Edge) map.get(this);
		NodeList nodes = e.vNodes;
		PolylineConnection conn = (PolylineConnection) getConnectionFigure();
		conn.setTargetDecoration(createArrow());
		if (nodes != null) {
			List<AbsoluteBendpoint> bends = new ArrayList<>();
			for (Node vn : nodes) {
				int x = vn.x;
				int y = vn.y;
				if (e.isFeedback()) {
					bends.add(new AbsoluteBendpoint(x, y + vn.height));
					bends.add(new AbsoluteBendpoint(x, y));
				} else {
					bends.add(new AbsoluteBendpoint(x, y));
					bends.add(new AbsoluteBendpoint(x, y + vn.height));
				}
			}
			conn.setRoutingConstraint(bends);
		} else {
			conn.setRoutingConstraint(Collections.emptyList());
		}
	}

	/**
	 * @see org.eclipse.gef.editparts.AbstractEditPart#createEditPolicies()
	 */
	@Override
	protected void createEditPolicies() {
		installEditPolicy(EditPolicy.CONNECTION_ENDPOINTS_ROLE, new ConnectionEndpointEditPolicy());
		installEditPolicy(EditPolicy.CONNECTION_ROLE, new TransitionEditPolicy());
	}

	/**
	 * @see org.eclipse.gef.editparts.AbstractConnectionEditPart#createFigure()
	 */
	@Override
	protected IFigure createFigure() {
		PolylineConnection conn = new PolylineConnection();
		conn.setAntialias(SWT.ON);
		conn.setLineWidthFloat(LINE_WIDTH);
		conn.addRoutingListener(RoutingAnimator.getDefault());
		conn.setConnectionRouter(new BendpointConnectionRouter());

		conn.setTargetDecoration(createArrow());
		return conn;
	}

	/**
	 * @see org.eclipse.gef.EditPart#setSelected(int)
	 */
	@Override
	public void setSelected(int value) {
		super.setSelected(value);
		float width = value != EditPart.SELECTED_NONE ? SELECTED_LINE_WIDTH : LINE_WIDTH;
		PolylineConnection conn = (PolylineConnection) getFigure();
		if (conn.getLineWidthFloat() != width) {
			// only the int setter erases the old stroke and recomputes the bounds of a polyline
			conn.setLineWidth((int) width);
			conn.setLineWidthFloat(width);
		}
		refreshVisuals();
	}

	@Override
	protected void refreshVisuals() {
		FlowColors colors = FlowColors.get();
		Color color = getSelected() != EditPart.SELECTED_NONE ? colors.selection() : colors.connection();
		// the arrow inherits both colors
		getFigure().setForegroundColor(color);
		getFigure().setBackgroundColor(color);
	}

	private static PolygonDecoration createArrow() {
		PolygonDecoration arrow = new PolygonDecoration();
		arrow.setAntialias(SWT.ON);
		arrow.setScale(9, 4);
		return arrow;
	}

	public void contributeToGraph(CompoundDirectedGraph graph, Map<AbstractGraphicalEditPart, Object> map) {
		RoutingAnimator.getDefault().invalidate(getConnectionFigure());
		Node source = (Node) map.get(getSource());
		Node target = (Node) map.get(getTarget());
		Edge e = new Edge(this, source, target);
		e.weight = 2;
		graph.edges.add(e);
		map.put(this, e);
	}

}
