<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="出错了"/>
<%-- 错误页由 web.xml 的 error-page 配置转发过来，状态码和提示保存在 jakarta.servlet.error.* 属性中 --%>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="msg" value="${requestScope['jakarta.servlet.error.message']}"/>
<%@ include file="common/header.jspf" %>

<div class="card empty">
    <h2>
        <c:choose>
            <c:when test="${code == 403}">403 没有权限</c:when>
            <c:when test="${code == 404}">404 页面不存在</c:when>
            <c:otherwise>${code} 服务器出错了</c:otherwise>
        </c:choose>
    </h2>
    <p>
        <c:choose>
            <c:when test="${code == 500}">系统处理请求时出现异常，请检查数据库是否已启动、配置是否正确。</c:when>
            <c:when test="${not empty msg}"><c:out value="${msg}"/></c:when>
            <c:otherwise>你访问的地址不存在。</c:otherwise>
        </c:choose>
    </p>
    <a class="btn" href="${ctx}/index">返回首页</a>
</div>

<%@ include file="common/footer.jspf" %>
