/**
 * 收藏按钮改为 Ajax 提交，点击后不刷新页面。
 * 页面中 class 含 fav-form 的表单都会被接管：用 fetch 把表单 POST 给 /user/favorites，
 * 请求头带上 X-Requested-With，Servlet 据此返回 JSON：{"favorite": true, "message": "已加入收藏"}。
 * 浏览器禁用 JavaScript 时，表单仍按普通方式提交，功能不受影响。
 */
document.addEventListener("submit", function (e) {
    var form = e.target;
    if (!form.classList.contains("fav-form")) {
        return;
    }
    e.preventDefault();
    var button = form.querySelector("button");
    button.disabled = true;

    fetch(form.action, {
        method: "POST",
        headers: {"X-Requested-With": "XMLHttpRequest"},
        body: new URLSearchParams(new FormData(form))
    }).then(function (resp) {
        if (resp.status === 401) {
            // 会话已过期，跳转到登录页
            window.location.href = form.action.replace(/\/user\/favorites$/, "/login");
            return null;
        }
        return resp.json();
    }).then(function (data) {
        if (!data) {
            return;
        }
        button.textContent = data.favorite ? "★ 已收藏" : "☆ 收藏";
        button.classList.toggle("is-on", data.favorite);
        button.classList.toggle("btn-outline", !data.favorite);
        showToast(data.message);
    }).catch(function () {
        showToast("操作失败，请刷新页面后重试");
    }).finally(function () {
        button.disabled = false;
    });
});

/** 页面底部弹出一条提示，2 秒后消失 */
function showToast(text) {
    var toast = document.createElement("div");
    toast.className = "toast";
    toast.textContent = text;
    document.body.appendChild(toast);
    setTimeout(function () {
        toast.remove();
    }, 2000);
}
