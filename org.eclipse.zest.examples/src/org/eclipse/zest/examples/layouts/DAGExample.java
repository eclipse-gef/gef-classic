/*******************************************************************************
 * Copyright 2005, 2025 CHISEL Group, University of Victoria, Victoria, BC, Canada.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Ian Bull
 *******************************************************************************/
package org.eclipse.zest.examples.layouts;

import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.zest.core.widgets.DAGExpandCollapseManager;
import org.eclipse.zest.core.widgets.DefaultSubgraph;
import org.eclipse.zest.core.widgets.Graph;
import org.eclipse.zest.core.widgets.GraphConnection;
import org.eclipse.zest.core.widgets.GraphItem;
import org.eclipse.zest.core.widgets.GraphNode;
import org.eclipse.zest.core.widgets.ZestStyles;
import org.eclipse.zest.examples.Messages;
import org.eclipse.zest.layouts.LayoutAlgorithm;
import org.eclipse.zest.layouts.algorithms.DirectedGraphLayoutAlgorithm;

public class DAGExample {
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		// Create the shell
		Display d = new Display();
		Shell shell = new Shell(d);
		shell.setText(Messages.DAGExample_Title);
		GridLayout gridLayout = new GridLayout();
		gridLayout.numColumns = 10;
		shell.setLayout(gridLayout);
		shell.setSize(500, 500);

		final Graph g = new Graph(shell, SWT.NONE);
		// LayoutAlgorithm algorithm = new CompositeLayoutAlgorithm(
		// new LayoutAlgorithm[] { new DirectedGraphLayoutAlgorithm(),
		// new HorizontalShiftAlgorithm() });
		LayoutAlgorithm algorithm = new DirectedGraphLayoutAlgorithm();

		g.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 10, 10));
		g.setSize(500, 500);

		g.setSubgraphFactory(new DefaultSubgraph.PrunedSuccessorsSubgraphFactory());
		g.setLayoutAlgorithm(algorithm, false);
		g.setExpandCollapseManager(new DAGExpandCollapseManager());

		GraphNode root = new GraphNode(g, SWT.NONE);
		root.setText(Messages.Root);
		GraphNode a = new GraphNode(g, SWT.NONE);
		a.setText(Messages.A);
		GraphNode b = new GraphNode(g, SWT.NONE);
		b.setText(Messages.B);
		GraphNode c = new GraphNode(g, SWT.NONE);
		c.setText(Messages.C);
		GraphNode e = new GraphNode(g, SWT.NONE);
		e.setText(Messages.D);
		GraphNode f = new GraphNode(g, SWT.NONE);
		f.setText(Messages.E);
		GraphNode h = new GraphNode(g, SWT.NONE);
		h.setText(Messages.F);

		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, root, a);
		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, root, b);
		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, root, c);
		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, a, c);
		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, c, e);

		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, e, f);
		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, e, h);
		new GraphConnection(g, ZestStyles.CONNECTIONS_DIRECTED, root, h);

		hookMenu(g);

		final Button buttonTopDown = new Button(shell, SWT.FLAT);
		buttonTopDown.setText(Messages.TopDown);

		final Button buttonBottomUp = new Button(shell, SWT.FLAT);
		buttonBottomUp.setText(Messages.BottomUp);
		buttonBottomUp.setLayoutData(new GridData());

		final Button buttonLeftRight = new Button(shell, SWT.FLAT);
		buttonLeftRight.setText(Messages.LeftRight);

		final Button buttonRightLeft = new Button(shell, SWT.FLAT);
		buttonRightLeft.setText(Messages.RightLeft);

		SelectionAdapter buttonListener = new SelectionAdapter() {
			@Override
			public void widgetSelected(SelectionEvent e) {

				g.applyLayout();
			}
		};
		buttonTopDown.addSelectionListener(buttonListener);
		buttonBottomUp.addSelectionListener(buttonListener);
		buttonLeftRight.addSelectionListener(buttonListener);
		buttonRightLeft.addSelectionListener(buttonListener);

		shell.open();
		while (!shell.isDisposed()) {
			while (!d.readAndDispatch()) {
				d.sleep();
			}
		}
	}

	private static void hookMenu(final Graph g) {
		MenuManager menuMgr = new MenuManager();
		Action expandAction = new Action() {
			@Override
			public void run() {
				List<? extends GraphItem> selection = g.getSelection();
				if (!selection.isEmpty()) {
					GraphNode selected = (GraphNode) selection.get(0);
					g.setExpanded(selected, true);
				}
			}
		};
		expandAction.setText(Messages.Expand);
		menuMgr.add(expandAction);

		Action collapseAction = new Action() {
			@Override
			public void run() {
				List<? extends GraphItem> selection = g.getSelection();
				if (!selection.isEmpty()) {
					GraphNode selected = (GraphNode) selection.get(0);
					g.setExpanded(selected, false);
				}
			}
		};
		collapseAction.setText(Messages.Collapse);
		menuMgr.add(collapseAction);

		g.setMenu(menuMgr.createContextMenu(g));
	}
}
