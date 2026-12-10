<template>
<div @click="handleChange" v-if="showFullScreenBtn" class="full-screen-btn-con">
    <Tooltip :content="modelValue ? '退出全屏' : '全屏'" placement="bottom">
        <Icon :type="modelValue ? 'ios-contract' : 'ios-expand'" :size="24"></Icon>
    </Tooltip>
</div>
</template>

<script>
export default {
    name: "fullScreen",
    props: {
        modelValue: {
            type: Boolean,
            default: false
        }
    },
    computed: {
        showFullScreenBtn() {
            return window.navigator.userAgent.indexOf("MSIE") < 0;
        }
    },
    methods: {
        handleFullscreen() {
            let main = document.body;
            if (this.modelValue) {
                if (document.exitFullscreen) {
                    document.exitFullscreen();
                } else if (document.mozCancelFullScreen) {
                    document.mozCancelFullScreen();
                } else if (document.webkitCancelFullScreen) {
                    document.webkitCancelFullScreen();
                } else if (document.msExitFullscreen) {
                    document.msExitFullscreen();
                }
            } else {
                if (main.requestFullscreen) {
                    main.requestFullscreen();
                } else if (main.mozRequestFullScreen) {
                    main.mozRequestFullScreen();
                } else if (main.webkitRequestFullScreen) {
                    main.webkitRequestFullScreen();
                } else if (main.msRequestFullscreen) {
                    main.msRequestFullscreen();
                }
            }
        },
        handleChange() {
            this.handleFullscreen();
        }
    },
    created() {
        let isFullscreen =
            document.fullscreenElement ||
            document.mozFullScreenElement ||
            document.webkitFullscreenElement ||
            document.fullScreen ||
            document.mozFullScreen ||
            document.webkitIsFullScreen;
        isFullscreen = !!isFullscreen;
        document.addEventListener("fullscreenchange", () => {
            this.$emit("update:modelValue", !this.modelValue);
            this.$emit("on-change", !this.modelValue);
        });
        document.addEventListener("mozfullscreenchange", () => {
            this.$emit("update:modelValue", !this.modelValue);
            this.$emit("on-change", !this.modelValue);
        });
        document.addEventListener("webkitfullscreenchange", () => {
            this.$emit("update:modelValue", !this.modelValue);
            this.$emit("on-change", !this.modelValue);
        });
        document.addEventListener("msfullscreenchange", () => {
            this.$emit("update:modelValue", !this.modelValue);
            this.$emit("on-change", !this.modelValue);
        });
        this.$emit("update:modelValue", isFullscreen);
    }
};
</script>
