<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="岗位库"/>
<c:set var="activeNav" value="jobs"/>
<%@ include file="common/header.jspf" %>

<div class="card">
    <form class="filter-bar" method="get" action="${ctx}/jobs">
        <div>
            <label>关键词</label>
            <input type="text" name="keyword" value="<c:out value='${query.keyword}'/>" placeholder="岗位、公司或描述">
        </div>
        <div>
            <label>地区</label>
            <select name="area">
                <option value="">不限</option>
                <c:forEach var="a" items="${applicationScope.areas}">
                    <option value="<c:out value='${a}'/>" ${a == query.area ? 'selected' : ''}><c:out value="${a}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>学历要求</label>
            <select name="degree">
                <option value="">不限</option>
                <c:forEach var="d" items="${applicationScope.jobDegrees}">
                    <option value="${d}" ${d == query.degree ? 'selected' : ''}>${d}</option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>岗位类别</label>
            <select name="category">
                <option value="">不限</option>
                <c:forEach var="cat" items="${applicationScope.categories}">
                    <option value="<c:out value='${cat}'/>" ${cat == query.category ? 'selected' : ''}><c:out value="${cat}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>月薪不低于（K）</label>
            <input type="number" name="minSalary" min="0" step="1" value="${query.minSalary > 0 ? query.minSalary : ''}">
        </div>
        <div>
            <button class="btn" type="submit">查询</button>
        </div>
    </form>
</div>

<div class="list-head">
    <span>共找到 <b>${pageBean.total}</b> 个岗位</span>
    <a class="small" href="${ctx}/jobs">清空条件</a>
</div>

<c:if test="${empty pageBean.list}">
    <div class="card empty">没有符合条件的岗位，换个条件试试</div>
</c:if>

<div class="job-grid">
    <c:forEach var="job" items="${pageBean.list}">
        <div class="job-card">
            <div class="job-top">
                <div class="company-avatar"><c:out value="${job.companyInitial}"/></div>
                <div class="job-main">
                    <a class="job-name" href="${ctx}/job?id=${job.id}"><c:out value="${job.jobName}"/></a>
                    <div class="job-meta">
                        <span><c:out value="${job.companyName}"/></span>
                        <span><c:out value="${job.areaName}"/></span>
                        <span><c:out value="${job.degreeName}"/></span>
                    </div>
                </div>
                <div class="salary">${job.salaryText}</div>
            </div>
            <div style="margin-top:10px">
                <c:forEach var="s" items="${job.requiredSkillSet}">
                    <span class="tag"><c:out value="${s}"/></span>
                </c:forEach>
            </div>
            <%-- 有真实描述时显示描述，否则显示专业要求 --%>
            <div class="job-desc">
                <c:choose>
                    <c:when test="${not empty job.shortDescription}"><c:out value="${job.shortDescription}"/></c:when>
                    <c:otherwise>专业要求：<c:out value="${empty job.major ? '不限' : job.major}"/></c:otherwise>
                </c:choose>
            </div>
            <div class="job-foot">
                <span>
                    <c:out value="${empty job.companySize ? '规模未知' : job.companySize}"/>
                    <c:if test="${not empty job.companyType}"> · <c:out value="${job.companyType}"/></c:if>
                </span>
                <c:choose>
                    <c:when test="${empty sessionScope.loginUser}">
                        <a class="btn btn-outline btn-sm" href="${ctx}/login">登录后收藏</a>
                    </c:when>
                    <c:otherwise>
                        <%-- 有 JavaScript 时由 fav.js 改为 Ajax 提交，不刷新页面；没有时按普通表单提交 --%>
                        <form class="inline-form fav-form" method="post" action="${ctx}/user/favorites">${csrf}
                            <input type="hidden" name="jobId" value="${job.id}">
                            <input type="hidden" name="back" value="<c:out value='${currentUrl}'/>">
                            <c:set var="isFav" value="${favoriteIds.contains(job.id)}"/>
                            <button class="btn btn-sm ${isFav ? 'is-on' : 'btn-outline'}" type="submit">${isFav ? '★ 已收藏' : '☆ 收藏'}</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </c:forEach>
</div>

    <%-- 分页：每个页码链接都带上当前查询条件 --%>
    <c:if test="${pageBean.totalPages > 1}">
        <div class="pager">
            <c:forEach var="i" begin="${pageBean.beginPage}" end="${pageBean.endPage}">
                <c:if test="${i == pageBean.beginPage && i > 1}">
                    <c:url var="firstUrl" value="/jobs">
                        <c:param name="keyword" value="${query.keyword}"/>
                        <c:param name="area" value="${query.area}"/>
                        <c:param name="degree" value="${query.degree}"/>
                        <c:param name="category" value="${query.category}"/>
                        <c:param name="minSalary" value="${query.minSalary > 0 ? query.minSalary : ''}"/>
                        <c:param name="page" value="1"/>
                    </c:url>
                    <a href="${firstUrl}">首页</a>
                </c:if>
                <c:url var="pageUrl" value="/jobs">
                    <c:param name="keyword" value="${query.keyword}"/>
                    <c:param name="area" value="${query.area}"/>
                    <c:param name="degree" value="${query.degree}"/>
                    <c:param name="category" value="${query.category}"/>
                    <c:param name="minSalary" value="${query.minSalary > 0 ? query.minSalary : ''}"/>
                    <c:param name="page" value="${i}"/>
                </c:url>
                <c:choose>
                    <c:when test="${i == pageBean.page}"><span class="cur">${i}</span></c:when>
                    <c:otherwise><a href="${pageUrl}">${i}</a></c:otherwise>
                </c:choose>
                <c:if test="${i == pageBean.endPage && i < pageBean.totalPages}">
                    <c:url var="lastUrl" value="/jobs">
                        <c:param name="keyword" value="${query.keyword}"/>
                        <c:param name="area" value="${query.area}"/>
                        <c:param name="degree" value="${query.degree}"/>
                        <c:param name="category" value="${query.category}"/>
                        <c:param name="minSalary" value="${query.minSalary > 0 ? query.minSalary : ''}"/>
                        <c:param name="page" value="${pageBean.totalPages}"/>
                    </c:url>
                    <a href="${lastUrl}">末页</a>
                </c:if>
            </c:forEach>
            <span class="muted">第 ${pageBean.page} / ${pageBean.totalPages} 页</span>
        </div>
    </c:if>

<%@ include file="common/footer.jspf" %>
