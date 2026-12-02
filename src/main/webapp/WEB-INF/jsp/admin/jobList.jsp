<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="岗位管理"/>
<c:set var="activeNav" value="admin"/>
<c:set var="adminTab" value="jobs"/>
<%@ include file="../common/header.jspf" %>
<%@ include file="nav.jspf" %>

<div class="card">
    <div class="card-title">
        <form class="inline-form" method="get" action="${ctx}/admin/jobs" style="display:flex;gap:8px">
            <input type="text" name="keyword" value="<c:out value='${query.keyword}'/>" placeholder="岗位、公司或描述" style="width:280px">
            <button class="btn btn-outline" type="submit">查询</button>
        </form>
        <a class="btn" href="${ctx}/admin/job/edit">新增岗位</a>
    </div>
    <p class="muted small">共 ${pageBean.total} 个岗位</p>
    <table class="table">
        <tr><th style="width:60px">编号</th><th>岗位</th><th>公司</th><th style="width:70px">地区</th><th style="width:100px">学历</th><th style="width:80px">月薪</th><th style="width:130px">操作</th></tr>
        <c:forEach var="job" items="${pageBean.list}">
            <tr>
                <td>${job.id}</td>
                <td><a href="${ctx}/job?id=${job.id}"><c:out value="${job.jobName}"/></a></td>
                <td><c:out value="${job.companyName}"/></td>
                <td><c:out value="${job.areaName}"/></td>
                <td><c:out value="${job.degreeName}"/></td>
                <td>${job.salaryText}</td>
                <td>
                    <a class="btn btn-outline btn-sm" href="${ctx}/admin/job/edit?id=${job.id}">编辑</a>
                    <form class="inline-form" method="post" action="${ctx}/admin/job/delete"
                          onsubmit="return confirm('确定删除该岗位吗？相关的收藏和匹配记录也会一起删除。')">${csrf}
                        <input type="hidden" name="id" value="${job.id}">
                        <button class="btn btn-danger btn-sm" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>

    <c:if test="${pageBean.totalPages > 1}">
        <div class="pager">
            <c:if test="${pageBean.page > 1}">
                <c:url var="prevUrl" value="/admin/jobs"><c:param name="keyword" value="${query.keyword}"/><c:param name="page" value="${pageBean.page - 1}"/></c:url>
                <a href="${prevUrl}">上一页</a>
            </c:if>
            <c:forEach var="i" begin="${pageBean.beginPage}" end="${pageBean.endPage}">
                <c:url var="pageUrl" value="/admin/jobs"><c:param name="keyword" value="${query.keyword}"/><c:param name="page" value="${i}"/></c:url>
                <c:choose>
                    <c:when test="${i == pageBean.page}"><span class="cur">${i}</span></c:when>
                    <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:if test="${pageBean.page < pageBean.totalPages}">
                <c:url var="nextUrl" value="/admin/jobs"><c:param name="keyword" value="${query.keyword}"/><c:param name="page" value="${pageBean.page + 1}"/></c:url>
                <a href="${nextUrl}">下一页</a>
            </c:if>
            <span class="muted">第 ${pageBean.page} / ${pageBean.totalPages} 页</span>
        </div>
    </c:if>
</div>

<%@ include file="../common/footer.jspf" %>
