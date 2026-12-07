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
package org.eclipse.gef.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;

import org.eclipse.draw2d.BasicColorProvider;
import org.eclipse.draw2d.ColorProvider;
import org.eclipse.draw2d.ColorProvider.SystemColorFactory;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.FreeformLayer;
import org.eclipse.draw2d.FreeformLayout;
import org.eclipse.draw2d.IFigure;

import java.util.List;

import org.eclipse.gef.EditPart;
import org.eclipse.gef.GraphicalEditPart;
import org.eclipse.gef.editparts.AbstractConnectionEditPart;
import org.eclipse.gef.editparts.AbstractGraphicalEditPart;
import org.eclipse.gef.editparts.ScalableFreeformRootEditPart;
import org.eclipse.gef.internal.ThemeService;
import org.eclipse.gef.internal.ui.palette.editparts.DrawerFigure;
import org.eclipse.gef.palette.PaletteDrawer;
import org.eclipse.gef.palette.PaletteGroup;
import org.eclipse.gef.palette.PaletteRoot;
import org.eclipse.gef.palette.PaletteToolbar;
import org.eclipse.gef.ui.palette.PaletteViewer;
import org.eclipse.gef.ui.parts.ScrollingGraphicalViewer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ViewerThemeChangeTest {

	private final Color listBackground = new Color(1, 2, 3);
	private final Color button = new Color(4, 5, 6);
	private ColorProvider originalProvider;
	private Shell shell;
	private PaletteViewer viewer;
	private PaletteRoot root;
	private PaletteToolbar toolbar;
	private PaletteGroup group;
	private PaletteDrawer drawer;

	@BeforeEach
	public void setUp() {
		originalProvider = SystemColorFactory.getColorProvider();
		shell = new Shell();
		viewer = new PaletteViewer();
		viewer.createControl(shell);
		root = new PaletteRoot();
		toolbar = new PaletteToolbar("Toolbar"); //$NON-NLS-1$
		group = new PaletteGroup("Group"); //$NON-NLS-1$
		drawer = new PaletteDrawer("Drawer"); //$NON-NLS-1$
		root.add(toolbar);
		root.add(group);
		root.add(drawer);
		viewer.setPaletteRoot(root);
		SystemColorFactory.setColorProvider(new BasicColorProvider() {
			@Override
			public Color getListBackground() {
				return listBackground;
			}

			@Override
			public Color getButton() {
				return button;
			}
		});
	}

	@AfterEach
	public void tearDown() {
		SystemColorFactory.setColorProvider(originalProvider);
		shell.dispose();
	}

	@Test
	public void testThemePropertyRefreshesPalette() {
		viewer.setProperty(ThemeService.THEME_PROPERTY, new Object());
		assertPaletteColors();
	}

	@Test
	public void testThemeChangeReachesOpenViewer() {
		ThemeService.themeChanged(new Object());
		Display display = shell.getDisplay();
		while (display.readAndDispatch()) {
			// process the deferred update
		}
		assertPaletteColors();
	}

	@Test
	public void testThemePropertyRefreshesConnections() {
		ScrollingGraphicalViewer diagram = new ScrollingGraphicalViewer();
		diagram.createControl(shell);
		diagram.setRootEditPart(new ScalableFreeformRootEditPart());
		diagram.setEditPartFactory((context, model) -> {
			EditPart part = LINK.equals(model) ? new LinkPart() : new NodePart();
			part.setModel(model);
			return part;
		});
		diagram.setContents(DIAGRAM);
		int before = linkRefreshes;
		diagram.setProperty(ThemeService.THEME_PROPERTY, new Object());
		assertEquals(before + 1, linkRefreshes);
	}

	private void assertPaletteColors() {
		assertEquals(listBackground, getFigure(root).getBackgroundColor());
		assertEquals(listBackground, getFigure(group).getBackgroundColor());
		assertEquals(button, getFigure(toolbar).getBackgroundColor());
		assertEquals(listBackground,
				((DrawerFigure) getFigure(drawer)).getScrollpane().getContents().getBackgroundColor());
	}

	private IFigure getFigure(Object model) {
		return ((GraphicalEditPart) viewer.getEditPartForModel(model)).getFigure();
	}

	private static final String DIAGRAM = "diagram"; //$NON-NLS-1$
	private static final String SOURCE = "source"; //$NON-NLS-1$
	private static final String TARGET = "target"; //$NON-NLS-1$
	private static final String LINK = "link"; //$NON-NLS-1$
	private int linkRefreshes;

	private static class NodePart extends AbstractGraphicalEditPart {
		@Override
		protected IFigure createFigure() {
			if (DIAGRAM.equals(getModel())) {
				FreeformLayer layer = new FreeformLayer();
				layer.setLayoutManager(new FreeformLayout());
				return layer;
			}
			return new Figure();
		}

		@Override
		protected void createEditPolicies() {
		}

		@Override
		protected List<?> getModelChildren() {
			return DIAGRAM.equals(getModel()) ? List.of(SOURCE, TARGET) : List.of();
		}

		@Override
		protected List<?> getModelSourceConnections() {
			return SOURCE.equals(getModel()) ? List.of(LINK) : List.of();
		}

		@Override
		protected List<?> getModelTargetConnections() {
			return TARGET.equals(getModel()) ? List.of(LINK) : List.of();
		}
	}

	private class LinkPart extends AbstractConnectionEditPart {
		@Override
		protected void createEditPolicies() {
		}

		@Override
		protected void refreshVisuals() {
			linkRefreshes++;
		}
	}
}
