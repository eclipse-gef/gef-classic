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
package org.eclipse.zest.layouts.algorithms;

import org.eclipse.zest.layouts.LayoutAlgorithm;
import org.eclipse.zest.layouts.interfaces.LayoutContext;

public class CompositeLayoutAlgorithm implements LayoutAlgorithm {

	private LayoutAlgorithm[] algorithms = null;

	public CompositeLayoutAlgorithm(LayoutAlgorithm[] algorithms) {
		this.algorithms = algorithms;
	}

	/**
	 * @deprecated Since Zest 2.0, use
	 *             {@link #CompositeLayoutAlgorithm(LayoutAlgorithm[])}
	 */
	@Deprecated
	public CompositeLayoutAlgorithm(int style, LayoutAlgorithm[] layoutAlgorithms) {
		this(layoutAlgorithms);
	}

	@Override
	public void applyLayout(boolean clean) {
		for (LayoutAlgorithm algorithm : algorithms) {
			algorithm.applyLayout(clean);
		}
	}

	@Override
	public void setLayoutContext(LayoutContext context) {
		for (LayoutAlgorithm algorithm : algorithms) {
			algorithm.setLayoutContext(context);
		}
	}
}
