/**
 * XSS 防护工具
 * 
 * 用于过滤和转义用户输入，防止 XSS 攻击
 */

/**
 * HTML 实体编码映射
 */
const HTML_ENTITIES: Record<string, string> = {
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#x27;',
  '/': '&#x2F;',
  '`': '&#x60;',
  '=': '&#x3D;',
}

/**
 * 转义 HTML 特殊字符
 * @param str 原始字符串
 * @returns 转义后的字符串
 */
export function escapeHtml(str: string): string {
  if (!str || typeof str !== 'string') {
    return ''
  }
  return str.replace(/[&<>"'`=/]/g, (char) => HTML_ENTITIES[char] || char)
}

/**
 * 解码 HTML 实体
 * @param str 编码后的字符串
 * @returns 解码后的字符串
 */
export function unescapeHtml(str: string): string {
  if (!str || typeof str !== 'string') {
    return ''
  }
  
  const entities: Record<string, string> = {
    '&amp;': '&',
    '&lt;': '<',
    '&gt;': '>',
    '&quot;': '"',
    '&#x27;': "'",
    '&#x2F;': '/',
    '&#x60;': '`',
    '&#x3D;': '=',
    '&nbsp;': ' ',
  }
  
  return str.replace(/&[^;]+;/g, (entity) => entities[entity] || entity)
}

/**
 * 危险标签列表
 */
const DANGEROUS_TAGS = [
  'script',
  'iframe',
  'object',
  'embed',
  'applet',
  'meta',
  'link',
  'style',
  'base',
  'form',
]

/**
 * 危险属性列表
 */
const DANGEROUS_ATTRS = [
  'onload',
  'onerror',
  'onclick',
  'onmouseover',
  'onmouseout',
  'onkeydown',
  'onkeyup',
  'onkeypress',
  'onfocus',
  'onblur',
  'onsubmit',
  'onreset',
  'onchange',
  'oninput',
  'onscroll',
  'onresize',
  'ondrag',
  'ondrop',
  'oncontextmenu',
  'onwheel',
  'oncopy',
  'oncut',
  'onpaste',
]

/**
 * 移除危险的 HTML 标签
 * @param html HTML 字符串
 * @returns 清理后的 HTML
 */
export function stripDangerousTags(html: string): string {
  if (!html || typeof html !== 'string') {
    return ''
  }
  
  let result = html
  
  // 移除危险标签及其内容
  DANGEROUS_TAGS.forEach((tag) => {
    const regex = new RegExp(`<${tag}[^>]*>.*?</${tag}>`, 'gi')
    result = result.replace(regex, '')
    
    // 自闭合标签
    const selfClosingRegex = new RegExp(`<${tag}[^>]*/?>`, 'gi')
    result = result.replace(selfClosingRegex, '')
  })
  
  // 移除 javascript: 协议
  result = result.replace(/javascript\s*:/gi, '')
  
  // 移除 data: 协议中的脚本
  result = result.replace(/data\s*:\s*text\/html[^"'>]*/gi, '')
  
  // 移除 vbscript: 协议
  result = result.replace(/vbscript\s*:/gi, '')
  
  return result
}

/**
 * 移除危险的 HTML 属性
 * @param html HTML 字符串
 * @returns 清理后的 HTML
 */
export function stripDangerousAttrs(html: string): string {
  if (!html || typeof html !== 'string') {
    return ''
  }
  
  let result = html
  
  // 移除事件处理属性
  DANGEROUS_ATTRS.forEach((attr) => {
    const regex = new RegExp(`\\s*${attr}\\s*=\\s*["'][^"']*["']`, 'gi')
    result = result.replace(regex, '')
  })
  
  // 移除 style 中的 expression
  result = result.replace(/expression\s*\([^)]*\)/gi, '')
  
  // 移除 style 中的 url(javascript:)
  result = result.replace(/url\s*\(\s*["']?\s*javascript:/gi, 'url(')
  
  return result
}

/**
 * 清理 HTML 内容，移除潜在的危险元素
 * @param html HTML 字符串
 * @param options 配置选项
 * @returns 清理后的 HTML
 */
export function sanitizeHtml(
  html: string,
  options: {
    allowTags?: string[]
    allowAttrs?: string[]
    escape?: boolean
  } = {}
): string {
  if (!html || typeof html !== 'string') {
    return ''
  }
  
  const { allowTags = [], allowAttrs = [], escape = false } = options
  
  let result = html
  
  // 先移除危险标签
  result = stripDangerousTags(result)
  
  // 移除危险属性
  result = stripDangerousAttrs(result)
  
  // 如果指定了允许的标签，移除其他所有标签
  if (allowTags.length > 0) {
    result = result.replace(/<\/?([a-z][a-z0-9]*)\b[^>]*>/gi, (match, tagName) => {
      if (allowTags.includes(tagName.toLowerCase())) {
        return match
      }
      return ''
    })
  }
  
  // 如果需要完全转义
  if (escape) {
    result = escapeHtml(result)
  }
  
  return result
}

/**
 * 白名单过滤器 - 只允许特定的标签和属性
 */
const DEFAULT_ALLOWED_TAGS = [
  'p',
  'br',
  'span',
  'strong',
  'b',
  'em',
  'i',
  'u',
  'a',
  'ul',
  'ol',
  'li',
  'h1',
  'h2',
  'h3',
  'h4',
  'h5',
  'h6',
  'blockquote',
  'pre',
  'code',
  'hr',
  'div',
  'table',
  'thead',
  'tbody',
  'tr',
  'td',
  'th',
]

const DEFAULT_ALLOWED_ATTRS = [
  'href',
  'title',
  'target',
  'rel',
  'class',
  'id',
  'style',
]

/**
 * 使用白名单过滤 HTML
 * @param html HTML 字符串
 * @param allowedTags 允许的标签列表
 * @param allowedAttrs 允许的属性列表
 * @returns 过滤后的 HTML
 */
export function filterHtml(
  html: string,
  allowedTags: string[] = DEFAULT_ALLOWED_TAGS,
  allowedAttrs: string[] = DEFAULT_ALLOWED_ATTRS
): string {
  if (!html || typeof html !== 'string') {
    return ''
  }
  
  // 创建 DOM 解析器
  const parser = new DOMParser()
  const doc = parser.parseFromString(html, 'text/html')
  
  // 递归清理节点
  function cleanNode(node: Node): void {
    if (node.nodeType === Node.ELEMENT_NODE) {
      const element = node as Element
      const tagName = element.tagName.toLowerCase()
      
      // 检查标签是否在白名单中
      if (!allowedTags.includes(tagName)) {
        // 如果不在白名单中，用文本内容替换
        const text = document.createTextNode(element.textContent || '')
        element.parentNode?.replaceChild(text, element)
        return
      }
      
      // 清理属性
      const attrs = Array.from(element.attributes)
      attrs.forEach((attr) => {
        if (!allowedAttrs.includes(attr.name.toLowerCase())) {
          element.removeAttribute(attr.name)
        }
        
        // 检查 href 属性是否安全
        if (attr.name.toLowerCase() === 'href') {
          const value = attr.value.toLowerCase()
          if (
            value.startsWith('javascript:') ||
            value.startsWith('vbscript:') ||
            value.startsWith('data:text/html')
          ) {
            element.removeAttribute(attr.name)
          }
        }
        
        // 检查 style 属性
        if (attr.name.toLowerCase() === 'style') {
          if (
            attr.value.includes('expression') ||
            attr.value.includes('javascript:')
          ) {
            element.removeAttribute(attr.name)
          }
        }
      })
    }
    
    // 递归处理子节点
    Array.from(node.childNodes).forEach(cleanNode)
  }
  
  cleanNode(doc.body)
  
  return doc.body.innerHTML
}

/**
 * 安全的 innerHTML 设置
 * @param element DOM 元素
 * @param html HTML 字符串
 */
export function setSafeInnerHTML(element: HTMLElement, html: string): void {
  element.innerHTML = sanitizeHtml(html)
}

/**
 * 验证 URL 是否安全
 * @param url URL 字符串
 * @returns 是否安全
 */
export function isSafeUrl(url: string): boolean {
  if (!url || typeof url !== 'string') {
    return false
  }
  
  try {
    const parsed = new URL(url, window.location.origin)
    
    // 只允许 http, https, mailto 协议
    const safeProtocols = ['http:', 'https:', 'mailto:']
    if (!safeProtocols.includes(parsed.protocol)) {
      return false
    }
    
    return true
  } catch {
    return false
  }
}

/**
 * 清理 URL，移除危险的协议
 * @param url URL 字符串
 * @returns 清理后的 URL
 */
export function sanitizeUrl(url: string): string {
  if (!url || typeof url !== 'string') {
    return ''
  }
  
  // 移除空白字符
  url = url.trim()
  
  // 检查危险的协议
  const dangerousProtocols = ['javascript:', 'vbscript:', 'data:text/html']
  const lowerUrl = url.toLowerCase()
  
  for (const protocol of dangerousProtocols) {
    if (lowerUrl.startsWith(protocol)) {
      return ''
    }
  }
  
  return url
}

/**
 * XSS 防护 Vue 指令
 * 用于替代 v-html，提供安全的 HTML 渲染
 */
export const vSafeHtml = {
  mounted(el: HTMLElement, binding: { value: string }) {
    el.innerHTML = sanitizeHtml(binding.value)
  },
  updated(el: HTMLElement, binding: { value: string }) {
    el.innerHTML = sanitizeHtml(binding.value)
  },
}

// 导出默认对象
export default {
  escapeHtml,
  unescapeHtml,
  stripDangerousTags,
  stripDangerousAttrs,
  sanitizeHtml,
  filterHtml,
  setSafeInnerHTML,
  isSafeUrl,
  sanitizeUrl,
  vSafeHtml,
  DEFAULT_ALLOWED_TAGS,
  DEFAULT_ALLOWED_ATTRS,
}
