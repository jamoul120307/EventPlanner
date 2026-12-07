package client;

import javax.swing.JFrame;

public abstract class BaseView extends JFrame {
    protected BaseView(String title) { super(title); }
    public abstract void showResponse(Response response);
}
