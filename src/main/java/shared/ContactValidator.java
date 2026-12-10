package shared;

import client.ContactUpdate;

public final class ContactValidator {

    private ContactValidator() {}

    public static String validate(ContactUpdate contact) {
        if (contact == null || contact.supplierId() <= 0)
            return "Select a valid supplier.";

        if (empty(contact.contactName()) ||
                contact.contactName().strip().length() > 100)
            return "Enter a contact name (up to 100 characters)";

        if (empty(contact.phone()) ||
                contact.phone().strip().length() > 30 ||
                !contact.phone().strip().matches("\\+?[0-9 ()-]+"))
            return "Enter a valid phone number.";

        int phoneDigits = contact.phone()
                .replaceAll("[^0-9]", "").length();

        if (phoneDigits < 9 || phoneDigits > 15)
            return "Enter a valid phone number (9-15 digits).";

        if (empty(contact.email()) ||
                contact.email().strip().length() > 254 ||
                !contact.email().strip().matches(
                    "[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+"))
            return "Enter a valid email address.";

        if (empty(contact.address()) ||
                contact.address().strip().length() > 255)
            return "Enter an address (up to 255 characters).";

        return null;
    }

    private static boolean empty(String value) {
        return value == null || value.isBlank();
    }
}