package eventplanner.protocol;

import java.io.Serializable;

/** Only these contact fields may be changed by the prototype. */
public record ContactUpdate(long supplierId, String contactName,
                            String phone, String email, String address) implements Serializable {
    private static final long serialVersionUID = 1L;
}
