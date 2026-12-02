<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${job.jobName}"/>
<c:set var="activeNav" value="jobs"/>
<%@ include file="common/header.jspf" %>

<div class="card">
    <div class="detail-head">
        <div class="left">
            <div class="company-avatar"><c:out value="${job.companyInitial}"/></div>
            <div>
                <h2 style="margin-bottom:6px"><c:out value="${job.jobName}"/></h2>
                <div class="salary">${job.salaryText}</div>
            </div>
        </div>
        <div>
            <c:choose>
                <c:when test="${empty sessionScope.loginUser}">
                    <a class="btn btn-outline" href="${ctx}/login">登录后收藏</a>
                </c:when>
                <c:otherwise>
                    <form class="inline-form fav-form" method="post" action="${ctx}/user/favorites">${csrf}
                        <input type="hidden" name="jobId" value="${job.id}">
                        <input type="hidden" name="back" value="<c:out value='${currentUrl}'/>">
                        <button class="btn ${favorite ? 'is-on' : 'btn-outline'}" type="submit">${favorite ? '★ 已收藏' : '☆ 收藏'}</button>
                    </form>
                    <a class="btn" href="${ctx}/user/advice?jobId=${job.id}">生成发展建议</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <div class="info-grid">
        <div><span>公司</span><c:out value="${job.companyName}"/></div>
        <div><span>地区</span><c:out value="${job.areaName}"/></div>
        <div><span>学历</span><c:out value="${job.degreeName}"/></div>
        <div><span>公司类型</span><c:out value="${empty job.companyType ? '未知' : job.companyType}"/></div>
        <div><span>公司规模</span><c:out value="${empty job.companySize ? '未知' : job.companySize}"/></div>
        <div><span>类别</span><c:out value="${empty job.category ? '未分类' : job.category}"/></div>
        <div style="grid-column: span 3"><span>专业要求</span><c:out value="${empty job.major ? '不限专业' : job.major}"/></div>
    </div>
</div>

<div class="two-col">
    <div class="card">
        <div class="card-title">岗位描述</div>
        <c:choose>
            <c:when test="${not empty job.cleanDescription}">
                <div class="description"><c:out value="${job.cleanDescription}"/></div>
            </c:when>
            <c:otherwise>
                <p class="muted">该岗位在招聘平台上只填写了上方的基本信息，没有详细的岗位描述。</p>
            </c:otherwise>
        </c:choose>
        <c:if test="${not empty job.sourceUrl}">
            <p class="small muted">原始链接：<a href="<c:out value='${job.sourceUrl}'/>" target="_blank" rel="noopener"><c:out value="${job.sourceUrl}"/></a></p>
        </c:if>
    </div>

    <div>
        <div class="card">
            <div class="card-title">岗位要求的技能</div>
            <c:choose>
                <c:when test="${empty job.requiredSkillSet}">
                    <span class="muted">岗位描述中没有识别出具体技能</span>
                </c:when>
                <c:otherwise>
                    <c:forEach var="s" items="${job.requiredSkillSet}">
                        <span class="tag tag-blue"><c:out value="${s}"/></span>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>

        <c:choose>
            <c:when test="${not empty match}">
                <div class="card">
                    <div class="card-title">我与该岗位的匹配度 <span class="salary">${match.totalScore} 分</span></div>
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
            </c:when>
            <c:when test="${not empty sessionScope.loginUser}">
                <div class="card muted">填写<a href="${ctx}/user/profile">职业画像</a>后，这里会显示你与该岗位的匹配度。</div>
            </c:when>
        </c:choose>
    </div>
</div>

<script src="${ctx}/js/radar.js"></script>
<%@ include file="common/footer.jspf" %>
