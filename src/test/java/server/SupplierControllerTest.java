package server;

import client.ContactUpdate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SupplierControllerTest {
    private ContactUpdate update(String phone, String email) { return new ContactUpdate(1, "Noa Levi", phone, email, "12 Haifa Street"); }
    @Test void acceptsValidContactsAndFormattedPhone() { assertNull(SupplierController.validate(update("(050) 123-4567", "noa@example.com"))); }
    @Test void rejectsInvalidContactDataBeforeItCanReachDatabase() {
        assertNotNull(SupplierController.validate(update("12", "a@example.com")));
        assertNotNull(SupplierController.validate(update("+972 (50) 123-4567", "a@example.com")));
        assertNotNull(SupplierController.validate(update("050-123-4567", "bad-email")));
        assertNotNull(SupplierController.validate(update("050-123-4567", "a@b..com")));
        assertNotNull(SupplierController.validate(new ContactUpdate(1, " ", "0501234567", "a@b.com", "Haifa")));
    }
    @Test void rejectsNullPayloadAndOverlongFields() {
        assertNotNull(SupplierController.validate(null));
        assertNotNull(SupplierController.validate(new ContactUpdate(1, "x".repeat(101), "0501234567", "a@b.com", "Haifa")));
    }
}
