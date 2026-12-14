<template>
<div class="login">
    <!-- 左侧品牌区 -->
    <section class="login-brand">
        <div class="brand-top">
            <img class="brand-mark" src="../assets/logo-min.png" alt="" />
            <span class="brand-name">资产出入库管理系统</span>
        </div>
        <div class="brand-main">
            <p class="eyebrow">ASSET STOCK MANAGEMENT</p>
            <h1>资产有序，<br />管理有据。</h1>
            <p class="brand-sub">入库、领用、审核与盘点，一套系统完成资产全生命周期管理。</p>
            <div class="brand-rule"></div>
            <p class="brand-meta">入库 · 领用 · 审核</p>
        </div>
        <div class="brand-foot">© 2026 - 至今 · 资产出入库管理系统</div>
    </section>

    <!-- 右侧表单区 -->
    <section class="login-panel">
        <div class="form-card">
            <h2>登录控制台</h2>
            <p class="form-hint">使用账号密码或企业微信扫码登录</p>

            <Tabs v-model="tabName" @on-click="changeTabName" class="login-tab">
                <TabPane label="账号密码" name="userAndPassword">
                    <Form ref="usernameLoginForm" :model="form" :rules="usernameLoginFormRules" class="login-form">
                        <FormItem prop="username">
                            <Input v-model="form.username" size="large" clearable placeholder="登录账号" autocomplete="off">
                                <template #prefix><Icon type="md-person" /></template>
                            </Input>
                        </FormItem>
                        <FormItem prop="password">
                            <Input type="password" v-model="form.password" size="large" placeholder="登录密码" password autocomplete="off">
                                <template #prefix><Icon type="md-lock" /></template>
                            </Input>
                        </FormItem>
                        <FormItem prop="imgCode">
                            <div class="captcha-row">
                                <Input v-model="form.imgCode" size="large" clearable placeholder="图形验证码" :maxlength="10" />
                                <div class="captcha-image">
                                    <Spin v-if="loadingCaptcha" fix size="small"></Spin>
                                    <img :src="captchaImg" @click="getCaptchaImg" alt="验证码" />
                                </div>
                            </div>
                        </FormItem>
                    </Form>
                    <div class="form-row">
                        <Checkbox v-model="saveLogin">自动登录</Checkbox>
                        <router-link class="link" to="/regist">没有账号？立即注册</router-link>
                    </div>
                    <Button class="login-btn" type="primary" size="large" :loading="loading" @click="submitLogin" long>
                        {{ loading ? '正在登录...' : '登 录' }}
                    </Button>
                </TabPane>
                <TabPane label="企业微信扫码" name="mobile">
                    <div v-if="tabName === 'mobile'" id="qywxsmqywxsm"></div>
                </TabPane>
            </Tabs>
        </div>
        <p class="compliance">
            <span>帮助</span><i></i><span>隐私</span><i></i><span>条款</span>
            <em>浙ICP备XXXXXXXX号</em>
        </p>
    </section>
</div>
</template>

<script>
import {
    login,
    userInfo,
    initCaptcha,
    drawCodeImage
} from "@/api/index";
import Cookies from "js-cookie";
import util from "@/libs/util.js";
export default {
    components: {
    },
    data() {
        return {
            saoMaFx: false,
            captchaId: "",
            captchaImg: "",
            loadingCaptcha: false,
            error: false,
            tabName: "userAndPassword",
            saveLogin: true,
            loading: false,
            form: {
                username: "admin",
                password: "123456",
                mobile: "",
                code: ""
            },
            usernameLoginFormRules: {
                username: [{
                    required: true,
                    message: "账号不能为空",
                    trigger: "blur"
                }],
                password: [{
                    required: true,
                    message: "密码不能为空",
                    trigger: "blur"
                }],
                imgCode: [{
                    required: true,
                    message: "验证码不能为空",
                    trigger: "blur"
                }]
            }
        };
    },
    methods: {
        getCaptchaImg() {
            this.loadingCaptcha = true;
            initCaptcha().then(res => {
                this.loadingCaptcha = false;
                if (res.success) {
                    this.captchaId = res.result;
                    this.captchaImg = drawCodeImage + this.captchaId;
                }
            });
        },
        changeTabName(e) {
            if (e != "userAndPassword") {
                this.$nextTick(() => {
                    window.WwLogin({
                        "id": "qywxsmqywxsm",
                        "appid": "wwf94bb44e76e308f8",
                        "agentid": "1000002",
                        "redirect_uri": "https://artskyhome.com:8080/%23/login",
                        "state": "ZYH1314520",
                        "href": "",
                    });
                });
            }
        },
        afterLogin(res) {
            let accessToken = res.result;
            this.setStore("accessToken", accessToken);
            userInfo().then((res) => {
                if (res.success) {
                    delete res.result.permissions;
                    let roles = [];
                    res.result.roles.forEach((e) => {
                        roles.push(e.name);
                    });
                    delete res.result.roles;
                    this.setStore("roles", roles);
                    this.setStore("saveLogin", this.saveLogin);
                    if (this.saveLogin) {
                        Cookies.set("userInfo", JSON.stringify(res.result), {
                            expires: 7,
                        });
                    } else {
                        Cookies.set("userInfo", JSON.stringify(res.result));
                    }
                    this.setStore("userInfo", res.result);
                    this.$store.commit("setAvatarPath", res.result.avatar);
                    util.initRouter(this);
                    this.$router.push({
                        name: "home_index",
                    });
                } else {
                    this.loading = false;
                }
            });
        },
        submitLogin() {
            this.$refs.usernameLoginForm.validate(valid => {
                if (valid) {
                    this.loading = true;
                    login({
                        username: this.form.username,
                        password: this.form.password,
                        code: this.form.imgCode,
                        captchaId: this.captchaId,
                        saveLogin: this.saveLogin
                    }).then(res => {
                        if (res.success) {
                            this.afterLogin(res);
                        } else {
                            this.loading = false;
                            this.getCaptchaImg();
                        }
                    });
                }
            });
        }
    },
    mounted() {
        this.getCaptchaImg();
    }
};
</script>

<style lang="less">
.login {
    display: flex;
    min-height: 100vh;
    width: 100%;
    background: var(--bg);

    /* ---------- 左：品牌 ---------- */
    .login-brand {
        position: relative;
        flex: 0 0 48%;
        max-width: 720px;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        padding: 48px 56px 40px;
        background: radial-gradient(circle at 18% 12%, #fffdf7 0%, #f2efe6 52%, #eeeae0 100%);
        border-right: 1px solid var(--line);
        overflow: hidden;

        &::after {
            content: "";
            position: absolute;
            right: -120px;
            bottom: -120px;
            width: 360px;
            height: 360px;
            border-radius: 50%;
            border: 1px solid rgba(176, 141, 87, 0.22);
        }
    }

    .brand-top {
        display: flex;
        align-items: center;
        gap: 12px;
        position: relative;
        z-index: 1;
    }

    .brand-mark {
        height: 30px;
        width: auto;
    }

    .brand-name {
        font-size: 14px;
        font-weight: 600;
        letter-spacing: 0.04em;
        color: var(--ink);
    }

    .brand-main {
        position: relative;
        z-index: 1;
        max-width: 440px;
    }

    .eyebrow {
        margin: 0 0 22px;
        font-size: 11px;
        letter-spacing: 0.24em;
        color: var(--gold-deep);
    }

    h1 {
        margin: 0 0 20px;
        font-size: 46px;
        line-height: 1.28;
        font-weight: 600;
        letter-spacing: -0.01em;
        color: var(--ink);
    }

    .brand-sub {
        margin: 0;
        max-width: 360px;
        font-size: 14px;
        line-height: 1.9;
        color: var(--ink-2);
    }

    .brand-rule {
        width: 56px;
        height: 2px;
        margin: 32px 0 18px;
        background: var(--gold);
    }

    .brand-meta {
        margin: 0;
        font-size: 12px;
        letter-spacing: 0.16em;
        color: var(--ink-3);
    }

    .brand-foot {
        position: relative;
        z-index: 1;
        font-size: 12px;
        color: var(--ink-3);
    }

    /* ---------- 右：表单 ---------- */
    .login-panel {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 48px 24px 32px;
    }

    .form-card {
        width: 100%;
        max-width: 420px;
        padding: 40px 38px 34px;
        background: #fff;
        border: 1px solid var(--line);
        border-radius: 20px;
        box-shadow: var(--shadow);
    }

    h2 {
        margin: 0 0 8px;
        font-size: 24px;
        font-weight: 600;
        letter-spacing: -0.01em;
        color: var(--ink);
    }

    .form-hint {
        margin: 0 0 22px;
        font-size: 13px;
        color: var(--ink-3);
    }

    .login-tab {
        .ivu-tabs-nav-container {
            font-size: 14px;
        }

        .ivu-tabs-nav .ivu-tabs-tab {
            padding: 8px 0;
            margin-right: 28px;
        }

        .ivu-tabs-ink-bar {
            width: 28px !important;
            height: 2px;
        }

        .ivu-tabs-bar {
            margin-bottom: 24px;
        }
    }

    .login-form {
        .ivu-form-item {
            margin-bottom: 18px;
        }

        .ivu-input-large {
            height: 46px;
            line-height: 46px;
            font-size: 14px;
        }

        .ivu-input-prefix {
            width: 36px;
            line-height: 44px;
        }

        .ivu-input-prefix i {
            font-size: 16px;
            color: #b7b0a3;
            line-height: 44px;
        }
    }

    .captcha-row {
        display: flex;
        align-items: center;
        gap: 12px;

        .ivu-input-wrapper {
            flex: 1;
        }
    }

    .captcha-image {
        position: relative;
        width: 108px;
        height: 46px;
        flex: 0 0 108px;
        border: 1px solid var(--line);
        border-radius: 8px;
        overflow: hidden;
        background: var(--surface-2);

        img {
            width: 100%;
            height: 100%;
            object-fit: contain;
            cursor: pointer;
            display: block;
        }
    }

    .form-row {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin: 4px 0 22px;
    }

    .link {
        font-size: 13px;
        color: var(--gold-deep);
    }

    .login-btn {
        width: 100%;
        height: 48px;
        font-size: 15px;
        letter-spacing: 0.32em;
        border-radius: 10px;
        background: var(--gold);
        border-color: var(--gold);
        box-shadow: 0 10px 24px rgba(176, 141, 87, 0.24);

        &:hover,
        &:focus {
            background: var(--gold-deep);
            border-color: var(--gold-deep);
        }
    }

    .compliance {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-top: 26px;
        font-size: 12px;
        color: var(--ink-3);

        i {
            width: 1px;
            height: 10px;
            background: var(--line-strong);
        }

        em {
            font-style: normal;
            margin-left: 6px;
            color: #bdb6a8;
        }
    }
}

@media (max-width: 960px) {
    .login {
        .login-brand {
            display: none;
        }

        .login-panel {
            padding: 32px 18px;
        }

        .form-card {
            padding: 32px 24px;
            box-shadow: none;
        }
    }
}
</style>
