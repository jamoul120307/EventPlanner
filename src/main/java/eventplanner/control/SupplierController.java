package eventplanner.control;

import eventplanner.entity.SupplierDAO;
import eventplanner.protocol.*;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SupplierController {
    private static final Logger LOG = Logger.getLogger(SupplierController.class.getName());
    private final SupplierDAO supplierDAO;
    public SupplierController(SupplierDAO supplierDAO) { this.supplierDAO = supplierDAO; }

    public Response dispatch(Request request) {
        if (request == null || request.id() == null || request.action() == null)
            return Response.error(request == null ? null : request.id(), Response.Code.BAD_REQUEST, "Invalid request.");
        try {
            return switch (request.action()) {
                case LIST_SUPPLIERS -> Response.ok(request.id(), "Supplier list updated.", supplierDAO.findAll());
                case UPDATE_SUPPLIER_CONTACT -> update(request);
            };
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Supplier database operation failed", e);
            return Response.error(request.id(), Response.Code.DATABASE_ERROR, "The database operation failed. Check the server and try again.");
        }
    }

    private Response update(Request request) throws SQLException {
        ContactUpdate update = request.update();
        String error = validate(update);
        if (error != null) return Response.error(request.id(), Response.Code.VALIDATION_ERROR, error);
        ContactUpdate contact = new ContactUpdate(update.supplierId(), update.contactName().strip(),
                update.phone().strip(), update.email().strip(), update.address().strip());
        if (!supplierDAO.updateContact(contact)) {
            return Response.error(request.id(), Response.Code.NOT_FOUND, "Supplier not found. Refresh the list.");
        }
        return Response.ok(request.id(), "Contact details saved successfully.", supplierDAO.findAll());
    }

    public static String validate(ContactUpdate contact) {
        if (contact == null || contact.supplierId() <= 0) return "Select a valid supplier.";
        if (empty(contact.contactName()) || contact.contactName().strip().length() > 100) return "Enter a contact name (up to 100 characters).";
        if (empty(contact.phone()) || contact.phone().strip().length() > 30 || !contact.phone().strip().matches("\\+?[0-9 ()-]+")) return "Enter a valid phone number.";
        int phoneDigits = contact.phone().replaceAll("[^0-9]", "").length();
        if (phoneDigits < 7 || phoneDigits > 15) return "The phone number must contain 7 to 15 digits.";
        if (empty(contact.email()) || contact.email().strip().length() > 254 || !contact.email().strip().matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")) return "Enter a valid email address, for example name@example.com.";
        if (empty(contact.address()) || contact.address().strip().length() > 255) return "Enter an address (up to 255 characters).";
        return null;
    }
    private static boolean empty(String value) { return value == null || value.isBlank(); }
}
