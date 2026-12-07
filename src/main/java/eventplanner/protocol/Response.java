package eventplanner.protocol;

import eventplanner.entity.Supplier;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record Response(UUID requestId, Code code, String message,
                       ArrayList<Supplier> suppliers) implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Code { OK, VALIDATION_ERROR, NOT_FOUND, DATABASE_ERROR, BAD_REQUEST }
    public boolean success() { return code == Code.OK; }
    public static Response ok(UUID id, String message, List<Supplier> suppliers) {
        return new Response(id, Code.OK, message, new ArrayList<>(suppliers));
    }
    public static Response error(UUID id, Code code, String message) {
        return new Response(id, code, message, new ArrayList<>());
    }
}
