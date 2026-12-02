<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="首页"/>
<c:set var="activeNav" value="home"/>
<%@ include file="common/header.jspf" %>

<section class="hero">
    <div class="eyebrow">CAREER MATCH · 大学生职业匹配</div>
    <h1>找到和你最匹配的岗位</h1>
    <p>基于 ${jobCount} 条真实校园招聘岗位，从意向方向、技能、专业、城市、学历、薪资六个维度打分，并告诉你还缺哪些技能。</p>
    <form class="hero-search" action="${ctx}/jobs" method="get">
        <input type="text" name="keyword" placeholder="搜索岗位名称、公司或描述，例如 Java、会计、新媒体">
        <button class="btn" type="submit">搜索岗位</button>
    </form>
</section>

<div class="stat-row">
    <div class="stat"><div class="num">${jobCount}</div><div class="label">真实岗位</div></div>
    <div class="stat"><div class="num">${areaCount}</div><div class="label">覆盖地区</div></div>
    <div class="stat"><div class="num">${userCount}</div><div class="label">注册用户</div></div>
    <div class="stat"><div class="num">${onlineCount}</div><div class="label"><span class="dot"></span>当前在线</div></div>
</div>

<div class="card">
    <div class="card-title">
        三步完成职业匹配
        <c:choose>
            <c:when test="${empty sessionScope.loginUser}">
                <a class="btn" href="${ctx}/register">免费注册</a>
            </c:when>
            <c:when test="${profileReady}">
                <form class="inline-form" method="post" action="${ctx}/user/match">${csrf}
                    <button class="btn" type="submit">开始匹配</button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="btn" href="${ctx}/user/profile">填写职业画像</a>
            </c:otherwise>
        </c:choose>
    </div>
    <div class="steps">
        <div class="step"><span class="no">STEP 01</span><b>填写职业画像</b><span class="muted">专业、学历、技能、意向方向、期望城市和月薪</span></div>
        <div class="step"><span class="no">STEP 02</span><b>系统多维打分</b><span class="muted">六个维度加权计算，从岗位库中选出最匹配的 10 个岗位</span></div>
        <div class="step"><span class="no">STEP 03</span><b>查看差距与建议</b><span class="muted">绿色是已具备的技能，红色是还缺的技能，并生成一个月学习计划</span></div>
    </div>
</div>

<div class="card">
    <div class="card-title">热门岗位类别</div>
    <div class="chips">
        <c:forEach var="cat" items="${hotCategories}">
            <c:url var="catUrl" value="/jobs"><c:param name="category" value="${cat}"/></c:url>
            <a class="chip" href="${catUrl}"><c:out value="${cat}"/></a>
        </c:forEach>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
