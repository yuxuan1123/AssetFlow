# asset-stock 前端 Vue2 → Vue3 迁移清单

> 基于 `E:/Project/asset-stock/front` 源码逐项扫描生成，覆盖所有 Vue2 特有写法及需要修改的依赖、API 和模板语法。

## 一、现状统计

| 项目 | 数量 | 扫描范围 |
|---|---|---|
| Vue 文件总数 | 103 个 | `front/src/**/*.vue` |
| View UI 组件种类 | 39 种 | 模板里 `<Button>` 等标签 |
| View UI 组件使用次数 | 1548 次 | 全部 `.vue` 模板 |
| `Vue.prototype` 挂载全局方法 | 10 处 | `main.js` |
| `Vue.use` 插件注册 | 7 处 | `main.js` / `router/index.js` / `store/index.js` |
| `Vue.directive` 自定义指令 | 2 处 | `hasPermission.js` / `hasRole.js` |
| `new Vue()` 入口 | 1 处 | `main.js` |
| `slot="xxx"` 命名插槽 | 92 处 | 全部 `.vue` |
| `slot-scope` 作用域插槽 | 12 处 | 集中在 `views/code/vue/index.vue` |
| `@on-*` View UI 自定义事件 | 219 处 | 全部 `.vue`（如 `@on-click`） |
| `v-model` | 352 处 | 全部 `.vue` |
| `this.$store` | 50 处 | 全部 `.vue` |
| `this.$router` / `this.$route` | 41 处 | 全部 `.vue` |
| `require()` 图片加载 | 6 处 | `main.js` 等 |

---

## 二、依赖包升级对照表

| 当前依赖 | 当前版本 | Vue3 替代方案 | 改动量 | 说明 |
|---|---|---|---|---|
| `vue` | 2.6.14 | `vue` ^3.4.x | 大 | 核心框架，所有组件需适配 |
| `view-design` | 4.7.0 | `view-ui-plus` ^1.6.x | **极大** | View UI 官方无 Vue3 版，需换 View UI Plus（iView 团队出品），39 种组件 API 有大量差异 |
| `vue-router` | 3.5.4 | `vue-router` ^4.3.x | 中 | 路由 API 完全重写，见第四节 |
| `vuex` | 3.6.2 | `pinia` ^2.1.x 或 `vuex` ^4.1.x | 中 | 推荐 Pinia，或最小改动用 Vuex 4 |
| `vuedraggable` | 2.24.3 | `vuedraggable` ^4.1.0 | 小 | 4.x 支持 Vue3，API 基本不变 |
| `vue-awesome` | 4.5.0 | `@fortawesome/vue-fontawesome` 或内联 SVG | 中 | 原库不支持 Vue3，图标需替换 |
| `vue-lazyload` | 1.3.4 | `vue-lazyload` ^3.x | 小 | 3.x 支持 Vue3 |
| `vue-clipboard2` | 0.3.3 | `vue-clipboard3` 或 `navigator.clipboard` | 小 | 原库不支持 Vue3 |
| `@vue/cli-service` | 4.5.17 | `vite` ^5.x（推荐）或 Vue CLI 5 | 中 | Vite 需重写 `vue.config.js` |
| `vue-template-compiler` | 2.6.14 | `@vue/compiler-sfc` | 小 | Vue3 用新编译器，旧的删除 |
| `@vue/cli-plugin-*` | 4.5.17 | 删除，改用 Vite 插件 | 中 | babel/router/vuex 插件不需要了 |
| `compression-webpack-plugin` | 3.0.0 | `vite-plugin-compression` | 小 | Vite 下换插件 |
| `axios` | 0.27.2 | 保持不变或升 1.x | 小 | 非 Vue 专属，可不动 |
| `less` / `less-loader` | 3.10.3 / 5.0.0 | 保持或升级 | 小 | Vite 下 less-loader 由 Vite 内置处理 |

---

## 三、应用入口 `main.js` 改造表

| 行号 | Vue2 写法 | Vue3 写法 | 说明 |
|---|---|---|---|
| 1 | `import Vue from 'vue'` | `import { createApp } from 'vue'` | 不再导入 Vue 构造器 |
| 2-3 | `import ViewUI from 'view-design'` + CSS | `import ViewUIPlus from 'view-ui-plus'` + 对应 CSS | 组件库整体替换 |
| 7 | `import Icon from 'vue-awesome/components/Icon'` | 换 FontAwesome 组件或删除 | 图标库替换 |
| 16-17 | `Vue.config.silent = true` / `Vue.config.productionTip` | `app.config.errorHandler = ...`（按需） | Vue3 移除了 silent/productionTip |
| 18-21 | `Vue.use(VueLazyload, {...})` | `app.use(VueLazyload, {...})` | 插件注册方式变 |
| 22 | `Vue.use(ViewUI)` | `app.use(ViewUIPlus)` | 组件库注册 |
| 23 | `Vue.component('icon', Icon)` | `app.component('icon', Icon)` | 全局组件注册 |
| 24-26 | `Vue.use(VueClipboard)` / `Vue.use(hasPermission)` / `Vue.use(hasRole)` | `app.use(...)` | 插件注册 |
| 27-36 | `Vue.prototype.getRequest = ...`（10 处） | `app.config.globalProperties.getRequest = ...`（10 处逐个改） | Vue3 用 `globalProperties` 替代 prototype |
| 38-52 | `new Vue({ el: '#app', router, store, render: h => h(App) })` | `const app = createApp(App); app.use(router); app.use(store); app.mount('#app')` | 应用创建方式完全重写 |
| 43-45 | `data: { currentPageName: '' }` 挂在根实例 | 移到 App.vue 的 `setup()` 或 Pinia | Vue3 根实例不再这样用 data |
| 46-51 | `mounted()` 里调 `util.initRouter(this)` | `onMounted(() => util.initRouter(proxy))` | Composition API 或保持 Options API |

---

## 四、路由 `router/index.js` 改造表

| 行号 | Vue2 写法 | Vue3 写法 | 说明 |
|---|---|---|---|
| 1 | `import Vue from 'vue'` | 删除 | —— |
| 2 | `import ViewUI from 'view-design'` → `ViewUI.LoadingBar` | `import { LoadingBar } from 'view-ui-plus'` | LoadingBar 导入方式变 |
| 4 | `import VueRouter from 'vue-router'` | `import { createRouter, createWebHashHistory } from 'vue-router'` | —— |
| 8 | `Vue.use(VueRouter)` | 删除 | Vue Router 4 不需要 `use` |
| 9-12 | 重写 `VueRouter.prototype.push` 捕获重复导航异常 | 删除 | Vue Router 4 的 push 返回 Promise，重复导航不再抛错 |
| 14-17 | `const RouterConfig = { routes: routers }` | `const router = createRouter({ history: createWebHashHistory(), routes: routers })` | 必须显式指定 history 模式 |
| 19 | `new VueRouter(RouterConfig)` | 用上面的 `createRouter` | —— |
| 21-46 | `router.beforeEach((to, from, next) => {...})` | `router.beforeEach((to, from) => {...})`，用 `return` 替代 `next()` | Vue Router 4 的 next 是可选的，推荐直接 return |
| 49 | `Util.openNewPage(router.app, ...)` | `router.app` 在 Vue Router 4 中已移除，需用 `app` 实例替代 | 需重构 `Util.openNewPage` |

---

## 五、组件库 View UI → View UI Plus 改造表（**最大工作量**）

### 5.1 通用差异

| 项目 | Vue2 (View UI) | Vue3 (View UI Plus) | 影响范围 |
|---|---|---|---|
| 包名 | `view-design` | `view-ui-plus` | 全部 import |
| CSS 路径 | `view-design/dist/styles/iview.css` | `view-ui-plus/dist/styles/viewuiplus.css` | `main.js` |
| 组件注册 | `Vue.use(ViewUI)` | `app.use(ViewUIPlus)` | `main.js` |
| 按需引入 | `import { Message } from 'view-design'` | `import { Message } from 'view-ui-plus'` | `libs/axios.js` 等 |
| 事件名 | `@on-click`、`@on-change` | 部分保留 `on-`，部分改为标准 `@click`/`@change`，需逐个对照文档 | 219 处 |
| Table 列渲染 | `slot-scope="{ row }" slot="xxx"` | `<template #xxx="{ row }">` | 12 处 |
| 命名插槽 | `<div slot="top">` | `<template #top><div>...</div></template>` | 92 处 |
| Modal / Drawer | `v-model` 控制显示 | 仍支持 `v-model`，但部分 prop 名变化 | 需逐个检查 |
| Form 校验 | `this.$refs.form.validate()` | 仍可用，但 ref 用法改为 `ref` + `getCurrentInstance` | 需检查 |

### 5.2 高频组件核对清单

| 组件 | 使用次数 | 主要风险点 |
|---|---|---|
| `Button` | 248 | 低，API 基本一致 |
| `FormItem` | 234 | 中，`prop` / `label` 用法基本一致，校验规则需测 |
| `Input` | 213 | 中，`prefix` 插槽写法需改为 `#prefix` |
| `Form` | 189 | 中，`model` / `rules` 一致，校验回调需测 |
| `Row` / `Col` | 195 | 低，栅格 API 一致 |
| `Icon` | 95 | 高，`vue-awesome` 图标库需整体替换 |
| `Card` | 53 | 低 |
| `InputNumber` | 44 | 低 |
| `Table` | 33 | **高**，列定义、slot-scope、分页、排序 API 差异大 |
| `Select` / `Option` | 32+ | 中，事件名可能变 |
| `Page` | 30 | 中，`@on-change` 需核对 |
| `Modal` / `Drawer` | 30 | 中，slot 和事件需核对 |
| `Tabs` / `TabPane` | 20+ | 中 |
| `Dropdown` | 多处 | 中 |
| `Spin` / `Loading` | 多处 | 低 |

---

## 六、模板语法改造表

| 语法 | Vue2 写法 | Vue3 写法 | 出现位置 |
|---|---|---|---|
| 命名插槽 | `<div slot="top">...</div>` | `<template #top><div>...</div></template>` | 92 处，如 `Main.vue:5`、`login.vue:22` |
| 作用域插槽 | `<template slot-scope="{ row }" slot="field">` | `<template #field="{ row }">` | 12 处，`views/code/vue/index.vue:17-89` |
| 事件修饰符 | `@click.native` | `@click`（Vue3 移除 .native） | 需全局搜索 |
| `v-model` 自定义组件 | `value` prop + `input` 事件 | `modelValue` prop + `update:modelValue` 事件 | 352 处中自定义组件部分 |
| `keep-alive` | `<keep-alive :include="cachePage">` | `<router-view v-slot="{ Component }">` + `<KeepAlive>` | `Main.vue:92` |
| `key` 位置 | 放在 `template` 上 | 放在内层的 `router-view` 上 | 配合 keep-alive |

---

## 七、全局 API 与实例属性改造表

| Vue2 API | 出现次数 | Vue3 替代 | 文件 |
|---|---|---|---|
| `Vue.prototype.xxx = ...` | 10 | `app.config.globalProperties.xxx = ...` | `main.js:27-36` |
| `this.$store` | 50 | `useStore()` 或保持 Options API 的 `this.$store` | 全部 `.vue` |
| `this.$router` / `this.$route` | 41 | `useRouter()` / `useRoute()` 或保持 Options API | 全部 `.vue` |
| `this.$Message` / `$Modal` | 0（当前用 `import { Message }`） | 从 `view-ui-plus` 导入，或用 `getCurrentInstance().proxy.$Message` | `libs/axios.js` |
| `require('./assets/xxx.png')` | 6 | `import xxx from './assets/xxx.png'` | `main.js:19-20` 等 |
| `filters: {}` | 0 | Vue3 移除 filters，改用 `computed` 或方法 | 本项目无 |
| 事件总线 `$on/$off` | 0 | 用 `mitt` | 本项目无 |
| `.sync` 修饰符 | 0 | 改用 `v-model:xxx` | 本项目无 |

---

## 八、自定义指令改造表

| 文件 | Vue2 写法 | Vue3 写法 | 说明 |
|---|---|---|---|
| `libs/hasPermission.js:3-10` | `Vue.directive('has', { inserted(el, binding, vnode) {...} })` | `app.directive('has', { mounted(el, binding, vnode) {...} })` | 钩子 `inserted` → `mounted`；`vnode.context.$route` 需用 `useRoute()` 或 `binding.instance.$route` |
| `libs/hasRole.js:5-13` | `Vue.directive('hasRole', { inserted(el, binding) {...} })` | `app.directive('hasRole', { mounted(el, binding) {...} })` | 同上 |

> 使用方式 `v-has="'xxx'"` / `v-hasRole="'xxx'"` 的模板写法不变。

---

## 九、状态管理改造表

| 文件 | Vue2 写法 | Vue3 写法（Vuex 4，最小改动） | Vue3 写法（Pinia，推荐） |
|---|---|---|---|
| `store/index.js:1,7` | `import Vue from 'vue'` + `Vue.use(Vuex)` | `import { createStore } from 'vuex'` | `import { createPinia } from 'pinia'` |
| `store/index.js:9` | `new Vuex.Store({...})` | `createStore({...})` | `createPinia()` |
| `store/modules/app.js` / `user.js` | `state: {}` | `state: () => ({})` | `defineStore('app', { state: () => ({}) })` |
| 组件中 `this.$store.state.xxx` | Options API | 保持不变 | `useAppStore().xxx` |
| 组件中 `this.$store.commit('xxx')` | Options API | 保持不变 | `useAppStore().xxxAction()` |

---

## 十、HTTP 封装改造表

| 文件:行号 | Vue2 写法 | Vue3 写法 | 说明 |
|---|---|---|---|
| `libs/axios.js:4` | `import { Message } from 'view-design'` | `import { Message } from 'view-ui-plus'` | 组件库替换 |
| `libs/axios.js:23` | `router.history.current.name` | `router.currentRoute.value.name` | Vue Router 4 的 currentRoute 是 Ref |
| `libs/axios.js:29` | `router.push('/login')` | 保持不变（需 catch 重复导航） | —— |
| `libs/util.js` | 内部可能用 `router.app`、`this.$router` | 检查并替换为传入的 router 实例 | 需逐行核对 |

---

## 十一、构建配置改造表（`vue.config.js` → `vite.config.js`）

| 配置项 | Vue2 (Vue CLI) | Vue3 (Vite) |
|---|---|---|
| 开发服务器 | `devServer: { host, port: 8080 }` | `server: { host, port: 8080 }` |
| 代理 | `devServer.proxy['/zwz'] = { target: 'http://127.0.0.1:8081' }` | `server.proxy['/zwz'] = { target: 'http://127.0.0.1:8081', changeOrigin: true }` |
| 压缩插件 | `CompressionPlugin` from `compression-webpack-plugin` | `vite-plugin-compression` |
| `productionSourceMap` | `false` | `build.sourcemap: false` |
| 路径别名 `@` | Vue CLI 默认支持 | `resolve.alias: { '@': path.resolve(__dirname, 'src') }` |
| `require()` 图片 | Webpack 支持 | Vite 需改 `import` 或 `new URL('./x.png', import.meta.url).href` |
| 入口 HTML | `public/index.html` | 根目录 `index.html` |
| 环境变量 | `process.env.VUE_APP_*` | `import.meta.env.VITE_*` |

---

## 十二、按优先级的迁移顺序建议

| 阶段 | 任务 | 涉及文件 | 预估工作量 |
|---|---|---|---|
| 1 | 依赖包升级 + 构建工具切换到 Vite | `package.json`、新建 `vite.config.js`、删 `vue.config.js` | 0.5 天 |
| 2 | 应用入口 + 路由 + 状态管理改造 | `main.js`、`router/index.js`、`store/*` | 1 天 |
| 3 | 组件库替换（View UI → View UI Plus） | 103 个 `.vue`，重点 `Table`/`Form`/`Input` | 3-5 天 |
| 4 | 模板语法（slot、slot-scope、事件名） | `Main.vue`、`login.vue`、`regist.vue`、`views/code/vue/index.vue` 等 | 2 天 |
| 5 | 自定义指令 + HTTP 封装 + util 工具 | `libs/hasPermission.js`、`hasRole.js`、`axios.js`、`util.js` | 0.5 天 |
| 6 | 回归测试与修复 | 全系统 | 2-3 天 |

**合计预估：约 9-12 个工作日**（熟悉 Vue3 的前提下）。

---

## 十三、快速检查命令

迁移过程中可用以下命令统计剩余未改的 Vue2 写法：

```powershell
cd E:/Project/asset-stock/front/src
$files = Get-ChildItem . -Recurse -Include '*.vue','*.js' -File
$pat = @{
 'Vue.prototype'='Vue\.prototype\.'; 'new Vue'='new Vue\('; 'Vue.use'='Vue\.use\(';
 'slot='='slot="'; 'slot-scope'='slot-scope'; '@on-*'='@on-[a-z-]+';
 'this.$store'='this\.\$store'; 'require()'='require\('
}
foreach($k in $pat.Keys){ $n=0; foreach($f in $files){ $c=Get-Content $f.FullName -Raw -Encoding UTF8; $n += ([regex]::Matches($c,$pat[$k])).Count }; "{0}: {1}" -f $k,$n }
```

目标：迁移完成后所有计数归零（`@on-*` 视 View UI Plus 兼容情况而定）。

---

## 十四、Swagger API 文档适配

> `asset-stock` 后端**带了 Swagger 依赖和注解，但没有启用**。前端迁移到 Vue3 后，无论用不用 Swagger，都建议把 API 文档配起来，方便对照接口调试。

### 14.1 现状检查

| 检查项 | 结果 | 证据 |
|---|---|---|
| `springfox-swagger2` 依赖 | ✅ 有（3.0.0） | `back/pom.xml:119-124` |
| Swagger 注解（`@Api`/`@ApiOperation`/`@ApiModel`） | ✅ 100+ 处 | 所有 Controller 和 Entity |
| `springfox-swagger-ui` 依赖（UI 页面） | ❌ 没有 | `pom.xml` 中无 |
| Swagger 配置类（`@EnableSwagger2` + `Docket`） | ❌ 没有 | `back/src/main/java` 中搜索为 0 |
| Security 放行 Swagger 路径 | ❌ 没有 | 访问 `/swagger-ui.html` 被 302 到 `/zwz/common/needLogin` |
| `/v2/api-docs` 直接访问 | ❌ 被拦截 | 302 跳转到登录 |

### 14.2 启用 Swagger 的三步改造

**第 1 步：`pom.xml` 加 UI 依赖**

```xml
<!-- 在 springfox-swagger2 后面加 -->
<dependency>
    <groupId>io.springfox</groupId>
    <artifactId>springfox-swagger-ui</artifactId>
    <version>3.0.0</version>
</dependency>
```

**第 2 步：新建 Swagger 配置类**

路径：`back/src/main/java/cn/zwz/basics/config/SwaggerConfig.java`

```java
package cn.zwz.basics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SwaggerConfig {
    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("cn.zwz"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("资产出入库管理系统 API")
                .description("asset-stock 接口文档")
                .version("1.0")
                .build();
    }
}
```

**第 3 步：放行 Swagger 路径（二选一）**

方式 A — 改 `application.yml` 的 `release.authentication`，追加：

```yaml
release:
  authentication:
    - /swagger-ui.html
    - /swagger-resources/**
    - /v2/api-docs
    - /webjars/**
    - /doc.html
```

方式 B — 改 `WebSecurityConfig.java:93-96`，在 `.anyRequest().authenticated()` 前加：

```java
.antMatchers("/swagger-ui.html", "/swagger-resources/**",
             "/v2/api-docs", "/webjars/**").permitAll()
```

> 注意：项目有自定义的 `MyFilterSecurityInterceptor` 动态权限拦截，如果加了上面的白名单还是被拦，需要在该拦截器里同样放行 Swagger 路径。

### 14.3 启动后访问地址

| 地址 | 用途 |
|---|---|
| `http://localhost:8081/swagger-ui.html` | Swagger UI 页面（在线调试接口） |
| `http://localhost:8081/v2/api-docs` | OpenAPI JSON（可导入 Postman/Apifox） |
| `http://localhost:8081/swagger-resources` | 资源列表 |

> 后端 context-path 是 `/`，所以路径前**不需要**加 `/zwz`。

### 14.4 Vue3 前端迁移时如何使用 Swagger

| 场景 | 做法 |
|---|---|
| 迁移后验证接口是否调对 | 打开 Swagger UI，找到对应接口，对比 URL、请求方法、参数名 |
| 自动生成前端 API 代码 | 用 `/v2/api-docs` 导入 Apifox/Postman，或生成 TypeScript 客户端 |
| 检查 View UI Plus 替换后的请求变化 | Swagger 只看后端契约，前端请求参数应保持一致 |
| 调试 401/403 | Swagger UI 右上角 Authorize 填入 `accessToken` 请求头 |

### 14.5 与 Vue3 迁移的关系

Swagger 适配**独立于前端框架**，属于后端增强，两者可以并行：

| 维度 | Vue3 迁移 | Swagger 适配 |
|---|---|---|
| 影响范围 | `front/` 103 个 Vue 文件 | `back/` 2-3 个文件 |
| 是否互相阻塞 | 否 | 否 |
| 建议顺序 | 先做 Swagger（半天），用文档校对接口，再做 Vue3 迁移 | 先做 |

**建议**：先花半天启用 Swagger，迁移 Vue3 时随时对照接口文档，避免改错请求参数。
