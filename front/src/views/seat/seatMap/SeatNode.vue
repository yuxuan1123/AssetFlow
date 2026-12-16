<template>
<div
    class="seat-tile"
    :class="[seat.status, { compact: compact && !isZone, 'is-shared': seat.type === 'shared', 'is-wall': seat.type === 'wall', 'is-zone': isZone, 'is-hit': isHit, 'is-readonly': readonly }]"
    :style="{ '--owner-gap': `${ownerGap}px` }"
>
    <div class="seat-head">
        <span class="seat-code">{{ seat.code }}</span>
    </div>
    <div v-if="showFoot" class="seat-foot">
        <span class="seat-owner" :class="{ muted: !ownerLabel && !isZone }">{{ footLabel }}</span>
    </div>

    <NodeResizer
        v-if="id && !readonly"
        :node-id="id"
        :is-visible="selected"
        :min-width="minWidth"
        :min-height="minHeight"
        :max-width="limits.maxWidth"
        :max-height="limits.maxHeight"
        color="#b08d57"
        @resize-end="handleResizeEnd"
    />
</div>
</template>

<script setup>
import { computed, inject } from 'vue';
import { NodeResizer } from '@vue-flow/node-resizer';
import '@vue-flow/node-resizer/dist/style.css';
import { SEAT_STATUS, displayName } from './model';

const props = defineProps({
    id: { type: String, default: '' },
    data: { type: Object, required: true },
    selected: { type: Boolean, default: false }
});

const seat = computed(() => props.data.seat);
const statusLabel = computed(() => (SEAT_STATUS[seat.value.status] || {}).label || '');
// 功能区：不是工位，用 occupant 存「功能区名称」，原样展示（不剥英文/数字）
const isZone = computed(() => seat.value.type === 'zone');
// 中英混排只显示中文，避免英文名挤爆格子
const ownerLabel = computed(() =>
    isZone.value ? seat.value.occupant || '' : displayName(seat.value.occupant)
);

// 由页面注入：网格尺寸、可拖拽范围与松手后的吸附逻辑
const controls = inject('seatControls', null);
const readonly = computed(() => !!(controls && controls.readonly && controls.readonly.value));
const limits = computed(() =>
    controls ? controls.limits(seat.value) : { maxWidth: undefined, maxHeight: undefined }
);
const minWidth = computed(() =>
    controls ? controls.cell.value.w - controls.inset.value * 2 : 20
);
const minHeight = computed(() =>
    controls ? controls.cell.value.h - controls.inset.value * 2 : 20
);

// 格子净高（像素），名字/间距/是否精简都按它算
const tileHeight = computed(() => {
    if (!controls || !controls.cell) {
        return 0;
    }
    return seat.value.rowSpan * controls.cell.value.h - controls.inset.value * 2;
});

// 高度不足 30px 放不下名字，只显示编号（2F 25–27.5px 小格；6F 40px 正常显示）
const compact = computed(() => (tileHeight.value > 0 ? tileHeight.value < 30 : seat.value.rowSpan <= 1));

// 功能区始终展示「编号 + 功能区名称」；普通座位矮格只显示编号，墙不显示名字
const showFoot = computed(() => isZone.value || (!compact.value && seat.value.type !== 'wall'));
const footLabel = computed(() =>
    isZone.value ? ownerLabel.value || '功能区' : ownerLabel.value || statusLabel.value
);

// 编号与名字之间的间距：按格子净高自适应，矮格子不挤、高格子拉开
// 2F 主力格 49.5px → 约 10px，6F 40px → 约 6px，25px 小格 → 2px
const ownerGap = computed(() => {
    if (!tileHeight.value) {
        return 6;
    }
    return Math.round(Math.min(14, Math.max(2, (tileHeight.value - 24) / 2.5)));
});

// 搜索命中高亮：编号、原始人名、去英文后的人名任一匹配即可
const isHit = computed(() => {
    const key = controls && controls.searchKey ? controls.searchKey.value : '';
    if (!key) {
        return false;
    }
    const norm = (value) => String(value || '').toLowerCase().replace(/\s+/g, '');
    const owner = seat.value.occupant || '';
    return (
        norm(seat.value.code).includes(key) ||
        norm(owner).includes(key) ||
        norm(displayName(owner)).includes(key)
    );
});

const handleResizeEnd = ({ params }) => {
    if (controls) {
        controls.onResizeEnd(seat.value, params);
    }
};
</script>

<style lang="less" scoped>
.seat-tile {
    position: relative;
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 4px 6px;
    border: 1px solid var(--line);
    border-radius: 6px;
    background: #fff;
    cursor: grab;
    user-select: none;
    transition: border-color 0.16s ease, box-shadow 0.16s ease, background 0.16s ease;
}

.seat-tile:hover {
    border-color: var(--gold);
}

/* 只读模式：不可拖动，光标不再是抓手 */
.seat-tile.is-readonly {
    cursor: pointer;
}

.seat-tile.compact {
    padding: 1px 5px;
    justify-content: center;
}

/* 编号做成左上角小角标，让名字占据格子正中 */
.seat-head {
    position: absolute;
    top: 2px;
    left: 5px;
    right: 5px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 4px;
    min-width: 0;
    pointer-events: none;
}

.seat-code {
    font-size: 10px;
    font-weight: 600;
    color: var(--ink-3);
    letter-spacing: 0.01em;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

/* 单行座位没有名字，编号回到正中显示 */
.seat-tile.compact .seat-head {
    position: static;
    justify-content: center;
}

.seat-tile.compact .seat-code {
    font-size: 11px;
}

.seat-foot {
    width: 100%;
    min-width: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    /* 编号在上、名字居中偏下，间距由格子净高决定 */
    margin-top: var(--owner-gap, 6px);
}

.seat-owner {
    display: block;
    max-width: 100%;
    font-family: "Microsoft YaHei", "微软雅黑", sans-serif;
    font-size: 13px;
    font-weight: 400;
    line-height: 1.2;
    color: var(--ink-2);
    text-align: center;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.seat-owner.muted {
    color: var(--ink-3);
}

/* 状态：编号颜色即状态（替代原来的圆点图例） */
.seat-tile.free {
    background: #fff;
    border-color: #fff;
}

.seat-tile.free:hover {
    border-color: var(--gold);
}

.seat-tile.free .seat-code {
    color: var(--ink-3);
}

.seat-tile.occupied .seat-code {
    color: var(--gold);
}

.seat-tile.reserved .seat-code {
    color: var(--ink);
}

.seat-tile.maintenance .seat-code {
    color: var(--danger);
}

.seat-tile.occupied {
    background: #fdfaf3;
    border-color: #e6d8bd;
}

.seat-tile.occupied .seat-owner {
    color: var(--ink);
}

.seat-tile.reserved {
    border-style: dashed;
    border-color: #8f3a30;
    background: var(--danger);
}

.seat-tile.reserved .seat-owner,
.seat-tile.reserved .seat-owner.muted {
    color: var(--ink);
}

.seat-tile.maintenance {
    background: var(--surface-3);
    border-color: #e3ded3;
}

.seat-tile.maintenance .seat-owner {
    color: var(--ink-3);
}

.seat-tile.is-shared:not(.occupied) {
    border-style: dashed;
}

/* 墙：橙色实心填满格子，编号用淡灰色居中显示 */
.seat-tile.is-wall {
    background: #f28c28;
    border-color: #e07a1a;
    border-radius: 2px;
    padding: 0;
    align-items: center;
    justify-content: center;
}

.seat-tile.is-wall:hover {
    border-color: #c86410;
}

.seat-tile.is-wall .seat-head {
    position: static;
    justify-content: center;
    min-width: 0;
}

.seat-tile.is-wall .seat-code {
    color: rgba(80, 80, 80, 0.42);
    font-size: 12px;
    font-weight: 500;
    text-align: center;
}

.seat-tile.is-wall.compact .seat-code {
    font-size: 10px;
}

/* 功能区：沿用 6F 会议室/洽谈室的斜纹卡片样式，展示编号 + 功能区名称 */
.seat-tile.is-zone {
    background: repeating-linear-gradient(135deg, #fbfaf7 0 6px, #f2eee5 6px 12px);
    border-style: solid;
    border-color: #e3ded3;
    border-radius: 6px;
    padding: 4px 6px;
}

.seat-tile.is-zone:hover {
    border-color: var(--gold);
}

.seat-tile.is-zone .seat-code {
    color: var(--ink-3);
}

.seat-tile.is-zone .seat-owner {
    font-size: 10.5px;
    color: var(--ink-3);
    letter-spacing: 0.06em;
    line-height: 1.3;
}

/* 搜索命中：金色描边 + 外发光，压过状态底色 */
.seat-tile.is-hit {
    border-color: var(--gold-deep);
    box-shadow: 0 0 0 2px rgba(176, 141, 87, 0.45), 0 4px 14px rgba(176, 141, 87, 0.22);
}
</style>
