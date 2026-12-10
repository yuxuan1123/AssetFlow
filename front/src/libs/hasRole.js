import { getStore } from './storage';

const hasRole = {
    install (app, options) {
        app.directive('hasRole', {
            mounted (el, binding) {
                let roles = getStore("roles");
                if (roles && !roles.includes(binding.value)) {
                    if (el.parentNode) {
                        el.parentNode.removeChild(el);
                    }
                }
            }
        });
    }
};

export default hasRole;
