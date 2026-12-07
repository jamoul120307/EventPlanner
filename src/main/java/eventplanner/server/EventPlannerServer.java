package eventplanner.server;

import eventplanner.control.SupplierController;
import eventplanner.protocol.Request;
import eventplanner.protocol.Response;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import java.io.IOException;
import java.util.logging.Logger;

/** Control/communication tier. The desktop client never connects directly to MySQL. */
public final class EventPlannerServer extends AbstractServer {
    private static final Logger LOG = Logger.getLogger(EventPlannerServer.class.getName());
    private final SupplierController controller;
    public EventPlannerServer(int port, SupplierController controller) { super(port); this.controller = controller; }

    @Override protected void handleMessageFromClient(Object message, ConnectionToClient client) {
        Response response = message instanceof Request request ? controller.dispatch(request)
                : Response.error(null, Response.Code.BAD_REQUEST, "סוג הודעה לא נתמך.");
        try { synchronized (client) { client.sendToClient(response); } }
        catch (IOException e) { LOG.warning("Client disconnected before receiving response: " + e.getMessage()); }
    }
    @Override protected void serverStarted() { LOG.info("EventPlanner OCSF server listening on TCP " + getPort()); }
    @Override protected void listeningException(Throwable e) { LOG.severe("Server listener stopped: " + e.getMessage()); }
}
