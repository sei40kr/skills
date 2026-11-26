package jp.example.shop.master;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jp.example.shop.common.Db;

/**
 * Delivery time slots. Operators add and withdraw slots in M_DELIVERY_SLOT from the admin console.
 */
public class DeliverySlotDao {

    /** Active slots in display order, as String[] {code, label}. */
    public List findActive() throws SQLException {
        Connection conn = Db.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                "SELECT SLOT_CODE, LABEL FROM M_DELIVERY_SLOT WHERE ACTIVE = TRUE ORDER BY SORT_ORDER");
        ResultSet rs = ps.executeQuery();
        List result = new ArrayList();
        while (rs.next()) {
            result.add(new String[] {rs.getString(1), rs.getString(2)});
        }
        return result;
    }

    public boolean exists(String slotCode) throws SQLException {
        Connection conn = Db.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM M_DELIVERY_SLOT WHERE SLOT_CODE = ? AND ACTIVE = TRUE");
        ps.setString(1, slotCode);
        return ps.executeQuery().next();
    }
}
