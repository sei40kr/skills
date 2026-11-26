package jp.example.shop.order;

public final class OrderConstants {

    public static final String PAYMENT_CARD = "1";
    public static final String PAYMENT_BANK = "2";
    public static final String PAYMENT_COD = "3";

    /** Cash-on-delivery fee in yen, tax included. */
    public static final long COD_FEE = 330;

    public static final int TAX_RATE_PERCENT = 10;

    public static final int MAX_LINES = 20;

    /** Earliest delivery date, in days after today. */
    public static final int MIN_DELIVERY_LEAD_DAYS = 3;

    private OrderConstants() {
    }
}
