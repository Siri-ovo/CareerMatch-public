/**
 * 用 SVG 画雷达图。
 * 页面中写 <svg class="radar" data-labels="方向,技能,..." data-values="80,50,..."></svg>，
 * 页面加载后本脚本找到所有这样的元素，按分项得分画出多边形。分值范围 0~100。
 */
document.addEventListener("DOMContentLoaded", function () {
    var NS = "http://www.w3.org/2000/svg";

    function el(name, attrs, parent) {
        var node = document.createElementNS(NS, name);
        for (var k in attrs) {
            node.setAttribute(k, attrs[k]);
        }
        parent.appendChild(node);
        return node;
    }

    document.querySelectorAll("svg.radar").forEach(function (svg) {
        var labels = svg.dataset.labels.split(",");
        var values = svg.dataset.values.split(",").map(Number);
        var size = 260, cx = size / 2, cy = size / 2 + 4, r = 84;
        var n = labels.length;
        svg.setAttribute("viewBox", "0 0 " + size + " " + size);
        svg.setAttribute("width", size);
        svg.setAttribute("height", size);

        // 第 i 个顶点的角度：从正上方开始顺时针排列
        function point(i, ratio) {
            var angle = -Math.PI / 2 + 2 * Math.PI * i / n;
            return [cx + r * ratio * Math.cos(angle), cy + r * ratio * Math.sin(angle)];
        }

        // 背景网格：20、40、60、80、100 五圈
        for (var level = 1; level <= 5; level++) {
            var pts = [];
            for (var i = 0; i < n; i++) {
                pts.push(point(i, level / 5).join(","));
            }
            el("polygon", {points: pts.join(" "), fill: "none", stroke: "#e2e7f0"}, svg);
        }

        // 轴线和标签
        for (var j = 0; j < n; j++) {
            var end = point(j, 1);
            el("line", {x1: cx, y1: cy, x2: end[0], y2: end[1], stroke: "#e2e7f0"}, svg);
            var pos = point(j, 1.25);
            var text = el("text", {
                x: pos[0], y: pos[1] + 4, "text-anchor": "middle",
                "font-size": 12, fill: "#45526b"
            }, svg);
            text.textContent = labels[j] + " " + values[j];
        }

        // 得分多边形
        var dataPts = [];
        for (var m = 0; m < n; m++) {
            dataPts.push(point(m, Math.max(0, Math.min(100, values[m])) / 100).join(","));
        }
        el("polygon", {
            points: dataPts.join(" "),
            fill: "rgba(58,111,240,0.15)", stroke: "#3a6ff0", "stroke-width": 2
        }, svg);
    });
});
