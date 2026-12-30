/*******************************************************************************
 * Copyright (c) 2011, 2026 Stephan Schwiebert and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors: Stephan Schwiebert - initial API and implementation
 ******************************************************************************/
package org.eclipse.zest.examples.cloudio.application.handlers;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.jface.viewers.StructuredSelection;

/**
 *
 * @author sschwieb
 *
 */
public class DeselectAllHandler extends AbstractTagCloudHandler {

	@Override
	protected void doExecute(ExecutionEvent event) {
		StructuredSelection selection = new StructuredSelection();
		getViewer().setSelection(selection);
	}
}
