package jp.example.shop.order;

import java.util.Iterator;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jp.example.shop.common.DateUtil;
import jp.example.shop.master.DeliverySlotDao;
import jp.example.shop.payment.PaymentGateway;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

/**
 * confirm.jsp -> complete.jsp.
 */
public class OrderRegisterAction extends Action {

    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrderForm f = (OrderForm) form;

        // Recompute the total in case the hidden fields were tampered with.
        long subtotal = 0;
        for (Iterator it = f.getLines().iterator(); it.hasNext();) {
            OrderLineForm line = (OrderLineForm) it.next();
            subtotal += Long.parseLong(line.getUnitPrice()) * Long.parseLong(line.getQuantity());
        }
        long tax = subtotal * OrderConstants.TAX_RATE_PERCENT / 100;
        long point = isEmpty(f.getUsePoint()) ? 0 : Long.parseLong(f.getUsePoint());
        f.setTotalAmount(String.valueOf(subtotal + tax - point));

        if (!isEmpty(f.getDeliveryTimeSlot())
                && !new DeliverySlotDao().exists(f.getDeliveryTimeSlot())) {
            // The slot was withdrawn from the master while the customer was on the confirm screen.
            f.setDeliveryTimeSlot(null);
        }

        String type = f.getPaymentType();
        if (OrderConstants.PAYMENT_CARD.equals(type)) {
            PaymentGateway.authorize(f.getCardNo(), f.getCardExpire(), Long.parseLong(f.getTotalAmount()));
        } else if (OrderConstants.PAYMENT_BANK.equals(type)) {
            // the customer transfers after receiving the confirmation mail
        } else if (OrderConstants.PAYMENT_COD.equals(type)) {
            // collected by the carrier
        } else {
            throw new IllegalStateException("unknown payment type: " + type);
        }

        OrderDao dao = new OrderDao();
        f.setOrderNo(dao.nextOrderNo());
        f.setOrderDateTime(DateUtil.nowTimestamp());
        f.setDispOrderDate(DateUtil.format(f.getOrderDateTime(), "yyyy年MM月dd日 HH:mm"));
        dao.insert(f);

        return mapping.findForward("complete");
    }

    private static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }
}
