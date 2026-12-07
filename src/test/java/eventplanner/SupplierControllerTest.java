package eventplanner;

import eventplanner.control.SupplierController;
import eventplanner.protocol.ContactUpdate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SupplierControllerTest {
    private ContactUpdate update(String phone, String email) { return new ContactUpdate(1, "נועה לוי", phone, email, "חיפה 12"); }
    @Test void acceptsHebrewContactsAndInternationalPhone() { assertNull(SupplierController.validate(update("+972 (50) 123-4567", "noa@example.com"))); }
    @Test void rejectsInvalidContactDataBeforeItCanReachDatabase() {
        assertNotNull(SupplierController.validate(update("12", "a@example.com")));
        assertNotNull(SupplierController.validate(update("050-123-4567", "bad-email")));
        assertNotNull(SupplierController.validate(update("050-123-4567", "a@b..com")));
        assertNotNull(SupplierController.validate(new ContactUpdate(1, " ", "0501234567", "a@b.com", "חיפה")));
    }
    @Test void rejectsNullPayloadAndOverlongFields() {
        assertNotNull(SupplierController.validate(null));
        assertNotNull(SupplierController.validate(new ContactUpdate(1, "x".repeat(101), "0501234567", "a@b.com", "חיפה")));
    }
}
