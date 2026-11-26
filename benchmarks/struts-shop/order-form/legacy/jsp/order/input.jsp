<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://struts.apache.org/tags-html" prefix="html" %>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic" %>
<html:form action="/order/confirm">
  <h2>お客様情報</h2>
  姓 <html:text property="lastName" maxlength="40"/>
  名 <html:text property="firstName" maxlength="40"/>
  セイ <html:text property="lastNameKana" maxlength="20"/>
  メイ <html:text property="firstNameKana" maxlength="20"/>
  メール <html:text property="email" maxlength="100"/>
  自宅電話 <html:text property="homeTel" maxlength="11"/>
  携帯電話 <html:text property="mobileTel" maxlength="11"/>
  <p>※自宅・携帯のどちらか一方は必須です</p>

  <h2>お届け先</h2>
  郵便番号 <html:text property="zipCode" maxlength="8"/>
  住所1 <html:text property="address1" maxlength="50"/>
  住所2 <html:text property="address2" maxlength="50"/>
  建物名 <html:text property="buildingName" maxlength="50"/>

  <h2>お届け希望日時</h2>
  日付 <html:text property="deliveryDate" maxlength="8"/>
  時間帯
  <html:select property="deliveryTimeSlot">
    <html:option value="">指定なし</html:option>
    <%-- slots: DeliverySlotDao.findActive(), put in request scope by the menu action --%>
    <logic:iterate id="slot" name="slots" type="java.lang.String[]">
      <html:option value="<%= slot[0] %>"><%= slot[1] %></html:option>
    </logic:iterate>
  </html:select>

  <h2>お支払い方法</h2>
  <html:radio property="paymentType" value="1"/>クレジットカード
  <html:radio property="paymentType" value="2"/>銀行振込
  <html:radio property="paymentType" value="3"/>代金引換（手数料330円）
  カード番号 <html:text property="cardNo" maxlength="16"/>
  有効期限(MMYY) <html:text property="cardExpire" maxlength="4"/>

  <logic:present name="loginSession">
    <h2>ポイント</h2>
    利用ポイント <html:text property="usePoint" maxlength="6"/>
  </logic:present>

  <h2>ギフト</h2>
  <html:checkbox property="giftFlag" value="1"/>ギフト包装する
  メッセージ <html:textarea property="giftMessage"/>

  クーポンコード <html:text property="couponCode" maxlength="10"/>
  備考 <html:textarea property="remarks"/>

  <h2>ご注文商品</h2>
  <logic:iterate id="line" name="orderForm" property="lines" indexId="i">
    <html:hidden property="<%= \"lines[\" + i + \"].productCode\" %>"/>
    数量 <html:text property="<%= \"lines[\" + i + \"].quantity\" %>" maxlength="2"/>
  </logic:iterate>

  <html:submit value="確認画面へ"/>
</html:form>
