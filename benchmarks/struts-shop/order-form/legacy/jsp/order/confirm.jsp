<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://struts.apache.org/tags-bean" prefix="bean" %>
<%@ taglib uri="http://struts.apache.org/tags-html" prefix="html" %>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic" %>
<html:form action="/order/register">
  <h2>お客様情報</h2>
  お名前 <bean:write name="orderForm" property="fullName"/> 様
  メール
  <logic:notEmpty name="orderForm" property="email"><bean:write name="orderForm" property="email"/></logic:notEmpty>
  <logic:empty name="orderForm" property="email">（未登録）</logic:empty>
  自宅電話 <bean:write name="orderForm" property="homeTel"/>
  携帯電話 <bean:write name="orderForm" property="mobileTel"/>

  <h2>お届け先</h2>
  〒<bean:write name="orderForm" property="zipCode"/>
  <bean:write name="orderForm" property="address1"/><bean:write name="orderForm" property="address2"/>
  <logic:notEmpty name="orderForm" property="buildingName"><bean:write name="orderForm" property="buildingName"/></logic:notEmpty>
  <logic:empty name="orderForm" property="buildingName">（建物名なし）</logic:empty>

  <h2>お届け希望日時</h2>
  <logic:empty name="orderForm" property="deliveryDate">指定なし</logic:empty>
  <logic:notEmpty name="orderForm" property="deliveryDate">
    <bean:write name="orderForm" property="deliveryDate"/>
    <logic:notEmpty name="orderForm" property="deliveryTimeSlot"><bean:write name="orderForm" property="deliveryTimeSlot"/></logic:notEmpty>
  </logic:notEmpty>

  <h2>お支払い方法</h2>
  <logic:equal name="orderForm" property="paymentType" value="1">クレジットカード</logic:equal>
  <logic:equal name="orderForm" property="paymentType" value="2">銀行振込</logic:equal>
  <logic:equal name="orderForm" property="paymentType" value="3">代金引換（手数料 <bean:write name="orderForm" property="codFee"/>円）</logic:equal>

  <logic:equal name="orderForm" property="giftFlag" value="1">
    <h2>ギフト</h2>
    <logic:notEmpty name="orderForm" property="giftMessage">メッセージ：<bean:write name="orderForm" property="giftMessage"/></logic:notEmpty>
    <logic:empty name="orderForm" property="giftMessage">メッセージカードなし</logic:empty>
  </logic:equal>

  <logic:equal name="orderForm" property="dispCouponArea" value="1">
    クーポン <bean:write name="orderForm" property="couponCode"/>
  </logic:equal>

  備考 <bean:write name="orderForm" property="remarks"/>

  <h2>ご注文商品</h2>
  <logic:iterate id="line" name="orderForm" property="lines">
    <bean:write name="line" property="productName"/>
    <bean:write name="line" property="unitPrice"/>円 × <bean:write name="line" property="quantity"/>
    = <bean:write name="line" property="lineAmount"/>円
  </logic:iterate>
  小計 <bean:write name="orderForm" property="subtotal"/>円
  消費税 <bean:write name="orderForm" property="taxAmount"/>円
  <logic:notEmpty name="orderForm" property="usePoint">ポイント利用 -<bean:write name="orderForm" property="usePoint"/>円</logic:notEmpty>
  合計 <bean:write name="orderForm" property="totalAmount"/>円

  <html:submit value="注文する"/>
</html:form>
