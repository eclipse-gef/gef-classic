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

package org.eclipse.gef.examples.theming;

import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import org.eclipse.core.runtime.preferences.InstanceScope;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.resource.ResourceLocator;
import org.eclipse.jface.util.IPropertyChangeListener;

import org.eclipse.ui.IActionBars;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.ActionFactory;
import org.eclipse.ui.part.ViewPart;
import org.eclipse.ui.preferences.ScopedPreferenceStore;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.ConnectionLayer;
import org.eclipse.draw2d.ManhattanConnectionRouter;
import org.eclipse.draw2d.geometry.Dimension;

import org.eclipse.gef.DefaultEditDomain;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.GraphicalViewer;
import org.eclipse.gef.KeyHandler;
import org.eclipse.gef.LayerConstants;
import org.eclipse.gef.MouseWheelHandler;
import org.eclipse.gef.MouseWheelZoomHandler;
import org.eclipse.gef.commands.CommandStack;
import org.eclipse.gef.editparts.ScalableFreeformRootEditPart;
import org.eclipse.gef.editparts.ZoomManager;
import org.eclipse.gef.palette.MarqueeToolEntry;
import org.eclipse.gef.palette.PaletteGroup;
import org.eclipse.gef.palette.PaletteRoot;
import org.eclipse.gef.palette.PanningSelectionToolEntry;
import org.eclipse.gef.palette.ToolEntry;
import org.eclipse.gef.ui.actions.RedoAction;
import org.eclipse.gef.ui.actions.ToggleGridAction;
import org.eclipse.gef.ui.actions.ToggleSnapToGeometryAction;
import org.eclipse.gef.ui.actions.UndoAction;
import org.eclipse.gef.ui.actions.ZoomComboContributionItem;
import org.eclipse.gef.ui.actions.ZoomInAction;
import org.eclipse.gef.ui.actions.ZoomOutAction;
import org.eclipse.gef.ui.palette.FlyoutPaletteComposite;
import org.eclipse.gef.ui.palette.FlyoutPaletteComposite.FlyoutPreferences;
import org.eclipse.gef.ui.palette.PaletteViewerProvider;
import org.eclipse.gef.ui.parts.GraphicalViewerKeyHandler;
import org.eclipse.gef.ui.parts.ScrollingGraphicalViewer;

import org.eclipse.gef.examples.theming.commands.AutoLayout;
import org.eclipse.gef.examples.theming.model.SchemaDiagram;
import org.eclipse.gef.examples.theming.model.TableNode;
import org.eclipse.gef.examples.theming.parts.TableEditPart;
import org.eclipse.gef.examples.theming.parts.ThemingEditPartFactory;

/**
 * A view to try out theming of GEF and the platform. It shows a database schema with the parts of GEF that have colors
 * of their own: palette, grid, selection handles, drag feedback and marquee.
 */
public class ThemingView extends ViewPart {

	private final DefaultEditDomain editDomain = new DefaultEditDomain(null);
	private final ScalableFreeformRootEditPart rootEditPart = new ScalableFreeformRootEditPart();
	// edits in the Colors and Fonts preferences don't change the theme, so the viewer doesn't refresh
	private final IPropertyChangeListener themeListener = event -> refreshTables();
	private GraphicalViewer viewer;
	private Font headerFont;
	private Font badgeFont;
	private Image tableIcon;

	@Override
	public void createPartControl(Composite parent) {
		FontData data = parent.getFont().getFontData()[0];
		headerFont = new Font(parent.getDisplay(), data.getName(), data.getHeight(), SWT.BOLD);
		badgeFont = new Font(parent.getDisplay(), data.getName(), Math.max(data.getHeight() - 3, 7), SWT.BOLD);
		tableIcon = icon("table.svg").createImage(); //$NON-NLS-1$

		editDomain.setPaletteRoot(createPaletteRoot());
		FlyoutPaletteComposite palette = new FlyoutPaletteComposite(parent, SWT.NONE, getSite().getPage(),
				new PaletteViewerProvider(editDomain), createPalettePreferences());
		createViewer(palette);
		palette.setGraphicalControl(viewer.getControl());

		getSite().setSelectionProvider(viewer);
		contributeActions();
		PlatformUI.getWorkbench().getThemeManager().addPropertyChangeListener(themeListener);
	}

	private void createViewer(Composite parent) {
		viewer = new ScrollingGraphicalViewer();
		viewer.createControl(parent);
		editDomain.addViewer(viewer);
		viewer.getControl().setBackground(ColorConstants.listBackground);
		viewer.setRootEditPart(rootEditPart);
		((ConnectionLayer) rootEditPart.getLayer(LayerConstants.CONNECTION_LAYER))
				.setConnectionRouter(new ManhattanConnectionRouter());
		viewer.setEditPartFactory(new ThemingEditPartFactory(headerFont, badgeFont, tableIcon));
		viewer.setContents(new SchemaDiagram());
		viewer.setProperty(MouseWheelHandler.KeyGenerator.getKey(SWT.MOD1), MouseWheelZoomHandler.SINGLETON);
		viewer.setKeyHandler(new GraphicalViewerKeyHandler(viewer).setParent(new KeyHandler()));
	}

	private static FlyoutPreferences createPalettePreferences() {
		FlyoutPreferences preferences = FlyoutPaletteComposite.createFlyoutPreferences(
				new ScopedPreferenceStore(InstanceScope.INSTANCE, "org.eclipse.gef.examples.theming")); //$NON-NLS-1$
		// the palette is one of the things to look at, so it starts open
		if (preferences.getPaletteState() == 0) {
			preferences.setPaletteState(FlyoutPaletteComposite.STATE_PINNED_OPEN);
		}
		return preferences;
	}

	private static PaletteRoot createPaletteRoot() {
		PaletteRoot root = new PaletteRoot();
		PaletteGroup tools = new PaletteGroup("Tools"); //$NON-NLS-1$
		ToolEntry selection = new PanningSelectionToolEntry();
		tools.add(selection);
		tools.add(new MarqueeToolEntry());
		root.add(tools);
		root.setDefaultEntry(selection);
		return root;
	}

	private void contributeActions() {
		UndoAction undo = new UndoAction(this);
		RedoAction redo = new RedoAction(this);
		editDomain.getCommandStack().addCommandStackEventListener(event -> {
			undo.update();
			redo.update();
		});
		Action layout = new Action("Auto Layout") { //$NON-NLS-1$
			@Override
			public void run() {
				autoLayout();
			}
		};
		layout.setImageDescriptor(icon("layout.svg")); //$NON-NLS-1$

		IActionBars bars = getViewSite().getActionBars();
		bars.setGlobalActionHandler(ActionFactory.UNDO.getId(), undo);
		bars.setGlobalActionHandler(ActionFactory.REDO.getId(), redo);
		IToolBarManager toolBar = bars.getToolBarManager();
		toolBar.add(layout);
		toolBar.add(new Separator());
		toolBar.add(new ZoomOutAction(getZoomManager()));
		toolBar.add(new ZoomInAction(getZoomManager()));
		toolBar.add(new ZoomComboContributionItem(getSite().getPage()));
		IMenuManager menu = bars.getMenuManager();
		menu.add(withoutCommand(new ToggleGridAction(viewer)));
		menu.add(withoutCommand(new ToggleSnapToGeometryAction(viewer)));
	}

	/** GEF names commands for its toggle actions that nothing declares, which the workbench would log. */
	private static Action withoutCommand(Action action) {
		action.setActionDefinitionId(null);
		return action;
	}

	private static ImageDescriptor icon(String name) {
		return ResourceLocator.imageDescriptorFromBundle(ThemingView.class, "icons/" + name) //$NON-NLS-1$
				.orElseGet(ImageDescriptor::getMissingImageDescriptor);
	}

	private void autoLayout() {
		Map<TableNode, Dimension> sizes = new LinkedHashMap<>();
		for (EditPart part : viewer.getContents().getChildren()) {
			TableEditPart table = (TableEditPart) part;
			sizes.put(table.getModel(), table.getPreferredSize());
		}
		editDomain.getCommandStack().execute(AutoLayout.createCommand(sizes));
	}

	private void refreshTables() {
		if (viewer.getControl() != null && !viewer.getControl().isDisposed()) {
			viewer.getContents().getChildren().forEach(EditPart::refresh);
		}
	}

	private ZoomManager getZoomManager() {
		return rootEditPart.getZoomManager();
	}

	@Override
	public <T> T getAdapter(Class<T> type) {
		if (type == CommandStack.class) {
			return type.cast(editDomain.getCommandStack());
		}
		if (type == ZoomManager.class) {
			return type.cast(getZoomManager());
		}
		if (type == GraphicalViewer.class) {
			return type.cast(viewer);
		}
		return super.getAdapter(type);
	}

	@Override
	public void setFocus() {
		viewer.getControl().setFocus();
	}

	@Override
	public void dispose() {
		PlatformUI.getWorkbench().getThemeManager().removePropertyChangeListener(themeListener);
		editDomain.setActiveTool(null);
		super.dispose();
		if (headerFont != null) {
			headerFont.dispose();
			badgeFont.dispose();
			tableIcon.dispose();
		}
	}
}
