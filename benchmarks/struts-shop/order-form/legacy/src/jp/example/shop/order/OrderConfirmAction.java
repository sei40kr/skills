package jp.example.shop.order;

import java.util.Iterator;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jp.example.shop.common.DateUtil;
import jp.example.shop.common.LoginSession;
import jp.example.shop.master.Product;
import jp.example.shop.master.ProductDao;
import jp.example.shop.member.MemberService;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

/**
 * input.jsp -> confirm.jsp. Runs after OrderForm.validate() succeeds.
 */
public class OrderConfirmAction extends Action {

    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        OrderForm f = (OrderForm) form;
        ActionErrors errors = new ActionErrors();

        LoginSession login = LoginSession.get(request);
        if (login != null) {
            f.setMemberId(login.getMemberId());
            // MemberService lives in the member backend; its source is not in this repository.
            f.setMemberRank(MemberService.getRank(login.getMemberId()));
        } else {
            f.setMemberId(null);
            f.setMemberRank(null);
            f.setUsePoint(null);
        }

        if (f.getLines().isEmpty()) {
            errors.add("lines", new ActionMessage("errors.lines.required"));
        }
        if (f.getLines().size() > OrderConstants.MAX_LINES) {
            errors.add("lines", new ActionMessage("errors.lines.max", String.valueOf(OrderConstants.MAX_LINES)));
        }

        if (!isEmpty(f.getDeliveryDate())) {
            String min = DateUtil.addDays(DateUtil.today(), OrderConstants.MIN_DELIVERY_LEAD_DAYS);
            if (f.getDeliveryDate().compareTo(min) < 0) {
                errors.add("deliveryDate", new ActionMessage("errors.deliveryDate.tooEarly"));
            }
        }

        if (!errors.isEmpty()) {
            saveErrors(request, errors);
            return mapping.getInputForward();
        }

        f.setFullName(f.getLastName() + "　" + f.getFirstName());

        ProductDao productDao = new ProductDao();
        long subtotal = 0;
        for (Iterator it = f.getLines().iterator(); it.hasNext();) {
            OrderLineForm line = (OrderLineForm) it.next();
            Product p = productDao.find(line.getProductCode());
            line.setProductName(p.getName());
            line.setUnitPrice(String.valueOf(p.getPrice()));
            long amount = p.getPrice() * Long.parseLong(line.getQuantity());
            line.setLineAmount(String.valueOf(amount));
            subtotal += amount;
        }
        f.setSubtotal(String.valueOf(subtotal));

        long tax = subtotal * OrderConstants.TAX_RATE_PERCENT / 100;
        f.setTaxAmount(String.valueOf(tax));

        long codFee = 0;
        if (OrderConstants.PAYMENT_COD.equals(f.getPaymentType())) {
            codFee = OrderConstants.COD_FEE;
        }
        f.setCodFee(String.valueOf(codFee));

        long point = isEmpty(f.getUsePoint()) ? 0 : Long.parseLong(f.getUsePoint());
        if (point > subtotal) {
            errors.add("usePoint", new ActionMessage("errors.usePoint.exceedsSubtotal"));
            saveErrors(request, errors);
            return mapping.getInputForward();
        }
        f.setTotalAmount(String.valueOf(subtotal + tax + codFee - point));

        f.setDispCouponArea(isEmpty(f.getCouponCode()) ? "0" : "1");

        if (!"1".equals(f.getGiftFlag())) {
            f.setGiftMessage("");
        }

        if (f.getBuildingName() == null) {
            f.setBuildingName("");
        }
        f.setZipCode(f.getZipCode().replaceAll("-", ""));

        return mapping.findForward("confirm");
    }

    private static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }
}
