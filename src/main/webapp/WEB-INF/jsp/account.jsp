<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="个人中心"/>
<%@ include file="common/header.jspf" %>

<c:set var="me" value="${sessionScope.loginUser}"/>
<div class="page-title"><h2>个人中心</h2></div>

<div class="two-col">
    <div class="card">
        <div class="card-title">修改密码</div>
        <c:if test="${not empty error}">
            <div class="alert-error"><c:out value="${error}"/></div>
        </c:if>
        <form method="post" action="${ctx}/user/account">${csrf}
            <div class="form-row">
                <label for="oldPassword">原密码</label>
                <input type="password" id="oldPassword" name="oldPassword" required>
            </div>
            <div class="form-grid">
                <div class="form-row">
                    <label for="newPassword">新密码</label>
                    <input type="password" id="newPassword" name="newPassword" minlength="6" maxlength="64" required>
                    <div class="hint">6 到 64 位，不能与原密码相同</div>
                </div>
                <div class="form-row">
                    <label for="confirm">确认新密码</label>
                    <input type="password" id="confirm" name="confirm" minlength="6" maxlength="64" required>
                </div>
            </div>
            <button class="btn" type="submit">保存新密码</button>
        </form>
    </div>

    <div class="card">
        <div class="account-head">
            <div class="avatar-lg"><c:out value="${me.username.substring(0, 1).toUpperCase()}"/></div>
            <div>
                <h3 style="margin-bottom:4px"><c:out value="${me.username}"/></h3>
                <span class="tag ${me.admin ? 'tag-green' : ''}">${me.admin ? '管理员' : '学生'}</span>
            </div>
        </div>
        <div class="info-grid" style="grid-template-columns:1fr">
            <div><span>注册时间</span><fmt:formatDate value="${me.createTime}" pattern="yyyy-MM-dd HH:mm"/></div>
            <div><span>常用入口</span><a href="${ctx}/user/profile">职业画像</a> · <a href="${ctx}/user/history">匹配历史</a> · <a href="${ctx}/user/favorites">我的收藏</a></div>
        </div>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
