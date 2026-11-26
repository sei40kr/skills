package jp.example.shop.master;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jp.example.shop.common.Db;

/**
 * Product master. Operators change names and prices from the admin console at any time.
 */
public class ProductDao {

    public Product find(String productCode) throws SQLException {
        Connection conn = Db.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                "SELECT PRODUCT_CODE, NAME, PRICE FROM M_PRODUCT WHERE PRODUCT_CODE = ?");
        ps.setString(1, productCode);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            throw new IllegalArgumentException("no such product: " + productCode);
        }
        return new Product(rs.getString(1), rs.getString(2), rs.getLong(3));
    }
}
