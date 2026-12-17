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
package org.eclipse.gef.examples.flow.figures;

/**
 * A figure that shows its selection state itself instead of through handles.
 */
public interface SelectableFigure {

	void setSelected(boolean selected);

	void setFocus(boolean focus);
}
