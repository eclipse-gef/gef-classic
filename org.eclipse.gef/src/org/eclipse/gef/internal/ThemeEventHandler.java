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

package org.eclipse.gef.internal;

import java.util.Hashtable;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;

/**
 * Forwards the theme changes of the Eclipse theme engine to
 * {@link ThemeService}.
 */
public class ThemeEventHandler implements EventHandler {

	private static final String THEME_CHANGED = "org/eclipse/e4/ui/css/swt/theme/ThemeManager/themeChanged"; //$NON-NLS-1$
	private static final String THEME = "theme"; //$NON-NLS-1$

	static ServiceRegistration<EventHandler> register(BundleContext context) {
		Hashtable<String, Object> properties = new Hashtable<>();
		properties.put(EventConstants.EVENT_TOPIC, THEME_CHANGED);
		return context.registerService(EventHandler.class, new ThemeEventHandler(), properties);
	}

	@Override
	public void handleEvent(Event event) {
		ThemeService.themeChanged(event.getProperty(THEME));
	}
}
