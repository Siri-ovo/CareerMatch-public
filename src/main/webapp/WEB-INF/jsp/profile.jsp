<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="职业画像"/>
<c:set var="activeNav" value="profile"/>
<%@ include file="common/header.jspf" %>

<div class="page-title">
    <h2>职业画像</h2>
    <c:if test="${profile.readyForMatch}">
        <form class="inline-form" method="post" action="${ctx}/user/match">${csrf}
            <button class="btn btn-lg" type="submit">开始匹配</button>
        </form>
    </c:if>
</div>

<div class="two-col">
    <div class="card">
        <c:if test="${not empty error}">
            <div class="alert-error"><c:out value="${error}"/></div>
        </c:if>
        <form method="post" action="${ctx}/user/profile">${csrf}
            <div class="form-grid">
                <div class="form-row">
                    <label for="major">专业</label>
                    <input type="text" id="major" name="major" value="<c:out value='${profile.major}'/>" placeholder="例如 软件工程">
                </div>
                <div class="form-row">
                    <label for="degree">学历</label>
                    <select id="degree" name="degree">
                        <option value="">请选择</option>
                        <c:forEach var="d" items="${applicationScope.userDegrees}">
                            <option value="${d}" ${d == profile.degree ? 'selected' : ''}>${d}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <label for="direction">意向方向</label>
                <input type="text" id="direction" name="direction" value="<c:out value='${profile.direction}'/>" placeholder="例如 Java 开发，多个方向用逗号分隔">
                <div class="hint">和岗位名称、类别比较，决定岗位是不是你想做的</div>
            </div>
            <div class="form-row">
                <label for="skills">掌握的技能</label>
                <input type="text" id="skills" name="skills" value="<c:out value='${profile.skills}'/>" placeholder="例如 Java, MySQL, HTML, Excel, 英语">
                <div class="hint">多个技能用逗号分隔。系统用技能词典识别，识别结果显示在右侧</div>
            </div>
            <div class="form-grid">
                <div class="form-row">
                    <label for="city">期望地区</label>
                    <select id="city" name="city">
                        <option value="">不限</option>
                        <c:forEach var="a" items="${applicationScope.areas}">
                            <c:if test="${a != '全国'}">
                                <option value="<c:out value='${a}'/>" ${a == profile.city ? 'selected' : ''}><c:out value="${a}"/></option>
                            </c:if>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-row">
                    <label for="expectSalary">期望月薪（千元）</label>
                    <input type="number" id="expectSalary" name="expectSalary" min="0" max="100" step="0.5"
                           value="${profile.expectSalary > 0 ? profile.expectSalary : ''}" placeholder="例如 8，不填表示不限">
                </div>
            </div>
            <button class="btn" type="submit">保存画像</button>
        </form>
    </div>

    <div>
        <div class="card">
            <div class="card-title">系统识别出的技能</div>
            <c:choose>
                <c:when test="${empty recognized}">
                    <span class="muted">还没有识别出技能。技能名称尽量写常见写法，例如 Java、MySQL、Excel。</span>
                </c:when>
                <c:otherwise>
                    <c:forEach var="s" items="${recognized}"><span class="tag tag-green"><c:out value="${s}"/></span></c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="card">
            <div class="card-title">匹配规则</div>
            <div class="formula">
                总分 = 0.25×方向 + 0.30×技能 + 0.15×专业 + 0.10×城市 + 0.10×学历 + 0.10×薪资
            </div>
            <ul class="small muted" style="padding-left:18px;margin-bottom:0">
                <li>方向词整体出现在岗位名称中得满分，部分出现按比例得分</li>
                <li>技能分 = 已具备的岗位要求技能数 ÷ 岗位要求技能数 × 100</li>
                <li>缺少的技能 = 岗位要求的技能 − 你掌握的技能</li>
                <li>专业、学历符合要求得满分；岗位不限专业得 80 分</li>
                <li>期望月薪超出岗位上限时按超出比例扣分</li>
            </ul>
        </div>
    </div>
</div>

<%@ include file="common/footer.jspf" %>
