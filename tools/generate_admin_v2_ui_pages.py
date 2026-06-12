from __future__ import annotations

from pathlib import Path
from typing import Iterable, Sequence

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "ui-concepts" / "admin-v2"
W, H = 1680, 1000

BG = "#EEF4FB"
SURFACE = "#FFFFFF"
SURFACE_2 = "#F8FAFC"
BORDER = "#D9E2EE"
GRID = "#E8EEF5"
TEXT = "#182033"
MUTED = "#667085"
SOFT = "#98A2B3"
BLUE = "#2563EB"
BLUE_DARK = "#1D4ED8"
BLUE_SOFT = "#EAF1FF"
GREEN = "#16A34A"
GREEN_SOFT = "#DCFCE7"
AMBER = "#D97706"
AMBER_SOFT = "#FEF3C7"
RED = "#DC2626"
RED_SOFT = "#FEE2E2"
PURPLE = "#7C3AED"
PURPLE_SOFT = "#EDE9FE"
TEAL = "#0D9488"
TEAL_SOFT = "#CCFBF1"
NAV_BG = "#FBFCFE"


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    candidates = [
        r"C:\Windows\Fonts\msyhbd.ttc" if bold else r"C:\Windows\Fonts\msyh.ttc",
        r"C:\Windows\Fonts\simhei.ttf",
        r"C:\Windows\Fonts\arial.ttf",
    ]
    for p in candidates:
        if Path(p).exists():
            return ImageFont.truetype(p, size=size)
    return ImageFont.load_default()


F10 = font(10)
F11 = font(11)
F12 = font(12)
F13 = font(13)
F14 = font(14)
F15 = font(15)
F16 = font(16)
F18 = font(18)
F20 = font(20, True)
F24 = font(24, True)
F30 = font(30, True)
F38 = font(38, True)


def rr(d: ImageDraw.ImageDraw, box, fill=SURFACE, outline=BORDER, r=14, width=1):
    d.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)


def shadow_card(d: ImageDraw.ImageDraw, box, fill=SURFACE, outline=BORDER, r=16):
    x1, y1, x2, y2 = box
    d.rounded_rectangle((x1 + 4, y1 + 6, x2 + 4, y2 + 6), radius=r, fill="#DDE7F3")
    d.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=1)


def text(d, xy, s, f=F14, fill=TEXT):
    d.text(xy, s, font=f, fill=fill)


def line(d, x1, y1, x2, y2, fill=GRID, width=1):
    d.line((x1, y1, x2, y2), fill=fill, width=width)


def pill(d, x, y, s, tone="blue", pad=10, f=F12):
    palette = {
        "blue": (BLUE_SOFT, BLUE),
        "green": (GREEN_SOFT, GREEN),
        "amber": (AMBER_SOFT, AMBER),
        "red": (RED_SOFT, RED),
        "purple": (PURPLE_SOFT, PURPLE),
        "teal": (TEAL_SOFT, TEAL),
        "gray": ("#F2F4F7", MUTED),
    }
    bg, fg = palette.get(tone, palette["gray"])
    tw = d.textbbox((0, 0), s, font=f)[2]
    rr(d, (x, y, x + tw + pad * 2, y + 28), fill=bg, outline=bg, r=8)
    text(d, (x + pad, y + 5), s, f, fg)
    return x + tw + pad * 2


def button(d, x, y, s, kind="primary", w=None):
    styles = {
        "primary": (BLUE, BLUE, "#FFFFFF"),
        "success": (GREEN, GREEN, "#FFFFFF"),
        "danger": (RED_SOFT, "#FCA5A5", RED),
        "warning": (AMBER_SOFT, "#FCD34D", AMBER),
        "ghost": (SURFACE, BORDER, TEXT),
    }
    fill, outline, fg = styles[kind]
    tw = d.textbbox((0, 0), s, font=F14)[2]
    ww = w or tw + 36
    rr(d, (x, y, x + ww, y + 40), fill=fill, outline=outline, r=10)
    text(d, (x + (ww - tw) / 2, y + 10), s, F14, fg)
    return x + ww


def canvas():
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, W, H), fill=BG)
    d.ellipse((1160, -310, 1880, 280), fill="#DFEAFE")
    d.ellipse((930, 705, 1820, 1230), fill="#E8F7EF")
    d.rectangle((248, 92, W, H), fill=BG)
    return img


NAV = [
    ("工作台", "01"),
    ("采集任务", "02"),
    ("待审队列", "03"),
    ("冲突处理", "04"),
    ("内容管理", "05"),
    ("证据管理", "06"),
    ("发布管理", "07"),
    ("来源管理", "08"),
    ("规则管理", "09"),
    ("用户权限", "10"),
    ("审计日志", "11"),
    ("系统设置", "12"),
]


def shell(d: ImageDraw.ImageDraw, title: str, subtitle: str, active: str):
    d.rectangle((0, 0, 248, H), fill=NAV_BG)
    line(d, 248, 0, 248, H, "#D2DDEB")
    text(d, (28, 26), "WorldCup Data", F22 if False else F20, TEXT)
    text(d, (28, 56), "赛事数据运营后台", F13, MUTED)
    rr(d, (28, 88, 212, 132), fill=BLUE_SOFT, outline="#C7D7FE", r=12)
    d.ellipse((44, 102, 66, 124), fill=BLUE)
    text(d, (78, 101), "2026 FIFA World Cup", F13, BLUE_DARK)
    y = 164
    for name, idx in NAV:
        selected = name == active
        if selected:
            rr(d, (14, y - 9, 226, y + 39), fill="#EEF4FF", outline="#B8CEFF", r=12)
            d.rectangle((14, y - 9, 18, y + 39), fill=BLUE)
            d.ellipse((30, y + 4, 50, y + 24), fill=BLUE)
            text(d, (34 if len(idx) == 1 else 31, y + 6), idx, F10, "#FFFFFF")
            text(d, (64, y + 4), name, F16, BLUE_DARK)
        else:
            d.ellipse((30, y + 4, 50, y + 24), fill="#EEF2F7", outline="#D7DEE8")
            text(d, (34 if len(idx) == 1 else 31, y + 6), idx, F10, MUTED)
            text(d, (64, y + 4), name, F16, TEXT)
        y += 54
    rr(d, (18, 836, 228, 958), fill=SURFACE, outline=BORDER, r=14)
    text(d, (34, 858), "运行状态", F14, TEXT)
    pill(d, 34, 888, "服务正常", "green")
    text(d, (34, 926), "P95 148ms · 冲突率 7.4%", F12, MUTED)

    d.rectangle((248, 0, W, 92), fill=SURFACE)
    line(d, 248, 92, W, 92, BORDER)
    text(d, (282, 24), title, F30, TEXT)
    text(d, (282, 60), subtitle, F14, MUTED)
    rr(d, (1048, 24, 1252, 58), fill=SURFACE_2, outline=BORDER, r=10)
    text(d, (1064, 33), "当前赛事：世界杯 2026", F13, TEXT)
    button(d, 1270, 22, "新建", "primary", 86)
    button(d, 1370, 22, "导出", "ghost", 86)
    d.ellipse((1494, 20, 1544, 70), fill=BLUE_SOFT, outline="#BBD2FF")
    text(d, (1558, 28), "Alex Morgan", F14, TEXT)
    text(d, (1558, 50), "Data Admin", F12, MUTED)


def section_title(d, x, y, title, desc=""):
    text(d, (x, y), title, F20, TEXT)
    if desc:
        text(d, (x, y + 30), desc, F13, MUTED)


def metric(d, x, y, w, title, value, sub, tone="blue"):
    color = {"blue": BLUE, "green": GREEN, "amber": AMBER, "red": RED, "purple": PURPLE, "teal": TEAL}[tone]
    bg = {"blue": BLUE_SOFT, "green": GREEN_SOFT, "amber": AMBER_SOFT, "red": RED_SOFT, "purple": PURPLE_SOFT, "teal": TEAL_SOFT}[tone]
    shadow_card(d, (x, y, x + w, y + 126))
    d.rectangle((x, y, x + w, y + 5), fill=color)
    text(d, (x + 20, y + 22), title, F13, MUTED)
    text(d, (x + 20, y + 50), value, F30, TEXT)
    text(d, (x + 20, y + 94), sub, F13, color)
    d.ellipse((x + w - 66, y + 24, x + w - 26, y + 64), fill=bg, outline=color, width=2)


def mini_chart(d, x, y, w, h, title, tone="blue"):
    color = {"blue": BLUE, "green": GREEN, "amber": AMBER, "red": RED, "purple": PURPLE, "teal": TEAL}[tone]
    shadow_card(d, (x, y, x + w, y + h))
    section_title(d, x + 20, y + 18, title)
    base = y + h - 44
    line(d, x + 24, base, x + w - 24, base)
    vals = [36, 50, 46, 68, 58, 78, 66, 86, 76, 90, 84, 96]
    pts = []
    for i, v in enumerate(vals):
        px = x + 34 + i * ((w - 68) / (len(vals) - 1))
        py = base - v * (h - 96) / 100
        pts.append((px, py))
    d.line(pts, fill=color, width=4)
    for px, py in pts:
        d.ellipse((px - 4, py - 4, px + 4, py + 4), fill=color)


def data_table(d, x, y, w, h, title, headers: Sequence[str], rows: Sequence[Sequence[str]], widths=None):
    shadow_card(d, (x, y, x + w, y + h))
    text(d, (x + 20, y + 18), title, F18, TEXT)
    top = y + 58
    d.rectangle((x + 1, top, x + w - 1, top + 42), fill=SURFACE_2)
    line(d, x, top + 42, x + w, top + 42, BORDER)
    if widths is None:
        widths = [1 / len(headers)] * len(headers)
    col_x = [x + 20]
    for i in range(len(widths) - 1):
        col_x.append(col_x[-1] + int((w - 40) * widths[i]))
    for i, htxt in enumerate(headers):
        text(d, (col_x[i], top + 13), htxt, F12, MUTED)
    row_h = (h - 112) // max(1, len(rows))
    yy = top + 56
    for idx, row in enumerate(rows):
        if idx % 2 == 0:
            d.rectangle((x + 1, yy - 9, x + w - 1, yy + row_h - 10), fill="#FCFDFF")
        for i, cell in enumerate(row):
            c = TEXT
            if "冲突" in cell or "失败" in cell or "高危" in cell or "驳回" in cell or "回滚" in cell:
                c = RED
            elif "通过" in cell or "成功" in cell or "已发布" in cell or "正常" in cell or "采用" in cell:
                c = GREEN
            elif "待" in cell or "补证" in cell or "警告" in cell:
                c = AMBER
            text(d, (col_x[i], yy), cell, F13, c)
        line(d, x + 16, yy + row_h - 13, x + w - 16, yy + row_h - 13)
        yy += row_h


def toolbar(d, x, y, w, actions=True):
    shadow_card(d, (x, y, x + w, y + 70))
    rr(d, (x + 20, y + 18, x + 330, y + 52), fill=SURFACE_2, outline=BORDER, r=10)
    text(d, (x + 38, y + 27), "搜索关键词 / ID / 实体", F13, MUTED)
    pill(d, x + 350, y + 21, "全部赛事", "gray")
    pill(d, x + 450, y + 21, "状态", "gray")
    pill(d, x + 522, y + 21, "优先级", "gray")
    if actions:
        button(d, x + w - 230, y + 16, "批量操作", "ghost", 100)
        button(d, x + w - 116, y + 16, "新建", "primary", 86)


def dashboard_page():
    img = canvas()
    d = ImageDraw.Draw(img)
    shell(d, "后台工作台", "运营健康、审核积压、冲突和发布情况集中监控", "工作台")
    for x, item in zip([282, 612, 942, 1272], [
        ("今日采集", "486", "较昨日 +18%", "blue"),
        ("待审事实", "128", "24 个高优先级", "amber"),
        ("冲突事实", "37", "7 个高危", "red"),
        ("今日发布", "62", "平均 2h34m", "green"),
    ]):
        metric(d, x, 122, 300, *item)
    mini_chart(d, 282, 278, 410, 230, "采集成功率", "green")
    mini_chart(d, 720, 278, 410, 230, "审核积压趋势", "amber")
    mini_chart(d, 1158, 278, 414, 230, "冲突率变化", "red")
    data_table(d, 282, 540, 630, 380, "高优先级待审", ["事实", "类型", "来源", "状态"], [
        ["球员身价更新", "Player", "7", "待审核"],
        ["法国队首发阵容", "Team", "5", "通过"],
        ["比赛场地容量", "Venue", "3", "冲突"],
        ["伤病状态变更", "Player", "2", "补证"],
        ["比分结果确认", "Match", "6", "通过"],
    ], [0.42, 0.2, 0.16, 0.22])
    data_table(d, 944, 540, 628, 380, "最近发布批次", ["批次", "实体", "变更", "耗时"], [
        ["PUB-0612-014", "球员", "18", "12m"],
        ["PUB-0612-013", "赛程", "8", "9m"],
        ["PUB-0612-012", "球队", "11", "18m"],
        ["PUB-0612-011", "证据", "43", "24m"],
        ["PUB-0612-010", "比赛", "5", "7m"],
    ], [0.38, 0.18, 0.18, 0.2])
    return img


def table_page(title, subtitle, active, fname_key, table_title, headers, rows, side_title, side_lines, actions=True):
    img = canvas()
    d = ImageDraw.Draw(img)
    shell(d, title, subtitle, active)
    toolbar(d, 282, 120, 1290, actions)
    data_table(d, 282, 220, 890, 700, table_title, headers, rows)
    shadow_card(d, (1204, 220, 1572, 920))
    section_title(d, 1228, 244, side_title)
    y = 304
    tones = ["blue", "green", "amber", "red", "purple", "teal"]
    for idx, line_text in enumerate(side_lines):
        rr(d, (1228, y, 1548, y + 58), fill=SURFACE_2, outline=BORDER, r=12)
        d.ellipse((1244, y + 18, 1266, y + 40), fill={"blue": BLUE_SOFT, "green": GREEN_SOFT, "amber": AMBER_SOFT, "red": RED_SOFT, "purple": PURPLE_SOFT, "teal": TEAL_SOFT}[tones[idx % len(tones)]])
        text(d, (1280, y + 18), line_text, F14, TEXT)
        y += 76
    button(d, 1228, 850, "查看详情", "primary", 120)
    button(d, 1362, 850, "导出", "ghost", 90)
    return img


def review_queue_page():
    return table_page(
        "待审队列",
        "审核候选事实，确认数据是否可进入发布层",
        "待审队列",
        "review",
        "待审事实",
        ["事实摘要", "实体", "来源", "冲突", "优先级", "分配"],
        [
            ["姆巴佩身价更新", "Player", "7", "无冲突", "高", "Alex"],
            ["巴西队名单变化", "Team", "5", "轻微冲突", "高", "Sarah"],
            ["英法比分确认", "Match", "6", "无冲突", "中", "David"],
            ["球员伤病状态", "Player", "2", "冲突", "高危", "未分配"],
            ["场馆容量更新", "Venue", "3", "轻微冲突", "中", "Maria"],
            ["天气预报", "Match", "2", "无冲突", "低", "System"],
        ],
        "选中事实",
        ["证据完整度 92%", "官方来源 2 个", "建议：可通过", "发布预览正常"],
    )


def fact_review_page():
    img = canvas()
    d = ImageDraw.Draw(img)
    shell(d, "事实审核详情", "查看证据链、冲突和发布预览，完成审核决策", "待审队列")
    shadow_card(d, (282, 122, 610, 920))
    section_title(d, 306, 148, "候选事实")
    text(d, (306, 208), "Kylian Mbappé scored", F22 if False else F20, TEXT)
    text(d, (306, 238), "3 goals for France", F20, TEXT)
    text(d, (306, 268), "vs England", F20, TEXT)
    text(d, (306, 296), "事实类型：球员表现", F14, MUTED)
    text(d, (306, 326), "比赛：France 3 - 1 England", F14, MUTED)
    text(d, (306, 356), "提交来源：Data Ingestion Pipeline", F14, MUTED)
    rr(d, (306, 420, 586, 620), fill=BLUE_SOFT, outline="#BBD2FF", r=14)
    text(d, (330, 446), "关联球员", F14, MUTED)
    text(d, (330, 482), "Kylian Mbappé", F24, TEXT)
    pill(d, 330, 530, "VERIFIED", "green")
    text(d, (330, 574), "Confidence 95%", F14, GREEN)
    shadow_card(d, (638, 122, 1168, 920))
    section_title(d, 662, 148, "证据链", "5 个来源，3 个支持，1 个部分支持，1 个低可信")
    evidence = [
        ("FIFA Match Centre", "官方", "98/100", "支持"),
        ("beIN SPORTS", "转播", "92/100", "支持"),
        ("L'Équipe", "媒体", "74/100", "部分支持"),
        ("Social Post", "社媒", "35/100", "低可信"),
        ("Fan Site", "球迷站", "28/100", "反驳"),
    ]
    y = 220
    for name, typ, score, result in evidence:
        rr(d, (662, y, 1144, y + 104), fill=SURFACE_2, outline=BORDER, r=12)
        text(d, (686, y + 20), name, F16, TEXT)
        pill(d, 686, y + 56, typ, "blue")
        text(d, (862, y + 58), score, F14, GREEN if "9" in score else AMBER if "74" in score else RED)
        pill(d, 1030, y + 54, result, "green" if result == "支持" else "amber" if result == "部分支持" else "red")
        y += 122
    shadow_card(d, (1196, 122, 1572, 920))
    section_title(d, 1220, 148, "审核决策")
    rr(d, (1220, 204, 1548, 302), fill=GREEN_SOFT, outline="#86EFAC", r=14)
    text(d, (1244, 228), "推荐：通过并发布", F20, GREEN)
    text(d, (1244, 264), "证据覆盖充分，无关键冲突。", F14, TEXT)
    text(d, (1220, 342), "审核备注", F15, MUTED)
    rr(d, (1220, 372, 1548, 510), fill="#FFFFFF", outline=BORDER, r=12)
    text(d, (1240, 394), "确认官方与转播来源一致，低可信来源不影响结论。", F14, TEXT)
    button(d, 1220, 566, "通过并发布", "success", 150)
    button(d, 1220, 624, "请求补证", "warning", 150)
    button(d, 1220, 682, "驳回事实", "danger", 150)
    return img


def conflict_detail_page():
    img = canvas()
    d = ImageDraw.Draw(img)
    shell(d, "冲突处理详情", "并排比较来源，裁定可信事实并写入审核链路", "冲突处理")
    shadow_card(d, (282, 122, 760, 920))
    section_title(d, 306, 150, "冲突摘要")
    text(d, (306, 210), "Kylian Mbappé market value", F24, TEXT)
    text(d, (306, 246), "字段：market_value · 影响页面：球员详情、球队详情", F14, MUTED)
    rr(d, (306, 310, 736, 430), fill=GREEN_SOFT, outline="#86EFAC", r=16)
    text(d, (330, 336), "来源 A：Transfermarkt", F18, GREEN)
    text(d, (330, 374), "€180.0M", F30, TEXT)
    text(d, (536, 382), "可信度 98/100", F15, GREEN)
    rr(d, (306, 462, 736, 582), fill=RED_SOFT, outline="#FCA5A5", r=16)
    text(d, (330, 488), "来源 B：Sports Daily", F18, RED)
    text(d, (330, 526), "€160.0M", F30, TEXT)
    text(d, (536, 534), "可信度 42/100", F15, RED)
    data_table(d, 790, 122, 782, 420, "来源对照", ["来源", "类型", "更新时间", "准确率", "建议"], [
        ["Transfermarkt", "数据库", "10:35", "98%", "采用"],
        ["FIFA", "官方", "09:40", "96%", "参考"],
        ["ESPN", "媒体", "09:18", "88%", "参考"],
        ["Sports Daily", "媒体", "08:54", "42%", "驳回"],
    ], [0.24, 0.16, 0.18, 0.18, 0.18])
    shadow_card(d, (790, 574, 1572, 920))
    section_title(d, 814, 604, "处理决策")
    text(d, (814, 660), "推荐采用 Transfermarkt + FIFA 作为主来源，驳回低可信媒体值。", F18, TEXT)
    button(d, 814, 720, "指定主来源", "success", 128)
    button(d, 960, 720, "请求补证", "warning", 120)
    button(d, 1096, 720, "标记观察", "ghost", 120)
    button(d, 1232, 720, "驳回候选", "danger", 120)
    rr(d, (814, 800, 1548, 858), fill=SURFACE_2, outline=BORDER, r=12)
    text(d, (834, 818), "审核备注：使用高可信数据库值，并保留媒体冲突记录供后续追踪。", F14, TEXT)
    return img


def editor_page(title, subtitle, active, main_title, visual="form"):
    img = canvas()
    d = ImageDraw.Draw(img)
    shell(d, title, subtitle, active)
    shadow_card(d, (282, 122, 618, 920))
    section_title(d, 306, 150, main_title)
    fields = ["名称", "归属赛事", "状态", "负责人", "发布状态"]
    vals = ["Argentina", "World Cup 2026", "已发布", "Alex Morgan", "审核通过"]
    for i, (k, v) in enumerate(zip(fields, vals)):
        yy = 210 + i * 78
        text(d, (306, yy), k, F13, MUTED)
        rr(d, (306, yy + 24, 588, yy + 62), fill=SURFACE_2, outline=BORDER, r=9)
        text(d, (322, yy + 34), v, F14, GREEN if "通过" in v or "发布" in v else TEXT)
    button(d, 306, 690, "保存草稿", "ghost", 112)
    button(d, 432, 690, "发布预览", "primary", 112)
    shadow_card(d, (646, 122, 1124, 920))
    section_title(d, 670, 150, "可视化编辑区")
    if visual == "field":
        rr(d, (690, 220, 1080, 760), fill="#EAF7EE", outline="#A7D9B8", r=16)
        for yy in [310, 400, 490, 580, 670]:
            line(d, 690, yy, 1080, yy, "#B7DEC2")
        d.ellipse((846, 386, 924, 464), outline="#79B58A", width=2)
        pts = [(885, 710), (760, 610), (885, 610), (1010, 610), (760, 500), (885, 500), (1010, 500), (760, 365), (885, 360), (1010, 365), (885, 260)]
        for idx, (px, py) in enumerate(pts, 1):
            d.ellipse((px - 18, py - 18, px + 18, py + 18), fill="#FFFFFF", outline=GREEN, width=2)
            text(d, (px - 6, py - 8), str(idx), F12, TEXT)
    else:
        for i, lab in enumerate(["速度", "射门", "盘带", "传球", "对抗", "防守"]):
            yy = 230 + i * 72
            text(d, (690, yy), lab, F15, TEXT)
            d.rectangle((770, yy + 5, 1040, yy + 19), fill="#E5E7EB")
            d.rectangle((770, yy + 5, 770 + int(270 * (94 - i * 8) / 100), yy + 19), fill=BLUE)
    data_table(d, 1152, 122, 420, 798, "发布检查", ["检查项", "状态"], [
        ["基础资料", "通过"],
        ["证据关联", "通过"],
        ["图片资源", "通过"],
        ["前台预览", "正常"],
        ["冲突检测", "待审核"],
        ["发布准入", "补证"],
    ], [0.62, 0.3])
    return img


def settings_page():
    img = canvas()
    d = ImageDraw.Draw(img)
    shell(d, "系统设置", "配置环境、安全、上传、缓存、限流和告警策略", "系统设置")
    cards = [
        ("环境配置", ["当前环境：production", "配置中心：enabled", "版本：v1.1.0"]),
        ("安全策略", ["CSRF：enabled", "Token TTL：2h", "服务签名：required"]),
        ("上传限制", ["图片：5MB", "快照：20MB", "允许类型：png/jpg/webp/pdf"]),
        ("告警配置", ["采集失败率 > 10%", "审核积压 > 200", "发布失败立即告警"]),
    ]
    for idx, (title, items) in enumerate(cards):
        x = 282 + (idx % 2) * 650
        y = 122 + (idx // 2) * 380
        shadow_card(d, (x, y, x + 610, y + 330))
        section_title(d, x + 24, y + 24, title)
        yy = y + 86
        for item in items:
            rr(d, (x + 24, yy, x + 568, yy + 50), fill=SURFACE_2, outline=BORDER, r=10)
            text(d, (x + 42, yy + 15), item, F15, TEXT)
            yy += 68
    button(d, 1246, 860, "保存设置", "primary", 120)
    button(d, 1382, 860, "重置", "ghost", 90)
    return img


PAGES = [
    ("01-admin-dashboard.png", dashboard_page),
    ("02-admin-review-queue.png", review_queue_page),
    ("03-admin-fact-review-detail.png", fact_review_page),
    ("04-admin-ingestion-tasks.png", lambda: table_page("采集任务", "监控外部数据来源抓取、解析和重试", "采集任务", "", "采集任务列表", ["任务名称", "来源", "类型", "周期", "成功率", "状态"], [["FIFA 球员档案同步", "FIFA", "球员", "30m", "98%", "成功"], ["Transfermarkt 身价", "TM", "身价", "2h", "92%", "成功"], ["媒体伤病监控", "News", "伤病", "15m", "74%", "部分失败"], ["赛程变更扫描", "Official", "赛程", "10m", "100%", "成功"], ["社媒事件抓取", "Social", "事件", "5m", "61%", "失败"]], "任务健康", ["成功率 91%", "失败任务 12", "平均耗时 36s", "告警 3 条"])),
    ("05-admin-ingestion-log.png", lambda: table_page("采集任务详情", "查看单个任务的运行日志、失败样本和重试记录", "采集任务", "", "运行日志", ["时间", "阶段", "结果", "traceId"], [["10:42:01", "请求来源", "成功", "tr-8a21"], ["10:42:04", "解析 HTML", "成功", "tr-8a21"], ["10:42:08", "字段映射", "警告", "tr-8a21"], ["10:27:01", "请求来源", "失败", "tr-7c92"], ["10:12:05", "字段映射", "失败", "tr-69af"]], "失败样本", ["URL-8841 字段缺失", "URL-8842 超时", "URL-8843 结构变化", "URL-8844 403"])),
    ("06-admin-conflict-list.png", lambda: table_page("冲突处理", "集中处理多来源事实冲突，防止错误发布到前台", "冲突处理", "", "冲突事实列表", ["冲突事实", "实体", "字段", "来源A", "来源B", "状态"], [["姆巴佩身价", "Player", "market_value", "€160M", "€180M", "高危"], ["巴西队名单", "Team", "squad", "26人", "25人", "补证"], ["场馆容量", "Venue", "capacity", "88966", "89000", "待处理"], ["比赛时间", "Match", "kickoff", "21:00", "20:30", "高危"]], "冲突概览", ["待处理 37", "高危 7", "影响页面 18", "平均处理 42m"])),
    ("07-admin-conflict-detail.png", conflict_detail_page),
    ("08-admin-competition-management.png", lambda: table_page("赛事管理", "配置可复用赛事、阶段结构、参赛队伍和发布状态", "内容管理", "", "赛事列表", ["赛事名称", "类型", "赛季", "主办地", "队伍", "状态"], [["2026 FIFA World Cup", "国家队", "2026", "北美", "48", "已发布"], ["UEFA Champions League", "俱乐部", "2026/27", "欧洲", "36", "待发布"], ["AFC Asian Cup", "国家队", "2027", "亚洲", "24", "草稿"]], "赛事模板", ["世界杯模板", "欧冠模板", "亚洲杯模板", "小组赛 + 淘汰赛"])),
    ("09-admin-team-editor.png", lambda: editor_page("球队编辑", "维护球队资料、阵容、阵型、证据和发布预览", "内容管理", "球队基础资料", "field")),
    ("10-admin-player-editor.png", lambda: editor_page("球员编辑", "维护球员基础资料、能力画像、标签、海报和证据", "内容管理", "球员基础资料", "bars")),
    ("11-admin-match-editor.png", lambda: editor_page("比赛编辑", "维护比赛信息、比分、事件、阵容和发布预览", "内容管理", "比赛基础资料", "field")),
    ("12-admin-evidence-library.png", lambda: table_page("证据管理", "检索、复用和排查来源证据", "证据管理", "", "证据库", ["证据ID", "来源", "类型", "关联事实", "可信度", "状态"], [["EV-000812", "FIFA", "官方", "比赛结果", "98", "通过"], ["EV-000813", "Transfermarkt", "数据库", "身价", "96", "通过"], ["EV-000814", "L'Équipe", "媒体", "伤病", "74", "补证"], ["EV-000815", "Sports Daily", "媒体", "身价", "42", "冲突"]], "证据统计", ["官方来源 284", "高可信 91%", "冲突证据 37", "快照缺失 8"])),
    ("13-admin-publication-log.png", lambda: table_page("发布管理", "追踪发布批次、变更内容、审核链路和回滚记录", "发布管理", "", "发布批次", ["批次", "赛事", "实体", "变更", "审核人", "状态"], [["PUB-0612-014", "世界杯", "球员", "18", "Alex", "已发布"], ["PUB-0612-013", "世界杯", "赛程", "8", "Sarah", "已发布"], ["PUB-0612-012", "世界杯", "球队", "11", "David", "已发布"], ["PUB-0611-089", "世界杯", "比赛", "5", "James", "回滚"]], "发布健康", ["今日发布 62", "待发布 21", "平均 8m", "回滚 3"])),
    ("14-admin-source-management.png", lambda: table_page("来源管理", "管理抓取源、可信等级、限频和异常告警", "来源管理", "", "来源列表", ["来源名称", "类型", "等级", "频率", "成功率", "状态"], [["FIFA Official", "官方", "A+", "10m", "99%", "正常"], ["Transfermarkt", "数据库", "A", "2h", "96%", "正常"], ["ESPN", "媒体", "B+", "30m", "88%", "正常"], ["Sports Daily", "媒体", "C", "30m", "61%", "警告"]], "来源配置", ["API + HTML", "限频 60 req/min", "失败告警 >10%", "签名校验 enabled"])),
    ("15-admin-rules-management.png", lambda: table_page("规则管理", "配置冲突判定、发布准入、能力模板和对比维度", "规则管理", "", "规则列表", ["规则名称", "类型", "状态", "影响范围"], [["高可信来源优先", "冲突", "正常", "全部实体"], ["单来源禁止发布", "发布", "正常", "事实发布"], ["球员身价需双源", "证据", "正常", "球员"], ["伤病状态需补证", "发布", "警告", "球员"]], "规则操作", ["测试规则", "保存草稿", "启用规则", "查看影响范围"])),
    ("16-admin-users-permissions.png", lambda: table_page("用户与权限", "管理后台账号、角色、权限矩阵和登录记录", "用户权限", "", "用户列表", ["用户", "角色", "状态", "最近登录", "操作"], [["Alex Morgan", "超级管理员", "正常", "10:44", "编辑"], ["Sarah K.", "内容审核员", "正常", "10:22", "编辑"], ["David L.", "运营管理员", "正常", "09:58", "编辑"], ["James T.", "内容审核员", "停用", "昨日", "启用"]], "权限矩阵", ["采集任务：运营", "事实审核：审核员", "规则配置：管理员", "审计日志：只读"])),
    ("17-admin-audit-log.png", lambda: table_page("审计日志", "追踪关键操作、变更前后值和 traceId", "审计日志", "", "审计记录", ["时间", "操作人", "操作", "目标实体", "操作前", "操作后"], [["10:44:12", "Alex", "发布", "PUB-0612-014", "待发布", "已发布"], ["10:38:05", "Sarah", "审核通过", "FCT-000812", "待审", "通过"], ["10:31:44", "David", "修改阵容", "TEAM-ARG", "4-4-2", "4-3-3"], ["09:55:21", "Alex", "回滚", "PUB-0611-089", "已发布", "已回滚"]], "审计筛选", ["按用户", "按实体", "按时间", "按 traceId"])),
    ("18-admin-system-settings.png", settings_page),
]


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name, fn in PAGES:
        path = OUT / name
        img = fn()
        img.save(path, quality=96)
        print(path)


if __name__ == "__main__":
    main()
