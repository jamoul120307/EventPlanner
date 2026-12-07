package eventplanner.entity;

import java.io.Serializable;

public record Supplier(long id, String name, String category, String city,
                       String contactName, String phone, String email, String address) implements Serializable {
    private static final long serialVersionUID = 1L;
}
