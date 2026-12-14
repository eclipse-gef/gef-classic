/*******************************************************************************
 * Copyright (c) 2026 Vector Informatik GmbH and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.draw2d.test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayDeque;
import java.util.Deque;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.LineAttributes;
import org.eclipse.swt.widgets.Display;

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.SWTGraphics;
import org.eclipse.draw2d.ScaledGraphics;
import org.eclipse.draw2d.test.utils.GraphicsRecorder;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link ScaledGraphics} scales line dashes and dash offsets with
 * its zoom, like it does for the line width.
 */
@SuppressWarnings({ "removal", "deprecation" })
public class ScaledGraphicsLineAttributesTest {

	private final LineAttributesRecorder recorder = new LineAttributesRecorder();
	private final Graphics graphics = new ScaledGraphics(recorder);

	@AfterEach
	public void tearDown() {
		graphics.dispose();
		recorder.dispose();
	}

	@Test
	public void testSetLineDashFloatIsZoomed() {
		graphics.scale(2.5);
		graphics.setLineDash(new float[] { 2f, 3f });
		assertArrayEquals(new float[] { 5f, 7.5f }, recorder.attributes.dash);
		assertEquals(SWT.LINE_CUSTOM, recorder.attributes.style);
	}

	@Test
	public void testSetLineDashIntIsZoomed() {
		graphics.scale(2.5);
		graphics.setLineDash(new int[] { 2, 3 });
		assertArrayEquals(new float[] { 5f, 8f }, recorder.attributes.dash);
	}

	@Test
	public void testSetLineDashIntStaysPositiveWhenZoomedOut() {
		graphics.scale(0.25);
		graphics.setLineDash(new int[] { 1, 1 });
		assertArrayEquals(new float[] { 1f, 1f }, recorder.attributes.dash);
	}

	@Test
	public void testSetLineDashFloatStaysAtLeastOnePixelWhenZoomedOut() {
		graphics.scale(0.25);
		graphics.setLineDash(new float[] { 1f, 2f, 8f });
		assertArrayEquals(new float[] { 1f, 1f, 2f }, recorder.attributes.dash);
		graphics.setLineAttributes(new LineAttributes(1f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_CUSTOM,
				new float[] { 1f, 2f }, 0f, 10f));
		assertArrayEquals(new float[] { 1f, 1f }, recorder.attributes.dash);
	}

	@Test
	public void testSetLineDashFloatKeepsSubPixelDashes() {
		graphics.setLineDash(new float[] { 0.5f, 0.5f });
		assertArrayEquals(new float[] { 0.5f, 0.5f }, recorder.attributes.dash);
		graphics.scale(0.5);
		graphics.setLineDash(new float[] { 0.5f, 2f });
		assertArrayEquals(new float[] { 0.25f, 1f }, recorder.attributes.dash);
	}

	/**
	 * A dash lengthened to one pixel is made up for by the following gap, so that
	 * a pattern aligned to a grid (like the dotted lines of a grid layer) stays
	 * aligned when zoomed out.
	 */
	@Test
	public void testSetLineDashFloatKeepsPatternLengthWhenZoomedOut() {
		graphics.scale(0.75);
		graphics.setLineDash(new float[] { 1f, 11f, 1f, 11f, 1f, 23f });
		assertArrayEquals(new float[] { 1f, 8f, 1f, 8f, 1f, 17f }, recorder.attributes.dash);
	}

	/**
	 * A gap shortened by the length added to a dash must not end up just below a
	 * whole number, as {@link SWTGraphics} truncates it without advanced
	 * graphics.
	 */
	@Test
	public void testSetLineDashFloatShortenedGapKeepsWholeNumbers() {
		graphics.scale(0.6);
		graphics.setLineDash(new float[] { 1f, 14f });
		assertArrayEquals(new float[] { 1f, 8f }, recorder.attributes.dash);
	}

	/**
	 * A pattern with an odd number of values swaps dashes and gaps on every
	 * repetition, so no value is shortened.
	 */
	@Test
	public void testSetLineDashOddLengthIsNotShortened() {
		graphics.scale(0.25);
		graphics.setLineDash(new float[] { 1f, 8f, 8f });
		assertArrayEquals(new float[] { 1f, 2f, 2f }, recorder.attributes.dash);
		graphics.setLineDash(new int[] { 1, 8, 8 });
		assertArrayEquals(new float[] { 1f, 2f, 2f }, recorder.attributes.dash);
	}

	@Test
	public void testSetLineDashIntKeepsPatternLengthWhenZoomedOut() {
		graphics.scale(0.25);
		graphics.setLineDash(new int[] { 1, 11, 1, 11 });
		// pattern length 24 * 0.25 = 6, instead of 8 without shortening the gaps
		assertArrayEquals(new float[] { 1f, 2f, 1f, 2f }, recorder.attributes.dash);
	}

	@Test
	public void testSetLineDashIntKeepsEvenPatternsEven() {
		graphics.scale(1.5);
		graphics.setLineDash(new int[] { 1, 1 });
		assertArrayEquals(new float[] { 2f, 2f }, recorder.attributes.dash);
		graphics.scale(1.25 / 1.5);
		assertArrayEquals(new float[] { 1f, 1f }, recorder.attributes.dash);
	}

	/**
	 * Zoomed float dashes that are whole numbers must not end up just below them,
	 * as {@link SWTGraphics} truncates them without advanced graphics.
	 */
	@Test
	public void testSetLineDashFloatKeepsWholeNumbers() {
		graphics.scale(0.8);
		graphics.setLineDash(new float[] { 17f, 20f, 30f });
		assertArrayEquals(new float[] { 13.6f, 16f, 24f }, recorder.attributes.dash);
	}

	/**
	 * The zoom of a printer graphics contains the ratio of printer and screen
	 * resolution. Custom dashes set through line attributes print as with the
	 * former printer specific scaling, as long as no further scale is applied.
	 */
	@Test
	public void testPrinterResolutionZoomMatchesFormerPrinterDashScaling() {
		float printerDot = 600f / 96f + 0.0000001f;
		graphics.scale(600.0 / 96.0);
		graphics.setLineAttributes(new LineAttributes(1f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_CUSTOM,
				new float[] { 3f, 5f }, 1f, 10f));
		assertArrayEquals(new float[] { 3f * printerDot, 5f * printerDot }, recorder.attributes.dash, 0.0001f);
		assertEquals(printerDot, recorder.attributes.dashOffset, 0.0001f);

		// a further scale while painting now applies to the dashes as well
		graphics.scale(2);
		assertArrayEquals(new float[] { 37.5f, 62.5f }, recorder.attributes.dash, 0.0001f);
		assertEquals(12.5f, recorder.attributes.dashOffset, 0.0001f);

		// dashes set individually are zoomed as well, which they were not before
		graphics.setLineDash(new int[] { 4, 2 });
		assertArrayEquals(new float[] { 50f, 25f }, recorder.attributes.dash);
	}

	@Test
	public void testPrinterResolutionZoomKeepsWholePrinterPixels() {
		graphics.scale(600.0 / 144.0);
		graphics.setLineAttributes(new LineAttributes(1f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_CUSTOM,
				new float[] { 30f }, 0f, 10f));
		assertArrayEquals(new float[] { 125f }, recorder.attributes.dash);
	}

	/**
	 * Without advanced graphics, {@link SWTGraphics} truncates float dashes to
	 * integers when drawing. Dashes zoomed below one pixel must therefore not
	 * become zero, which the GC rejects.
	 */
	@Test
	@SuppressWarnings("static-method")
	public void testDrawWithFloatDashesZoomedOutOnSWTGraphics() {
		Image image = new Image(Display.getDefault(), 20, 20);
		GC gc = new GC(image);
		SWTGraphics swtGraphics = new SWTGraphics(gc);
		Graphics scaledGraphics = new ScaledGraphics(swtGraphics);
		try {
			scaledGraphics.scale(0.5);
			scaledGraphics.setLineDash(new float[] { 1f, 1f });
			assertDoesNotThrow(() -> scaledGraphics.drawLine(0, 0, 30, 0));
			scaledGraphics.setLineAttributes(new LineAttributes(1f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_CUSTOM,
					new float[] { 1.5f, 1.5f }, 0f, 10f));
			assertDoesNotThrow(() -> scaledGraphics.drawLine(0, 2, 30, 2));
		} finally {
			scaledGraphics.dispose();
			swtGraphics.dispose();
			gc.dispose();
			image.dispose();
		}
	}

	@Test
	public void testSetLineDashNullResetsDashes() {
		graphics.scale(2);
		graphics.setLineDash(new float[] { 2f, 3f });
		graphics.setLineDash((float[]) null);
		assertNull(recorder.attributes.dash);
		graphics.setLineDash(new int[] { 2, 3 });
		graphics.setLineDash((int[]) null);
		assertNull(recorder.attributes.dash);
		assertEquals(SWT.LINE_SOLID, recorder.attributes.style);
	}

	@Test
	public void testSetLineDashOffsetIsZoomed() {
		graphics.scale(2);
		graphics.setLineDashOffset(1.5f);
		assertEquals(3f, recorder.attributes.dashOffset);
	}

	@Test
	public void testSetLineAttributesIsZoomed() {
		graphics.scale(2);
		graphics.setLineAttributes(new LineAttributes(1.5f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_CUSTOM,
				new float[] { 2f, 3f }, 0.5f, 10f));
		assertEquals(3f, recorder.attributes.width);
		assertArrayEquals(new float[] { 4f, 6f }, recorder.attributes.dash);
		assertEquals(1f, recorder.attributes.dashOffset);
	}

	@Test
	public void testSetLineAttributesWithNonCustomStyleZoomsDashes() {
		graphics.scale(2);
		graphics.setLineAttributes(new LineAttributes(1f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_DASH,
				new float[] { 4f, 2f }, 0f, 10f));
		assertEquals(SWT.LINE_DASH, recorder.attributes.style);
		assertArrayEquals(new float[] { 8f, 4f }, recorder.attributes.dash);

		// the style is kept when the zoom changes
		graphics.scale(1.5);
		assertEquals(SWT.LINE_DASH, recorder.attributes.style);
		assertArrayEquals(new float[] { 12f, 6f }, recorder.attributes.dash);
	}

	@Test
	public void testSetLineAttributesWithoutDashes() {
		graphics.scale(2);
		graphics.setLineAttributes(new LineAttributes(1.5f));
		assertEquals(3f, recorder.attributes.width);
		assertNull(recorder.attributes.dash);
	}

	@Test
	public void testGetLineAttributesReturnsUnzoomedValues() {
		graphics.scale(2);
		LineAttributes attributes = new LineAttributes(1.5f, SWT.CAP_FLAT, SWT.JOIN_MITER, SWT.LINE_CUSTOM,
				new float[] { 2f, 3f }, 0.5f, 10f);
		graphics.setLineAttributes(attributes);

		LineAttributes actual = graphics.getLineAttributes();
		assertEquals(1.5f, actual.width);
		assertArrayEquals(new float[] { 2f, 3f }, actual.dash);
		assertEquals(0.5f, actual.dashOffset);

		// setting the queried attributes again must not change the applied values
		graphics.setLineAttributes(actual);
		assertArrayEquals(new float[] { 4f, 6f }, recorder.attributes.dash);
		assertEquals(1f, recorder.attributes.dashOffset);
	}

	@Test
	public void testGetLineAttributesReturnsRoundedIntDashesUnchanged() {
		graphics.scale(0.25);
		graphics.setLineDash(new int[] { 1, 3 });
		assertArrayEquals(new float[] { 1f, 3f }, graphics.getLineAttributes().dash);

		graphics.scale(6); // zoom 1.5, so that 3 is zoomed to 4.5 and rounded
		graphics.setLineDash(new int[] { 3 });
		assertArrayEquals(new float[] { 5f }, recorder.attributes.dash);
		assertArrayEquals(new float[] { 3f }, graphics.getLineAttributes().dash);
	}

	@Test
	public void testGetLineAttributesKeepsAppliedDashes() {
		graphics.scale(2);
		graphics.setLineDash(new int[] { 4, 2 });
		graphics.setLineDashOffset(1f);
		graphics.getLineAttributes();
		assertArrayEquals(new float[] { 8f, 4f }, recorder.attributes.dash);
		assertEquals(2f, recorder.attributes.dashOffset);
	}

	@Test
	public void testGetLineAttributesUnzoomsUntouchedDashState() {
		recorder.setLineDash(new float[] { 7f });
		recorder.setLineDashOffset(3f);
		graphics.scale(2);
		LineAttributes actual = graphics.getLineAttributes();
		assertArrayEquals(new float[] { 3.5f }, actual.dash);
		assertEquals(1.5f, actual.dashOffset);
	}

	/**
	 * Restoring queried attributes must apply untouched dash lengths of whole
	 * pixels as they were, not just below a whole number, as {@link SWTGraphics}
	 * truncates them without advanced graphics.
	 */
	@Test
	public void testRestoringUntouchedDashStateKeepsIt() {
		float[] dash = { 1f, 2f, 4f, 8f, 16f, 32f };
		recorder.setLineDash(dash);
		recorder.setLineDashOffset(4f);
		graphics.scale(0.12);
		graphics.setLineAttributes(graphics.getLineAttributes());
		assertArrayEquals(dash, recorder.attributes.dash, 0.0001f);
		for (int i = 0; i < dash.length; i++) {
			assertEquals((int) dash[i], (int) recorder.attributes.dash[i]);
		}
		assertEquals(4f, recorder.attributes.dashOffset, 0.0001f);
	}

	@Test
	public void testRestoringUntouchedDashStateKeepsWholeGaps() {
		recorder.setLineDash(new float[] { 1f, 2f });
		graphics.scale(0.6);
		graphics.setLineAttributes(graphics.getLineAttributes());
		assertEquals(1, (int) recorder.attributes.dash[0]);
		assertEquals(2, (int) recorder.attributes.dash[1]);
	}

	@Test
	public void testScaleRezoomsDashes() {
		graphics.setLineDash(new float[] { 2f, 3f });
		graphics.setLineDashOffset(1f);
		graphics.scale(2);
		assertArrayEquals(new float[] { 4f, 6f }, recorder.attributes.dash);
		assertEquals(2f, recorder.attributes.dashOffset);
		assertEquals(SWT.LINE_CUSTOM, recorder.attributes.style);
	}

	@Test
	public void testScaleRezoomsIntDashesWithRounding() {
		graphics.setLineDash(new int[] { 1, 3 });
		graphics.scale(0.25);
		assertArrayEquals(new float[] { 1f, 1f }, recorder.attributes.dash);
		graphics.scale(4);
		assertArrayEquals(new float[] { 1f, 3f }, recorder.attributes.dash);
	}

	@Test
	public void testScaleKeepsNonCustomLineStyle() {
		graphics.setLineDash(new float[] { 2f, 3f });
		graphics.setLineStyle(SWT.LINE_SOLID);
		graphics.scale(2);
		assertEquals(SWT.LINE_SOLID, recorder.attributes.style);
		// the dash pattern is still zoomed, as it becomes active again with a custom
		// line style
		assertArrayEquals(new float[] { 4f, 6f }, recorder.attributes.dash);
	}

	@Test
	public void testScaleKeepsUntouchedDashState() {
		recorder.setLineDash(new float[] { 7f });
		recorder.setLineStyle(SWT.LINE_DOT);
		graphics.scale(2);
		assertArrayEquals(new float[] { 7f }, recorder.attributes.dash);
		assertEquals(SWT.LINE_DOT, recorder.attributes.style);
	}

	@Test
	public void testPopStateRestoresDashesForRestoredZoom() {
		graphics.scale(2);
		graphics.setLineDash(new float[] { 1f });
		graphics.setLineDashOffset(1f);
		graphics.pushState();
		graphics.setLineDash(new float[] { 3f });
		graphics.setLineDashOffset(2f);
		graphics.scale(2);
		assertArrayEquals(new float[] { 12f }, recorder.attributes.dash);
		assertEquals(8f, recorder.attributes.dashOffset);

		graphics.popState();
		assertArrayEquals(new float[] { 2f }, recorder.attributes.dash);
		assertEquals(2f, recorder.attributes.dashOffset);
		assertArrayEquals(new float[] { 1f }, graphics.getLineAttributes().dash);
		assertEquals(1f, graphics.getLineAttributes().dashOffset);

		// zooming after restoring must use the restored dash pattern and offset
		graphics.scale(3);
		assertArrayEquals(new float[] { 6f }, recorder.attributes.dash);
		assertEquals(6f, recorder.attributes.dashOffset);
	}

	@Test
	public void testRestoreStateRestoresDashesForRestoredZoom() {
		graphics.scale(2);
		graphics.setLineDash(new int[] { 1 });
		graphics.setLineDashOffset(1f);
		graphics.pushState();
		graphics.setLineDash(new int[] { 3 });
		graphics.setLineDashOffset(2f);
		graphics.scale(2);

		graphics.restoreState();
		assertArrayEquals(new float[] { 2f }, recorder.attributes.dash);
		assertEquals(2f, recorder.attributes.dashOffset);

		// the state is kept on the stack and can be restored again
		graphics.setLineDash(new int[] { 5 });
		graphics.restoreState();
		assertArrayEquals(new float[] { 2f }, recorder.attributes.dash);
		graphics.popState();
	}

	@Test
	public void testNestedScaledGraphicsTakesOverDashes() {
		graphics.setLineDash(new float[] { 2f });
		Graphics nested = new ScaledGraphics(graphics);
		nested.scale(2);
		assertArrayEquals(new float[] { 4f }, recorder.attributes.dash);
		nested.dispose();
	}

	/**
	 * Records the line attributes, mimicking the behavior of {@link SWTGraphics}
	 * regarding dashes and line style, including that
	 * {@link #getLineAttributes()} returns the live state.
	 */
	private static class LineAttributesRecorder extends GraphicsRecorder {
		private final Deque<LineAttributes> stack = new ArrayDeque<>();
		private final LineAttributes attributes = new LineAttributes(1f);

		@Override
		public void setLineWidthFloat(float width) {
			attributes.width = width;
		}

		@Override
		public float getLineWidthFloat() {
			return attributes.width;
		}

		@Override
		public void setLineDash(int[] value) {
			if (value == null) {
				setLineDash((float[]) null);
				return;
			}
			float[] floatValue = new float[value.length];
			for (int i = 0; i < value.length; i++) {
				floatValue[i] = value[i];
			}
			setLineDash(floatValue);
		}

		@Override
		public void setLineDash(float[] value) {
			attributes.dash = value == null ? null : value.clone();
			attributes.style = value == null ? SWT.LINE_SOLID : SWT.LINE_CUSTOM;
		}

		@Override
		public void setLineDashOffset(float value) {
			attributes.dashOffset = value;
		}

		@Override
		public void setLineStyle(int value) {
			attributes.style = value;
		}

		@Override
		public void setLineAttributes(LineAttributes value) {
			restore(value);
		}

		@Override
		public LineAttributes getLineAttributes() {
			return attributes;
		}

		@Override
		public void pushState() {
			stack.push(SWTGraphics.clone(attributes));
		}

		@Override
		public void popState() {
			restore(stack.pop());
		}

		@Override
		public void restoreState() {
			restore(stack.peek());
		}

		private void restore(LineAttributes state) {
			attributes.width = state.width;
			attributes.dash = state.dash == null ? null : state.dash.clone();
			attributes.dashOffset = state.dashOffset;
			attributes.style = state.style;
		}
	}
}
