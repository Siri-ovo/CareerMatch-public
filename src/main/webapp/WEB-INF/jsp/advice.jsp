<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="发展建议"/>
<c:set var="activeNav" value="match"/>
<%@ include file="common/header.jspf" %>

<div class="page-title">
    <h2>发展建议：<c:out value="${job.jobName}"/></h2>
    <a class="btn btn-outline" href="${ctx}/job?id=${job.id}">查看岗位详情</a>
</div>

<div class="two-col">
    <div class="card">
        <div class="card-title">
            建议内容
            <span class="tag ${advice.source == '规则生成' ? '' : 'tag-green'}">来源：<c:out value="${advice.source}"/></span>
        </div>
        <c:if test="${not empty advice.failReason}">
            <p class="small muted">大模型暂时不可用（<c:out value="${advice.failReason}"/>），已改用系统根据匹配分项生成的建议。</p>
        </c:if>
        <div class="advice-text"><c:out value="${advice.content}"/></div>
    </div>

    <div class="card">
        <div class="card-title">匹配度 <span class="salary">${match.totalScore} 分</span></div>
        <div class="radar-wrap">
            <svg class="radar" data-labels="方向,技能,专业,城市,学历,薪资"
                 data-values="${match.directionScore},${match.skillScore},${match.majorScore},${match.cityScore},${match.degreeScore},${match.salaryScore}"></svg>
        </div>
        <div class="skill-line"><b>已具备</b>
            <c:forEach var="s" items="${match.matchedSkillSet}"><span class="tag tag-green"><c:out value="${s}"/></span></c:forEach>
            <c:if test="${empty match.matchedSkillSet}"><span class="muted">无</span></c:if>
        </div>
        <div class="skill-line"><b>缺少</b>
            <c:forEach var="s" items="${match.missingSkillSet}"><span class="tag tag-red"><c:out value="${s}"/></span></c:forEach>
            <c:if test="${empty match.missingSkillSet}"><span class="muted">无</span></c:if>
        </div>
    </div>
</div>

<script src="${ctx}/js/radar.js"></script>
<%@ include file="common/footer.jspf" %>
