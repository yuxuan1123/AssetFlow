import { createApp } from 'vue';
import ViewUIPlus from 'view-ui-plus';
import 'view-ui-plus/dist/styles/viewuiplus.css';
import './styles/theme.less';
import App from './App.vue';
import { router } from './router/index';
import store from './store';
import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';
import { setStore, getStore, removeStore } from '@/libs/storage';
import { format } from "date-fns";
import hasPermission from '@/libs/hasPermission';
import hasRole from '@/libs/hasRole';
import VueLazyload from 'vue-lazyload';
import clipboard from '@/libs/clipboard';
import imgError from './assets/img-error.png';
import loadingImg from './assets/loading2.gif';

const app = createApp(App);

app.use(VueLazyload, {
    error: imgError,
    loading: loadingImg
});
app.use(ViewUIPlus);

// View UI Plus 表格的列宽重算会被 resize 观察器、滚动条状态监听反复触发，
// 相同条件下重复重算会导致列宽与表格宽度反复变化（缓慢缩小、左移、右侧留白）。
// 这里按「容器宽度 + 滚动条状态 + 数据量 + 列配置」做收敛保护，条件未变时不再重算。
const TableComponent = app.component('Table');
if (TableComponent && TableComponent.methods && TableComponent.methods.handleResize) {
    const originalHandleResize = TableComponent.methods.handleResize;
    TableComponent.methods.handleResize = function (...args) {
        const columns = this.cloneColumns || [];
        const resizeKey = [
            this.$el ? this.$el.offsetWidth : 0,
            this.showVerticalScrollBar ? 1 : 0,
            this.showHorizontalScrollBar ? 1 : 0,
            this.bodyHeight || 0,
            this.data ? this.data.length : 0,
            columns.map(col => (col.width || 0) + '/' + (col.minWidth || 0)).join(',')
        ].join('|');
        if (this.__tableResizeKey === resizeKey) {
            return;
        }
        this.__tableResizeKey = resizeKey;
        return originalHandleResize.apply(this, args);
    };
}

// Vue 3 的 h() 不再把字符串解析为已注册组件，render 函数通过该注册表获取组件
window.__VUI__ = {
    Button: app.component("Button"),
    Icon: app.component("Icon"),
    Tag: app.component("Tag"),
    Tooltip: app.component("Tooltip"),
    Avatar: app.component("Avatar")
};
app.use(clipboard);
app.use(hasPermission);
app.use(hasRole);

app.config.globalProperties.getRequest = getRequest;
app.config.globalProperties.postRequest = postRequest;
app.config.globalProperties.putRequest = putRequest;
app.config.globalProperties.postBodyRequest = postBodyRequest;
app.config.globalProperties.getNoAuthRequest = getNoAuthRequest;
app.config.globalProperties.postNoAuthRequest = postNoAuthRequest;
app.config.globalProperties.setStore = setStore;
app.config.globalProperties.getStore = getStore;
app.config.globalProperties.removeStore = removeStore;
app.config.globalProperties.format = format;

app.use(router);
app.use(store);

app.mount('#app');
