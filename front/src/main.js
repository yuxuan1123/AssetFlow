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
