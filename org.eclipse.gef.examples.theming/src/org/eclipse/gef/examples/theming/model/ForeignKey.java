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

/** A reference from a column of one table to the primary key of another. */
public record ForeignKey(TableNode source, int column, TableNode target) {

	@Override
	public String toString() {
		return source.getName() + "." + source.getColumns().get(column).name() + " -> " + target.getName(); //$NON-NLS-1$ //$NON-NLS-2$
	}

	// the two nodes reference their keys, so the generated methods would recurse
	@Override
	public boolean equals(Object other) {
		return this == other;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(this);
	}
}
