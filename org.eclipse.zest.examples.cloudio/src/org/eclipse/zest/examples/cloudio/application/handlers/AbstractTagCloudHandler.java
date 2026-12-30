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

import org.eclipse.swt.widgets.Shell;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.zest.cloudio.TagCloudViewer;
import org.eclipse.zest.examples.cloudio.application.ui.TagCloudViewPart;

/**
 *
 * @author sschwieb
 *
 */
public abstract class AbstractTagCloudHandler extends AbstractHandler {

	private Shell shell;
	private TagCloudViewPart tcViewPart;

	@Override
	public final Object execute(ExecutionEvent event) throws ExecutionException {
		final IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindow(event);
		this.shell = window.getShell();
		this.tcViewPart = (TagCloudViewPart) window.getActivePage().getActivePart();
		doExecute(event);
		return null;
	}

	protected Shell getShell() {
		return shell;
	}

	protected TagCloudViewer getViewer() {
		return tcViewPart.getViewer();
	}

	/**
	 * @see #execute(ExecutionEvent)
	 */
	protected abstract void doExecute(ExecutionEvent event);
}
