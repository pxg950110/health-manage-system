import { h, type Component } from 'vue'
import * as ElementPlusIcons from '@element-plus/icons-vue'
import {
  LayoutDashboard,
  Users,
  HeartPulse,
  ClipboardList,
  Database,
  FileText,
  Bell,
  Brain,
  Settings,
  BookOpen,
  Languages,
  Building2,
  Search,
  Plus,
  type LucideIcon
} from 'lucide-vue-next'

// Lucide 图标映射
const lucideIconMap: Record<string, LucideIcon> = {
  LayoutDashboard,
  Users,
  HeartPulse,
  ClipboardList,
  Database,
  FileText,
  Bell,
  Brain,
  Settings,
  BookOpen,
  Languages,
  Building2,
  Search,
  Plus
}

// 自定义 SVG 图标路径
const customSvgPaths: Record<string, string> = {
  PushPin: 'M16 9V4h1c.55 0 1-.45 1-1s-.45-1-1-1H7c-.55 0-1 .45-1 1s.45 1 1 1h1v5c0 1.66-1.34 3-3 3v2h5.97v7l1 1 1-1v-7H19v-2c-1.66 0-3-1.34-3-3z',
  Stethoscope: 'M19 8c-1.66 0-3 1.34-3 3 0 1.3.84 2.4 2 2.82V17c0 1.1-.9 2-2 2s-2-.9-2-2v-2c0-2.21-1.79-4-4-4H8V5.79c.88-.39 1.5-1.27 1.5-2.29 0-1.38-1.12-2.5-2.5-2.5S4.5 2.12 4.5 3.5c0 1.02.62 1.9 1.5 2.29V11c0 .55.45 1 1 1h1c1.1 0 2 .9 2 2v2c0 2.21 1.79 4 4 4s4-1.79 4-4v-3.18c1.16-.41 2-1.51 2-2.82 0-1.66-1.34-3-3-3zm0 4c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zM7.5 4c-.28 0-.5-.22-.5-.5s.22-.5.5-.5.5.22.5.5-.22.5-.5.5z',
  Syringe: 'M11.15 15.18l-1.39-1.39-3.54 3.54 1.39 1.39 3.54-3.54zm4.24-4.24l-1.39-1.39-3.54 3.54 1.39 1.39 3.54-3.54zm2.12-2.12l-1.39-1.39-3.54 3.54 1.39 1.39 3.54-3.54zm-9.9 9.9l-1.39-1.39-2.12 2.12c-.39.39-.39 1.02 0 1.41l.71.71c.39.39 1.02.39 1.41 0l2.12-2.12-.73-.73zm-2.82-5.66l8.49-8.49 4.95 4.95-8.49 8.49-4.95-4.95zm10.6-10.6l1.41-1.41c.39-.39 1.02-.39 1.41 0l2.83 2.83c.39.39.39 1.02 0 1.41l-1.41 1.41-4.24-4.24z',
  Brain: 'M12 2c-1.5 0-2.75.95-3.24 2.26-.33-.16-.69-.26-1.08-.26C5.79 4 4 5.79 4 8c0 .69.19 1.34.51 1.9C3.56 10.57 3 11.47 3 12.5c0 1.17.71 2.18 1.72 2.63-.14.43-.22.89-.22 1.37 0 2.21 1.79 4 4 4 .55 0 1.07-.11 1.54-.31.56.84 1.51 1.31 2.46 1.31s1.9-.47 2.46-1.31c.47.2.99.31 1.54.31 2.21 0 4-1.79 4-4 0-.48-.08-.94-.22-1.37 1.01-.45 1.72-1.46 1.72-2.63 0-1.03-.56-1.93-1.51-2.6.32-.56.51-1.21.51-1.9 0-2.21-1.79-4-3.68-4-.39 0-.75.1-1.08.26C14.75 2.95 13.5 2 12 2zm0 2c.83 0 1.5.67 1.5 1.5S12.83 7 12 7s-1.5-.67-1.5-1.5S11.17 4 12 4zm-4.32 2c.72 0 1.32.6 1.32 1.32 0 .54-.32 1.01-.78 1.21l-.13.06c-.2.08-.41.13-.63.13-.72 0-1.32-.6-1.32-1.32S6.96 6 7.68 6zm8.64 0c.72 0 1.32.6 1.32 1.32s-.6 1.32-1.32 1.32c-.22 0-.43-.05-.63-.13l-.13-.06c-.46-.2-.78-.67-.78-1.21 0-.72.6-1.32 1.32-1.32zM5 12.5c0-.83.67-1.5 1.5-1.5s1.5.67 1.5 1.5S7.33 14 6.5 14 5 13.33 5 12.5zm12.5-1.5c.83 0 1.5.67 1.5 1.5s-.67 1.5-1.5 1.5-1.5-.67-1.5-1.5.67-1.5 1.5-1.5zM7 18c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm2.5 2c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm5 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm2.5-2c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z',
  Lungs: 'M12 2c-.55 0-1 .45-1 1v7.17l-2.59-2.58C7.52 6.7 6 7.4 6 8.81V18c0 1.1.9 2 2 2h1c1.1 0 2-.9 2-2v-3c0-.55.45-1 1-1s1 .45 1 1v3c0 1.1.9 2 2 2h1c1.1 0 2-.9 2-2V8.81c0-1.41-1.52-2.11-2.41-1.22L13 10.17V3c0-.55-.45-1-1-1zm-5 16c-.55 0-1-.45-1-1V8.81c0-.11.06-.17.11-.2.05-.03.13-.05.22.02l3.67 3.68V18H7zm9 0h-3v-5.69l3.67-3.68c.09-.07.17-.05.22-.02.05.03.11.09.11.2V17c0 .55-.45 1-1 1z'
}

// 创建 SVG 图标组件
function createSvgIcon(path: string): Component {
  return {
    name: 'CustomSvgIcon',
    render() {
      return h(
        'svg',
        {
          viewBox: '0 0 24 24',
          fill: 'currentColor',
          class: 'custom-svg-icon'
        },
        [
          h('path', { d: path })
        ]
      )
    }
  }
}

// 获取图标组件
export function getIconComponent(iconName: string): Component | null {
  // 优先检查 Lucide 图标
  if (iconName in lucideIconMap) {
    return lucideIconMap[iconName] as unknown as Component
  }

  // 检查是否是 Element Plus 图标
  if (iconName in ElementPlusIcons) {
    return (ElementPlusIcons as Record<string, Component>)[iconName]
  }

  // 检查是否是自定义 SVG 图标
  if (iconName in customSvgPaths) {
    return createSvgIcon(customSvgPaths[iconName])
  }

  return null
}

// 检查图标是否存在
export function hasIcon(iconName: string): boolean {
  return iconName in lucideIconMap || iconName in ElementPlusIcons || iconName in customSvgPaths
}

// 获取所有自定义图标名称
export function getCustomIconNames(): string[] {
  return Object.keys(customSvgPaths)
}

export default {
  getIconComponent,
  hasIcon,
  getCustomIconNames
}
