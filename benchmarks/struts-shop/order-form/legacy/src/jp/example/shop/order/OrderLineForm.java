package jp.example.shop.order;

import java.io.Serializable;

/**
 * One line of OrderForm.lines.
 */
public class OrderLineForm implements Serializable {

    private String productCode;
    private String productName;
    private String unitPrice;
    private String quantity;
    private String lineAmount;

    // Standard JavaBean getters and setters for every field follow.
    // They contain no logic: each getter returns the field and each setter assigns it.
}
