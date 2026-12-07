package eventplanner;

import eventplanner.client.EventPlannerClient;
import eventplanner.control.SupplierController;
import eventplanner.entity.*;
import eventplanner.protocol.*;
import eventplanner.server.EventPlannerServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/** Real TCP + course OCSF + real MySQL. Explicit opt-in avoids touching unrelated databases. */
@EnabledIfSystemProperty(named="eventplanner.integration", matches="true")
class PrototypeIntegrationTest {
    private Response send(EventPlannerClient client, Request request) throws Exception { return client.sendRequest(request).get(15, TimeUnit.SECONDS); }
    @Test void fullSupplierRoundTripPersistenceValidationAndRestart() throws Exception {
        Database database = Database.fromConfiguration(); SupplierDAO dao = new SupplierDAO(database);
        int port; try (ServerSocket socket = new ServerSocket(0)) { port = socket.getLocalPort(); }
        EventPlannerServer server = new EventPlannerServer(port, new SupplierController(dao)); server.listen();
        EventPlannerClient firstClient = new EventPlannerClient("127.0.0.1", port), secondClient = new EventPlannerClient("127.0.0.1", port);
        Supplier original = null;
        try {
            firstClient.openConnection(); secondClient.openConnection();
            Response list = send(firstClient, Request.list()); assertTrue(list.success()); assertTrue(list.suppliers().size() >= 6);
            original = list.suppliers().get(0);
            ContactUpdate update = new ContactUpdate(original.id(), "בדיקת שמירה ' SQL", "052-765-4321", "saved@example.com", "רחוב בדיקה 42, חיפה");
            Response saved = send(firstClient, Request.update(update)); assertTrue(saved.success());
            Supplier fresh = saved.suppliers().stream().filter(s -> s.id() == update.supplierId()).findFirst().orElseThrow();
            assertEquals("052-765-4321", fresh.phone()); assertEquals("בדיקת שמירה ' SQL", fresh.contactName());
            assertEquals("saved@example.com", dao.findAll().get(0).email()); // Independent JDBC read.
            assertEquals(Response.Code.VALIDATION_ERROR, send(firstClient, Request.update(new ContactUpdate(fresh.id(), fresh.contactName(), "abc", fresh.email(), fresh.address()))).code());
            assertEquals(Response.Code.NOT_FOUND, send(firstClient, Request.update(new ContactUpdate(999999, "לא קיים", "0501234567", "firstClient@example.com", "כתובת"))).code());
            firstClient.closeConnection(); secondClient.closeConnection(); server.close();
            server = new EventPlannerServer(port, new SupplierController(new SupplierDAO(Database.fromConfiguration()))); server.listen();
            firstClient = new EventPlannerClient("127.0.0.1", port); firstClient.openConnection();
            assertEquals("saved@example.com", send(firstClient, Request.list()).suppliers().get(0).email());
        } finally {
            try { firstClient.closeConnection(); } catch (Exception ignored) { }
            try { secondClient.closeConnection(); } catch (Exception ignored) { }
            server.close();
            if (original != null) {
                Supplier latest = dao.findAll().get(0);
                dao.updateContact(new ContactUpdate(original.id(), original.contactName(), original.phone(), original.email(), original.address()));
            }
        }
    }
}
