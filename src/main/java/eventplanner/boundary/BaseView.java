package eventplanner.boundary;

import eventplanner.protocol.Response;
import javax.swing.JFrame;

/** Boundary tier: all response rendering happens on the Swing event dispatch thread. */
public abstract class BaseView extends JFrame {
    protected BaseView(String title) { super(title); }
    public abstract void showResponse(Response response);
}
