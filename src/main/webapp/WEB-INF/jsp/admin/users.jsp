<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="用户管理"/>
<c:set var="activeNav" value="admin"/>
<c:set var="adminTab" value="users"/>
<%@ include file="../common/header.jspf" %>
<%@ include file="nav.jspf" %>

<div class="card">
    <table class="table">
        <tr><th style="width:60px">编号</th><th>用户名</th><th style="width:100px">角色</th><th style="width:180px">注册时间</th><th style="width:220px">操作</th></tr>
        <c:forEach var="u" items="${users}">
            <tr>
                <td>${u.id}</td>
                <td><c:out value="${u.username}"/></td>
                <td>
                    <span class="tag ${u.admin ? 'tag-blue' : ''}">${u.admin ? '管理员' : '学生'}</span>
                </td>
                <td><fmt:formatDate value="${u.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                    <c:choose>
                        <c:when test="${u.id == sessionScope.loginUser.id}">
                            <span class="muted">当前登录账号</span>
                        </c:when>
                        <c:otherwise>
                            <form class="inline-form" method="post" action="${ctx}/admin/users">${csrf}
                                <input type="hidden" name="id" value="${u.id}">
                                <input type="hidden" name="action" value="role">
                                <input type="hidden" name="role" value="${u.admin ? 'student' : 'admin'}">
                                <button class="btn btn-outline btn-sm" type="submit">${u.admin ? '设为学生' : '设为管理员'}</button>
                            </form>
                            <form class="inline-form" method="post" action="${ctx}/admin/users"
                                  onsubmit="return confirm('确定删除该用户吗？其画像、收藏和匹配记录也会一起删除。')">${csrf}
                                <input type="hidden" name="id" value="${u.id}">
                                <input type="hidden" name="action" value="delete">
                                <button class="btn btn-danger btn-sm" type="submit">删除</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
    </table>
</div>

<%@ include file="../common/footer.jspf" %>
