<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="匹配结果"/>
<c:set var="activeNav" value="match"/>
<%@ include file="common/header.jspf" %>

<div class="page-title">
    <h2>匹配结果</h2>
    <div>
        <a class="btn btn-outline" href="${ctx}/user/profile">修改画像</a>
        <form class="inline-form" method="post" action="${ctx}/user/match">${csrf}
            <button class="btn" type="submit">重新匹配</button>
        </form>
    </div>
</div>

<c:if test="${not empty records}">
    <%-- 第一名单独展示雷达图，直观看出各项得分 --%>
    <c:set var="best" value="${records[0]}"/>
    <div class="two-col">
        <div class="card">
            <div class="card-title">本次画像</div>
            <div class="info-grid" style="margin-top:0">
                <div><span>专业</span><c:out value="${empty profile.major ? '未填写' : profile.major}"/></div>
                <div><span>学历</span><c:out value="${empty profile.degree ? '未填写' : profile.degree}"/></div>
                <div><span>地区</span><c:out value="${empty profile.city ? '不限' : profile.city}"/></div>
                <div style="grid-column: span 2"><span>意向方向</span><c:out value="${profile.direction}"/></div>
                <div><span>期望月薪</span>${profile.expectSalary > 0 ? profile.expectSalary.toString().concat('K') : '不限'}</div>
                <div style="grid-column: span 3"><span>技能</span><c:out value="${profile.skills}"/></div>
            </div>
            <p class="small muted" style="margin-bottom:0">
                匹配时间：<fmt:formatDate value="${best.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/>，
                从岗位库中按总分取前 ${records.size()} 个岗位。
            </p>
            <div class="formula" style="margin-top:12px">
                总分 = 0.25×方向 + 0.30×技能 + 0.15×专业 + 0.10×城市 + 0.10×学历 + 0.10×薪资
            </div>
        </div>
        <div class="card">
            <div class="card-title">最佳匹配：<c:out value="${best.job.jobName}"/></div>
            <div class="radar-wrap">
                <svg class="radar" data-labels="方向,技能,专业,城市,学历,薪资"
                     data-values="${best.directionScore},${best.skillScore},${best.majorScore},${best.cityScore},${best.degreeScore},${best.salaryScore}"></svg>
            </div>
        </div>
    </div>
</c:if>

<div class="card">
    <c:if test="${empty records}">
        <div class="empty">没有找到匹配的岗位，可以放宽期望地区后重新匹配</div>
    </c:if>
    <c:forEach var="r" items="${records}" varStatus="st">
        <div class="match-item">
            <div class="rank ${r.totalScore >= 75 ? '' : (r.totalScore >= 60 ? 'mid' : 'low')}">
                <span class="score">${r.totalScore}</span><span class="unit">第 ${st.count} 名</span>
            </div>
            <div>
                <a class="job-name" href="${ctx}/job?id=${r.jobId}"><c:out value="${r.job.jobName}"/></a>
                <span class="salary" style="margin-left:10px">${r.job.salaryText}</span>
                <div class="job-meta">
                    <span><c:out value="${r.job.companyName}"/></span>
                    <span><c:out value="${r.job.areaName}"/></span>
                    <span><c:out value="${r.job.degreeName}"/></span>
                </div>
                <div class="skill-line"><b>已具备</b>
                    <c:forEach var="s" items="${r.matchedSkillSet}"><span class="tag tag-green"><c:out value="${s}"/></span></c:forEach>
                    <c:if test="${empty r.matchedSkillSet}"><span class="muted">无</span></c:if>
                    <b style="margin-left:12px">缺少</b>
                    <c:forEach var="s" items="${r.missingSkillSet}"><span class="tag tag-red"><c:out value="${s}"/></span></c:forEach>
                    <c:if test="${empty r.missingSkillSet}"><span class="muted">无</span></c:if>
                </div>
                <div style="margin-top:8px">
                    <a class="btn btn-outline btn-sm" href="${ctx}/user/advice?jobId=${r.jobId}">生成发展建议</a>
                </div>
            </div>
            <div class="bars">
                <div class="bar-row"><span>方向</span><span class="bar"><i style="width:${r.directionScore}%"></i></span><span class="val">${r.directionScore}</span></div>
                <div class="bar-row"><span>技能</span><span class="bar"><i style="width:${r.skillScore}%"></i></span><span class="val">${r.skillScore}</span></div>
                <div class="bar-row"><span>专业</span><span class="bar"><i style="width:${r.majorScore}%"></i></span><span class="val">${r.majorScore}</span></div>
                <div class="bar-row"><span>城市</span><span class="bar"><i style="width:${r.cityScore}%"></i></span><span class="val">${r.cityScore}</span></div>
                <div class="bar-row"><span>学历</span><span class="bar"><i style="width:${r.degreeScore}%"></i></span><span class="val">${r.degreeScore}</span></div>
                <div class="bar-row"><span>薪资</span><span class="bar"><i style="width:${r.salaryScore}%"></i></span><span class="val">${r.salaryScore}</span></div>
            </div>
        </div>
    </c:forEach>
</div>

<script src="${ctx}/js/radar.js"></script>
<%@ include file="common/footer.jspf" %>
