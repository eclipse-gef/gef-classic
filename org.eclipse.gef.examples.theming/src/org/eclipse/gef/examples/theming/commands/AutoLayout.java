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

package org.eclipse.gef.examples.theming.commands;

import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Insets;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.graph.DirectedGraph;
import org.eclipse.draw2d.graph.DirectedGraphLayout;
import org.eclipse.draw2d.graph.Edge;
import org.eclipse.draw2d.graph.Node;

import org.eclipse.gef.commands.CompoundCommand;

import org.eclipse.gef.examples.theming.model.ForeignKey;
import org.eclipse.gef.examples.theming.model.TableNode;

/** Arranges the tables from left to right along their foreign keys. */
public final class AutoLayout {

	private static final int MARGIN = 20;
	private static final Insets PADDING = new Insets(14, 30, 14, 30);

	private AutoLayout() {
	}

	/** Returns the command that moves each table to its place, given the sizes of the tables. */
	public static CompoundCommand createCommand(Map<TableNode, Dimension> sizes) {
		DirectedGraph graph = new DirectedGraph();
		graph.setDirection(PositionConstants.EAST);
		graph.setDefaultPadding(PADDING);
		Map<TableNode, Node> nodes = new LinkedHashMap<>();
		sizes.forEach((table, size) -> {
			Node node = new Node(table);
			node.width = size.width;
			node.height = size.height;
			nodes.put(table, node);
			graph.nodes.add(node);
		});
		for (TableNode table : sizes.keySet()) {
			for (ForeignKey key : table.getOutgoing()) {
				graph.edges.add(new Edge(nodes.get(key.target()), nodes.get(table)));
			}
		}
		new DirectedGraphLayout().visit(graph);

		CompoundCommand command = new CompoundCommand("Auto Layout"); //$NON-NLS-1$
		nodes.forEach((table, node) -> command
				.add(new MoveTableCommand(table, new Point(node.x + MARGIN, node.y + MARGIN))));
		return command;
	}
}
