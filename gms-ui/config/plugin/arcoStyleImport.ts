/**
 * Theme import
 * 样式按需引入
 * https://github.com/arco-design/arco-plugins/blob/main/packages/plugin-vite-vue/README.md
 * https://arco.design/vue/docs/start
 */
import { vitePluginForArco } from '@arco-plugins/vite-vue';

export default function configArcoStyleImportPlugin() {
  // style: 'css' 使用 Arco 预编译 CSS，避免开发环境首次访问时编译全量 arco.less（约 15 秒）
  const arcoResolverPlugin = vitePluginForArco({ style: 'css' });
  return arcoResolverPlugin;
}
