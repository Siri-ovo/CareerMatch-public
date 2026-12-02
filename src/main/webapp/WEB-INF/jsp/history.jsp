<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="匹配历史"/>
<c:set var="activeNav" value="history"/>
<%@ include file="common/header.jspf" %>

<div class="page-title"><h2>匹配历史</h2></div>

<c:if test="${empty history}">
    <div class="card empty">还没有匹配记录</div>
</c:if>

<%-- history 是 Map：entry.key 为批次号，entry.value 为该批次的匹配结果列表 --%>
<c:forEach var="entry" items="${history}">
    <c:set var="first" value="${entry.value[0]}"/>
    <div class="card">
        <div class="batch-head">
            <div>
                <b><fmt:formatDate value="${first.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></b>
                <span class="muted">共 ${entry.value.size()} 个岗位，最高 ${first.totalScore} 分</span>
            </div>
            <div>
                <a class="btn btn-outline btn-sm" href="${ctx}/user/match?batch=${entry.key}">查看详情</a>
                <form class="inline-form" method="post" action="${ctx}/user/history" onsubmit="return confirm('确定删除这次匹配记录吗？')">${csrf}
                    <input type="hidden" name="batch" value="${entry.key}">
                    <button class="btn btn-danger btn-sm" type="submit">删除</button>
                </form>
            </div>
        </div>
        <table class="table" style="margin-top:10px">
            <tr><th style="width:60px">排名</th><th>岗位</th><th>公司</th><th style="width:70px">地区</th><th style="width:70px">总分</th><th>缺少的技能</th></tr>
            <c:forEach var="r" items="${entry.value}" varStatus="st" end="4">
                <tr>
                    <td>${st.count}</td>
                    <td><a href="${ctx}/job?id=${r.jobId}"><c:out value="${r.job.jobName}"/></a></td>
                    <td><c:out value="${r.job.companyName}"/></td>
                    <td><c:out value="${r.job.areaName}"/></td>
                    <td><b>${r.totalScore}</b></td>
                    <td>
                        <c:forEach var="s" items="${r.missingSkillSet}"><span class="tag tag-red"><c:out value="${s}"/></span></c:forEach>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </div>
</c:forEach>

<%@ include file="common/footer.jspf" %>
