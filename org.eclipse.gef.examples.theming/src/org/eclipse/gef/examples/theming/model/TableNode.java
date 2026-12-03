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

package org.eclipse.gef.examples.theming.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.draw2d.geometry.Point;

/** A database table with its position in the diagram and its foreign keys. */
public class TableNode {

	private final String name;
	private final List<Column> columns;
	private final List<ForeignKey> outgoing = new ArrayList<>();
	private final List<ForeignKey> incoming = new ArrayList<>();
	private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
	private Point location;

	TableNode(String name, Point location, List<Column> columns) {
		this.name = name;
		this.location = location;
		this.columns = List.copyOf(columns);
	}

	public String getName() {
		return name;
	}

	public List<Column> getColumns() {
		return columns;
	}

	/** Returns the foreign keys of this table. */
	public List<ForeignKey> getOutgoing() {
		return Collections.unmodifiableList(outgoing);
	}

	/** Returns the foreign keys that reference this table. */
	public List<ForeignKey> getIncoming() {
		return Collections.unmodifiableList(incoming);
	}

	public Point getLocation() {
		return location.getCopy();
	}

	public void setLocation(Point newLocation) {
		Point old = location;
		location = newLocation.getCopy();
		changes.firePropertyChange("location", old, location); //$NON-NLS-1$
	}

	public void addPropertyChangeListener(PropertyChangeListener listener) {
		changes.addPropertyChangeListener(listener);
	}

	public void removePropertyChangeListener(PropertyChangeListener listener) {
		changes.removePropertyChangeListener(listener);
	}

	int indexOf(String column) {
		for (int i = 0; i < columns.size(); i++) {
			if (columns.get(i).name().equals(column)) {
				return i;
			}
		}
		throw new IllegalArgumentException(name + " has no column " + column); //$NON-NLS-1$
	}

	void addReference(String column, TableNode target) {
		ForeignKey key = new ForeignKey(this, indexOf(column), target);
		outgoing.add(key);
		target.incoming.add(key);
	}
}
