<template>
<div class="area-tile">
    <span class="area-label">{{ area.label }}</span>
</div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
    data: { type: Object, required: true }
});

const area = computed(() => props.data.area);
</script>

<style lang="less" scoped>
.area-tile {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 4px 6px;
    border: 1px solid #e3ded3;
    border-radius: 6px;
    background: repeating-linear-gradient(135deg, #fbfaf7 0 6px, #f2eee5 6px 12px);
    text-align: center;
}

.area-label {
    font-size: 10.5px;
    color: var(--ink-3);
    letter-spacing: 0.06em;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    max-width: 100%;
}
</style>
