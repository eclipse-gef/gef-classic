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

import org.eclipse.draw2d.geometry.Point;

import org.eclipse.gef.commands.Command;

import org.eclipse.gef.examples.theming.model.TableNode;

/** Moves a table. */
public class MoveTableCommand extends Command {

	private final TableNode table;
	private final Point target;
	private Point source;

	public MoveTableCommand(TableNode table, Point target) {
		super("Move " + table.getName()); //$NON-NLS-1$
		this.table = table;
		this.target = target;
	}

	@Override
	public void execute() {
		source = table.getLocation();
		redo();
	}

	@Override
	public void redo() {
		table.setLocation(target);
	}

	@Override
	public void undo() {
		table.setLocation(source);
	}
}
