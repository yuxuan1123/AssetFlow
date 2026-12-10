const hasPermission = {
    install (app, options) {
        app.directive('has', {
            mounted (el, binding) {
                const instance = binding.instance;
                const route = instance && instance.$route;
                let permTypes = route && route.meta ? route.meta.permTypes : null;
                if (permTypes && !permTypes.includes(binding.value)) {
                    if (el.parentNode) {
                        el.parentNode.removeChild(el);
                    }
                }
            }
        });
    }
};

export default hasPermission;
