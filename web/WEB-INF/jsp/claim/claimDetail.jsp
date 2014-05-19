<%@ page contentType="text/html;charset=ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
  <title>ClaimsOne - Claim <c:out value="${claim.claimNumber}"/></title>
  <link rel="stylesheet" type="text/css" href="<c:url value='/css/claimsone.css'/>"/>
</head>
<body>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<h2>Claim <c:out value="${claim.claimNumber}"/></h2>

<table class="detail" cellpadding="2" cellspacing="0">
  <tr><th>Policy</th><td><c:out value="${claim.policyId}"/></td>
      <th>Region</th><td><c:out value="${claim.regionCode}"/></td></tr>
  <tr><th>Line</th><td><c:out value="${claim.lineOfBusiness}"/></td>
      <th>Status</th><td><c:out value="${claim.claimStatus}"/></td></tr>
  <%-- CLM-1377 converted mainframe claims can have no loss date --%>
  <tr><th>Loss date</th><td>
      <c:choose>
        <c:when test="${claim.lossDate != null}"><fmt:formatDate value="${claim.lossDate}" pattern="MM/dd/yyyy"/></c:when>
        <c:otherwise><i>not on file</i></c:otherwise>
      </c:choose></td>
      <th>Reported</th><td><fmt:formatDate value="${claim.reportedDate}" pattern="MM/dd/yyyy"/></td></tr>
  <tr><th>Cause of loss</th><td colspan="3"><c:out value="${claim.causeOfLoss}"/></td></tr>
</table>

<h3>Payments</h3>
<table class="grid" cellpadding="2" cellspacing="0">
  <tr><th>Paid</th><th>Type</th><th align="right">Amount</th></tr>
  <c:forEach var="p" items="${payments}">
  <tr><td><fmt:formatDate value="${p.paidDate}" pattern="MM/dd/yyyy"/></td>
      <td><c:out value="${p.paymentType}"/></td>
      <td align="right"><fmt:formatNumber value="${p.amount}" type="currency"/></td></tr>
  </c:forEach>
</table>

<h3>Recoveries</h3>
<table class="grid" cellpadding="2" cellspacing="0">
  <tr><th>Date</th><th>Type</th><th>Source</th><th align="right">Amount</th></tr>
  <c:forEach var="r" items="${recoveries}">
  <tr><td><fmt:formatDate value="${r.recoveryDate}" pattern="MM/dd/yyyy"/></td>
      <td><c:out value="${r.recoveryType}"/></td>
      <td><c:out value="${r.recoverySource}"/></td>
      <td align="right"><fmt:formatNumber value="${r.amount}" type="currency"/></td></tr>
  </c:forEach>
</table>
<p><a href="<c:url value='/recovery/post.htm'><c:param name='claimId' value='${claim.claimId}'/></c:url>">Post recovery</a></p>

</body>
</html>
