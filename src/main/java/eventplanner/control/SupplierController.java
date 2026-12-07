package eventplanner.control;

import eventplanner.entity.SupplierDAO;
import eventplanner.protocol.*;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Checks contact data before saving it. */
public final class SupplierController {
    private static final Logger LOG = Logger.getLogger(SupplierController.class.getName());
    private final SupplierDAO supplierDAO;
    public SupplierController(SupplierDAO supplierDAO) { this.supplierDAO = supplierDAO; }

    public Response dispatch(Request request) {
        if (request == null || request.id() == null || request.action() == null)
            return Response.error(request == null ? null : request.id(), Response.Code.BAD_REQUEST, "בקשה לא תקינה.");
        try {
            return switch (request.action()) {
                case LIST_SUPPLIERS -> Response.ok(request.id(), "רשימת הספקים עודכנה.", supplierDAO.findAll());
                case UPDATE_SUPPLIER_CONTACT -> update(request);
            };
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Supplier database operation failed", e);
            return Response.error(request.id(), Response.Code.DATABASE_ERROR, "לא ניתן להשלים את הפעולה במסד הנתונים. נסו שוב לאחר בדיקת השרת.");
        }
    }

    private Response update(Request request) throws SQLException {
        ContactUpdate update = request.update();
        String error = validate(update);
        if (error != null) return Response.error(request.id(), Response.Code.VALIDATION_ERROR, error);
        ContactUpdate contact = new ContactUpdate(update.supplierId(), update.contactName().strip(),
                update.phone().strip(), update.email().strip(), update.address().strip());
        if (!supplierDAO.updateContact(contact)) {
            return Response.error(request.id(), Response.Code.NOT_FOUND, "הספק אינו קיים. רעננו את הרשימה.");
        }
        return Response.ok(request.id(), "פרטי הקשר נשמרו בהצלחה.", supplierDAO.findAll());
    }

    /** Also used for immediate client feedback; server always checks independently. */
    public static String validate(ContactUpdate contact) {
        if (contact == null || contact.supplierId() <= 0) return "יש לבחור ספק תקין.";
        if (empty(contact.contactName()) || contact.contactName().strip().length() > 100) return "הזינו שם איש קשר (עד 100 תווים).";
        if (empty(contact.phone()) || contact.phone().strip().length() > 30 || !contact.phone().strip().matches("\\+?[0-9 ()-]+")) return "הזינו מספר טלפון תקין.";
        int phoneDigits = contact.phone().replaceAll("[^0-9]", "").length();
        if (phoneDigits < 7 || phoneDigits > 15) return "מספר הטלפון חייב להכיל 7 עד 15 ספרות.";
        if (empty(contact.email()) || contact.email().strip().length() > 254 || !contact.email().strip().matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+")) return "הזינו כתובת דוא״ל תקינה, למשל name@example.com.";
        if (empty(contact.address()) || contact.address().strip().length() > 255) return "הזינו כתובת (עד 255 תווים).";
        return null;
    }
    private static boolean empty(String value) { return value == null || value.isBlank(); }
}
