<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://struts.apache.org/tags-bean" prefix="bean" %>
<h2>ご注文ありがとうございました</h2>
注文番号 <bean:write name="orderForm" property="orderNo"/>
注文日時 <bean:write name="orderForm" property="dispOrderDate"/>
お支払い合計 <bean:write name="orderForm" property="totalAmount"/>円
