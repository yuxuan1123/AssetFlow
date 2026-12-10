/**
 * 复制到剪贴板指令，替代不支持 Vue3 的 vue-clipboard2
 * 用法：
 *   v-clipboard:copy="要复制的文本或返回文本的函数"
 *   v-clipboard:success="复制成功回调"
 *   v-clipboard:error="复制失败回调"
 */

const copyText = (text) => {
    if (navigator.clipboard && window.isSecureContext) {
        return navigator.clipboard.writeText(text);
    }
    return new Promise((resolve, reject) => {
        try {
            const textarea = document.createElement('textarea');
            textarea.value = text;
            textarea.setAttribute('readonly', '');
            textarea.style.position = 'absolute';
            textarea.style.left = '-9999px';
            document.body.appendChild(textarea);
            textarea.select();
            const success = document.execCommand('copy');
            document.body.removeChild(textarea);
            success ? resolve() : reject(new Error('复制失败'));
        } catch (e) {
            reject(e);
        }
    });
};

const toFunction = (value) => (typeof value === 'function' ? value : null);

const clipboard = {
    install(app) {
        app.directive('clipboard', {
            mounted(el, binding) {
                if (binding.arg === 'copy') {
                    el._clipboardValue = binding.value;
                    el._clipboardCopy = () => {
                        const value = el._clipboardValue;
                        const text = typeof value === 'function' ? value() : value;
                        copyText(text).then(() => {
                            if (el._clipboardSuccess) {
                                el._clipboardSuccess();
                            }
                        }).catch((err) => {
                            if (el._clipboardError) {
                                el._clipboardError(err);
                            }
                        });
                    };
                    el.addEventListener('click', el._clipboardCopy);
                } else if (binding.arg === 'success') {
                    el._clipboardSuccess = toFunction(binding.value);
                } else if (binding.arg === 'error') {
                    el._clipboardError = toFunction(binding.value);
                }
            },
            updated(el, binding) {
                if (binding.arg === 'copy') {
                    el._clipboardValue = binding.value;
                } else if (binding.arg === 'success') {
                    el._clipboardSuccess = toFunction(binding.value);
                } else if (binding.arg === 'error') {
                    el._clipboardError = toFunction(binding.value);
                }
            },
            unmounted(el) {
                if (el._clipboardCopy) {
                    el.removeEventListener('click', el._clipboardCopy);
                    delete el._clipboardCopy;
                }
                delete el._clipboardValue;
                delete el._clipboardSuccess;
                delete el._clipboardError;
            }
        });
    }
};

export default clipboard;
