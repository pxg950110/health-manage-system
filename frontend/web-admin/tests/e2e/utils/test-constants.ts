/**
 * 测试常量配置
 */

// 测试账号
export const TEST_ACCOUNTS = {
  admin: {
    username: 'admin',
    password: 'admin123'
  },
  doctor: {
    username: 'doctor',
    password: 'doctor123'
  },
  nurse: {
    username: 'nurse',
    password: 'nurse123'
  }
}

// 13种专病配置
export const CHRONIC_DISEASES = [
  { code: 'stroke', name: '脑卒中', path: '/chronic-disease/stroke' },
  { code: 'copd', name: '慢阻肺', path: '/chronic-disease/copd' },
  { code: 'hyperlipidemia', name: '高脂血症', path: '/chronic-disease/hyperlipidemia' },
  { code: 'gout', name: '痛风', path: '/chronic-disease/gout' },
  { code: 'asthma', name: '哮喘', path: '/chronic-disease/asthma' },
  { code: 'chronic-bronchitis', name: '慢性支气管炎', path: '/chronic-disease/chronic-bronchitis' },
  { code: 'cor-pulmonale', name: '肺源性心脏病', path: '/chronic-disease/cor-pulmonale' },
  { code: 'pulmonary-embolism', name: '肺栓塞', path: '/chronic-disease/pulmonary-embolism' },
  { code: 'hepatitis-b', name: '慢性乙型肝炎', path: '/chronic-disease/hepatitis-b' },
  { code: 'osteoporosis', name: '骨质疏松症', path: '/chronic-disease/osteoporosis' },
  { code: 'rheumatoid-arthritis', name: '类风湿关节炎', path: '/chronic-disease/rheumatoid-arthritis' },
  { code: 'thyroid', name: '甲状腺疾病', path: '/chronic-disease/thyroid' },
  { code: 'kidney', name: '慢性肾脏病', path: '/chronic-disease/kidney' }
]

// 专病管理路由
export const SPECIAL_DISEASES = [
  { code: 'diabetes', name: '糖尿病', path: '/special-disease/diabetes' },
  { code: 'hypertension', name: '高血压', path: '/special-disease/hypertension' },
  { code: 'chd', name: '冠心病', path: '/special-disease/chd' },
  { code: 'stroke', name: '脑卒中', path: '/special-disease/stroke' },
  { code: 'copd', name: '慢阻肺', path: '/special-disease/copd' }
]

// 测试超时配置
export const TIMEOUTS = {
  navigation: 30000,
  action: 10000,
  api: 15000,
  short: 5000
}

// 表单验证消息
export const VALIDATION_MESSAGES = {
  required: '此字段为必填项',
  invalidPhone: '请输入有效的手机号码',
  invalidIdCard: '请输入有效的身份证号码',
  invalidEmail: '请输入有效的邮箱地址'
}
