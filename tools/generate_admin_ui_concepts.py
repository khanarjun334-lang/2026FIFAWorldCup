from __future__ import annotations

from pathlib import Path
from typing import Iterable, Sequence

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "ui-concepts"
W, H = 1672, 941

BG = "#06100f"
PANEL = "#0e1917"
PANEL_2 = "#13211e"
PANEL_3 = "#182824"
BORDER = "#263b36"
GRID = "#20342f"
TEXT = "#f4f1e8"
MUTED = "#9fb1aa"
GREEN = "#9be11c"
GREEN_2 = "#16d36e"
AMBER = "#f7b928"
RED = "#ff4d3f"
BLUE = "#55c7ff"
PURPLE = "#a78bfa"


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    candidates = [
        r"C:\Windows\Fonts\msyhbd.ttc" if bold else r"C:\Windows\Fonts\msyh.ttc",
        r"C:\Windows\Fonts\simhei.ttf",
        r"C:\Windows\Fonts\arial.ttf",
    ]
    for path in candidates:
        if path and Path(path).exists():
            return ImageFont.truetype(path, size=size)
    return ImageFont.load_default()


F10 = font(10)
F12 = font(12)
F13 = font(13)
F14 = font(14)
F16 = font(16)
F18 = font(18)
F20 = font(20, True)
F24 = font(24, True)
F30 = font(30, True)
F42 = font(42, True)


def rect(draw: ImageDraw.ImageDraw, box, fill=PANEL, outline=BORDER, r=8, width=1):
    draw.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)


def pill(draw: ImageDraw.ImageDraw, x, y, text, fill, fg=None, pad=12):
    fg = fg or TEXT
    bbox = draw.textbbox((0, 0), text, font=F13)
    tw = bbox[2] - bbox[0]
    rect(draw, (x, y, x + tw + pad * 2, y + 25), fill=fill, outline=fill, r=7)
    draw.text((x + pad, y + 4), text, font=F13, fill=fg)
    return x + tw + pad * 2


def label(draw, x, y, text, color=MUTED, f=F13):
    draw.text((x, y), text, font=f, fill=color)


def value(draw, x, y, text, color=TEXT, f=F24):
    draw.text((x, y), text, font=f, fill=color)


def line(draw, x1, y1, x2, y2, color=GRID, width=1):
    draw.line((x1, y1, x2, y2), fill=color, width=width)


def create_canvas() -> Image.Image:
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    for y in range(H):
        mix = y / H
        r = int(6 + 8 * mix)
        g = int(16 + 18 * mix)
        b = int(15 + 12 * mix)
        d.line((0, y, W, y), fill=(r, g, b))
    for x in range(260, W, 112):
        d.line((x, 80, x, H), fill="#071614", width=1)
    for y in range(120, H, 92):
        d.line((230, y, W, y), fill="#071614", width=1)
    d.ellipse((1050, -180, 1850, 420), fill="#071b19")
    d.ellipse((830, 630, 1910, 1120), fill="#081b13")
    return img


NAV = [
    "工作台",
    "采集任务",
    "待审队列",
    "冲突处理",
    "内容管理",
    "证据管理",
    "发布管理",
    "来源管理",
    "规则管理",
    "用户权限",
    "审计日志",
    "系统设置",
]


def draw_shell(draw: ImageDraw.ImageDraw, title: str, subtitle: str, active: str):
    draw.rectangle((0, 0, 232, H), fill="#050b0a")
    line(draw, 232, 0, 232, H, "#23342f")
    draw.text((30, 24), "WORLD CUP 2026", font=F20, fill=TEXT)
    draw.text((30, 52), "DATA ADMIN CONSOLE", font=F12, fill=MUTED)
    line(draw, 20, 96, 214, 96, "#23342f")
    y = 124
    for item in NAV:
        if item == active:
            rect(draw, (14, y - 10, 218, y + 34), fill="#152912", outline="#35560f", r=8)
            draw.rectangle((0, y - 10, 4, y + 34), fill=GREEN)
            draw.text((58, y), item, font=F15 if False else F16, fill=GREEN)
            pill(draw, 182, y - 2, "●", "#233910", GREEN, pad=5)
        else:
            draw.text((58, y), item, font=F16, fill=MUTED)
        draw.text((28, y - 1), "▣", font=F16, fill=MUTED if item != active else GREEN)
        y += 52

    rect(draw, (18, 812, 214, 912), fill="#071716", outline="#203a35", r=8)
    draw.text((32, 832), "系统状态", font=F14, fill=TEXT)
    draw.text((32, 860), "● 运行正常", font=F14, fill=GREEN)
    draw.text((32, 888), "P95 148ms · 冲突率 7.4%", font=F12, fill=MUTED)

    line(draw, 232, 78, W, 78, "#23342f")
    draw.text((262, 24), title, font=F30, fill=TEXT)
    draw.text((262, 58), subtitle, font=F14, fill=MUTED)
    rect(draw, (1120, 20, 1312, 54), fill="#07100f", outline="#243a35", r=8)
    draw.text((1136, 29), "当前赛事：世界杯 2026", font=F13, fill=TEXT)
    rect(draw, (1330, 20, 1432, 54), fill="#07100f", outline="#243a35", r=8)
    draw.text((1348, 29), "生产环境", font=F13, fill=GREEN)
    draw.text((1482, 28), "Alex Morgan", font=F14, fill=TEXT)
    draw.text((1482, 48), "Data Admin", font=F12, fill=MUTED)
    draw.ellipse((1448, 20, 1474, 46), fill="#1f3f34", outline=GREEN)


def metric_card(draw, x, y, w, h, title, main, delta, color=GREEN):
    rect(draw, (x, y, x + w, y + h), fill=PANEL, outline=BORDER, r=8)
    draw.text((x + 18, y + 18), title, font=F14, fill=MUTED)
    draw.text((x + 18, y + 44), main, font=F30, fill=TEXT)
    draw.text((x + 18, y + h - 28), delta, font=F13, fill=color)
    draw.ellipse((x + w - 64, y + 24, x + w - 24, y + 64), outline=color, width=3)


def draw_table(draw, x, y, w, h, headers: Sequence[str], rows: Sequence[Sequence[str]], widths=None):
    rect(draw, (x, y, x + w, y + h), fill=PANEL, outline=BORDER, r=8)
    top = y + 46
    line(draw, x, top, x + w, top, "#324640")
    if widths is None:
        widths = [1 / len(headers)] * len(headers)
    col_x = [x + 18]
    for i in range(len(widths) - 1):
        col_x.append(col_x[-1] + int((w - 36) * widths[i]))
    for i, head in enumerate(headers):
        draw.text((col_x[i], y + 18), head, font=F13, fill=MUTED)
    row_h = (h - 58) // max(1, len(rows))
    yy = top + 12
    for idx, row in enumerate(rows):
        if idx % 2 == 0:
            draw.rectangle((x + 1, yy - 8, x + w - 1, yy + row_h - 9), fill="#0b1614")
        for i, cell in enumerate(row):
            col = TEXT
            if "失败" in cell or "冲突" in cell or "高危" in cell:
                col = RED
            elif "通过" in cell or "成功" in cell or "已发布" in cell or "正常" in cell:
                col = GREEN
            elif "待" in cell or "补证" in cell or "警告" in cell:
                col = AMBER
            draw.text((col_x[i], yy), cell, font=F13, fill=col)
        line(draw, x + 12, yy + row_h - 12, x + w - 12, yy + row_h - 12, "#172823")
        yy += row_h


def draw_chart(draw, x, y, w, h, title, color=GREEN):
    rect(draw, (x, y, x + w, y + h), fill=PANEL, outline=BORDER, r=8)
    draw.text((x + 18, y + 18), title, font=F16, fill=TEXT)
    base = y + h - 42
    line(draw, x + 24, base, x + w - 24, base, "#2a3f39")
    points = []
    vals = [42, 56, 50, 70, 62, 84, 72, 92, 78, 88, 82, 96]
    for i, v in enumerate(vals):
        px = x + 34 + i * ((w - 68) / (len(vals) - 1))
        py = base - v * (h - 84) / 100
        points.append((px, py))
    draw.line(points, fill=color, width=3)
    for px, py in points:
        draw.ellipse((px - 3, py - 3, px + 3, py + 3), fill=color)


def page_dashboard() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "后台工作台", "采集、审核、冲突、发布的全局运营视图", "工作台")
    metrics = [
        ("今日采集", "486", "↑ 18% 较昨日", GREEN),
        ("待审事实", "128", "24 个高优先级", AMBER),
        ("冲突事实", "37", "7 个高危", RED),
        ("今日发布", "62", "平均 2h34m", GREEN),
    ]
    x = 258
    for title, main, delta, color in metrics:
        metric_card(d, x, 112, 310, 128, title, main, delta, color)
        x += 326
    draw_chart(d, 258, 266, 420, 220, "采集成功率", GREEN)
    draw_chart(d, 704, 266, 420, 220, "审核积压趋势", AMBER)
    draw_chart(d, 1150, 266, 462, 220, "冲突率变化", RED)
    draw_table(
        d,
        258,
        516,
        658,
        360,
        ["高优先级待审", "类型", "来源", "状态"],
        [
            ["球员身价更新", "Player", "7", "待审核"],
            ["法国队首发阵容", "Team", "5", "通过"],
            ["比赛场地容量", "Venue", "3", "冲突"],
            ["伤病状态变更", "Player", "2", "补证"],
            ["比分结果确认", "Match", "6", "通过"],
        ],
        [0.42, 0.2, 0.16, 0.22],
    )
    draw_table(
        d,
        944,
        516,
        668,
        360,
        ["最近发布批次", "实体", "变更", "耗时"],
        [
            ["PUB-2026-0612-014", "球员", "18", "12m"],
            ["PUB-2026-0612-013", "赛程", "8", "9m"],
            ["PUB-2026-0612-012", "球队", "11", "18m"],
            ["PUB-2026-0612-011", "证据", "43", "24m"],
            ["PUB-2026-0612-010", "比赛", "5", "7m"],
        ],
        [0.38, 0.18, 0.18, 0.2],
    )
    return img


def page_ingestion_tasks() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "采集任务", "监控外部数据来源抓取、解析和重试", "采集任务")
    rect(d, (258, 112, 1612, 178), fill=PANEL, outline=BORDER)
    pill(d, 282, 132, "全部赛事", "#0b1715")
    pill(d, 382, 132, "数据类型", "#0b1715")
    pill(d, 482, 132, "状态：全部", "#0b1715")
    pill(d, 604, 132, "失败任务 12", "#251813", AMBER)
    pill(d, 742, 132, "+ 新建任务", "#1d3316", GREEN)
    draw_table(
        d,
        258,
        206,
        1354,
        656,
        ["任务名称", "来源", "数据类型", "周期", "上次运行", "成功率", "状态", "操作"],
        [
            ["FIFA 球员档案同步", "FIFA", "球员", "30m", "10:42", "98%", "成功", "日志"],
            ["Transfermarkt 身价", "TM", "身价", "2h", "10:35", "92%", "成功", "执行"],
            ["媒体伤病监控", "News", "伤病", "15m", "10:31", "74%", "部分失败", "重试"],
            ["赛程变更扫描", "Official", "赛程", "10m", "10:29", "100%", "成功", "日志"],
            ["社媒事件抓取", "Social", "事件", "5m", "10:25", "61%", "失败", "重试"],
            ["球队阵容核对", "DB", "阵容", "1h", "10:12", "89%", "成功", "执行"],
            ["场馆信息同步", "Venue", "场馆", "6h", "09:50", "96%", "成功", "日志"],
        ],
        [0.24, 0.12, 0.12, 0.1, 0.12, 0.1, 0.1, 0.1],
    )
    return img


def page_ingestion_log() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "采集任务详情", "查看单个任务的运行日志、失败样本和重试记录", "采集任务")
    rect(d, (258, 112, 548, 862), fill=PANEL, outline=BORDER)
    d.text((282, 136), "任务配置", font=F20, fill=TEXT)
    fields = [("任务", "媒体伤病监控"), ("来源", "权威媒体 + 官方公告"), ("周期", "每 15 分钟"), ("解析规则", "injury-status-v3"), ("负责人", "Sarah K."), ("状态", "部分失败")]
    yy = 184
    for k, v in fields:
        label(d, 282, yy, k)
        value(d, 282, yy + 22, v, AMBER if v == "部分失败" else TEXT, F16)
        yy += 72
    draw_chart(d, 282, 640, 242, 190, "近 24h 成功率", AMBER)
    draw_table(
        d,
        574,
        112,
        650,
        750,
        ["时间", "阶段", "结果", "traceId"],
        [
            ["10:42:01", "请求来源", "成功", "tr-8a21"],
            ["10:42:04", "解析 HTML", "成功", "tr-8a21"],
            ["10:42:08", "字段映射", "警告", "tr-8a21"],
            ["10:42:12", "生成事实", "成功", "tr-8a21"],
            ["10:27:01", "请求来源", "失败", "tr-7c92"],
            ["10:12:01", "请求来源", "成功", "tr-69af"],
            ["10:12:05", "字段映射", "失败", "tr-69af"],
        ],
        [0.22, 0.26, 0.18, 0.25],
    )
    draw_table(
        d,
        1250,
        112,
        362,
        750,
        ["失败样本", "原因"],
        [
            ["URL-8841", "字段缺失"],
            ["URL-8842", "超时"],
            ["URL-8843", "结构变化"],
            ["URL-8844", "403"],
            ["URL-8845", "字段缺失"],
            ["URL-8846", "超时"],
        ],
        [0.45, 0.55],
    )
    return img


def page_conflict_list() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "冲突处理", "集中处理多来源事实冲突，防止错误发布到前台", "冲突处理")
    metric_card(d, 258, 112, 310, 118, "待处理冲突", "37", "7 个高危", RED)
    metric_card(d, 586, 112, 310, 118, "平均处理时长", "42m", "↓ 8m", GREEN)
    metric_card(d, 914, 112, 310, 118, "影响页面", "18", "球队/球员/赛程", AMBER)
    metric_card(d, 1242, 112, 370, 118, "已裁定来源", "214", "本周 +39", GREEN)
    draw_table(
        d,
        258,
        260,
        1354,
        602,
        ["冲突事实", "实体", "冲突字段", "来源 A", "来源 B", "影响页面", "优先级", "状态"],
        [
            ["姆巴佩身价", "Player", "market_value", "€160M", "€180M", "球员详情", "高危", "待处理"],
            ["巴西队名单", "Team", "squad", "26人", "25人", "球队页", "高", "补证"],
            ["场馆容量", "Venue", "capacity", "88966", "89000", "赛事页", "中", "待处理"],
            ["比赛时间", "Match", "kickoff", "21:00", "20:30", "赛程页", "高危", "待处理"],
            ["伤病状态", "Player", "injury", "可出战", "存疑", "球员详情", "高", "观察"],
            ["主教练信息", "Team", "coach", "A Smith", "A. Smyth", "球队页", "低", "待处理"],
        ],
        [0.22, 0.12, 0.14, 0.12, 0.12, 0.13, 0.08, 0.1],
    )
    return img


def page_conflict_detail() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "冲突详情", "并排比较来源，裁定可信事实并写入审核链路", "冲突处理")
    rect(d, (258, 112, 770, 862), fill=PANEL, outline=BORDER)
    d.text((282, 138), "冲突摘要", font=F20, fill=TEXT)
    d.text((282, 184), "Kylian Mbappé market value", font=F24, fill=TEXT)
    d.text((282, 222), "字段：market_value · 影响页面：球员详情、球队详情", font=F14, fill=MUTED)
    rect(d, (282, 272, 746, 392), fill="#12221c", outline="#3a5c28")
    d.text((306, 294), "来源 A：Transfermarkt", font=F18, fill=GREEN)
    d.text((306, 330), "值：€180.0M", font=F30, fill=TEXT)
    d.text((538, 334), "可信度 98/100", font=F16, fill=GREEN)
    rect(d, (282, 420, 746, 540), fill="#221615", outline="#67312b")
    d.text((306, 442), "来源 B：Sports Daily", font=F18, fill=RED)
    d.text((306, 478), "值：€160.0M", font=F30, fill=TEXT)
    d.text((538, 482), "可信度 42/100", font=F16, fill=RED)
    draw_table(
        d,
        794,
        112,
        818,
        420,
        ["来源", "类型", "更新时间", "历史准确率", "建议"],
        [
            ["Transfermarkt", "数据库", "10:35", "98%", "采用"],
            ["FIFA", "官方", "09:40", "96%", "参考"],
            ["ESPN", "媒体", "09:18", "88%", "参考"],
            ["Sports Daily", "媒体", "08:54", "42%", "反驳"],
        ],
        [0.24, 0.16, 0.18, 0.18, 0.18],
    )
    rect(d, (794, 562, 1612, 862), fill=PANEL, outline=BORDER)
    d.text((818, 590), "处理决策", font=F20, fill=TEXT)
    d.text((818, 632), "推荐：采用 Transfermarkt + FIFA 作为主来源，驳回低可信媒体值。", font=F18, fill=TEXT)
    pill(d, 818, 688, "指定主来源", "#1d3316", GREEN)
    pill(d, 952, 688, "请求补证", "#251813", AMBER)
    pill(d, 1064, 688, "标记观察", "#102132", BLUE)
    pill(d, 1180, 688, "驳回候选", "#2a1715", RED)
    d.text((818, 750), "审核备注", font=F16, fill=MUTED)
    rect(d, (818, 780, 1584, 836), fill="#07100f", outline="#2a403a", r=8)
    d.text((836, 798), "使用高可信数据库值，并保留媒体冲突记录供后续追踪。", font=F14, fill=TEXT)
    return img


def page_competitions() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "赛事管理", "配置可复用赛事、阶段结构、参赛队伍和发布状态", "内容管理")
    rect(d, (258, 112, 1612, 178), fill=PANEL, outline=BORDER)
    pill(d, 282, 132, "+ 新建赛事", "#1d3316", GREEN)
    pill(d, 404, 132, "类型", "#0b1715")
    pill(d, 474, 132, "状态", "#0b1715")
    pill(d, 544, 132, "发布状态", "#0b1715")
    draw_table(
        d,
        258,
        206,
        1354,
        656,
        ["赛事名称", "类型", "年份/赛季", "主办地", "阶段模板", "参赛队", "状态", "发布"],
        [
            ["2026 FIFA World Cup", "国家队", "2026", "北美", "世界杯模板", "48", "进行中", "已发布"],
            ["UEFA Champions League", "俱乐部", "2026/27", "欧洲", "欧冠模板", "36", "草稿", "待发布"],
            ["AFC Asian Cup", "国家队", "2027", "亚洲", "亚洲杯模板", "24", "配置中", "草稿"],
            ["Women World Cup", "国家队", "2027", "待定", "世界杯模板", "32", "草稿", "草稿"],
        ],
        [0.24, 0.12, 0.13, 0.12, 0.18, 0.08, 0.1, 0.1],
    )
    return img


def page_team_editor() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "球队编辑", "维护球队资料、阵容、阵型、证据和发布预览", "内容管理")
    rect(d, (258, 112, 636, 862), fill=PANEL, outline=BORDER)
    d.text((282, 138), "基础资料", font=F20, fill=TEXT)
    for i, (k, v) in enumerate([("队名", "Argentina"), ("国家", "阿根廷"), ("主教练", "Lionel Scaloni"), ("阵型", "4-3-3"), ("发布状态", "已发布")]):
        yy = 190 + i * 92
        label(d, 282, yy, k)
        rect(d, (282, yy + 26, 610, yy + 66), fill="#07100f", outline="#2a403a")
        d.text((296, yy + 36), v, font=F16, fill=TEXT if v != "已发布" else GREEN)
    rect(d, (664, 112, 1166, 862), fill=PANEL, outline=BORDER)
    d.text((688, 138), "首发阵型编辑", font=F20, fill=TEXT)
    rect(d, (704, 188, 1126, 790), fill="#0e2a1c", outline="#376447", r=10)
    for yy in [288, 388, 488, 588, 688]:
        line(d, 704, yy, 1126, yy, "#49785a")
    d.ellipse((856, 386, 974, 504), outline="#79b58a", width=2)
    positions = [(915, 730), (790, 620), (915, 620), (1040, 620), (760, 500), (915, 500), (1070, 500), (790, 355), (915, 350), (1040, 355), (915, 245)]
    for idx, (px, py) in enumerate(positions, 1):
        d.ellipse((px - 20, py - 20, px + 20, py + 20), fill="#172b20", outline=GREEN, width=2)
        d.text((px - 7, py - 9), str(idx), font=F14, fill=TEXT)
    draw_table(
        d,
        1194,
        112,
        418,
        750,
        ["证据检查", "状态"],
        [
            ["队名", "通过"],
            ["主教练", "通过"],
            ["首发阵容", "待审核"],
            ["替补席", "补证"],
            ["赛程关联", "通过"],
            ["队徽资源", "通过"],
        ],
        [0.58, 0.35],
    )
    return img


def page_player_editor() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "球员编辑", "维护球员基础资料、能力画像、标签、海报和证据", "内容管理")
    rect(d, (258, 112, 596, 862), fill=PANEL, outline=BORDER)
    d.text((282, 138), "球员资料", font=F20, fill=TEXT)
    d.rectangle((282, 188, 440, 398), fill="#1b2d29", outline="#315a42")
    d.ellipse((326, 230, 396, 300), fill="#29463d", outline=GREEN)
    d.text((282, 424), "姓名：Kylian Mbappé", font=F16, fill=TEXT)
    d.text((282, 460), "位置：Forward", font=F16, fill=TEXT)
    d.text((282, 496), "国家队：France", font=F16, fill=TEXT)
    d.text((282, 532), "状态：可出战", font=F16, fill=GREEN)
    rect(d, (626, 112, 1068, 862), fill=PANEL, outline=BORDER)
    d.text((650, 138), "能力画像", font=F20, fill=TEXT)
    labels = ["速度", "射门", "盘带", "传球", "对抗", "防守"]
    values = [94, 91, 90, 78, 72, 46]
    yy = 198
    for lab, val in zip(labels, values):
        d.text((650, yy), lab, font=F14, fill=MUTED)
        d.rectangle((720, yy + 4, 998, yy + 16), fill="#07100f", outline="#223932")
        d.rectangle((720, yy + 4, 720 + int(278 * val / 100), yy + 16), fill=GREEN)
        d.text((1010, yy - 2), str(val), font=F14, fill=TEXT)
        yy += 64
    pill(d, 650, 620, "冲击型边锋", "#1d3316", GREEN)
    pill(d, 770, 620, "反击核心", "#102132", BLUE)
    pill(d, 876, 620, "高压终结", "#251813", AMBER)
    draw_table(
        d,
        1096,
        112,
        516,
        750,
        ["关联证据", "来源", "状态"],
        [
            ["现役俱乐部", "FIFA", "通过"],
            ["国家队号码", "Official", "通过"],
            ["身价", "TM", "冲突"],
            ["伤病状态", "News", "补证"],
            ["能力评分", "Manual", "待审核"],
            ["海报资源", "CMS", "通过"],
        ],
        [0.34, 0.28, 0.24],
    )
    return img


def page_match_editor() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "比赛编辑", "维护比赛信息、比分、事件、阵容和发布预览", "内容管理")
    rect(d, (258, 112, 690, 862), fill=PANEL, outline=BORDER)
    d.text((282, 138), "比赛基础信息", font=F20, fill=TEXT)
    d.text((282, 190), "France", font=F30, fill=TEXT)
    d.text((470, 190), "1 - 3", font=F42, fill=GREEN)
    d.text((604, 190), "England", font=F30, fill=TEXT)
    for i, (k, v) in enumerate([("时间", "2026-07-12 21:00"), ("阶段", "Quarter-Final"), ("场地", "MetLife Stadium"), ("状态", "已结束")]):
        yy = 286 + i * 70
        label(d, 282, yy, k)
        value(d, 382, yy, v, GREEN if v == "已结束" else TEXT, F16)
    draw_table(
        d,
        720,
        112,
        416,
        750,
        ["事件时间线", "类型"],
        [
            ["10' Mbappé", "进球"],
            ["45+2' Kane", "进球"],
            ["57' Bellingham", "黄牌"],
            ["70' Saka", "进球"],
            ["90+1' Mbappé", "进球"],
        ],
        [0.62, 0.3],
    )
    draw_table(
        d,
        1164,
        112,
        448,
        750,
        ["发布检查", "状态"],
        [
            ["比分证据", "通过"],
            ["事件证据", "待审核"],
            ["阵容", "通过"],
            ["比赛数据", "补证"],
            ["前台预览", "正常"],
            ["发布准入", "警告"],
        ],
        [0.56, 0.34],
    )
    return img


def page_evidence_library() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "证据管理", "检索、复用和排查来源证据", "证据管理")
    rect(d, (258, 112, 1612, 178), fill=PANEL, outline=BORDER)
    pill(d, 282, 132, "搜索 URL / 来源 / 实体", "#07100f")
    pill(d, 490, 132, "可信等级", "#0b1715")
    pill(d, 596, 132, "冲突状态", "#0b1715")
    pill(d, 708, 132, "重新抓取", "#1d3316", GREEN)
    draw_table(
        d,
        258,
        206,
        1354,
        656,
        ["证据", "来源", "类型", "关联事实", "可信度", "抓取时间", "状态", "操作"],
        [
            ["EV-000812", "FIFA Match Centre", "官方", "比赛结果", "98", "10:42", "通过", "查看"],
            ["EV-000813", "Transfermarkt", "数据库", "球员身价", "96", "10:35", "通过", "查看"],
            ["EV-000814", "L'Équipe", "媒体", "伤病状态", "74", "10:20", "补证", "查看"],
            ["EV-000815", "Sports Daily", "媒体", "身价", "42", "09:55", "冲突", "标记"],
            ["EV-000816", "Official Team", "官方", "队伍名单", "99", "09:30", "通过", "查看"],
            ["EV-000817", "Social Post", "社媒", "事件", "35", "09:10", "冲突", "标记"],
        ],
        [0.13, 0.18, 0.1, 0.18, 0.1, 0.13, 0.1, 0.08],
    )
    return img


def page_publications() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "发布管理", "追踪发布批次、变更内容、审核链路和回滚记录", "发布管理")
    metric_card(d, 258, 112, 310, 118, "今日发布", "62", "全部成功", GREEN)
    metric_card(d, 586, 112, 310, 118, "平均发布耗时", "8m", "↓ 2m", GREEN)
    metric_card(d, 914, 112, 310, 118, "待发布", "21", "需审核通过", AMBER)
    metric_card(d, 1242, 112, 370, 118, "回滚记录", "3", "近 7 天", RED)
    draw_table(
        d,
        258,
        260,
        1354,
        602,
        ["发布批次", "赛事", "实体", "变更", "审核人", "发布时间", "状态", "操作"],
        [
            ["PUB-0612-014", "世界杯", "球员", "18", "Alex", "10:44", "已发布", "详情"],
            ["PUB-0612-013", "世界杯", "赛程", "8", "Sarah", "10:18", "已发布", "详情"],
            ["PUB-0612-012", "世界杯", "球队", "11", "David", "09:52", "已发布", "详情"],
            ["PUB-0612-011", "世界杯", "证据", "43", "Maria", "09:21", "已发布", "详情"],
            ["PUB-0611-089", "世界杯", "比赛", "5", "James", "23:10", "回滚", "查看"],
        ],
        [0.17, 0.12, 0.1, 0.1, 0.12, 0.14, 0.1, 0.1],
    )
    return img


def page_sources() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "来源管理", "管理抓取源、可信等级、限频和异常告警", "来源管理")
    draw_table(
        d,
        258,
        112,
        858,
        750,
        ["来源名称", "类型", "可信等级", "频率", "成功率", "启用", "最近运行"],
        [
            ["FIFA Official", "官方", "A+", "10m", "99%", "正常", "10:42"],
            ["Transfermarkt", "数据库", "A", "2h", "96%", "正常", "10:35"],
            ["ESPN", "媒体", "B+", "30m", "88%", "正常", "10:12"],
            ["Sports Daily", "媒体", "C", "30m", "61%", "警告", "09:55"],
            ["Social Stream", "社媒", "D", "5m", "72%", "正常", "10:20"],
        ],
        [0.22, 0.12, 0.14, 0.1, 0.12, 0.12, 0.14],
    )
    rect(d, (1144, 112, 1612, 862), fill=PANEL, outline=BORDER)
    d.text((1168, 138), "来源配置", font=F20, fill=TEXT)
    for i, (k, v) in enumerate([("访问方式", "API + HTML"), ("限频策略", "60 req/min"), ("解析规则", "official-match-v2"), ("告警阈值", "失败率 > 10%"), ("可信等级", "A+")]):
        yy = 196 + i * 88
        label(d, 1168, yy, k)
        rect(d, (1168, yy + 26, 1584, yy + 66), fill="#07100f", outline="#2a403a")
        d.text((1182, yy + 36), v, font=F16, fill=TEXT)
    return img


def page_rules() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "规则管理", "配置冲突判定、发布准入、能力模板和对比维度", "规则管理")
    draw_table(
        d,
        258,
        112,
        650,
        750,
        ["规则名称", "类型", "状态", "影响范围"],
        [
            ["高可信来源优先", "冲突", "正常", "全部实体"],
            ["单来源禁止发布", "发布", "正常", "事实发布"],
            ["球员身价需双源", "证据", "正常", "球员"],
            ["比赛比分官方优先", "冲突", "正常", "比赛"],
            ["伤病状态需补证", "发布", "警告", "球员"],
        ],
        [0.34, 0.16, 0.16, 0.28],
    )
    rect(d, (936, 112, 1612, 862), fill=PANEL, outline=BORDER)
    d.text((960, 138), "位置能力模板：前锋", font=F20, fill=TEXT)
    dims = [("终结", 25), ("速度", 20), ("跑位", 20), ("盘带", 15), ("对抗", 10), ("传球", 10)]
    yy = 200
    for name, weight in dims:
        d.text((960, yy), name, font=F15 if False else F16, fill=TEXT)
        d.rectangle((1040, yy + 6, 1460, yy + 20), fill="#07100f", outline="#233a34")
        d.rectangle((1040, yy + 6, 1040 + int(420 * weight / 30), yy + 20), fill=GREEN)
        d.text((1480, yy - 2), f"{weight}%", font=F14, fill=MUTED)
        yy += 72
    pill(d, 960, 694, "测试规则", "#102132", BLUE)
    pill(d, 1072, 694, "保存草稿", "#251813", AMBER)
    pill(d, 1192, 694, "启用规则", "#1d3316", GREEN)
    return img


def page_users() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "用户与权限", "管理后台账号、角色、权限矩阵和登录记录", "用户权限")
    draw_table(
        d,
        258,
        112,
        758,
        750,
        ["用户", "角色", "状态", "最近登录", "操作"],
        [
            ["Alex Morgan", "超级管理员", "正常", "10:44", "编辑"],
            ["Sarah K.", "内容审核员", "正常", "10:22", "编辑"],
            ["David L.", "运营管理员", "正常", "09:58", "编辑"],
            ["Maria G.", "只读观察员", "正常", "09:20", "编辑"],
            ["James T.", "内容审核员", "停用", "昨日", "启用"],
        ],
        [0.24, 0.24, 0.14, 0.18, 0.12],
    )
    draw_table(
        d,
        1044,
        112,
        568,
        750,
        ["权限点", "管理员", "运营", "审核", "只读"],
        [
            ["采集任务", "✓", "✓", "-", "只读"],
            ["事实审核", "✓", "-", "✓", "只读"],
            ["发布管理", "✓", "✓", "-", "只读"],
            ["规则配置", "✓", "-", "-", "-"],
            ["用户权限", "✓", "-", "-", "-"],
            ["审计日志", "✓", "只读", "只读", "只读"],
        ],
        [0.3, 0.16, 0.16, 0.16, 0.16],
    )
    return img


def page_audit_log() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "审计日志", "追踪关键操作、变更前后值和 traceId", "审计日志")
    draw_table(
        d,
        258,
        112,
        1354,
        750,
        ["时间", "操作人", "操作类型", "目标实体", "操作前", "操作后", "traceId"],
        [
            ["10:44:12", "Alex", "发布", "PUB-0612-014", "待发布", "已发布", "tr-a921"],
            ["10:38:05", "Sarah", "审核通过", "FCT-000812", "待审", "通过", "tr-98ff"],
            ["10:31:44", "David", "修改阵容", "TEAM-ARG", "4-4-2", "4-3-3", "tr-77c1"],
            ["10:12:18", "Maria", "补证请求", "FCT-000801", "待审", "补证", "tr-62fa"],
            ["09:55:21", "Alex", "回滚", "PUB-0611-089", "已发布", "已回滚", "tr-5b0e"],
            ["09:42:10", "System", "采集失败", "JOB-INJURY", "运行中", "失败", "tr-4912"],
        ],
        [0.12, 0.12, 0.14, 0.18, 0.14, 0.14, 0.14],
    )
    return img


def page_settings() -> Image.Image:
    img = create_canvas()
    d = ImageDraw.Draw(img)
    draw_shell(d, "系统设置", "配置环境、安全、上传、缓存、限流和告警策略", "系统设置")
    sections = [
        ("环境配置", ["当前环境：production", "配置中心：enabled", "版本：v1.1.0"]),
        ("安全策略", ["CSRF：enabled", "Token TTL：2h", "服务签名：required"]),
        ("上传限制", ["图片：5MB", "快照：20MB", "允许类型：png/jpg/webp/pdf"]),
        ("告警配置", ["采集失败率 > 10%", "审核积压 > 200", "发布失败立即告警"]),
    ]
    x, y = 258, 112
    for idx, (title, items) in enumerate(sections):
        bx = x + (idx % 2) * 684
        by = y + (idx // 2) * 376
        rect(d, (bx, by, bx + 650, by + 330), fill=PANEL, outline=BORDER)
        d.text((bx + 24, by + 24), title, font=F20, fill=TEXT)
        yy = by + 84
        for item in items:
            rect(d, (bx + 24, yy, bx + 602, yy + 50), fill="#07100f", outline="#253c36")
            d.text((bx + 42, yy + 15), item, font=F16, fill=TEXT)
            yy += 70
    pill(d, 1390, 842, "保存设置", "#1d3316", GREEN)
    pill(d, 1510, 842, "重置", "#251813", AMBER)
    return img


PAGES = [
    ("10-admin-dashboard.png", page_dashboard),
    ("11-admin-ingestion-tasks.png", page_ingestion_tasks),
    ("12-admin-ingestion-log.png", page_ingestion_log),
    ("13-admin-conflict-list.png", page_conflict_list),
    ("14-admin-conflict-detail.png", page_conflict_detail),
    ("15-admin-competition-management.png", page_competitions),
    ("16-admin-team-editor.png", page_team_editor),
    ("17-admin-player-editor.png", page_player_editor),
    ("18-admin-match-editor.png", page_match_editor),
    ("19-admin-evidence-library.png", page_evidence_library),
    ("20-admin-publication-log.png", page_publications),
    ("21-admin-source-management.png", page_sources),
    ("22-admin-rules-management.png", page_rules),
    ("23-admin-users-permissions.png", page_users),
    ("24-admin-audit-log.png", page_audit_log),
    ("25-admin-system-settings.png", page_settings),
]


def make_overview(paths: Iterable[Path]):
    thumbs = []
    for path in paths:
        im = Image.open(path).resize((390, 220))
        thumbs.append((path.name, im))
    cols = 4
    rows = (len(thumbs) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * 430 + 40, rows * 280 + 90), BG)
    d = ImageDraw.Draw(sheet)
    d.text((30, 24), "后台管理界面总览", font=F30, fill=TEXT)
    d.text((30, 60), "包含工作台、采集、冲突、内容、证据、发布、来源、规则、权限、审计、系统设置。", font=F16, fill=MUTED)
    for idx, (name, im) in enumerate(thumbs):
        cx = 30 + (idx % cols) * 430
        cy = 100 + (idx // cols) * 280
        sheet.paste(im, (cx, cy))
        d.rectangle((cx, cy, cx + 390, cy + 220), outline=BORDER, width=2)
        d.text((cx, cy + 232), name, font=F14, fill=TEXT)
    sheet.save(OUT / "00-admin-backend-overview.png", quality=95)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    generated = []
    for name, fn in PAGES:
        path = OUT / name
        img = fn()
        img.save(path, quality=95)
        generated.append(path)
        print(path)
    make_overview(generated)
    print(OUT / "00-admin-backend-overview.png")


if __name__ == "__main__":
    main()
