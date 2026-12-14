<template>
<div class="seat-tile" :class="[seat.status, { compact, 'is-shared': seat.type === 'shared' }]">
    <div class="seat-head">
        <span class="seat-code">{{ seat.code }}</span>
        <i class="seat-dot"></i>
    </div>
    <div v-if="!compact" class="seat-foot">
        <span class="seat-owner" :class="{ muted: !seat.occupant }">{{ seat.occupant || statusLabel }}</span>
    </div>

    <NodeResizer
        v-if="id"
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
import { SEAT_STATUS } from './model';

const props = defineProps({
    id: { type: String, default: '' },
    data: { type: Object, required: true },
    selected: { type: Boolean, default: false }
});

const seat = computed(() => props.data.seat);
// 单行座位只有 22px 高，只显示编号
const compact = computed(() => seat.value.rowSpan <= 1);
const statusLabel = computed(() => (SEAT_STATUS[seat.value.status] || {}).label || '');

// 由页面注入：网格尺寸、可拖拽范围与松手后的吸附逻辑
const controls = inject('seatControls', null);
const limits = computed(() =>
    controls ? controls.limits(seat.value) : { maxWidth: undefined, maxHeight: undefined }
);
const minWidth = computed(() =>
    controls ? controls.cell.value.w - controls.inset.value * 2 : 20
);
const minHeight = computed(() =>
    controls ? controls.cell.value.h - controls.inset.value * 2 : 20
);

const handleResizeEnd = ({ params }) => {
    if (controls) {
        controls.onResizeEnd(seat.value, params);
    }
};
</script>

<style lang="less" scoped>
.seat-tile {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding: 5px 7px;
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

.seat-tile.compact {
    padding: 1px 5px;
    justify-content: center;
}

.seat-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 4px;
    min-width: 0;
}

.seat-code {
    font-size: 11px;
    font-weight: 600;
    color: var(--ink);
    letter-spacing: 0.01em;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.seat-tile.compact .seat-code {
    font-size: 10px;
}

.seat-dot {
    width: 5px;
    height: 5px;
    flex: none;
    border-radius: 50%;
    background: #cfc8ba;
}

.seat-foot {
    min-width: 0;
}

.seat-owner {
    display: block;
    font-size: 10.5px;
    line-height: 1.3;
    color: var(--ink-2);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.seat-owner.muted {
    color: var(--ink-3);
}

/* 状态 */
.seat-tile.occupied {
    background: #fdfaf3;
    border-color: #e6d8bd;
}

.seat-tile.occupied .seat-dot {
    background: var(--gold);
}

.seat-tile.occupied .seat-owner {
    color: var(--ink);
}

.seat-tile.reserved {
    border-style: dashed;
    border-color: #d9c9a9;
    background: #fffdf8;
}

.seat-tile.reserved .seat-dot {
    background: transparent;
    border: 1px solid var(--gold);
}

.seat-tile.maintenance {
    background: var(--surface-3);
    border-color: #e3ded3;
}

.seat-tile.maintenance .seat-code,
.seat-tile.maintenance .seat-owner {
    color: var(--ink-3);
}

.seat-tile.maintenance .seat-dot {
    background: var(--danger);
    opacity: 0.6;
}

.seat-tile.is-shared:not(.occupied) {
    border-style: dashed;
}
</style>
