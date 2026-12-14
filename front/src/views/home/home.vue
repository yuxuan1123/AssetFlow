<template>
<div class="home">
    <!-- 概览 -->
    <section class="hero">
        <div class="hero-main">
            <p class="eyebrow">OVERVIEW</p>
            <h1>{{ greeting }}，{{ name }}</h1>
            <p class="hero-meta">当前登入地址：{{ location }}</p>
        </div>
        <div class="clock">
            <span class="clock-date">{{ showtime }}</span>
            <span class="clock-time">{{ showtime2 }}</span>
        </div>
    </section>

    <!-- 常用模块 -->
    <section class="panel">
        <div class="panel-head">
            <div>
                <h2>常用模块</h2>
                <p>把高频入口固定在这里，随时直达。</p>
            </div>
            <button type="button" class="panel-action" @click="toOwnMenu">管理入口</button>
        </div>
        <div class="chips">
            <button v-for="(item, index) in addMenuTempList" :key="index" type="button" class="chip" :class="{ empty: item.name === 'null' }" @click="selectItem(item)">
                <span class="chip-dot"></span>
                {{ item.title }}
            </button>
        </div>
    </section>

    <!-- 快捷入口 -->
    <section class="quick-grid">
        <article class="quick-card" @click="toDaiBanPage">
            <span class="quick-kicker">TODO</span>
            <h3>我的待办</h3>
            <p>待处理事项集中查看</p>
            <span class="quick-arrow">→</span>
        </article>
        <article class="quick-card" @click="toFaQiPage">
            <span class="quick-kicker">CREATED</span>
            <h3>我的未办</h3>
            <p>我发起但尚未完成的流程</p>
            <span class="quick-arrow">→</span>
        </article>
        <article class="quick-card" @click="toJingBanPage">
            <span class="quick-kicker">HANDLED</span>
            <h3>我的经办</h3>
            <p>由我处理过的记录</p>
            <span class="quick-arrow">→</span>
        </article>
    </section>
</div>
</template>

<script>
import Cookies from "js-cookie";
import {
    ipInfo,
    getMyDoorList6
} from "./api.js";
export default {
    name: "home",
    data() {
        return {
            name: "",
            showtime: "",
            showtime2: "",
            location: "公司内网",
            addMenuTempList: [],
            timer: null
        };
    },
    computed: {
        greeting() {
            const hour = new Date().getHours();
            if (hour < 6) {
                return "夜深了";
            }
            if (hour < 9) {
                return "早上好";
            }
            if (hour < 12) {
                return "上午好";
            }
            if (hour < 14) {
                return "中午好";
            }
            if (hour < 18) {
                return "下午好";
            }
            return "晚上好";
        }
    },
    methods: {
        init() {
            this.getMyDoorListFx();
            let user = JSON.parse(Cookies.get("userInfo"));
            this.name = user.nickname;
            this.getNowTime();
            this.timer = setInterval(this.getNowTime, 1000);
            ipInfo().then((res) => {
                if (res.success) {
                    this.location = res.result;
                }
            });
        },
        selectItem(e) {
            if (e.name != undefined && e.name != "null") {
                this.$router.push({
                    name: e.name
                });
            }
        },
        toDaiBanPage() {
            this.$Message.success("正在开发，敬请期待！");
        },
        toFaQiPage() {
            this.$Message.success("正在开发，敬请期待！");
        },
        toJingBanPage() {
            this.$Message.success("正在开发，敬请期待！");
        },
        toOwnMenu() {
            this.$router.push("/myHome");
        },
        getMyDoorListFx() {
            getMyDoorList6().then((res) => {
                this.addMenuTempList = res.result || [];
            });
        },
        getNowTime() {
            this.showtime = this.format(new Date(), "yyyy年MM月dd日");
            this.showtime2 = this.format(new Date(), "HH:mm:ss");
        }
    },
    mounted() {
        this.init();
    },
    beforeUnmount() {
        if (this.timer) {
            clearInterval(this.timer);
        }
    }
};
</script>

<style lang="less" scoped>
.home {
    max-width: 1180px;
    margin: 0 auto;
    padding-bottom: 24px;
}

/* ---------- 概览 ---------- */
.hero {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 24px;
    padding: 22px 4px 30px;
}

.eyebrow {
    margin: 0 0 14px;
    font-size: 11px;
    letter-spacing: 0.24em;
    color: var(--gold-deep);
}

h1 {
    margin: 0 0 10px;
    font-size: 34px;
    line-height: 1.3;
    font-weight: 600;
    letter-spacing: -0.01em;
    color: var(--ink);
}

.hero-meta {
    margin: 0;
    font-size: 13px;
    color: var(--ink-3);
}

.clock {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 4px;
    padding-bottom: 4px;
}

.clock-date {
    font-size: 13px;
    letter-spacing: 0.06em;
    color: var(--ink-3);
}

.clock-time {
    font-size: 30px;
    font-weight: 300;
    letter-spacing: 0.04em;
    color: var(--ink);
    font-variant-numeric: tabular-nums;
}

/* ---------- 常用模块 ---------- */
.panel {
    padding: 26px 28px 24px;
    background: #fff;
    border: 1px solid var(--line);
    border-radius: var(--radius-lg);
    box-shadow: var(--shadow-sm);
}

.panel-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 20px;

    h2 {
        margin: 0 0 6px;
        font-size: 16px;
        font-weight: 600;
        color: var(--ink);
    }

    p {
        margin: 0;
        font-size: 12.5px;
        color: var(--ink-3);
    }
}

.panel-action {
    border: 1px solid var(--line-strong);
    background: #fff;
    color: var(--ink-2);
    font-family: var(--font-sans);
    font-size: 12.5px;
    padding: 7px 14px;
    border-radius: 999px;
    cursor: pointer;
    transition: all 0.18s ease;

    &:hover {
        color: var(--gold-deep);
        border-color: var(--gold);
        background: var(--gold-soft);
    }
}

.chips {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.chip {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 10px 16px;
    border-radius: 10px;
    border: 1px solid var(--line);
    background: var(--surface-2);
    color: var(--ink-2);
    font-family: var(--font-sans);
    font-size: 13px;
    cursor: pointer;
    transition: all 0.18s ease;

    &:hover {
        border-color: var(--gold);
        background: #fff;
        color: var(--ink);
        transform: translateY(-1px);
    }

    &.empty {
        color: #c3bcae;
        background: transparent;
        border-style: dashed;
        cursor: default;

        &:hover {
            transform: none;
            border-color: var(--line);
            color: #c3bcae;
        }
    }
}

.chip-dot {
    width: 5px;
    height: 5px;
    border-radius: 50%;
    background: var(--gold);
    flex: 0 0 auto;
}

.chip.empty .chip-dot {
    background: #d9d3c6;
}

/* ---------- 快捷入口 ---------- */
.quick-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 16px;
    margin-top: 18px;
}

.quick-card {
    position: relative;
    padding: 24px 24px 22px;
    background: #fff;
    border: 1px solid var(--line);
    border-radius: var(--radius-lg);
    box-shadow: var(--shadow-sm);
    cursor: pointer;
    overflow: hidden;
    transition: all 0.22s ease;

    &::after {
        content: "";
        position: absolute;
        left: 0;
        top: 24px;
        bottom: 24px;
        width: 2px;
        background: var(--gold);
        opacity: 0;
        transition: opacity 0.22s ease;
    }

    &:hover {
        transform: translateY(-2px);
        border-color: #ddd5c4;
        box-shadow: 0 16px 36px rgba(23, 23, 23, 0.08);

        &::after {
            opacity: 1;
        }

        .quick-arrow {
            color: var(--gold-deep);
            transform: translateX(3px);
        }
    }

    .quick-kicker {
        display: block;
        font-size: 10px;
        letter-spacing: 0.2em;
        color: var(--ink-3);
        margin-bottom: 14px;
    }

    h3 {
        margin: 0 0 6px;
        font-size: 17px;
        font-weight: 600;
        color: var(--ink);
    }

    p {
        margin: 0;
        font-size: 12.5px;
        color: var(--ink-3);
    }

    .quick-arrow {
        position: absolute;
        right: 22px;
        bottom: 20px;
        font-size: 16px;
        color: #cfc8b9;
        transition: all 0.2s ease;
    }
}

@media (max-width: 900px) {
    .hero {
        flex-direction: column;
        align-items: flex-start;
        gap: 14px;
    }

    .clock {
        align-items: flex-start;
    }

    .quick-grid {
        grid-template-columns: 1fr;
    }
}
</style>
