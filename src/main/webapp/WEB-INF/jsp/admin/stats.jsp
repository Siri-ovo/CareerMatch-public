<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="数据统计"/>
<c:set var="activeNav" value="admin"/>
<c:set var="adminTab" value="stats"/>
<%@ include file="../common/header.jspf" %>
<%@ include file="nav.jspf" %>

<div class="stat-row">
    <div class="stat"><div class="num">${jobCount}</div><div class="label">岗位总数</div></div>
    <div class="stat"><div class="num">${userCount}</div><div class="label">注册用户</div></div>
    <div class="stat"><div class="num">${applicationScope.areas.size()}</div><div class="label">覆盖地区</div></div>
    <div class="stat"><div class="num">${onlineCount}</div><div class="label"><span class="dot"></span>当前在线</div></div>
</div>

<div class="stat-grid">
    <div class="card">
        <div class="card-title">岗位数最多的地区</div>
        <c:forEach var="s" items="${areaStats}">
            <div class="hbar-row">
                <span class="name"><c:out value="${s.name}"/></span>
                <span class="hbar"><i style="width:${s.percent}%"></i></span>
                <span class="val">${s.count} 个 · 均薪 ${s.avgSalary}K</span>
            </div>
        </c:forEach>
    </div>
    <div>
        <div class="card">
            <div class="card-title">学历要求分布</div>
            <c:forEach var="s" items="${degreeStats}">
                <div class="hbar-row">
                    <span class="name"><c:out value="${s.name}"/></span>
                    <span class="hbar"><i style="width:${s.percent}%"></i></span>
                    <span class="val">${s.count} 个 · 均薪 ${s.avgSalary}K</span>
                </div>
            </c:forEach>
        </div>
        <div class="card">
            <div class="card-title">岗位数最多的类别</div>
            <c:forEach var="s" items="${categoryStats}">
                <div class="hbar-row">
                    <span class="name"><c:out value="${s.name}"/></span>
                    <span class="hbar"><i style="width:${s.percent}%"></i></span>
                    <span class="val">${s.count} 个 · 均薪 ${s.avgSalary}K</span>
                </div>
            </c:forEach>
        </div>
    </div>
</div>
<p class="small muted">均薪按每个岗位薪资范围的中间值计算，单位为千元/月。</p>

<%@ include file="../common/footer.jspf" %>
