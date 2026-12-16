<template>
<div class="seat-page">
    <div class="seat-head">
        <h2 class="seat-heading">座位表</h2>
        <span v-if="readonly" class="readonly-badge">仅查看</span>
        <div class="head-tools">
            <div class="floor-switch">
                <button
                    v-for="item in floorsMeta"
                    :key="item.id"
                    type="button"
                    class="floor-chip"
                    :class="{ active: item.id === activeFloorId }"
                    :title="`${item.name} ${item.title} · ${item.count} 座`"
                    @click="switchFloor(item.id)"
                >
                    <span class="floor-id">{{ item.name }}</span>
                </button>
            </div>
            <Input
                v-model="searchText"
                class="seat-search"
                size="small"
                placeholder="搜索编号 / 人名 / 功能区"
                clearable
                @on-enter="focusFirstHit"
            >
                <template #prefix>
                    <Icon type="ios-search" />
                </template>
            </Input>
            <span v-if="searchText" class="search-hint">{{ hitSeats.length ? `命中 ${hitSeats.length}` : '无匹配' }}</span>
            <Button v-if="!readonly" size="small" type="primary" :disabled="!activeFloor" @click="addSeat">新增座位</Button>
            <Button size="small" class="reset-btn" @click="loadFloors">刷新</Button>
        </div>
    </div>

    <div class="seat-body">
        <section class="seat-canvas">
            <VueFlow
                v-if="activeFloor"
                :id="flowId"
                v-model:nodes="nodes"
                v-model:edges="edges"
                :node-types="nodeTypes"
                :min-zoom="0.12"
                :max-zoom="2"
                :default-viewport="{ zoom: 0.8 }"
                :delete-key-code="null"
                :zoom-on-double-click="false"
                :edges-updatable="false"
                :nodes-draggable="!readonly"
                class="seat-flow"
                @node-click="onNodeClick"
                @pane-click="onPaneClick"
                @node-drag-stop="onNodeDragStop"
            >
                <Background variant="lines" :gap="GRID_LINE_GAP" :line-width="1" color="#ece8df" />
                <Controls position="bottom-left" :show-interactive="false" />
            </VueFlow>

            <SeatMiniMap
                v-if="activeFloor"
                :nodes="nodes"
                :viewport="viewport"
                :dimensions="dimensions"
                :color="miniMapColor"
                @move="onMiniMove"
            />

            <div v-if="!activeFloor" class="canvas-empty">
                {{ loading ? '正在加载座位表…' : '暂无楼层数据' }}
            </div>
        </section>

        <aside v-if="selectedSeat" class="seat-side">
                <div class="side-head">
                    <div>
                        <div class="side-kicker">{{ selectedSeat.type === 'zone' ? '功能区属性' : '座位属性' }} · {{ activeFloor.name }}</div>
                        <div class="side-title">{{ selectedSeat.code }}</div>
                    </div>
                    <span v-if="selectedSeat.type === 'zone'" class="status-pill zone">功能区</span>
                    <span v-else class="status-pill" :class="selectedSeat.status">{{ statusLabel(selectedSeat.status) }}</span>
                </div>

                <template v-if="readonly">
                    <div class="side-meta readonly-meta">
                        <div class="meta-row"><span>座位编号</span><b>{{ selectedSeat.code }}</b></div>
                        <div class="meta-row"><span>座位类型</span><b>{{ typeLabel(selectedSeat.type) }}</b></div>
                        <template v-if="selectedSeat.type === 'zone'">
                            <div class="meta-row"><span>功能区名称</span><b>{{ selectedSeat.occupant || '未命名' }}</b></div>
                        </template>
                        <template v-else>
                            <div class="meta-row"><span>状态</span><b>{{ statusLabel(selectedSeat.status) || '—' }}</b></div>
                            <div class="meta-row"><span>绑定人员</span><b>{{ selectedSeat.occupant || '未绑定' }}</b></div>
                        </template>
                        <div class="meta-row"><span>网格位置</span><b>第 {{ selectedSeat.row + 1 }} 行 · 第 {{ selectedSeat.col + 1 }} 列</b></div>
                        <div class="meta-row"><span>网格尺寸</span><b>rowSpan {{ selectedSeat.rowSpan }} × colSpan {{ selectedSeat.colSpan }}</b></div>
                        <div class="meta-row"><span>占用格子</span><b>{{ selectedSeat.rowSpan * selectedSeat.colSpan }} 格</b></div>
                    </div>

                    <div class="side-note">
                        <div class="note-title">只读模式</div>
                        <p>本页面仅支持查看与搜索座位，不能修改座位属性或位置。如需调整请前往「座位表 → 楼层座位」。</p>
                    </div>
                </template>

                <template v-else>
                <div class="field">
                    <label>座位编号</label>
                    <Input v-model="selectedSeat.code" size="small" placeholder="如 A01" @on-blur="persistSeat(selectedSeat)" />
                </div>

                <div class="field">
                    <label>网格尺寸 rowSpan / colSpan</label>
                    <div class="size-row">
                        <InputNumber
                            v-model="rowSpanModel"
                            :key="`row-${sizeKey}`"
                            size="small"
                            :min="1"
                            :max="activeFloor.grid.rows - selectedSeat.row"
                        />
                        <span class="size-unit">行</span>
                        <InputNumber
                            v-model="colSpanModel"
                            :key="`col-${sizeKey}`"
                            size="small"
                            :min="1"
                            :max="activeFloor.grid.cols - selectedSeat.col"
                        />
                        <span class="size-unit">列</span>
                    </div>
                </div>

                <div class="field">
                    <label>座位类型</label>
                    <Select v-model="selectedSeat.type" size="small" @on-change="persistSeat(selectedSeat)">
                        <Option v-for="(label, key) in SEAT_TYPE" :key="key" :value="key">{{ label }}</Option>
                    </Select>
                </div>

                <div v-if="selectedSeat.type !== 'zone'" class="field">
                    <label>状态</label>
                    <div class="status-picker">
                        <button
                            v-for="(item, key) in SEAT_STATUS"
                            :key="key"
                            type="button"
                            class="status-chip"
                            :class="[key, { active: selectedSeat.status === key }]"
                            @click="changeStatus(key)"
                        >
                            <i class="dot"></i>{{ item.label }}
                        </button>
                    </div>
                </div>

                <div class="field">
                    <label>{{ selectedSeat.type === 'zone' ? '功能区名称' : '绑定人员' }}</label>
                    <div class="owner-row">
                        <Input
                            v-model="selectedSeat.occupant"
                            size="small"
                            :placeholder="selectedSeat.type === 'zone' ? '如 会议室 / 洽谈室' : '未绑定'"
                            @on-blur="persistSeat(selectedSeat)"
                        />
                        <Button size="small" @click="clearOwner">清空</Button>
                    </div>
                </div>

                <div class="side-meta">
                    <div class="meta-row"><span>网格位置</span><b>第 {{ selectedSeat.row + 1 }} 行 · 第 {{ selectedSeat.col + 1 }} 列</b></div>
                    <div class="meta-row"><span>网格尺寸</span><b>rowSpan {{ selectedSeat.rowSpan }} × colSpan {{ selectedSeat.colSpan }}</b></div>
                    <div class="meta-row"><span>占用格子</span><b>{{ selectedSeat.rowSpan * selectedSeat.colSpan }} 格</b></div>
                    <div class="meta-row"><span>画布坐标</span><b>不存储，由行列换算</b></div>
                </div>

                <Button size="small" type="error" ghost long @click="removeSeat">删除座位</Button>

                <div class="side-note">
                    <div class="note-title">数据模型</div>
                    <p>floor → grid → seat。每个座位自带 rowSpan / colSpan，尺寸可以不一致；拖动后写回行列并吸附网格，不存像素坐标。</p>
                </div>
                </template>
        </aside>
    </div>

    <div class="seat-stats">
        <span class="stat-item"><i class="legend-dot free"></i>空闲 {{ stats.free }}</span>
        <span class="stat-item"><i class="legend-dot occupied"></i>使用中 {{ stats.occupied }}</span>
        <span class="stat-item"><i class="legend-dot reserved"></i>新人 {{ stats.reserved }}</span>
        <span class="stat-item"><i class="legend-dot maintenance"></i>维护中 {{ stats.maintenance }}</span>
        <span class="stat-total">共 {{ stats.total }} 个座位</span>
    </div>
</div>
</template>

<script setup>
import { computed, markRaw, nextTick, onMounted, provide, reactive, ref } from 'vue';
import { Message, Modal } from 'view-ui-plus';
import { VueFlow, useVueFlow } from '@vue-flow/core';
import { Background } from '@vue-flow/background';
import { Controls } from '@vue-flow/controls';
import '@vue-flow/core/dist/style.css';
import '@vue-flow/core/dist/theme-default.css';
import '@vue-flow/controls/dist/style.css';
import SeatNode from './SeatNode.vue';
import AreaNode from './AreaNode.vue';
import SeatMiniMap from './SeatMiniMap.vue';
import { addSeatInfo, delSeatInfo, getSeatMap, updateSeatFloor, updateSeatInfo } from '@/api/index';
import {
    GRID_LINE_GAP,
    SEAT_STATUS,
    SEAT_TYPE,
    areaAt,
    baseColSpan,
    buildFloors,
    cellToPosition,
    countSeats,
    displayName,
    firstFreeCell,
    floorToNodes,
    getSeats,
    nextSeatCode,
    positionToCell,
    seatAt,
    seatStyle
} from './model';

const props = defineProps({
    // 只读模式：仅可查看 / 搜索 / 切换楼层，禁止拖动、缩放、新增、编辑、删除
    readonly: { type: Boolean, default: false }
});

const flowId = props.readonly ? 'seat-map-view' : 'seat-map';
const nodeTypes = markRaw({ seat: SeatNode, area: AreaNode });

const floors = reactive([]);
const activeFloorId = ref('');
const activeFloor = computed(() => floors.find((item) => item.id === activeFloorId.value) || null);

const nodes = ref([]);
const edges = ref([]);
const selectedNodeId = ref(null);
const loading = ref(true);

const { fitView, setCenter, updateNode, viewport, dimensions } = useVueFlow({ id: flowId });

// 楼层内容宽高比差异很大（2F 70 列 × 294 行，6F 13 列 × 14 行），
// 上限给到 2 倍，6F 这类小图才能放大填满画布，否则只占三分之一高度
const fitCurrentFloor = () => {
    nextTick(() => fitView({ padding: 0.06, maxZoom: 2 }));
};

// 从后端拉取楼层 / 区域 / 座位
const loadFloors = async () => {
    loading.value = true;
    const res = await getSeatMap();
    floors.splice(0, floors.length, ...buildFloors((res && res.result) || []));
    activeFloorId.value = floors.length ? floors[0].id : '';
    selectedNodeId.value = null;
    nodes.value = activeFloor.value ? floorToNodes(activeFloor.value, props.readonly) : [];
    loading.value = false;
    fitCurrentFloor();
};

onMounted(loadFloors);

const selectedNode = computed(() => nodes.value.find((item) => item.id === selectedNodeId.value) || null);
const selectedSeat = computed(() => (selectedNode.value && selectedNode.value.data.seat) || null);

const floorsMeta = computed(() =>
    floors.map((floor) => ({
        id: floor.id,
        name: floor.name,
        title: floor.title,
        count: getSeats(floor).length
    }))
);

const stats = computed(() =>
    activeFloor.value ? countSeats(activeFloor.value) : { total: 0, free: 0, occupied: 0, reserved: 0, maintenance: 0 }
);

const statusLabel = (status) => (SEAT_STATUS[status] || {}).label || '';
const typeLabel = (type) => SEAT_TYPE[type] || type || '';

// ---------- 搜索：按编号或人名过滤，命中的座位在画布上高亮 ----------
const searchText = ref('');
const normalize = (value) => String(value || '').toLowerCase().replace(/\s+/g, '');

const hitSeats = computed(() => {
    const key = normalize(searchText.value);
    if (!key || !activeFloor.value) {
        return [];
    }
    return activeFloor.value.seats.filter((seat) => {
        const owner = seat.occupant || '';
        return (
            normalize(seat.code).includes(key) ||
            normalize(owner).includes(key) ||
            normalize(displayName(owner)).includes(key)
        );
    });
});

// 回车跳到第一个命中项并居中，避免命中项在视口外看不到
const focusFirstHit = () => {
    const hit = hitSeats.value[0];
    const floor = activeFloor.value;
    if (!hit || !floor) {
        return;
    }
    setCenter(
        (hit.col + hit.colSpan / 2) * floor.cell.w,
        (hit.row + hit.rowSpan / 2) * floor.cell.h,
        { zoom: 1.2, duration: 320 }
    );
    selectedNodeId.value = hit.id;
};

const switchFloor = (id) => {
    if (id === activeFloorId.value) {
        return;
    }
    activeFloorId.value = id;
    selectedNodeId.value = null;
    nodes.value = floorToNodes(activeFloor.value, props.readonly);
    fitCurrentFloor();
};

// 换座位 / 改属性后写回数据库，失败要明确提示，避免看起来保存了其实没落库
const persistSeat = async (seat) => {
    if (props.readonly || !seat || !activeFloor.value) {
        return;
    }
    const res = await updateSeatInfo({
        id: seat.id,
        floorId: activeFloor.value.id,
        code: seat.code,
        rowIndex: seat.row,
        colIndex: seat.col,
        rowSpan: seat.rowSpan,
        colSpan: seat.colSpan,
        seatType: seat.type,
        status: seat.status,
        occupant: seat.occupant || ''
    });
    if (!res || res.code !== 200) {
        Message.error(`座位 ${seat.code} 保存失败，请刷新后重试`);
    }
};

const changeStatus = (status) => {
    if (props.readonly || !selectedSeat.value) {
        return;
    }
    selectedSeat.value.status = status;
    persistSeat(selectedSeat.value);
};

const clearOwner = () => {
    if (props.readonly || !selectedSeat.value) {
        return;
    }
    selectedSeat.value.occupant = '';
    // 功能区名称清空不改变状态；普通座位清空人员后回到空闲
    if (selectedSeat.value.type !== 'zone') {
        selectedSeat.value.status = 'free';
    }
    persistSeat(selectedSeat.value);
};

// 把节点吸附到某个网格
const moveSeatNode = (seatId, row, col) => {
    updateNode(seatId, { position: cellToPosition(activeFloor.value, row, col) });
};

// 尺寸输入被拒绝时用它强制重置输入框显示
const sizeKey = ref(0);

// 调整座位占用的格子数：格子可自由缩放，但不能越界 / 压到别的座位或房间
const resizeSeat = (field, value) => {
    const seat = selectedSeat.value;
    if (props.readonly || !seat || value === null || value === undefined || value === '') {
        sizeKey.value += 1;
        return;
    }
    const floor = activeFloor.value;
    const rowSpan = field === 'rowSpan' ? Math.max(1, Math.round(Number(value))) : seat.rowSpan;
    const colSpan = field === 'colSpan' ? Math.max(1, Math.round(Number(value))) : seat.colSpan;

    if (seat.row + rowSpan > floor.grid.rows || seat.col + colSpan > floor.grid.cols) {
        Message.warning('超出楼层网格范围');
        sizeKey.value += 1;
        return;
    }

    const occupied = seatAt(floor, seat.row, seat.col, rowSpan, colSpan, seat.id);
    if (occupied) {
        Message.warning(`这个尺寸会和座位 ${occupied.code} 重叠`);
        sizeKey.value += 1;
        return;
    }

    const area = areaAt(floor, seat.row, seat.col, rowSpan, colSpan);
    if (area) {
        Message.warning(`这个尺寸会压到「${area.label}」`);
        sizeKey.value += 1;
        return;
    }

    seat.rowSpan = rowSpan;
    seat.colSpan = colSpan;
    updateNode(seat.id, { style: seatStyle(floor, rowSpan, colSpan) });
    persistSeat(seat);
};

const rowSpanModel = computed({
    get: () => (selectedSeat.value ? selectedSeat.value.rowSpan : 1),
    set: (value) => resizeSeat('rowSpan', value)
});

const colSpanModel = computed({
    get: () => (selectedSeat.value ? selectedSeat.value.colSpan : 1),
    set: (value) => resizeSeat('colSpan', value)
});

// 把节点位置和尺寸重新吸附到模型值
const snapSeatNode = (seat) => {
    const floor = activeFloor.value;
    updateNode(seat.id, {
        position: cellToPosition(floor, seat.row, seat.col),
        style: seatStyle(floor, seat.rowSpan, seat.colSpan)
    });
};

// 拖角缩放结束：像素尺寸换算回 rowSpan / colSpan 并按细分格吸附
const onSeatResizeEnd = (seat, params) => {
    if (props.readonly) {
        return;
    }
    const floor = activeFloor.value;
    const { row, col } = positionToCell(floor, params.x, params.y);
    const rowSpan = Math.max(1, Math.round((params.height + floor.inset * 2) / floor.cell.h));
    const colSpan = Math.max(1, Math.round((params.width + floor.inset * 2) / floor.cell.w));

    const nextRow = Math.min(row, floor.grid.rows - 1);
    const nextCol = Math.min(col, floor.grid.cols - 1);
    const nextRowSpan = Math.min(rowSpan, floor.grid.rows - nextRow);
    const nextColSpan = Math.min(colSpan, floor.grid.cols - nextCol);

    const occupied = seatAt(floor, nextRow, nextCol, nextRowSpan, nextColSpan, seat.id);
    const area = areaAt(floor, nextRow, nextCol, nextRowSpan, nextColSpan);

    if (occupied || area) {
        Message.warning(
            occupied ? `这个尺寸会和座位 ${occupied.code} 重叠` : `这个尺寸会压到「${area.label}」`
        );
        snapSeatNode(seat);
        return;
    }

    seat.row = nextRow;
    seat.col = nextCol;
    seat.rowSpan = nextRowSpan;
    seat.colSpan = nextColSpan;
    snapSeatNode(seat);
    persistSeat(seat);
};

// 座位节点通过 inject 拿到网格尺寸、可拖拽范围与松手回调
provide('seatControls', {
    readonly: computed(() => props.readonly),
    cell: computed(() => activeFloor.value.cell),
    inset: computed(() => activeFloor.value.inset),
    searchKey: computed(() => normalize(searchText.value)),
    limits: (seat) => {
        const floor = activeFloor.value;
        return {
            maxWidth: (floor.grid.cols - seat.col) * floor.cell.w - floor.inset * 2,
            maxHeight: (floor.grid.rows - seat.row) * floor.cell.h - floor.inset * 2
        };
    },
    onResizeEnd: onSeatResizeEnd
});

// 拖拽结束：位置换算回行列并写回模型，模型里始终只有行列没有像素
const onNodeDragStop = ({ node }) => {
    if (props.readonly) {
        return;
    }
    const seat = node.data && node.data.seat;
    if (!seat) {
        return;
    }
    const floor = activeFloor.value;
    const { row, col } = positionToCell(
        floor,
        node.position.x,
        node.position.y,
        seat.rowSpan,
        seat.colSpan
    );
    const occupied = seatAt(floor, row, col, seat.rowSpan, seat.colSpan, seat.id);
    const area = areaAt(floor, row, col, seat.rowSpan, seat.colSpan);

    if (occupied) {
        Message.warning(`第 ${row + 1} 行第 ${col + 1} 列已被座位 ${occupied.code} 占用`);
        moveSeatNode(seat.id, seat.row, seat.col);
        return;
    }

    if (area) {
        Message.warning(`「${area.label}」不是工位区，不能放置座位`);
        moveSeatNode(seat.id, seat.row, seat.col);
        return;
    }

    seat.row = row;
    seat.col = col;
    moveSeatNode(seat.id, row, col);
    persistSeat(seat);
};

const addSeat = async () => {
    const floor = activeFloor.value;
    if (props.readonly || !floor) {
        return;
    }
    const colSpan = baseColSpan(floor);
    let cell = firstFreeCell(floor, colSpan);
    let grew = false;
    if (!cell) {
        floor.grid.rows += 1;
        cell = { row: floor.grid.rows - 1, col: 0 };
        grew = true;
    }

    const payload = {
        floorId: floor.id,
        code: nextSeatCode(floor),
        rowIndex: cell.row,
        colIndex: cell.col,
        rowSpan: 1,
        colSpan,
        seatType: 'standard',
        status: 'free',
        occupant: ''
    };
    const res = await addSeatInfo(payload);
    const created = res && res.result;
    if (!created) {
        Message.error('新增座位失败');
        return;
    }
    if (grew) {
        updateSeatFloor({ id: floor.id, gridRows: floor.grid.rows });
    }

    const seat = {
        id: created.id,
        code: payload.code,
        row: cell.row,
        col: cell.col,
        rowSpan: 1,
        colSpan,
        status: 'free',
        occupant: '',
        type: 'standard'
    };

    floor.seats.push(seat);
    nodes.value = floorToNodes(floor);
    const added = nodes.value.find((item) => item.id === seat.id);
    if (added) {
        added.selected = true;
    }
    selectedNodeId.value = seat.id;
    Message.success(`已新增座位 ${seat.code}，可在右侧修改编号`);
};

const removeSeat = () => {
    const seat = selectedSeat.value;
    if (props.readonly || !seat) {
        return;
    }
    Modal.confirm({
        title: '删除座位',
        content: `确定删除座位 ${seat.code} 吗？`,
        onOk: () => {
            const floor = activeFloor.value;
            const index = floor.seats.findIndex((item) => item.id === seat.id);
            if (index >= 0) {
                floor.seats.splice(index, 1);
            }
            selectedNodeId.value = null;
            nodes.value = floorToNodes(floor);
            delSeatInfo({ seatId: seat.id }).then((res) => {
                if (!res || res.code !== 200) {
                    Message.error(`座位 ${seat.code} 删除失败，请刷新后重试`);
                }
            });
            Message.success(`已删除座位 ${seat.code}`);
        }
    });
};

const onNodeClick = ({ node }) => {
    selectedNodeId.value = node.data && node.data.seat ? node.id : null;
};

const onPaneClick = () => {
    selectedNodeId.value = null;
};

const miniMapColor = (node) => {
    if (node.type === 'area') {
        return '#efe9dd';
    }
    const seat = node.data && node.data.seat;
    if (seat && seat.type === 'zone') {
        return '#efe9dd';
    }
    const status = seat ? seat.status : '';
    if (status === 'occupied') {
        return '#d9c19a';
    }
    if (status === 'reserved') {
        return '#ece0c8';
    }
    if (status === 'maintenance') {
        return '#dcc6c2';
    }
    return '#ffffff';
};

// 缩略图拖动平移 / 滚轮缩放：立即生效，不做动画，手感才跟手
const onMiniMove = ({ x, y, zoom }) => {
    setCenter(x, y, { zoom: zoom === undefined ? viewport.value.zoom : zoom, duration: 0 });
};
</script>

<style lang="less">
.seat-page {
    display: flex;
    flex-direction: column;
    gap: 16px;
    height: calc(100vh - 128px);
    min-height: 560px;
}

/* ---------- 页头：标题 + 工具条压成一行 ---------- */
.seat-head {
    display: flex;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;
}

.seat-heading {
    flex: none;
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    letter-spacing: 0.01em;
    color: var(--ink);
}

.readonly-badge {
    flex: none;
    padding: 2px 9px;
    border: 1px solid #e3ded3;
    border-radius: 999px;
    background: var(--surface-2, #f7f5f0);
    font-size: 11.5px;
    color: var(--ink-3);
    letter-spacing: 0.04em;
}

.head-tools {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 8px;
    flex: 1;
    min-width: 0;
    flex-wrap: wrap;
}

.floor-switch {
    display: flex;
    align-items: center;
    gap: 6px;
}

.floor-chip {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 52px;
    height: 30px;
    padding: 0 12px;
    border: 1px solid var(--line);
    border-radius: 9px;
    background: #fff;
    font-family: inherit;
    cursor: pointer;
    transition: all 0.16s ease;
}

.floor-chip:hover {
    border-color: var(--line-strong);
}

.floor-chip.active {
    border-color: var(--gold);
    background: var(--gold-soft);
}

.floor-id {
    font-size: 13px;
    font-weight: 700;
    color: var(--ink);
}

.seat-search {
    width: 190px;
}

.search-hint {
    font-size: 11.5px;
    color: var(--gold-deep);
    white-space: nowrap;
}

.reset-btn {
    margin-left: 0;
}

/* ---------- 主体 ---------- */
.seat-body {
    flex: 1;
    min-height: 0;
    display: flex;
    gap: 16px;
}

.seat-canvas {
    position: relative;
    flex: 1;
    min-width: 0;
    border: 1px solid var(--line);
    border-radius: var(--radius-lg);
    background: #fbfaf7;
    box-shadow: var(--shadow-sm);
    overflow: hidden;
}

.seat-flow {
    width: 100%;
    height: 100%;
}

.canvas-empty {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 13px;
    color: var(--ink-3);
}

/* 图例已移除：状态由座位编号颜色表达，见 SeatNode.vue */
.legend-item {
    display: flex;
    align-items: center;
    gap: 6px;
}

.legend-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #cfc8ba;
    display: inline-block;
}

.legend-dot.occupied {
    background: var(--gold);
}

.legend-dot.reserved {
    background: transparent;
    border: 1px solid var(--gold);
}

.legend-dot.maintenance {
    background: var(--danger);
    opacity: 0.6;
}

/* ---------- 右侧属性面板 ---------- */
.seat-side {
    flex: 0 0 300px;
    width: 300px;
    display: flex;
    flex-direction: column;
    gap: 16px;
    padding: 18px;
    border: 1px solid var(--line);
    border-radius: var(--radius-lg);
    background: #fff;
    box-shadow: var(--shadow-sm);
    overflow: auto;
}

.side-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 10px;
}

.side-kicker {
    font-size: 11px;
    letter-spacing: 0.12em;
    color: var(--ink-3);
}

.side-title {
    margin-top: 4px;
    font-size: 16px;
    font-weight: 600;
    color: var(--ink);
    word-break: break-all;
}

.status-pill {
    flex: none;
    padding: 3px 10px;
    border-radius: 999px;
    font-size: 11.5px;
    color: var(--ink-2);
    background: var(--surface-3);
    border: 1px solid var(--line);
}

.status-pill.occupied {
    color: var(--gold-deep);
    background: var(--gold-soft);
    border-color: #e5d6b8;
}

.status-pill.reserved {
    color: var(--gold-deep);
    background: #fffdf8;
    border-style: dashed;
    border-color: #d9c9a9;
}

.status-pill.maintenance {
    color: var(--danger);
    background: var(--danger-soft);
    border-color: #e9d8d5;
}

.status-pill.zone {
    color: var(--ink-2);
    background: repeating-linear-gradient(135deg, #fbfaf7 0 6px, #f2eee5 6px 12px);
    border-color: #e3ded3;
}

.field {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.field > label {
    font-size: 12px;
    letter-spacing: 0.04em;
    color: var(--ink-3);
}

.owner-row {
    display: flex;
    gap: 8px;
}

.size-row {
    display: flex;
    align-items: center;
    gap: 6px;
}

.size-row .ivu-input-number {
    width: 82px;
}

.size-unit {
    font-size: 11.5px;
    color: var(--ink-3);
}

.status-picker {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
}

.status-chip {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 5px 10px;
    border: 1px solid var(--line);
    border-radius: 999px;
    background: #fff;
    font-family: inherit;
    font-size: 12px;
    color: var(--ink-2);
    cursor: pointer;
    transition: all 0.16s ease;
}

.status-chip .dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #cfc8ba;
}

.status-chip:hover {
    border-color: var(--line-strong);
}

.status-chip.active {
    border-color: var(--gold);
    background: var(--gold-soft);
    color: var(--ink);
}

.status-chip.active .dot {
    background: var(--gold);
}

.status-chip.maintenance.active {
    border-color: #d8b0a9;
    background: var(--danger-soft);
    color: var(--danger);
}

.status-chip.maintenance.active .dot {
    background: var(--danger);
}

.side-meta {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding-top: 12px;
    border-top: 1px dashed var(--line);
}

.meta-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    font-size: 12px;
    color: var(--ink-3);
}

.meta-row b {
    font-weight: 500;
    color: var(--ink-2);
    text-align: right;
}

.side-note {
    margin-top: auto;
    padding: 12px 14px;
    border: 1px dashed var(--line);
    border-radius: var(--radius);
    background: var(--surface-2);
}

.note-title {
    margin-bottom: 6px;
    font-size: 11px;
    letter-spacing: 0.1em;
    color: var(--ink-3);
}

.side-note p {
    margin: 0;
    font-size: 12px;
    line-height: 1.7;
    color: var(--ink-3);
}

/* ---------- 底部统计 ---------- */
.seat-stats {
    display: flex;
    align-items: center;
    gap: 18px;
    padding: 0 4px;
    font-size: 12px;
    color: var(--ink-3);
}

.stat-item {
    display: flex;
    align-items: center;
    gap: 6px;
}

.stat-total {
    margin-left: auto;
    color: var(--ink-2);
}

/* ---------- Vue Flow 皮肤 ---------- */
.seat-canvas .vue-flow__node {
    padding: 0;
    border: none;
    background: transparent;
    box-shadow: none;
    border-radius: 6px;
    font-size: 11px;
    color: var(--ink);
}

.seat-canvas .vue-flow__node.selected {
    box-shadow: 0 0 0 2px var(--gold), 0 6px 16px rgba(176, 141, 87, 0.16);
}

.seat-canvas .vue-flow__node.dragging {
    z-index: 10;
}

.seat-canvas .vue-flow__node.dragging .seat-tile {
    cursor: grabbing;
    box-shadow: 0 10px 24px rgba(23, 23, 23, 0.16);
}

/* 拖角缩放的把手 */
.seat-canvas .vue-flow__resize-control.handle {
    width: 6px;
    height: 6px;
    border-radius: 2px;
    border-color: #fff;
}

.seat-canvas .vue-flow__resize-control.line {
    border-color: var(--gold);
}

.seat-canvas .vue-flow__node:focus,
.seat-canvas .vue-flow__node:focus-visible {
    outline: none;
}

.seat-canvas .vue-flow__controls {
    border: 1px solid var(--line);
    border-radius: 10px;
    box-shadow: var(--shadow-sm);
    overflow: hidden;
}

.seat-canvas .vue-flow__controls-button {
    width: 28px;
    height: 28px;
    background: #fff;
    border-bottom: 1px solid var(--line);
}

.seat-canvas .vue-flow__controls-button:hover {
    background: var(--gold-soft);
}

.seat-canvas .vue-flow__controls-button svg {
    fill: var(--ink-2);
}

.seat-canvas .vue-flow__controls-button:last-child {
    border-bottom: none;
}

@media (max-width: 1280px) {
    .seat-side {
        flex: 0 0 268px;
        width: 268px;
    }
}
</style>
