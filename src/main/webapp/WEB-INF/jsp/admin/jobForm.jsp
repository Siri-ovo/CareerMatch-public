<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${job.id == 0 ? '新增岗位' : '编辑岗位'}"/>
<c:set var="activeNav" value="admin"/>
<c:set var="adminTab" value="jobs"/>
<%@ include file="../common/header.jspf" %>
<%@ include file="nav.jspf" %>

<div class="card">
    <div class="card-title">${pageTitle}</div>
    <c:if test="${not empty error}">
        <div class="alert-error"><c:out value="${error}"/></div>
    </c:if>
    <form method="post" action="${ctx}/admin/job/edit">${csrf}
        <input type="hidden" name="id" value="${job.id}">
        <div class="form-grid">
            <div class="form-row">
                <label>岗位名称 *</label>
                <input type="text" name="jobName" value="<c:out value='${job.jobName}'/>" maxlength="100" required>
            </div>
            <div class="form-row">
                <label>公司名称 *</label>
                <input type="text" name="companyName" value="<c:out value='${job.companyName}'/>" maxlength="100" required>
            </div>
            <div class="form-row">
                <label>地区</label>
                <select name="areaName">
                    <c:forEach var="a" items="${applicationScope.areas}">
                        <option value="<c:out value='${a}'/>" ${a == job.areaName ? 'selected' : ''}><c:out value="${a}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-row">
                <label>学历要求</label>
                <select name="degreeName">
                    <c:forEach var="d" items="${applicationScope.jobDegrees}">
                        <option value="${d}" ${d == job.degreeName ? 'selected' : ''}>${d}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-row">
                <label>最低月薪（千元）</label>
                <input type="number" name="salaryLow" min="0" step="0.5" value="${job.salaryLow}">
            </div>
            <div class="form-row">
                <label>最高月薪（千元）</label>
                <input type="number" name="salaryHigh" min="0" step="0.5" value="${job.salaryHigh}">
            </div>
            <div class="form-row">
                <label>岗位类别</label>
                <input type="text" name="category" value="<c:out value='${job.category}'/>" maxlength="30" placeholder="例如 Java">
            </div>
            <div class="form-row">
                <label>专业要求</label>
                <input type="text" name="major" value="<c:out value='${job.major}'/>" maxlength="255" placeholder="多个专业用空格分隔，不填表示不限">
            </div>
            <div class="form-row">
                <label>公司类型</label>
                <input type="text" name="companyType" value="<c:out value='${job.companyType}'/>" maxlength="30" placeholder="例如 民营企业">
            </div>
            <div class="form-row">
                <label>公司规模</label>
                <input type="text" name="companySize" value="<c:out value='${job.companySize}'/>" maxlength="20" placeholder="例如 100-499人">
            </div>
        </div>
        <div class="form-row">
            <label>岗位描述</label>
            <textarea name="description"><c:out value="${job.description}"/></textarea>
            <div class="hint">保存时系统会用技能词典从岗位名称和描述中重新提取“岗位要求的技能”</div>
        </div>
        <button class="btn" type="submit">保存</button>
        <a class="btn btn-outline" href="${ctx}/admin/jobs">返回</a>
    </form>
</div>

<%@ include file="../common/footer.jspf" %>
