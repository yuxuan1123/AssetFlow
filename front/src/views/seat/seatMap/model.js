/**
 * 座位表数据模型
 *
 * floor：一张图 = 一个楼层，floor.grid 是网格行列数，floor.cell 是单个网格的像素尺寸
 * seat：座位直接落在网格上，用 row / col / rowSpan / colSpan 描述尺寸，
 *       不存像素坐标，画布位置由行列 × 网格尺寸换算
 * area：楼层里的房间 / 功能区（仓库、会议室…），同样用行列 + span 表达
 *
 * 数据来自后端 /zyh/seatMap/list，座位属性（编号、类型、状态、绑定人员）与画布互不影响。
 */

// 原始表格的视觉格子尺寸：2F 会在此基础上把行 / 列再细分，单格像素相应变小
const BASE_CELL_W = 56;
const BASE_CELL_H = 22;

// 画布网格线间距（按原始格子画，细分后的网格只是更细的控制底座）
export const GRID_LINE_GAP = [BASE_CELL_W, BASE_CELL_H];

const SEAT_INSET = 2; // 座位在所占网格内的内缩上限，细分网格会自动缩小

export const SEAT_STATUS = {
    free: { label: '空闲' },
    occupied: { label: '使用中' },
    reserved: { label: '新人' },
    maintenance: { label: '维护中' }
};

export const SEAT_TYPE = {
    standard: '标准工位',
    shared: '共享工位',
    meeting: '会议位',
    wall: '墙',
    zone: '功能区'
};

// 功能区：不是真实工位，用名称代替绑定人员，画布上按会议室/洽谈室样式展示
export const isZoneSeat = (seat) => !!seat && seat.type === 'zone';

// 后端楼层数据 → 画布模型
export const buildFloors = (rows = []) =>
    rows.map((row) => ({
        id: row.id,
        name: row.name,
        title: row.title,
        grid: { rows: row.gridRows, cols: row.gridCols },
        cell: { w: row.cellW, h: row.cellH },
        inset: row.inset,
        areas: (row.areas || []).map((area) => ({
            id: area.id,
            label: area.label,
            row: area.rowIndex,
            col: area.colIndex,
            rowSpan: area.rowSpan,
            colSpan: area.colSpan
        })),
        seats: (row.seats || []).map((seat) => ({
            id: seat.id,
            code: seat.code,
            row: seat.rowIndex,
            col: seat.colIndex,
            rowSpan: seat.rowSpan,
            colSpan: seat.colSpan,
            status: seat.status || 'free',
            occupant: seat.occupant || '',
            type: seat.seatType || 'standard'
        }))
    }));

/**
 * 显示用姓名：中英混排只保留中文
 * "KHANTIDA PAENGSRI（潘雨奇）" → "潘雨奇"
 * "张三（ZHANG SAN）" → "张三"
 * 纯英文名（无中文）原样返回，避免显示为空
 */
export const displayName = (name) => {
    if (!name) {
        return '';
    }
    const text = String(name).trim();
    const pickChinese = (str) => (String(str).match(/[\u4e00-\u9fa5]/g) || []).join('');
    // 优先取括号内的中文（英文名（中文名）是常见写法）
    const bracket = /[（(]\s*([^）)]*?)\s*[）)]/.exec(text);
    const fromBracket = bracket ? pickChinese(bracket[1]) : '';
    if (fromBracket) {
        return fromBracket;
    }
    return pickChinese(text) || text;
};

export const getSeats = (floor) => floor.seats;

export const countSeats = (floor) => {
    const counter = { total: 0, free: 0, occupied: 0, reserved: 0, maintenance: 0 };
    floor.seats.forEach((item) => {
        counter.total += 1;
        counter[item.status] = (counter[item.status] || 0) + 1;
    });
    return counter;
};

// 两个矩形区域是否重叠
const overlaps = (item, row, col, rowSpan, colSpan) =>
    row < item.row + item.rowSpan &&
    row + rowSpan > item.row &&
    col < item.col + item.colSpan &&
    col + colSpan > item.col;

// 目标区域是否已有其他座位
export const seatAt = (floor, row, col, rowSpan, colSpan, exceptId) =>
    floor.seats.find((item) => item.id !== exceptId && overlaps(item, row, col, rowSpan, colSpan)) || null;

// 目标区域是否落在房间 / 功能区里
export const areaAt = (floor, row, col, rowSpan, colSpan) =>
    floor.areas.find((item) => overlaps(item, row, col, rowSpan, colSpan)) || null;

// 行列 → 画布像素；所有节点位置都由这里换算，模型里不存像素
export const cellToPosition = (floor, row, col) => ({
    x: col * floor.cell.w + floor.inset,
    y: row * floor.cell.h + floor.inset
});

// 座位尺寸（像素）由 span × 网格单元换算
export const seatStyle = (floor, rowSpan, colSpan) => ({
    width: `${colSpan * floor.cell.w - floor.inset * 2}px`,
    height: `${rowSpan * floor.cell.h - floor.inset * 2}px`
});

// 画布像素 → 行列，并按座位尺寸限制在网格范围内
export const positionToCell = (floor, x, y, rowSpan = 1, colSpan = 1) => ({
    row: Math.min(floor.grid.rows - rowSpan, Math.max(0, Math.round((y - floor.inset) / floor.cell.h))),
    col: Math.min(floor.grid.cols - colSpan, Math.max(0, Math.round((x - floor.inset) / floor.cell.w)))
});

// 新增座位时生成不冲突的编号，如 N01
export const nextSeatCode = (floor, letter = 'N') => {
    let max = 0;
    floor.seats.forEach((item) => {
        const matched = new RegExp(`^${letter}(\\d+)$`).exec(item.code);
        if (matched) {
            max = Math.max(max, Number(matched[1]));
        }
    });
    return `${letter}${String(max + 1).padStart(2, '0')}`;
};

// 找到第一个空闲的格位（不与座位、房间重叠），宽度按 colSpan 列算
export const firstFreeCell = (floor, colSpan = 1) => {
    for (let row = 0; row < floor.grid.rows; row += 1) {
        for (let col = 0; col + colSpan <= floor.grid.cols; col += 1) {
            if (!seatAt(floor, row, col, 1, colSpan) && !areaAt(floor, row, col, 1, colSpan)) {
                return { row, col };
            }
        }
    }
    return null;
};

// 该楼层的基准座位列跨度：取现有座位里出现最多的 colSpan（2F 是 1，6F 是 3）
export const baseColSpan = (floor) => {
    const counts = {};
    floor.seats.forEach((item) => {
        counts[item.colSpan] = (counts[item.colSpan] || 0) + 1;
    });
    const best = Object.keys(counts).sort((a, b) => counts[b] - counts[a])[0];
    return best ? Number(best) : 1;
};

export const buildSeatNode = (floor, seat, selected = false, readonly = false) => ({
    id: seat.id,
    type: 'seat',
    position: cellToPosition(floor, seat.row, seat.col),
    style: seatStyle(floor, seat.rowSpan, seat.colSpan),
    data: { seat },
    draggable: !readonly,
    connectable: false,
    selectable: true,
    selected
});

/**
 * 楼层 → Vue Flow 节点
 * 房间 / 功能区在下层，座位在上层；座位是平级节点，拖动后按行列重新吸附
 * readonly=true 时座位节点不可拖动（只读查看模式）
 */
export const floorToNodes = (floor, readonly = false) => {
    const nodes = [];

    floor.areas.forEach((area) => {
        nodes.push({
            id: area.id,
            type: 'area',
            position: { x: area.col * floor.cell.w, y: area.row * floor.cell.h },
            style: {
                width: `${area.colSpan * floor.cell.w}px`,
                height: `${area.rowSpan * floor.cell.h}px`
            },
            data: { area },
            draggable: false,
            connectable: false,
            selectable: false
        });
    });

    floor.seats.forEach((seat) => {
        nodes.push(buildSeatNode(floor, seat, false, readonly));
    });

    return nodes;
};
