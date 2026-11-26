package jp.example.shop.order;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.validator.ValidatorForm;

/**
 * Order entry form. Shared by input.jsp, confirm.jsp and complete.jsp (session scope).
 */
public class OrderForm extends ValidatorForm {

    private String orderNo;
    private String orderDateTime;      // yyyyMMddHHmmss
    private String dispOrderDate;

    private String memberId;
    private String memberRank;
    private String usePoint;

    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private String fullName;

    private String email;
    private String homeTel;
    private String mobileTel;

    private String zipCode;
    private String address1;
    private String address2;
    private String buildingName;

    private String deliveryDate;       // yyyyMMdd
    private String deliveryTimeSlot;

    private String paymentType;
    private String cardNo;
    private String cardExpire;         // MMYY
    private String codFee;

    private String giftFlag;
    private String giftMessage;

    private String couponCode;
    private String dispCouponArea;

    private String remarks;

    private List lines = new ArrayList(); // List<OrderLineForm>

    private String subtotal;
    private String taxAmount;
    private String totalAmount;

    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = super.validate(mapping, request);

        if (isEmpty(homeTel) && isEmpty(mobileTel)) {
            errors.add("homeTel", new ActionMessage("errors.tel.required"));
        }
        if (!isEmpty(deliveryTimeSlot) && isEmpty(deliveryDate)) {
            errors.add("deliveryDate", new ActionMessage("errors.deliveryDate.requiredWithSlot"));
        }
        if (OrderConstants.PAYMENT_CARD.equals(paymentType)) {
            if (isEmpty(cardNo)) {
                errors.add("cardNo", new ActionMessage("errors.required", "card number"));
            }
            if (isEmpty(cardExpire)) {
                errors.add("cardExpire", new ActionMessage("errors.required", "card expiry"));
            }
        }
        if ("1".equals(giftFlag) && giftMessage != null && giftMessage.length() > 50) {
            errors.add("giftMessage", new ActionMessage("errors.maxlength", "gift message", "50"));
        }
        return errors;
    }

    public void reset(ActionMapping mapping, HttpServletRequest request) {
        // unchecked checkboxes are not submitted
        giftFlag = "0";
    }

    private static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }

    // Standard JavaBean getters and setters for every field follow.
    // They contain no logic: each getter returns the field and each setter assigns it.
}
