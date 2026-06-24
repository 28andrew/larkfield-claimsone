<%@ page contentType="text/html;charset=ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head><title>ClaimsOne - Post recovery</title>
  <link rel="stylesheet" type="text/css" href="<c:url value='/css/claimsone.css'/>"/>
</head>
<body>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<h2>Post recovery, claim <c:out value="${claim.claimNumber}"/></h2>

<c:if test="${not empty error}"><div class="error"><c:out value="${error}"/></div></c:if>

<form:form commandName="recoveryForm" method="post">
  <form:hidden path="claimId"/>
  <table class="detail">
    <tr><th>Type</th><td>
      <form:select path="recoveryType">
        <form:option value="Subrogation"/>
        <form:option value="Salvage"/>
      </form:select></td></tr>
    <tr><th>Source</th><td>
      <form:select path="recoverySource">
        <form:option value="in_house" label="In house"/>
        <form:option value="salvage_auction" label="Salvage auction"/>
      </form:select>
      <%-- vendor_installment is posted by the Brightline remittance feed, not from this screen --%>
    </td></tr>
    <tr><th>Recovery date</th><td><form:input path="recoveryDate" size="10"/> (MM/DD/YYYY)</td></tr>
    <tr><th>Amount</th><td><form:input path="amount" size="12"/></td></tr>
  </table>
  <input type="submit" value="Post"/>
</form:form>
</body>
</html>
