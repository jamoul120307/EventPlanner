package eventplanner.server;

import eventplanner.control.SupplierController;
import eventplanner.entity.*;

public final class ServerMain {
    private ServerMain() { }
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5555;
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Port must be 1..65535");
        SupplierDAO dao = new SupplierDAO(Database.fromConfiguration());
        int count = dao.findAll().size(); // Fail before accepting clients if MySQL/schema is unavailable.
        System.out.println("MySQL connected. Suppliers: " + count);
        EventPlannerServer server = new EventPlannerServer(port, new SupplierController(dao));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> { try { server.close(); } catch (Exception ignored) { } }));
        server.listen();
    }
}
