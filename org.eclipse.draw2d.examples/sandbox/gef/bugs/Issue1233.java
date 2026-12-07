package gef.bugs;

import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.LightweightSystem;
import org.eclipse.draw2d.geometry.Rectangle;

public class Issue1233 {

	public static void main(String[] args) {
		Display display = new Display();
		Shell shell = new Shell(display);
		shell.setSize(400, 300);

		LightweightSystem lws = new LightweightSystem(shell);
		lws.setContents(new TestFigure());

		shell.open();

		while (!shell.isDisposed()) {
			if (!display.readAndDispatch()) {
				display.sleep();
			}
		}

		display.dispose();
	}

	private static class TestFigure extends Figure {

		@Override
		protected void paintFigure(Graphics graphics) {
			graphics.scale(10);
			graphics.clipRect(new Rectangle(0, 0, 20, 20));

			graphics.pushState();

			graphics.translate(0.5f, 0.0f);

			graphics.setBackgroundColor(ColorConstants.red);
			graphics.fillRectangle(new Rectangle(0, 0, 20, 20));

			graphics.popState();

			graphics.setBackgroundColor(ColorConstants.blue);
			graphics.fillRectangle(new Rectangle(0, 0, 20, 20));
		}
	}
}
