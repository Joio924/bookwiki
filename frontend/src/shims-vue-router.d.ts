declare module 'vue-router' {
  // 这里可以先留空，或者声明你需要的接口
  export function createRouter(options: any): any;
  export function createWebHistory(base?: string): any;
  export interface RouteRecordRaw {
    path: string;
    name?: string | symbol;
    component?: any;
    children?: RouteRecordRaw[];
    // ...其他属性
  }
}