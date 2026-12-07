package eventplanner.protocol;

import java.io.Serializable;
import java.util.UUID;

public record Request(UUID id, Action action, ContactUpdate update) implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Action { LIST_SUPPLIERS, UPDATE_SUPPLIER_CONTACT }
    public static Request list() { return new Request(UUID.randomUUID(), Action.LIST_SUPPLIERS, null); }
    public static Request update(ContactUpdate update) {
        return new Request(UUID.randomUUID(), Action.UPDATE_SUPPLIER_CONTACT, update);
    }
}
