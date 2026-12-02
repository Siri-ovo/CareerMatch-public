<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="登录"/>
<%@ include file="common/header.jspf" %>

<div class="card auth-box">
    <h2>欢迎回来</h2>
    <div class="auth-sub">登录后查看你的岗位匹配结果</div>
    <c:if test="${not empty error}">
        <div class="alert-error"><c:out value="${error}"/></div>
    </c:if>
    <form method="post" action="${ctx}/login">${csrf}
        <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>">
        <div class="form-row">
            <label for="username">用户名</label>
            <input type="text" id="username" name="username" value="<c:out value='${rememberName}'/>" required autofocus>
        </div>
        <div class="form-row">
            <label for="password">密码</label>
            <input type="password" id="password" name="password" required>
        </div>
        <div class="form-row">
            <label style="font-weight:normal"><input type="checkbox" name="remember" ${empty rememberName ? '' : 'checked'}> 记住用户名</label>
        </div>
        <button class="btn" type="submit">登录</button>
    </form>
    <div class="auth-links">还没有账号？<a href="${ctx}/register">立即注册</a></div>
</div>

<%@ include file="common/footer.jspf" %>
