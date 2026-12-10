package server;

import shared.ContactValidator;
import client.ContactUpdate;
import client.Request;
import client.Response;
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
        String error = ContactValidator.validate(update);
        if (error != null) return Response.error(request.id(), Response.Code.VALIDATION_ERROR, error);
        ContactUpdate contact = new ContactUpdate(update.supplierId(), update.contactName().strip(),
                update.phone().strip(), update.email().strip(), update.address().strip());
        if (!supplierDAO.updateContact(contact)) {
            return Response.error(request.id(), Response.Code.NOT_FOUND, "Supplier not found. Refresh the list.");
        }
        return Response.ok(request.id(), "Contact details saved successfully.", supplierDAO.findAll());
    }

}
