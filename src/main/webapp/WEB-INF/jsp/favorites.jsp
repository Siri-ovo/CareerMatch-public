<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="我的收藏"/>
<c:set var="activeNav" value="favorites"/>
<%@ include file="common/header.jspf" %>

<div class="page-title"><h2>我的收藏</h2></div>

<div class="card">
    <c:if test="${empty jobs}">
        <div class="empty">还没有收藏岗位，去<a href="${ctx}/jobs">岗位库</a>看看</div>
    </c:if>
    <c:if test="${not empty jobs}">
        <table class="table">
            <tr><th>岗位</th><th>公司</th><th>地区</th><th>学历</th><th>月薪</th><th style="width:200px">操作</th></tr>
            <c:forEach var="job" items="${jobs}">
                <tr>
                    <td><a href="${ctx}/job?id=${job.id}"><c:out value="${job.jobName}"/></a></td>
                    <td><c:out value="${job.companyName}"/></td>
                    <td><c:out value="${job.areaName}"/></td>
                    <td><c:out value="${job.degreeName}"/></td>
                    <td class="salary" style="font-size:14px">${job.salaryText}</td>
                    <td>
                        <a class="btn btn-outline btn-sm" href="${ctx}/user/advice?jobId=${job.id}">发展建议</a>
                        <form class="inline-form" method="post" action="${ctx}/user/favorites">${csrf}
                            <input type="hidden" name="jobId" value="${job.id}">
                            <input type="hidden" name="back" value="${ctx}/user/favorites">
                            <button class="btn btn-danger btn-sm" type="submit">取消收藏</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:if>
</div>

<%@ include file="common/footer.jspf" %>
