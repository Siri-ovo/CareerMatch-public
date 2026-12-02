<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="注册"/>
<%@ include file="common/header.jspf" %>

<div class="card auth-box">
    <h2>创建账号</h2>
    <div class="auth-sub">注册后填写职业画像，系统为你推荐岗位</div>
    <c:if test="${not empty error}">
        <div class="alert-error"><c:out value="${error}"/></div>
    </c:if>
    <form method="post" action="${ctx}/register">${csrf}
        <div class="form-row">
            <label for="username">用户名</label>
            <input type="text" id="username" name="username" value="<c:out value='${username}'/>" required autofocus>
            <div class="hint">3 到 20 位字母、数字、下划线或汉字</div>
        </div>
        <div class="form-row">
            <label for="password">密码</label>
            <input type="password" id="password" name="password" minlength="6" required>
        </div>
        <div class="form-row">
            <label for="confirm">确认密码</label>
            <input type="password" id="confirm" name="confirm" minlength="6" required>
        </div>
        <button class="btn" type="submit">注册</button>
    </form>
    <div class="auth-links">已有账号？<a href="${ctx}/login">去登录</a></div>
</div>

<%@ include file="common/footer.jspf" %>
