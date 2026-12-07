package eventplanner;

import eventplanner.boundary.SupplierView;
import eventplanner.client.ClientMain;
import eventplanner.control.SupplierController;
import eventplanner.entity.*;
import eventplanner.protocol.ContactUpdate;
import eventplanner.server.EventPlannerServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.ServerSocket;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import static org.junit.jupiter.api.Assertions.*;

/** Exercises the real Swing controls, real OCSF server and real MySQL together. */
@EnabledIfSystemProperty(named="eventplanner.gui", matches="true")
class PrototypeGuiTest {
    private SupplierView view;
    @Test void userCanConnectSelectValidateSaveAndRefresh() throws Exception {
        SupplierDAO dao = new SupplierDAO(Database.fromConfiguration());
        Supplier original = dao.findAll().get(0);
        int port; try (ServerSocket socket = new ServerSocket(0)) { port = socket.getLocalPort(); }
        EventPlannerServer server = new EventPlannerServer(port, new SupplierController(dao)); server.listen();
        try {
            edt(() -> { ClientMain.configureLookAndFeel(); view = new SupplierView("127.0.0.1", port); view.setVisible(true); });
            click("connect"); await(() -> table().getRowCount() >= 6 && button("refresh").isEnabled());
            edt(() -> table().setRowSelectionInterval(0, 0));
            edt(() -> assertEquals(original.contactName(), text("contactName").getText()));
            edt(() -> text("email").setText("invalid")); click("save");
            edt(() -> assertTrue(label("status").getText().contains("דוא״ל")));
            assertEquals(original.email(), dao.findAll().get(0).email());
            click("refresh"); await(() -> button("refresh").isEnabled());
            edt(() -> assertEquals(original.email(), text("email").getText()));
            edt(() -> text("phone").setText("052-765-4321")); click("save");
            await(() -> button("refresh").isEnabled() && label("status").getText().startsWith("פרטי הקשר נשמרו"));
            assertEquals("052-765-4321", dao.findAll().get(0).phone());
            edt(() -> assertEquals("052-765-4321", table().getValueAt(0, 4)));
            edt(() -> text("phone").setText(original.phone())); click("save");
            await(() -> button("refresh").isEnabled() && text("phone").getText().equals(original.phone()));
            click("refresh"); await(() -> button("refresh").isEnabled());
            edt(() -> { assertEquals(original.phone(), text("phone").getText()); assertTrue(text("address").isEnabled()); });
            capture("desktop.png", 1150, 600); capture("compact.png", 950, 500);
        } finally {
            if (view != null) edt(() -> view.dispatchEvent(new java.awt.event.WindowEvent(view, java.awt.event.WindowEvent.WINDOW_CLOSING)));
            server.close();
            Supplier current = dao.findAll().get(0);
            if (!current.phone().equals(original.phone())) dao.updateContact(new ContactUpdate(original.id(), original.contactName(), original.phone(), original.email(), original.address()));
        }
    }
    private void capture(String filename, int width, int height) throws Exception {
        Path output = Path.of("target", "screenshots", filename); Files.createDirectories(output.getParent());
        edt(() -> {
            view.setSize(width, height); view.validate();
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics(); view.paintAll(graphics); graphics.dispose();
            try { ImageIO.write(image, "png", output.toFile()); } catch (Exception e) { throw new RuntimeException(e); }
        });
    }
    private void click(String name) throws Exception { edt(() -> { assertTrue(button(name).isEnabled(), name); button(name).doClick(); }); }
    private JTable table() { return (JTable)find(view, "suppliers"); }
    private JTextField text(String name) { return (JTextField)find(view, name); }
    private JButton button(String name) { return (JButton)find(view, name); }
    private JLabel label(String name) { return (JLabel)find(view, name); }
    private Component find(Container parent, String name) {
        for (Component c : parent.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container child) { Component found = find(child, name); if (found != null) return found; }
        }
        return null;
    }
    private void await(BooleanSupplier check) throws Exception {
        for (int i=0; i<160; i++) {
            AtomicReference<Boolean> done = new AtomicReference<>(false);
            edt(() -> done.set(check.getAsBoolean())); if (done.get()) return;
            Thread.sleep(100);
        }
        fail("Desktop operation did not finish in 16 seconds");
    }
    private void edt(Runnable task) throws Exception { SwingUtilities.invokeAndWait(task); }
}
