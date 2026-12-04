/**
 * 通用工具类
 */
export class Tool {
  /**
   * 深拷贝对象：复制一份数据，避免修改副本时影响原数据（如编辑弹窗中修改表单）
   */
  static copy(obj: any) {
    return JSON.parse(JSON.stringify(obj))
  }

  /**
   * 将一维数组转换为树形结构（无限级分类）
   * @param list 扁平分类数据（含 parent 字段）
   * @param parentId 父id，顶级分类的 parent 为 0
   * 例如：Tool.array2Tree(data.content, 0) 返回 [{id,parent,name,sort,children:[...]}, ...]
   */
  static array2Tree(list: any[], parentId: any): any[] {
    const tree: any[] = []
    for (const item of list) {
      // 找到父id等于当前parentId的分类
      if (String(item.parent) === String(parentId)) {
        // 递归查找该分类下的子分类
        const children = Tool.array2Tree(list, item.id)
        if (children.length > 0) {
          item.children = children
        }
        tree.push(item)
      }
    }
    return tree
  }

  /**
   * 判断对象/字符串/数组是否非空
   */
  static isNotEmpty(obj: any) {
    if (obj === null || obj === undefined || obj === '') {
      return false
    }
    if (Array.isArray(obj)) {
      return obj.length > 0
    }
    if (typeof obj === 'object') {
      return Object.keys(obj).length > 0
    }
    return true
  }

  /**
   * 判断对象/字符串/数组是否为空
   */
  static isEmpty(obj: any) {
    return !Tool.isNotEmpty(obj)
  }

  /**
   * 生成指定长度的随机字符串（如WebSocket客户端的token）
   * @param len 生成长度
   * @param radix 字符集基数（默认62：数字+大小写字母）
   */
  static uuid(len: number, radix = 62) {
    const chars = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz'.split('')
    const uuid: string[] = []
    radix = radix || chars.length
    if (len) {
      for (let i = 0; i < len; i++) uuid[i] = chars[0 | Math.random() * radix]
    } else {
      let r
      uuid[8] = uuid[13] = uuid[18] = uuid[23] = '-'
      uuid[14] = '4'
      for (let i = 0; i < 36; i++) {
        if (!uuid[i]) {
          r = 0 | Math.random() * 16
          uuid[i] = chars[(i == 19) ? (r & 0x3) | 0x8 : r]
        }
      }
    }
    return uuid.join('')
  }
}
