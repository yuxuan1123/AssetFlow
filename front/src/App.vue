<template>
<div id="main" class="app-main">
    <router-view></router-view>
</div>
</template>

<script>
import util from "@/libs/util";
export default {
    data() {
        return {};
    },
    mounted() {
        // 根实例初始化：动态路由、已打开标签、缓存页面
        util.initRouter(this);
        this.$store.commit("setOpenedList");
        this.$store.commit("initCachepage");
    },
    beforeUnmount() {},
    methods: {}
};
</script>

<style lang="less">
html,
body {
    width: 100%;
    height: 100%;
    background: #f0f0f0;
}

.app-main {
    width: 100%;
    height: 100%;
}

.br button {
    margin-right: 8px;
}

.operation button {
    margin-right: 8px;
}

.operation .brr button {
    margin-right: 0px !important;
}

.ivu-btn-text:focus {
    box-shadow: none !important;
}

.ivu-tag {
    cursor: pointer;
}

.block-tool .ivu-tooltip,
.block-tool .ivu-tooltip-rel {
    display: block;
}

.block-pop .ivu-poptip,
.block-pop .ivu-poptip-rel {
    display: block;
}

.form-wangEditor,
.form-quill {
    .ivu-form-item-content {
        line-height: unset !important;
    }
}
</style>
