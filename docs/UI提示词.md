# 座位表 UI 改版提示词（只改样式，不动数据）

> 适用场景：对方项目只有「座位表」这一个页面，目标是让它的座位表与本项目视觉一致。
> 核心约束：**只做 UI 改版**——楼层、座位编号、行列位置、跨度、绑定人员、功能区名称等数据一律保持原样，不新增/删除/移动座位，不改数据结构，不改已有功能。
> 用法：先复制「完整版提示词」整段发给对方 AI，再把「差异修正清单」作为补充指令发出。

---

## 一、精简版提示词（快速使用）

```text
请只对现有「座位表」页面做 UI 改版，不要改动任何数据和功能：楼层、座位编号、行列位置、跨度、
绑定人员、功能区名称全部保持原样，不新增/删除/移动座位，不改数据结构，保留现有控件与交互
（楼层切换、搜索、缩放、定位开关等），只重绘样式。

风格：白色极简 + 墨黑文字 + 暗金点缀，禁止任何蓝色。
页面底色 #f7f5f0；画布底 #fbfaf7 + 等距网格线 #ece8df；描边 1px #e8e4db；圆角 16px（画布/面板）/6px（座位）；
阴影极淡 0 1px 2px rgba(23,23,23,.04)；文字三级 #171717 / #5f5b54 / #9a948a；
唯一强调色暗金 #b08d57（深 #96733f、浅底 #f3ecdf），危险色 #a6473c。

座位卡：白底 + 1px #e8e4db + 6px 圆角；编号做左上角角标 10px 弱色；姓名居中 13px 次色；
状态不靠大色块，靠编号颜色 + 极淡底：空闲白底灰编号；使用中底 #fdfaf3 描边 #e6d8bd 编号暗金；
新人虚线描边 #8f3a30 + 极浅红底 #f7ece9；维护中底 #f4f1ea 编号暗红。
墙/柱：橙色实心 #f28c28、圆角 2px。功能区（会议室/会客厅等）：135° 斜纹底。
选中：2px 暗金描边 + 柔光；搜索命中：深金描边 #96733f + 外发光。
缩略图：移到画布左上角，宽 180px，白底 1px #e8e4db 圆角 10px，视口外压暗。
工具条控件：主按钮暗金实心白字，次按钮白底描边 #d8d2c5，楼层切换用胶囊按钮（选中=金边+浅金底），
滑块/复选框等强调色改暗金。
```

---

## 二、完整版提示词（推荐，整段复制）

```text
【任务与边界】
你现在只做一件事：把现有「座位表」页面的 UI 改成下面规定的视觉。
必须遵守：
1. 不改动任何数据——楼层、座位编号、行列位置、行列跨度、绑定人员、功能区名称、柱子位置全部保持原样；
   不新增、不删除、不移动任何座位或功能区；不修改数据结构、接口字段、坐标换算逻辑。
2. 不删除、不改变现有功能与交互——楼层切换、搜索、清空、缩放、定位开关、拖拽等原有能力必须保留，
   只允许重绘它们的样式。
3. 不新增其他页面或模块，不做与座位表无关的改造。
4. 优先只改样式（CSS 变量 + 类样式）；确需调整结构时，仅限为实现「座位卡」所必需的最小改动。

【设计令牌（必须原样使用，优先写成 CSS 变量并全局生效）】
:root{
  --bg:#f7f5f0;            /* 页面底色：暖白，不是灰蓝 */
  --surface:#ffffff;
  --surface-2:#fbfaf7;     /* 画布底色 */
  --surface-3:#f4f1ea;     /* 弱底/维护中 */
  --ink:#171717;           /* 主文字（不用纯黑 #000） */
  --ink-2:#5f5b54;         /* 次文字（姓名） */
  --ink-3:#9a948a;         /* 弱文字（编号、标签） */
  --line:#e8e4db;          /* 常规描边 */
  --line-strong:#d8d2c5;   /* 按钮/悬停描边 */
  --gold:#b08d57;          /* 唯一强调色：暗金 */
  --gold-deep:#96733f;
  --gold-soft:#f3ecdf;
  --danger:#a6473c;
  --danger-soft:#f7ece9;
  --radius-lg:16px; --radius:10px; --radius-sm:8px;
  --shadow-sm:0 1px 2px rgba(23,23,23,.04);
  --font-sans:"Inter","HarmonyOS Sans SC","PingFang SC","Microsoft YaHei","Helvetica Neue",Arial,sans-serif;
}
字体栈用 --font-sans；正文 14px / 行高 1.6；文字选区底色 #e9dcc4。

【页面与画布】
- 页面底色 --bg；页面内边距 24px 28px 40px；页面内各块间距 16px。
- 画布容器：1px var(--line) 描边、圆角 16px、底色 var(--surface-2)（#fbfaf7）、阴影 --shadow-sm、溢出隐藏。
- 画布内叠加等距线条网格：间距等于单个网格尺寸，颜色 #ece8df，线宽 1px（淡，不抢内容）。
  如果现有实现是纯色底或表格线，请改为「暖白底 + 淡网格线」。

【工具条（保留现有控件，只重绘样式）】
- 标题 20px / 600 / var(--ink)。
- 楼层切换：改为胶囊按钮，最小宽 52px、高 30px、圆角 9px、白底 + 1px var(--line)；
  悬停描边 var(--line-strong)；选中态=描边 var(--gold) + 底 var(--gold-soft)，文字 13px/700 var(--ink)。
- 搜索框：宽约 190px、圆角 8px、白底、描边 var(--line)，带前缀放大镜图标；
  聚焦=描边 var(--gold) + box-shadow 0 0 0 3px rgba(176,141,87,.12)；占位色 #b7b0a3。
- 主按钮（如「搜索/新增」）：底 var(--gold)、白字、圆角 8px、字重 500、无阴影，悬停 var(--gold-deep)。
- 次按钮（如「清空/刷新」）：白底 + 描边 var(--line-strong) + 字 var(--ink-2)，
  悬停描边 var(--gold) + 字 var(--gold-deep)。
- 缩放滑块、复选框/开关等控件：强调色统一改为 var(--gold)，去掉蓝色。
- 命中提示文字：11.5px、var(--gold-deep)。

【座位卡（核心）】
基础样式：白底、1px var(--line)、圆角 6px、内边距 4px 6px、光标 grab、禁止选中文字；
悬停描边 var(--gold)；过渡 border-color / box-shadow / background .16s ease。
- 编号：做成左上角角标（top 2px、left 5px），10px / 600 / var(--ink-3)，单行省略。
- 姓名：居中显示，13px / 400 / var(--ink-2)，单行省略；没有姓名时显示状态文案并用弱色。
- 矮格（座位净高 < 30px）：只显示编号，编号回到正中并放大到 11px。
- 状态用「编号颜色 + 极淡底」表达，不加大色块、不加圆点图例：
    空闲：白底、描边 #fff 或 var(--line)，编号弱色；
    使用中：底 #fdfaf3、描边 #e6d8bd，编号 var(--gold)，姓名 var(--ink)；
    新人：虚线描边 #8f3a30、极浅红底 var(--danger-soft)，姓名 var(--ink)（不要用深红实心底，会看不清字）；
    维护中：底 var(--surface-3)、描边 #e3ded3，编号 var(--danger)，姓名 var(--ink-3)。
- 共享工位（未占用时）：虚线描边。
- 墙 / 柱：橙色实心 #f28c28、描边 #e07a1a、圆角 2px、内边距 0，编号用 rgba(80,80,80,.42) 居中。
- 功能区（会议室 / 会客厅 / 仓库等）：135° 斜纹底
  repeating-linear-gradient(135deg, #fbfaf7 0 6px, #f2eee5 6px 12px)，
  描边 #e3ded3、圆角 6px；编号弱色，名称 10.5px、字距 .06em、弱色。
- 选中态：box-shadow 0 0 0 2px var(--gold), 0 6px 16px rgba(176,141,87,.16)。
- 搜索命中：描边 var(--gold-deep) + box-shadow 0 0 0 2px rgba(176,141,87,.45), 0 4px 14px rgba(176,141,87,.22)；
  命中结果应在画布上高亮并定位到视口中央，不要用独立列表框盖住画布。
- 拖拽中：阴影 0 10px 24px rgba(23,23,23,.16)、光标 grabbing。
- 缩放把手：6×6、白描边、线条暗金。

【缩略图】
位置改到画布左上角（距上/左 12px），宽 180px，高度按内容宽高比自适应（最小 40px）；
白底、1px var(--line)、圆角 10px、阴影 --shadow-sm；
节点配色：空闲 #ffffff、使用中 #d9c19a、新人 #ece0c8、维护中 #dcc6c2、功能区 #efe9dd；
当前视口之外的区域用 rgba(247,245,240,.72) 压暗；保留原有拖动平移 / 滚轮缩放能力。

【底部统计（若页面已有统计条则按此重绘；没有可加一条纯展示的细统计条，不改动数据）】
一行 12px、var(--ink-3)；图例为 6px 圆点：空闲 #cfc8ba、使用中 var(--gold)、新人空心金边、维护中 var(--danger)；
「共 N 个座位」靠右显示，颜色 var(--ink-2)。

【右侧属性面板（仅当页面已存在该面板时按此重绘；没有就不要新增）】
宽 300px、白底、1px var(--line)、圆角 16px、内边距 18px、纵向间距 16px；
顶部小标签 11px / 字距 .12em / var(--ink-3)，标题 16px / 600，右侧状态胶囊（圆角 999px、11.5px）；
字段 label 12px / 字距 .04em / var(--ink-3)；状态切换用胶囊 chip（5px 10px、圆角 999px、12px，
选中=描边 var(--gold) + 底 var(--gold-soft)）；元信息区上方 1px 虚线分隔；删除按钮为描边危险按钮。

【禁止清单】
- 禁止任何蓝色（主色、按钮、链接、选中、滑块、复选框、边框高亮）。
- 禁止灰蓝色画布或页面底（如 #eef1f6、#f0f2f5），必须是 #fbfaf7 / #f7f5f0。
- 禁止把座位做成带粗边框的表格单元格、禁止表格竖线与重阴影。
- 禁止高饱和大色块、渐变背景、彩色卡片底、玻璃拟态、emoji 图标。
- 禁止纯黑 #000 与纯灰 #999；禁止用大色块区分状态。
- 禁止删除或改变现有数据与功能来「配合」改版。

【验收清单】
1. 页面与画布没有任何蓝色；唯一强调色是暗金。
2. 画布是暖白底 + 淡网格线，不是灰蓝纯色底。
3. 座位卡：白底细描边、6px 圆角、编号左上角角标、姓名居中；五态样式正确。
4. 柱/墙为橙色实心；功能区为斜纹底。
5. 选中与搜索命中有金色描边与发光。
6. 缩略图在左上角、白底细描边、视口外压暗。
7. 工具条控件全部重绘为暗金体系，功能与数据完全未变。
8. 改版前后座位数量、编号、位置、人员绑定完全一致。
```

---

## 三、可直接粘贴的 CSS（给对方的代码片段）

```css
:root {
    --bg: #f7f5f0;
    --surface: #ffffff;
    --surface-2: #fbfaf7;
    --surface-3: #f4f1ea;
    --ink: #171717;
    --ink-2: #5f5b54;
    --ink-3: #9a948a;
    --line: #e8e4db;
    --line-strong: #d8d2c5;
    --gold: #b08d57;
    --gold-deep: #96733f;
    --gold-soft: #f3ecdf;
    --danger: #a6473c;
    --danger-soft: #f7ece9;
    --radius-lg: 16px;
    --radius: 10px;
    --radius-sm: 8px;
    --shadow-sm: 0 1px 2px rgba(23, 23, 23, 0.04);
    --font-sans: "Inter", "HarmonyOS Sans SC", "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
}

body { background: var(--bg); color: var(--ink); font-family: var(--font-sans); font-size: 14px; line-height: 1.6; }

/* 画布 */
.seat-canvas {
    position: relative;
    border: 1px solid var(--line);
    border-radius: var(--radius-lg);
    background: var(--surface-2);      /* #fbfaf7 */
    box-shadow: var(--shadow-sm);
    overflow: hidden;
}
/* 网格线：间距按单格尺寸，线条颜色 #ece8df */

/* 座位卡 */
.seat-tile {
    position: relative;
    background: #fff;
    border: 1px solid var(--line);
    border-radius: 6px;
    padding: 4px 6px;
    cursor: grab;
    user-select: none;
    transition: border-color .16s ease, box-shadow .16s ease, background .16s ease;
}
.seat-tile:hover { border-color: var(--gold); }
.seat-tile .seat-code { position: absolute; top: 2px; left: 5px; font-size: 10px; font-weight: 600; color: var(--ink-3); }
.seat-tile .seat-owner { display: block; text-align: center; font-size: 13px; color: var(--ink-2); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.seat-tile.occupied { background: #fdfaf3; border-color: #e6d8bd; }
.seat-tile.occupied .seat-code { color: var(--gold); }
.seat-tile.occupied .seat-owner { color: var(--ink); }

.seat-tile.reserved { border-style: dashed; border-color: #8f3a30; background: var(--danger-soft); }
.seat-tile.reserved .seat-owner { color: var(--ink); }

.seat-tile.maintenance { background: var(--surface-3); border-color: #e3ded3; }
.seat-tile.maintenance .seat-code { color: var(--danger); }
.seat-tile.maintenance .seat-owner { color: var(--ink-3); }

.seat-tile.is-wall { background: #f28c28; border-color: #e07a1a; border-radius: 2px; padding: 0; }
.seat-tile.is-wall .seat-code { position: static; color: rgba(80, 80, 80, .42); font-size: 12px; text-align: center; }

.seat-tile.is-zone, .area-tile {
    background: repeating-linear-gradient(135deg, #fbfaf7 0 6px, #f2eee5 6px 12px);
    border: 1px solid #e3ded3;
    border-radius: 6px;
}
.seat-tile.is-zone .seat-owner { font-size: 10.5px; letter-spacing: .06em; color: var(--ink-3); }

.seat-tile.selected { box-shadow: 0 0 0 2px var(--gold), 0 6px 16px rgba(176, 141, 87, .16); }
.seat-tile.is-hit { border-color: var(--gold-deep); box-shadow: 0 0 0 2px rgba(176, 141, 87, .45), 0 4px 14px rgba(176, 141, 87, .22); }
.seat-tile.dragging { cursor: grabbing; box-shadow: 0 10px 24px rgba(23, 23, 23, .16); }

/* 缩略图 */
.seat-minimap {
    position: absolute; top: 12px; left: 12px; z-index: 6;
    width: 180px; background: #fff;
    border: 1px solid var(--line); border-radius: 10px;
    box-shadow: var(--shadow-sm); overflow: hidden; cursor: grab;
}

/* 工具条按钮 */
.btn-primary { background: var(--gold); border-color: var(--gold); color: #fff; border-radius: 8px; font-weight: 500; }
.btn-primary:hover { background: var(--gold-deep); border-color: var(--gold-deep); }
.btn-default { background: #fff; border-color: var(--line-strong); color: var(--ink-2); border-radius: 8px; }
.btn-default:hover { border-color: var(--gold); color: var(--gold-deep); }
.floor-chip { min-width: 52px; height: 30px; padding: 0 12px; border: 1px solid var(--line); border-radius: 9px; background: #fff; }
.floor-chip.active { border-color: var(--gold); background: var(--gold-soft); }
```

---

## 四、差异修正清单（对照对方截图，作为补充指令）

| # | 对方现状 | 目标效果 | 修正指令 |
| - | -------- | -------- | -------- |
| 1 | 画布灰蓝纯色底 | 暖白 #fbfaf7 + 淡网格线 #ece8df | 换底色并叠加等距线条网格 |
| 2 | 「搜索」为蓝色主按钮 | 暗金 #b08d57 实心白字 | 主按钮改暗金，全页去蓝 |
| 3 | 楼层切换是普通按钮 | 胶囊按钮，选中=金边 + 浅金底 #f3ecdf | 按 `.floor-chip` 样式重绘 |
| 4 | 座位是带边框的表格单元格 | 白底细描边 + 6px 圆角卡片，编号角标 10px、姓名居中 13px | 按座位卡规范重绘 |
| 5 | 柱为米黄色块 | 墙/柱橙色实心 #f28c28、圆角 2px | 改橙色实心 |
| 6 | 「会客厅」等区域是普通白框 | 135° 斜纹底功能区 | 改斜纹底 + 10.5px 字距标签 |
| 7 | 缩略图在右下角、橙色边框 | 左上角、宽 180px、白底 1px #e8e4db、圆角 10px、视口外压暗 | 调整位置与样式，节点用状态色 |
| 8 | 无选中 / 命中视觉 | 选中 2px 金描边 + 柔光；命中深金描边 + 外发光 | 补齐两种状态样式 |
| 9 | 缩放滑块、定位复选框为默认蓝色 | 强调色统一暗金 | 只改配色，保留功能 |
| 10 | 页面整体是组件库默认观感 | 统一令牌：16/10/8 圆角、极淡阴影、三级文字 | 全量替换为本文 CSS 变量 |

---

## 五、使用建议

1. 先发「完整版提示词」，让对方先把 CSS 变量全局生效，再逐块改画布、座位卡、缩略图、工具条。
2. 再发「差异修正清单」，对照截图逐条核对。
3. 明确要求对方改完后**自检数据未变**：座位数量、编号、位置、绑定人员与改版前一致。
4. 验收重点看三处：**有没有蓝色、画布是否为暖白 + 淡网格、座位卡是否用描边 + 编号颜色表达状态**。
5. 若对方使用组件库（Element Plus / Ant Design Vue），需要它把主题变量（主色、圆角、边框色）一并覆盖，避免默认蓝色残留。

---

## 六、6 楼行高与防重叠补充指令（改版后追加发送）

> 现象：改版后 6 楼座位卡太矮，左上角编号与居中姓名互相压住（编号 10px + 姓名 13px 放不进当前行高）。
> 目标：**只调 6 楼的单格高度**，让编号与姓名不再重叠；行高变大后所有行**自动向下平移**，任何格子都不重合。

### 6.1 一句话版

```text
6 楼座位行高太小，编号和姓名重叠了。请把 6 楼的单格高度调大到「座位净高 ≥ 40px（建议 44px）」，
并且所有行的纵向位置必须由「行号 × 新单格高度」统一换算，让下面的行自动向下平移，
严禁出现「行高变大但 y 坐标不变」导致格子重合。数据（编号、行列、跨度、绑定人员、功能区）一律不动。
```

### 6.2 完整版指令（整段复制）

```text
【问题】
6 楼座位表改版后，座位卡太矮：左上角编号（10px）与居中姓名（13px）互相压住，
看起来像「C03许丹」「B07彭天」这样编号和名字叠在一起。需要修复。

【目标】
1. 调大 6 楼的单格高度（cellH），保证每个座位卡的净高 ≥ 40px（建议 44px，更宽松）。
   净高 = rowSpan × cellH - inset × 2；inset 保持 2px（上下各留 2px，相邻两行之间自然留 4px 间隙）。
2. 行高变大后，所有行必须自动向下平移，任意两个座位 / 柱子 / 功能区不得重合。
3. 数据完全不动：座位编号、rowIndex / colIndex、rowSpan / colSpan、绑定人员、功能区名称全部保持原样；
   不新增、不删除、不移动任何座位。

【位置换算规则（关键，必须按此实现）】
所有纵向位置一律由「行号 × 新单格高度」换算，不要在旧像素坐标上打补丁：
    y      = rowIndex × cellH + inset
    height = rowSpan × cellH - inset × 2
    x      = colIndex × cellW + inset
    width  = colSpan × cellW - inset × 2
- 如果现有数据只存了像素 y、没有行号：先用 rowIndex = Math.round((oldY - inset) / oldCellH) 反推行号，
  再按上面的公式用新 cellH 重新计算 y；不要用 y += (newCellH - oldCellH) 这种增量累加，容易漂移。
- 柱子 / 墙 / 功能区必须用同一套 cellH 换算，否则会与座位错位。
- 画布网格线的间距同步改为新的 cellH，缩略图与 fitView 重新自适应。
- 改完后必须重新执行一次 fitView（缩放上限可给到 2 倍），保证整层仍能完整显示。

【座位卡内部排布（配合变高后的行高）】
- 编号：左上角角标（top 2px、left 5px），10px / 600 / #9a948a，绝对定位，不参与居中。
- 姓名：在编号下方的剩余空间里水平垂直居中，13px / 400 / #5f5b54，单行超出用省略号，
  不要换行、不要缩小字号来「挤进去」。
- 编号与姓名之间的间距按净高自适应：gap = round(min(14, max(2, (净高 - 24) / 2.5)))。
- 兜底规则：净高 < 30px 的矮格只显示编号（编号回到正中、放大到 11px），不显示姓名；
  净高 ≥ 30px 才显示「编号 + 姓名」。行高调大后 6 楼应全部走「编号 + 姓名」这一档。

【禁止】
- 禁止靠缩小字号、裁掉姓名、把姓名改成两行来「解决」重叠——只能调行高。
- 禁止只改某几行的高度、其余行保持原 y 坐标。
- 禁止逐个手动调整 y 坐标；必须统一由 rowIndex × cellH 换算。
- 禁止改动数据、增删座位、改变行列顺序。

【验收清单】
1. 任意座位卡内，编号与姓名不重叠、不被裁切。
2. 任意两个座位 / 柱子 / 功能区的包围盒不重合，相邻行之间保留约 4px 间隙。
3. 座位数量、编号、行列顺序、绑定人员、功能区名称与改版前完全一致。
4. 网格线与座位对齐；缩略图、fitView 正常，整层完整可见。
5. 其他楼层（2 楼等）不受影响，仍按各自 cellH 渲染。
```

### 6.3 可粘贴的代码片段

```javascript
// 6 楼：只调单格高度，其余不动
const SIX_F_CELL_H = 48;   // 原值更小，按需调整；inset=2 时座位净高 = 48 - 4 = 44px
const INSET = 2;

// 位置与尺寸统一由行列换算（不要在旧像素上累加增量）
const cellToPosition = (floor, row, col) => ({
    x: col * floor.cell.w + INSET,
    y: row * SIX_F_CELL_H + INSET
});
const seatStyle = (rowSpan, colSpan, floor) => ({
    width: `${colSpan * floor.cell.w - INSET * 2}px`,
    height: `${rowSpan * SIX_F_CELL_H - INSET * 2}px`
});

// 只有像素坐标、没有行号时：先反推行号，再用新行高重算
const rowIndex = Math.round((oldY - INSET) / oldCellH);
const newY = rowIndex * SIX_F_CELL_H + INSET;

// 净高与编号/姓名间距
const tileHeight = rowSpan * SIX_F_CELL_H - INSET * 2;
const compact = tileHeight < 30;                                  // 矮格只显示编号
const ownerGap = Math.round(Math.min(14, Math.max(2, (tileHeight - 24) / 2.5)));
```

```css
/* 座位卡内部：编号角标 + 姓名居中，不再互相压住 */
.seat-tile {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 4px 6px;
}
.seat-tile .seat-code {
    position: absolute;
    top: 2px;
    left: 5px;
    font-size: 10px;
    font-weight: 600;
    line-height: 1.2;
    color: var(--ink-3);
}
.seat-tile .seat-foot {
    width: 100%;
    margin-top: var(--owner-gap, 6px);   /* 由 JS 按净高注入 */
    display: flex;
    justify-content: center;
}
.seat-tile .seat-owner {
    font-size: 13px;
    line-height: 1.2;
    color: var(--ink-2);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
/* 矮格兜底：只显示编号 */
.seat-tile.compact .seat-code { position: static; font-size: 11px; }
.seat-tile.compact .seat-foot { display: none; }
```

### 6.4 补充说明（发给对方时的口头解释）

- 为什么会重叠：编号 10px + 姓名 13px + 上下内边距 4px，最少需要约 40px 净高；
  低于这个值，角标和居中文字必然互相压住。所以只能把行高加大，不能靠缩字号。
- 为什么会重合：如果行高变大但 y 坐标还是按旧行高算出来的，下一行不会下移，格子就会叠在一起。
  正确做法是让 y 永远等于「行号 × 新行高」，这样行高一改，下面所有行自动跟着下移，天然不会重合。
- 为什么不建议手动补偏移：手动给每个座位加偏移量，座位一多就容易漏、容易漂；
  统一由行列换算，改一次行高，全层自动对齐，柱子、功能区、网格线、缩略图也一起对齐。
