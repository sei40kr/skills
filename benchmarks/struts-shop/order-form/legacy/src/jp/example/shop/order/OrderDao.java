package jp.example.shop.order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Iterator;

import jp.example.shop.common.DateUtil;
import jp.example.shop.common.Db;

public class OrderDao {

    public String nextOrderNo() throws SQLException {
        Connection conn = Db.getConnection();
        PreparedStatement ps = conn.prepareStatement("SELECT 'O' || LPAD(NEXTVAL('SEQ_ORDER_NO')::TEXT, 9, '0')");
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getString(1);
    }

    public void insert(OrderForm f) throws SQLException {
        Connection conn = Db.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO T_ORDER (ORDER_NO, ORDERED_AT, MEMBER_ID, USE_POINT,"
                + " LAST_NAME, FIRST_NAME, LAST_NAME_KANA, FIRST_NAME_KANA,"
                + " EMAIL, HOME_TEL, MOBILE_TEL,"
                + " ZIP_CODE, ADDRESS1, ADDRESS2, BUILDING_NAME,"
                + " DELIVERY_DATE, DELIVERY_SLOT_CODE,"
                + " PAYMENT_TYPE, CARD_LAST4, CARD_EXPIRE,"
                + " GIFT_FLAG, GIFT_MESSAGE, COUPON_CODE, REMARKS,"
                + " SUBTOTAL, TAX_AMOUNT, COD_FEE, TOTAL_AMOUNT)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
        int i = 1;
        ps.setString(i++, f.getOrderNo());
        ps.setTimestamp(i++, DateUtil.toTimestamp(f.getOrderDateTime()));
        setStringOrNull(ps, i++, f.getMemberId());
        if (isEmpty(f.getUsePoint())) {
            ps.setNull(i++, Types.INTEGER);
        } else {
            ps.setInt(i++, Integer.parseInt(f.getUsePoint()));
        }
        ps.setString(i++, f.getLastName());
        ps.setString(i++, f.getFirstName());
        ps.setString(i++, f.getLastNameKana());
        ps.setString(i++, f.getFirstNameKana());
        setStringOrNull(ps, i++, f.getEmail());
        setStringOrNull(ps, i++, f.getHomeTel());
        setStringOrNull(ps, i++, f.getMobileTel());
        ps.setString(i++, f.getZipCode());
        ps.setString(i++, f.getAddress1());
        ps.setString(i++, f.getAddress2());
        setStringOrNull(ps, i++, f.getBuildingName());
        if (isEmpty(f.getDeliveryDate())) {
            ps.setNull(i++, Types.DATE);
        } else {
            ps.setDate(i++, DateUtil.toSqlDate(f.getDeliveryDate()));
        }
        setStringOrNull(ps, i++, f.getDeliveryTimeSlot());
        ps.setString(i++, f.getPaymentType());
        if (OrderConstants.PAYMENT_CARD.equals(f.getPaymentType())) {
            String cardNo = f.getCardNo();
            ps.setString(i++, cardNo.substring(cardNo.length() - 4));
            ps.setString(i++, f.getCardExpire());
        } else {
            ps.setNull(i++, Types.CHAR);
            ps.setNull(i++, Types.CHAR);
        }
        ps.setString(i++, f.getGiftFlag());
        ps.setString(i++, f.getGiftMessage());
        setStringOrNull(ps, i++, f.getCouponCode());
        ps.setString(i++, f.getRemarks() == null ? "" : f.getRemarks());
        ps.setLong(i++, Long.parseLong(f.getSubtotal()));
        ps.setLong(i++, Long.parseLong(f.getTaxAmount()));
        ps.setLong(i++, Long.parseLong(f.getCodFee()));
        ps.setLong(i++, Long.parseLong(f.getTotalAmount()));
        ps.executeUpdate();

        PreparedStatement lp = conn.prepareStatement(
                "INSERT INTO T_ORDER_LINE (ORDER_NO, LINE_NO, PRODUCT_CODE, PRODUCT_NAME, UNIT_PRICE, QUANTITY, LINE_AMOUNT)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)");
        int lineNo = 1;
        for (Iterator it = f.getLines().iterator(); it.hasNext();) {
            OrderLineForm line = (OrderLineForm) it.next();
            lp.setString(1, f.getOrderNo());
            lp.setInt(2, lineNo++);
            lp.setString(3, line.getProductCode());
            lp.setString(4, line.getProductName());
            lp.setLong(5, Long.parseLong(line.getUnitPrice()));
            lp.setInt(6, Integer.parseInt(line.getQuantity()));
            lp.setLong(7, Long.parseLong(line.getLineAmount()));
            lp.executeUpdate();
        }
    }

    /** Writes NULL for both null and the empty string. */
    private static void setStringOrNull(PreparedStatement ps, int index, String value) throws SQLException {
        if (isEmpty(value)) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }
}
