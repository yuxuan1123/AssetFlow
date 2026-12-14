<template>
<div class="main" :class="{ 'is-shrink': shrink }">
    <!-- 侧边栏 -->
    <aside class="app-sidebar">
        <div class="brand">
            <img class="brand-mark" src="../assets/logo-min.png" alt="资产出入库管理系统" />
            <span v-show="!shrink" class="brand-word">资产出入库</span>
        </div>
        <div class="menu-bar">
            <shrinkable-menu :shrink="shrink" theme="light" @on-change="handleSubmenuChange" :before-push="beforePush" :open-names="openedSubmenuArr" :menu-list="menuList">
            </shrinkable-menu>
        </div>
        <div class="sidebar-foot" v-show="!shrink">ASSET STOCK · V1.0</div>
    </aside>

    <!-- 页头 -->
    <header class="app-header">
        <Button class="collapse-btn" type="text" @click="toggleClick">
            <Icon :type="shrink ? 'md-arrow-forward' : 'md-arrow-back'" size="19"></Icon>
        </Button>
        <nav class="module-switch">
            <button v-for="item in navList" :key="item.name" type="button" class="module-item" :class="{ active: currNav === item.name }" @click="selectNav(item.name)">
                {{ item.title }}
            </button>
        </nav>
        <div class="header-right">
            <div class="header-action">
                <full-screen v-model="isFullScreen" @on-change="fullscreenChange"></full-screen>
            </div>
            <div class="header-action">
                <lock-screen></lock-screen>
            </div>
            <Dropdown transfer trigger="hover" class="user-dropdown" @on-click="handleClickUserDropdown">
                <div class="user-chip">
                    <span class="user-avatar">{{ username.slice(0, 1) }}</span>
                    <span class="user-name">{{ username }}</span>
                    <Icon type="ios-arrow-down" class="user-arrow"></Icon>
                </div>
                <template #list>
                    <DropdownMenu>
                        <DropdownItem name="changePass">修改密码</DropdownItem>
                        <DropdownItem name="ownSpace">个人门户</DropdownItem>
                        <DropdownItem name="loginout" divided>退出登录</DropdownItem>
                    </DropdownMenu>
                </template>
            </Dropdown>
        </div>
    </header>

    <!-- 内容区 -->
    <main class="app-content">
        <router-view v-slot="{ Component }">
            <KeepAlive :include="cachePage">
                <component :is="Component" />
            </KeepAlive>
        </router-view>
    </main>

    <circleLoading class="loading-position" v-show="loading" />
</div>
</template>

<script>
import shrinkableMenu from "./main-components/shrinkable-menu/shrinkable-menu.vue";
import fullScreen from "./main-components/fullscreen.vue";
import lockScreen from "./main-components/lockscreen/lockscreen.vue";
import circleLoading from "@/views/template/circle-loading.vue";
import Cookies from "js-cookie";
import util from "@/libs/util.js";

export default {
    components: {
        shrinkableMenu,
        fullScreen,
        lockScreen,
        circleLoading
    },
    data() {
        return {
            shrink: false,
            username: "",
            userId: "",
            isFullScreen: false,
            openedSubmenuArr: this.$store.state.app.openedSubmenuArr
        };
    },
    computed: {
        loading() {
            return this.$store.state.app.loading;
        },
        navList() {
            return this.$store.state.app.navList;
        },
        currNav() {
            return this.$store.state.app.currNav;
        },
        menuList() {
            return this.$store.state.app.menuList;
        },
        avatarPath() {
            return localStorage.avatorImgPath;
        },
        cachePage() {
            return this.$store.state.app.cachePage;
        }
    },
    methods: {
        init() {
            let pathArr = util.setCurrentPath(this, this.$route.name);
            if (pathArr.length >= 2) {
                this.$store.commit("addOpenSubmenu", pathArr[1].name);
            }
            let userInfo = JSON.parse(Cookies.get("userInfo"));
            this.username = userInfo.nickname;
            this.userId = userInfo.id;
            this.checkTag(this.$route.name);
            if (document.body.clientWidth <= 1200) {
                this.shrink = true;
            }
        },
        selectNav(name) {
            if (this.currNav === name) {
                return;
            }
            this.$store.commit("setCurrNav", name);
            this.setStore("currNav", name);
            this.$store.commit("clearAllTags");
            if (this.$route.name != "home_index") {
                this.$router.push({
                    name: "home_index"
                });
            }
            util.initRouter(this);
        },
        toggleClick() {
            this.shrink = !this.shrink;
        },
        handleClickUserDropdown(name) {
            if (name == "ownSpace") {
                util.openNewPage(this, "my_home_index");
                this.$router.push({
                    name: "my_home_index"
                });
            } else if (name == "changePass") {
                util.openNewPage(this, "password");
                this.$router.push({
                    name: "password"
                });
            } else if (name == "loginout") {
                this.$store.commit("setLoading", false);
                this.$store.commit("setLoading", true);
                this.$store.commit("logout", this);
                this.$store.commit("clearOpenedSubmenu");
                this.setStore("accessToken", "");
                location.reload();
            }
        },
        checkTag(name) {
            let openpageHasTag = this.$store.state.app.pageOpenedList.some(item => {
                if (item.name == name) {
                    return true;
                }
            });
            if (!openpageHasTag) {
                util.openNewPage(this, name, this.$route.params || {}, this.$route.query || {});
            }
        },
        handleSubmenuChange(val) {},
        beforePush(name) {
            return true;
        },
        fullscreenChange(isFullScreen) {},
        resize() {
            if (document.body.clientWidth <= 1100) {
                this.shrink = true;
            }
        }
    },
    watch: {
        $route(to) {
            this.$store.commit("setCurrentPageName", to.name);
            let pathArr = util.setCurrentPath(this, to.name);
            if (pathArr.length > 2) {
                this.$store.commit("addOpenSubmenu", pathArr[1].name);
            }
            this.checkTag(to.name);
            localStorage.currentPageName = to.name;
        }
    },
    mounted() {
        this.init();
        this.resize();
        window.addEventListener("resize", this.resize);
    },
    beforeUnmount() {
        window.removeEventListener("resize", this.resize);
    }
};
</script>

<style lang="less">
@import "./main.less";
</style>
