package eventplanner.entity;

import eventplanner.protocol.ContactUpdate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {
    private final Database database;

    public SupplierDAO(Database database) {
        this.database = database;
    }

    public List<Supplier> findAll() throws SQLException {
        String sql = "SELECT id, name, category, city, contact_name, phone, email, address FROM suppliers ORDER BY id";
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Supplier supplier = new Supplier(result.getLong("id"), result.getString("name"),
                        result.getString("category"), result.getString("city"), result.getString("contact_name"),
                        result.getString("phone"), result.getString("email"), result.getString("address"));
                suppliers.add(supplier);
            }
        }
        return suppliers;
    }

    public boolean updateContact(ContactUpdate update) throws SQLException {
        String sql = "UPDATE suppliers SET contact_name=?, phone=?, email=?, address=? WHERE id=?";
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, update.contactName());
            statement.setString(2, update.phone());
            statement.setString(3, update.email());
            statement.setString(4, update.address());
            statement.setLong(5, update.supplierId());
            return statement.executeUpdate() > 0;
        }
    }
}
