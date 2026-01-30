package com.rosan.spm.dal;

import com.rosan.spm.dal.db.DbConnection;
import com.rosan.spm.entities.Lease;
import com.rosan.spm.entities.Payment;
import com.rosan.spm.entities.Property;
import com.rosan.spm.entities.Tenant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SpmDaoImpl implements SpmDao{

    private final DbConnection dbConnection;
    private Connection txConnection = null; //holds transactional connection

    public SpmDaoImpl(DbConnection dbConnection){
        this.dbConnection = dbConnection;
    }

    @Override
    public void saveProperty(Property property) {
        String sql = "INSERT INTO PROPERTIES (NAME) VALUES (?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, property.getName());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) property.setId(rs.getInt(1));
            }

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save property", e);
        }
    }

    @Override
    public void updateProperty(Property property) {
        String sql = "UPDATE PROPERTIES SET NAME = ? WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, property.getName());
            ps.setInt(2, property.getId());
            ps.executeUpdate();
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update property", e);
        }
    }

    @Override
    public void deleteProperty(Integer id) {
        String sql = "DELETE FROM PROPERTIES WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete property", e);
        }
    }

    @Override
    public List<Property> findAllProperties() {
        String sql = "SELECT ID, NAME FROM PROPERTIES";
        List<Property> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Property p = new Property();
                p.setId(rs.getInt("ID"));
                p.setName(rs.getString("NAME"));
                list.add(p);
            }
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all properties", e);
        }
        return list;
    }

    @Override
    public Property findPropertyById(Integer id) {
        String sql = "SELECT ID, NAME FROM PROPERTIES WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Property p = new Property();
                    p.setId(rs.getInt("ID"));
                    p.setName(rs.getString("NAME"));
                    closeIfNotTx(conn);
                    return p;
                }
            }
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find property by id", e);
        }
        return null;
    }

    @Override
    public void saveTenant(Tenant tenant) {
        String sql = "INSERT INTO TENANTS (NAME, PHONE) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tenant.getName());
            ps.setString(2, tenant.getPhone());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) tenant.setId(rs.getInt(1));
            }

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save tenant", e);
        }
    }

    @Override
    public void updateTenant(Tenant tenant) {
        String sql = "UPDATE TENANTS SET NAME = ?, PHONE = ? WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenant.getName());
            ps.setString(2, tenant.getPhone());
            ps.setInt(3, tenant.getId());
            ps.executeUpdate();
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update tenant", e);
        }
    }

    @Override
    public void deleteTenant(Integer id) {
        String sql = "DELETE FROM TENANTS WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete tenant", e);
        }
    }

    @Override
    public List<Tenant> findAllTenants() {
        String sql = "SELECT ID, NAME, PHONE FROM TENANTS";
        List<Tenant> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tenant t = new Tenant();
                t.setId(rs.getInt("ID"));
                t.setName(rs.getString("NAME"));
                t.setPhone(rs.getString("PHONE"));
                list.add(t);
            }
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all tenants", e);
        }
        return list;
    }

    @Override
    public Tenant findTenantById(Integer id) {
        String sql = "SELECT ID, NAME, PHONE FROM TENANTS WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Tenant t = new Tenant();
                    t.setId(rs.getInt("ID"));
                    t.setName(rs.getString("NAME"));
                    t.setPhone(rs.getString("PHONE"));
                    closeIfNotTx(conn);
                    return t;
                }
            }
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find tenant by id", e);
        }
        return null;
    }

    @Override
    public void saveLease(Lease lease) {
        try {
            // Auto-save property if needed
            if (lease.getProperty() != null && lease.getProperty().getId() == null) {
                saveProperty(lease.getProperty());
            }

            // Auto-save tenant if needed
            if (lease.getTenant() != null && lease.getTenant().getId() == null) {
                saveTenant(lease.getTenant());
            }

            String sql = """
                INSERT INTO LEASES (PROPERTY_ID, TENANT_ID, START_DATE, AMOUNT, END_DATE, CREATED_AT)
                VALUES (?, ?, ?, ?, ?, ?)
            """;

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, lease.getProperty().getId());
                ps.setInt(2, lease.getTenant().getId());
                ps.setDate(3, Date.valueOf(lease.getStartDate()));
                ps.setDouble(4, lease.getAmount());
                ps.setObject(5, lease.getEndDate() == null ? null : Date.valueOf(lease.getEndDate()));
                ps.setTimestamp(6, Timestamp.valueOf(lease.getCreatedAt()));

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) lease.setId(rs.getInt(1));
                }

                closeIfNotTx(conn);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save lease", e);
        }
    }

    @Override
    public void updateLease(Lease lease) {
        String sql = """
            UPDATE LEASES SET PROPERTY_ID=?, TENANT_ID=?, START_DATE=?, AMOUNT=?, END_DATE=? 
            WHERE ID=?
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lease.getProperty().getId());
            ps.setInt(2, lease.getTenant().getId());
            ps.setDate(3, Date.valueOf(lease.getStartDate()));
            ps.setDouble(4, lease.getAmount());
            ps.setObject(5, lease.getEndDate() == null ? null : Date.valueOf(lease.getEndDate()));
            ps.setInt(6, lease.getId());
            ps.executeUpdate();

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update lease", e);
        }
    }

    @Override
    public void deleteLease(Integer id) {
        String sql = "DELETE FROM LEASES WHERE ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete lease", e);
        }
    }

    @Override
    public Lease findLeaseById(Integer id) {
        String sql = """
        SELECT L.ID, L.START_DATE, L.END_DATE, L.AMOUNT, L.CREATED_AT,
               P.ID AS P_ID, P.NAME AS P_NAME,
               T.ID AS T_ID, T.NAME AS T_NAME, T.PHONE AS T_PHONE
        FROM LEASES L
        JOIN PROPERTIES P ON L.PROPERTY_ID = P.ID
        JOIN TENANTS T ON L.TENANT_ID = T.ID
        WHERE L.ID = ?
    """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Lease lease = mapLease(rs);
                    closeIfNotTx(conn);
                    return lease;
                }
            }

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find lease by id", e);
        }

        return null;
    }

    @Override
    public List<Lease> findAllLeases() {
        String sql = """
        SELECT L.ID, L.START_DATE, L.END_DATE, L.AMOUNT, L.CREATED_AT,
               P.ID AS P_ID, P.NAME AS P_NAME,
               T.ID AS T_ID, T.NAME AS T_NAME, T.PHONE AS T_PHONE
        FROM LEASES L
        JOIN PROPERTIES P ON L.PROPERTY_ID = P.ID
        JOIN TENANTS T ON L.TENANT_ID = T.ID
        ORDER BY L.ID DESC
    """;

        List<Lease> leases = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                leases.add(mapLease(rs));
            }

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all leases", e);
        }

        return leases;
    }

    @Override
    public void savePayment(Payment payment) {
        String sql = "INSERT INTO PAYMENTS (LEASE_ID, PAID_DATE, AMOUNT) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, payment.getLease().getId());
            ps.setDate(2, Date.valueOf(payment.getPaidDate()));
            ps.setDouble(3, payment.getAmount());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) payment.setId(rs.getInt(1));
            }

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save payment", e);
        }
    }

    @Override
    public void updatePayment(Payment payment) {
        String sql = "UPDATE PAYMENTS SET LEASE_ID=?, PAID_DATE=?, AMOUNT=? WHERE ID=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, payment.getLease().getId());
            ps.setDate(2, Date.valueOf(payment.getPaidDate()));
            ps.setDouble(3, payment.getAmount());
            ps.setInt(4, payment.getId());

            ps.executeUpdate();
            closeIfNotTx(conn);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update payment", e);
        }
    }

    @Override
    public void deletePayment(Integer id) {
        String sql = "DELETE FROM PAYMENTS WHERE ID=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete payment", e);
        }
    }

    @Override
    public Payment findPaymentById(Integer id) {
        String sql = "SELECT ID, LEASE_ID, PAID_DATE, AMOUNT FROM PAYMENTS WHERE ID=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("ID"));
                    p.setPaidDate(rs.getDate("PAID_DATE").toLocalDate());
                    p.setAmount(rs.getDouble("AMOUNT"));

                    // Lease reference null allowed here
                    Lease l = new Lease();
                    l.setId(rs.getInt("LEASE_ID"));
                    p.setLease(l);

                    closeIfNotTx(conn);
                    return p;
                }
            }
            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find payment by id", e);
        }
        return null;
    }

    @Override
    public List<Payment> findPaymentsByLeaseId(Integer leaseId) {
        String sql = "SELECT ID, LEASE_ID, PAID_DATE, AMOUNT FROM PAYMENTS WHERE LEASE_ID=? ORDER BY PAID_DATE DESC";
        List<Payment> list = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, leaseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("ID"));
                    p.setPaidDate(rs.getDate("PAID_DATE").toLocalDate());
                    p.setAmount(rs.getDouble("AMOUNT"));

                    Lease l = new Lease();
                    l.setId(rs.getInt("LEASE_ID"));
                    p.setLease(l);

                    list.add(p);
                }
            }

            closeIfNotTx(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find payments by lease id", e);
        }

        return list;
    }

    @Override
    public void begin() {
        try {
            if (txConnection != null) return; // already in transaction
            txConnection = dbConnection.getConnection();
            txConnection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to begin transaction", e);
        }
    }

    @Override
    public void commit() {
        try {
            if (txConnection != null) {
                txConnection.commit();
                txConnection.close();
                txConnection = null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to commit transaction", e);
        }
    }

    @Override
    public void rollback() {
        try {
            if (txConnection != null) {
                txConnection.rollback();
                txConnection.close();
                txConnection = null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to rollback transaction", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return (txConnection != null) ? txConnection : dbConnection.getConnection();
    }

    private void closeIfNotTx(Connection conn) throws SQLException {
        if (txConnection == null && conn != null) conn.close();
    }

    // Helper mapper
    private Lease mapLease(ResultSet rs) throws SQLException {
        Lease lease = new Lease();
        lease.setId(rs.getInt("ID"));
        lease.setStartDate(rs.getDate("START_DATE").toLocalDate());
        lease.setEndDate(rs.getDate("END_DATE") == null ? null : rs.getDate("END_DATE").toLocalDate());
        lease.setAmount(rs.getDouble("AMOUNT"));
        lease.setCreatedAt(rs.getTimestamp("CREATED_AT").toLocalDateTime());

        Property p = new Property();
        p.setId(rs.getInt("P_ID"));
        p.setName(rs.getString("P_NAME"));
        lease.setProperty(p);

        Tenant t = new Tenant();
        t.setId(rs.getInt("T_ID"));
        t.setName(rs.getString("T_NAME"));
        t.setPhone(rs.getString("T_PHONE"));
        lease.setTenant(t);

        return lease;
    }
}
