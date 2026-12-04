module.exports = {
  root: true,
  env: {
    node: true
  },
  'extends': [
    'plugin:vue/vue3-essential',
    'eslint:recommended',
    '@vue/typescript/recommended'
  ],
  parserOptions: {
    ecmaVersion: 2020
  },
  // Vue 3 SFC 编译宏，由 @vue/compiler-sfc 注入，需声明为全局避免 no-undef 误报
  globals: {
    defineProps: 'readonly',
    defineEmits: 'readonly',
    defineExpose: 'readonly',
    defineSlots: 'readonly',
    withDefaults: 'readonly'
  },
// 规则
  rules: {
    'no-console': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    'no-debugger': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    'vue/multi-word-component-names' : 'off',
    'vue/no-unused-components' : 'off',
    'vue/no-unused-vars' : 'off',
    '@typescript-eslint/no-var-requires' : 'off',
    // 实训项目允许使用 any 类型，不再产生 no-explicit-any 警告
    '@typescript-eslint/no-explicit-any' : 'off',
    // 定义了但暂时没用的变量（如表格 record）不报警告
    '@typescript-eslint/no-unused-vars' : 'off'
  }
}
