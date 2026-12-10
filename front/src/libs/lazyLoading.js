// 动态加载 views 下的组件（Vite 使用 import.meta.glob 收集）
const modules = import.meta.glob('../views/**/*.vue');

export default (url) => () => {
    const loader = modules[`../views/${url}.vue`];
    if (!loader) {
        return Promise.reject(new Error(`未找到组件：views/${url}.vue`));
    }
    return loader();
};
