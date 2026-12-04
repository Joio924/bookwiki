const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  // fork-ts-checker 会 fork 子进程做类型检查，在受限环境（CI 容器 / 无权限终端）里会 spawn EPERM。
  // 需要时用 SKIP_TYPECHECK=1 跳过，正常开发不设置该变量，行为不变。
  chainWebpack: (config) => {
    if (process.env.SKIP_TYPECHECK === '1') {
      config.plugins.delete('fork-ts-checker');
    }
  },
  devServer: {
    // 开发服务器默认不带缓存头，浏览器会"猜"着缓存 app.js，改完界面刷新还是旧样子。
    // 演示项目统一关掉缓存，保证每次刷新拿到的都是最新代码。
    headers: {
      'Cache-Control': 'no-store, no-cache, must-revalidate'
    },
    client: {
      overlay: {
        errors: true,
        warnings: false,
        // 屏蔽 ResizeObserver 无害循环警告（开发模式常见），保留其他真实运行时错误
        runtimeErrors: (error) => {
          if (error && error.message && error.message.indexOf('ResizeObserver loop') > -1) {
            return false;
          }
          return true;
        }
      }
    }
  }
})
