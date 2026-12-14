/*******************************************************************************
 * Copyright 2005-2010, 2025 CHISEL Group, University of Victoria, Victoria,
 *                           BC, Canada and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors: The Chisel Group, University of Victoria - initial API and implementation
 *               Mateusz Matela
 *               Ian Bull
 *******************************************************************************/
package org.eclipse.zest.layouts;

import org.eclipse.zest.layouts.algorithms.AbstractLayoutAlgorithm;
import org.eclipse.zest.layouts.interfaces.LayoutContext;

/**
 * A simple interface used by all layouts. Consumers should extend
 * {@link AbstractLayoutAlgorithm} instead.
 *
 *
 * @author Casey Best
 * @author Ian Bull
 * @noextend This interface is not intended to be extended by clients.
 * @noimplement This interface is not intended to be implemented by clients.
 */
public interface LayoutAlgorithm {

	/**
	 * Sets the layout context for this algorithm. The receiver will unregister from
	 * its previous layout context and register to the new one (registration means
	 * for example adding listeners). After a call to this method, the receiving
	 * algorithm can compute and cache internal data related to given context and
	 * perform an initial layout.
	 *
	 * @param context a new layout context or null if this algorithm should not
	 *                perform any layout
	 * @since 2.0
	 */
	public void setLayoutContext(LayoutContext context);

	/**
	 * Makes this algorithm perform layout computation and apply it to its context.
	 *
	 * @param clean if true the receiver should assume that the layout context has
	 *              changed significantly and recompute the whole layout even if it
	 *              keeps track of changes with listeners. False can be used after
	 *              dynamic layout in a context is turned back on so that layout
	 *              algorithm working in background can apply accumulated changes.
	 *              Static layout algorithm can ignore this call entirely if clean
	 *              is false.
	 * @since 2.0
	 */
	public void applyLayout(boolean clean);
}
