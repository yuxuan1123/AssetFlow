import { createRouter, createWebHashHistory } from 'vue-router';
import { LoadingBar } from 'view-ui-plus';
import Util from '../libs/util';
import Cookies from 'js-cookie';
import store from '../store';
import { routers } from './router';

export const router = createRouter({
    history: createWebHashHistory(),
    routes: routers
});

router.beforeEach((to, from) => {
    LoadingBar.start();
    Util.title(to.meta.title);
    var name = to.name;
    if (Cookies.get('locking') == '1' && name !== 'locking') {
        return {
            name: 'locking',
            replace: true
        };
    } else if (Cookies.get('locking') == '0' && name == 'locking') {
        return false;
    } else {
        if (!Cookies.get('userInfo') && (name != 'login' && name != 'regist')) {
            return {
                name: 'login'
            };
        } else if (Cookies.get('userInfo') && name == 'login') {
            Util.title();
            return {
                name: 'home_index'
            };
        } else {
            return Util.toDefaultPage([...routers], name, router);
        }
    }
});

router.afterEach((to) => {
    Util.openNewPage(store, to.name, to.params, to.query);
    LoadingBar.finish();
    window.scrollTo(0, 0);
});
