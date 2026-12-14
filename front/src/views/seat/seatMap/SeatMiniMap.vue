<template>
<div
    class="seat-minimap"
    :class="{ dragging }"
    :style="{ height: `${miniHeight}px` }"
    @mousedown="startDrag"
    @wheel.prevent="onWheel"
>
    <svg
        v-if="bounds"
        :viewBox="`0 0 ${W} ${miniHeight}`"
        :width="W"
        :height="miniHeight"
        preserveAspectRatio="none"
    >
        <rect
            v-for="item in rects"
            :key="item.id"
            :x="item.x"
            :y="item.y"
            :width="item.w"
            :height="item.h"
            :fill="item.fill"
        />
        <path v-if="maskPath" :d="maskPath" fill="rgba(247, 245, 240, 0.72)" fill-rule="evenodd" />
    </svg>
</div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref } from 'vue';

// 宽度固定，高度按当前楼层内容的宽高比算 —— 每个楼层等比、不变形、不留白
const W = 180;
const MIN_H = 40;

const props = defineProps({
    nodes: { type: Array, default: () => [] },
    viewport: { type: Object, default: () => ({ x: 0, y: 0, zoom: 1 }) },
    dimensions: { type: Object, default: () => ({ width: 1, height: 1 }) },
    color: { type: Function, default: () => '#d9c19a' }
});

const emit = defineEmits(['move']);

const dragging = ref(false);

const parseSize = (value) => parseFloat(value) || 0;

// 全部节点的包围盒：缩略图可视范围就是它，不多留白
const bounds = computed(() => {
    const list = props.nodes;
    if (!list.length) {
        return null;
    }
    let minX = Infinity;
    let minY = Infinity;
    let maxX = -Infinity;
    let maxY = -Infinity;
    list.forEach((node) => {
        const x = (node.position && node.position.x) || 0;
        const y = (node.position && node.position.y) || 0;
        const w = parseSize(node.style && node.style.width);
        const h = parseSize(node.style && node.style.height);
        minX = Math.min(minX, x);
        minY = Math.min(minY, y);
        maxX = Math.max(maxX, x + w);
        maxY = Math.max(maxY, y + h);
    });
    if (!isFinite(minX)) {
        return null;
    }
    return { x: minX, y: minY, w: Math.max(1, maxX - minX), h: Math.max(1, maxY - minY) };
});

// 2F 内容 1960×718 → 180×66；6F 726×306 → 180×76
const miniHeight = computed(() => {
    const box = bounds.value;
    if (!box) {
        return 135;
    }
    return Math.max(MIN_H, Math.round((W * box.h) / box.w));
});

// 横纵同一个 scale，严格等比
const scale = computed(() => (bounds.value ? W / bounds.value.w : 1));

const rects = computed(() => {
    const box = bounds.value;
    if (!box) {
        return [];
    }
    const s = scale.value;
    return props.nodes.map((node) => {
        const x = (node.position && node.position.x) || 0;
        const y = (node.position && node.position.y) || 0;
        const w = parseSize(node.style && node.style.width);
        const h = parseSize(node.style && node.style.height);
        return {
            id: node.id,
            x: (x - box.x) * s,
            y: (y - box.y) * s,
            w: w * s,
            h: h * s,
            fill: props.color(node)
        };
    });
});

// 当前视口在缩略图上的位置，裁剪到画布内
const viewRect = computed(() => {
    const box = bounds.value;
    if (!box) {
        return null;
    }
    const s = scale.value;
    const zoom = props.viewport.zoom || 1;
    const vx = -props.viewport.x / zoom;
    const vy = -props.viewport.y / zoom;
    const vw = props.dimensions.width / zoom;
    const vh = props.dimensions.height / zoom;
    const x = Math.max(0, Math.min(W, (vx - box.x) * s));
    const y = Math.max(0, Math.min(miniHeight.value, (vy - box.y) * s));
    const w = Math.max(0, Math.min(W, (vx + vw - box.x) * s) - x);
    const h = Math.max(0, Math.min(miniHeight.value, (vy + vh - box.y) * s) - y);
    return { x, y, w, h };
});

// 外框减视口框，evenodd 填充，视口外压暗
const maskPath = computed(() => {
    const view = viewRect.value;
    if (!view) {
        return '';
    }
    return `M0,0 H${W} V${miniHeight.value} H0 Z M${view.x},${view.y} H${view.x + view.w} V${view.y + view.h} H${view.x} Z`;
});

// ---------- 交互：拖动平移、滚轮缩放，跟原生缩略图一致 ----------
let boxRect = null;

const clamp = (value, min, max) => Math.min(max, Math.max(min, value));

const pointToWorld = (event) => {
    const box = bounds.value;
    if (!box || !boxRect) {
        return null;
    }
    const ratioX = clamp((event.clientX - boxRect.left) / boxRect.width, 0, 1);
    const ratioY = clamp((event.clientY - boxRect.top) / boxRect.height, 0, 1);
    return { x: box.x + ratioX * box.w, y: box.y + ratioY * box.h };
};

const moveTo = (event) => {
    const point = pointToWorld(event);
    if (!point) {
        return;
    }
    emit('move', { x: point.x, y: point.y, zoom: props.viewport.zoom });
};

const onDrag = (event) => {
    moveTo(event);
};

const endDrag = () => {
    dragging.value = false;
    window.removeEventListener('mousemove', onDrag);
    window.removeEventListener('mouseup', endDrag);
};

const startDrag = (event) => {
    if (event.button !== 0) {
        return;
    }
    boxRect = event.currentTarget.getBoundingClientRect();
    dragging.value = true;
    moveTo(event);
    window.addEventListener('mousemove', onDrag);
    window.addEventListener('mouseup', endDrag);
};

const onWheel = (event) => {
    const box = bounds.value;
    if (!box) {
        return;
    }
    const factor = event.deltaY < 0 ? 1.12 : 1 / 1.12;
    const nextZoom = clamp((props.viewport.zoom || 1) * factor, 0.12, 2);
    // 以视口中心为锚点缩放
    const zoom = props.viewport.zoom || 1;
    const centerX = (-props.viewport.x + props.dimensions.width / 2) / zoom;
    const centerY = (-props.viewport.y + props.dimensions.height / 2) / zoom;
    emit('move', { x: centerX, y: centerY, zoom: nextZoom });
};

onBeforeUnmount(endDrag);
</script>

<style lang="less" scoped>
.seat-minimap {
    position: absolute;
    top: 12px;
    left: 12px;
    z-index: 6;
    width: 180px;
    border: 1px solid var(--line);
    border-radius: 10px;
    background: #fff;
    box-shadow: var(--shadow-sm);
    overflow: hidden;
    cursor: grab;
    user-select: none;
}

.seat-minimap.dragging {
    cursor: grabbing;
}

.seat-minimap svg {
    display: block;
    width: 100%;
    height: 100%;
}
</style>
