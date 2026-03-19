/**
 * 高血压专病组件配置
 * @description 血压监测组件的注册配置文件
 */

import { ComponentType, type ComponentConfig } from '@/types/specialized'
import BloodPressureMonitor from '../Specialized/Hypertension/BloodPressureMonitor.vue'

/**
 * 血压监测组件配置
 */
export const BloodPressureMonitorConfig: ComponentConfig = {
  // 组件唯一标识
  component_code: 'bp_monitor_001',
  
  // 组件显示名称
  component_name: '血压监测',
  
  // Vue组件对象
  component: BloodPressureMonitor,
  
  // 组件类型：专病组件
  type: ComponentType.SPECIALIZED,
  
  // 适用疾病列表（ICD-10代码）
  diseases: [
    'I10',  // 原发性高血压
    'I11',  // 高血压性心脏病
    'I12',  // 高血压性肾脏病
    'I13',  // 高血压性心脏和肾脏病
    'I15'   // 继发性高血压
  ],
  
  // 组件图标
  icon: 'Odometer',
  
  // 组件描述
  description: '用于记录和监测患者的血压数据，包括收缩压、舒张压、心率等指标，提供历史记录查询和统计分析功能。',
  
  // 组件属性定义
  props: {
    // 患者ID（可选）
    patientId: {
      type: Number,
      required: false,
      default: undefined,
      description: '患者ID，用于关联患者数据'
    }
  },
  
  // 排序权重
  order: 100,
  
  // 是否启用
  enabled: true,
  
  // 组件元数据
  metadata: {
    // 组件版本
    version: '1.0.0',
    
    // 作者信息
    author: 'Health Manager System',
    
    // 创建日期
    createdAt: '2026-03-19',
    
    // 最后更新日期
    updatedAt: '2026-03-19',
    
    // 标签
    tags: ['高血压', '血压监测', '慢病管理', '心血管'],
    
    // 功能特性
    features: [
      '血压数据录入（收缩压、舒张压、心率）',
      '测量时间和位置记录',
      '测量状态标记（静息、运动后、服药后等）',
      '数据验证（收缩压90-200、舒张压60-130）',
      '历史记录查询和展示',
      '数据统计分析（平均值、异常率等）',
      '血压等级自动判断',
      '异常数据标记和提醒',
      '本地数据存储（localStorage）'
    ],
    
    // 使用说明
    usage: [
      '1. 在患者详情页面添加该组件',
      '2. 录入血压数据时填写必填项（收缩压、舒张压、测量时间）',
      '3. 可选填写心率、测量位置、测量状态等信息',
      '4. 点击保存按钮提交数据',
      '5. 在历史记录中查看所有测量数据',
      '6. 查看统计数据了解血压控制情况'
    ],
    
    // 注意事项
    notes: [
      '建议每天在固定时间测量血压',
      '测量前应静息5-10分钟',
      '连续测量2-3次取平均值更准确',
      '异常数据应及时就医咨询',
      '本组件数据存储在本地，清除浏览器缓存会导致数据丢失'
    ]
  }
}

/**
 * 高血压相关组件配置列表
 */
export const HypertensionComponents: ComponentConfig[] = [
  BloodPressureMonitorConfig
  // 可以在此添加更多高血压相关组件
  // 例如：用药记录组件、随访计划组件等
]

/**
 * 默认导出
 */
export default HypertensionComponents
