/**
 * 测试数据生成工具
 * 用于开发和测试环境生成模拟数据
 */

import type { Patient, PatientFormData } from '@/api/patient'

// 随机种子姓名
const surnames = ['王', '李', '张', '刘', '陈', '杨', '黄', '赵', '周', '吴', '徐', '孙', '马', '胡', '朱', '郭', '何', '罗', '高', '林']
const givenNames = ['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '军', '洋', '勇', '艳', '杰', '娟', '涛', '明', '超', '秀', '霞', '平', '刚', '桂英', '玉兰', '萍', '毅', '浩', '宇', '轩', '然', '梓']

const departments = ['心内科', '呼吸科', '消化科', '内分泌科', '神经内科', '外科', '骨科', '儿科', '妇产科', '眼科']
const doctors = ['张医生', '李医生', '王医生', '刘医生', '陈医生', '杨医生', '黄医生', '赵医生']
const bloodTypes = ['A', 'B', 'AB', 'O']
const riskLevels = ['low', 'medium', 'high', 'critical']
const statuses = ['active', 'hospitalized', 'discharged', 'archived']

const diseases = ['高血压', '糖尿病', '冠心病', '慢性支气管炎', '哮喘', '胃炎', '肾炎', '肝炎']
const allergiesList = ['青霉素', '磺胺类', '阿司匹林', '头孢类', '花粉', '海鲜', '花生', '牛奶', '鸡蛋']

// 随机数生成器
function random(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

function randomItem<T>(arr: T[]): T {
  return arr[Math.floor(Math.random() * arr.length)]
}

function randomItems<T>(arr: T[], count: number): T[] {
  const shuffled = [...arr].sort(() => Math.random() - 0.5)
  return shuffled.slice(0, count)
}

// 生成随机手机号
function generatePhone(): string {
  const prefixes = ['130', '131', '132', '133', '135', '136', '137', '138', '139', '150', '151', '152', '153', '155', '156', '157', '158', '159', '180', '181', '182', '183', '185', '186', '187', '188', '189']
  const prefix = randomItem(prefixes)
  const suffix = String(random(10000000, 99999999))
  return prefix + suffix
}

// 生成随机身份证号
function generateIdCard(birthYear: number, birthMonth: number, birthDay: number): string {
  const areaCodes = ['110101', '310101', '440301', '500101', '420101', '610101'] // 北京,上海,深圳,重庆,武汉,西安
  const areaCode = randomItem(areaCodes)
  const birthday = `${birthYear}${String(birthMonth).padStart(2, '0')}${String(birthDay).padStart(2, '0')}`
  const sequenceCode = String(random(1, 999)).padStart(3, '0')

  // 计算校验码
  const id17 = areaCode + birthday + sequenceCode
  const weights = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
  const checkCodes = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']

  let sum = 0
  for (let i = 0; i < 17; i++) {
    sum += parseInt(id17[i]) * weights[i]
  }
  const checkCode = checkCodes[sum % 11]

  return id17 + checkCode
}

// 生成病历号
function generatePatientNo(index: number): string {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const number = String(index + 1).padStart(4, '0')
  return `P${year}${month}${day}${number}`
}

// 计算年龄
function calculateAge(birthDate: string): number {
  const birth = new Date(birthDate)
  const today = new Date()
  let age = today.getFullYear() - birth.getFullYear()
  const monthDiff = today.getMonth() - birth.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age--
  }
  return age
}

// 生成单个患者数据
export function generatePatient(index: number): PatientFormData {
  const gender = randomItem(['male', 'female'] as const)
  const age = random(18, 85)
  const birthYear = new Date().getFullYear() - age
  const birthMonth = random(1, 12)
  const birthDay = random(1, 28)
  const birthDate = `${birthYear}-${String(birthMonth).padStart(2, '0')}-${String(birthDay).padStart(2, '0')}`

  const hasAllergies = Math.random() > 0.6
  const allergies = hasAllergies ? randomItems(allergiesList, random(1, 3)) : []

  const patient: PatientFormData = {
    name: randomItem(surnames) + randomItem(givenNames),
    gender,
    birthDate,
    phone: generatePhone(),
    idCard: generateIdCard(birthYear, birthMonth, birthDay),
    bloodType: randomItem(bloodTypes),
    riskLevel: randomItem(riskLevels),
    emergencyContact: randomItem(surnames) + randomItem(givenNames),
    emergencyPhone: generatePhone(),
    address: `${randomItem(['北京市', '上海市', '广州市', '深圳市', '杭州市', '南京市', '武汉市', '成都市'])}${randomItem(['朝阳区', '海淀区', '浦东新区', '天河区', '福田区', '西湖区', '江汉区', '武侯区'])}${random(1, 200)}号`,
    allergies: allergies.length > 0 ? allergies : undefined
  }

  return patient
}

// 生成患者列表
export function generatePatientList(count: number): PatientFormData[] {
  return Array.from({ length: count }, (_, i) => generatePatient(i))
}

// 生成完整的患者数据（包含ID和额外字段）
export function generateFullPatient(index: number): Patient {
  const basePatient = generatePatient(index)
  const patientNo = generatePatientNo(index)
  const birthDate = basePatient.birthDate || '1980-01-01'

  return {
    id: index + 1,
    patientNo,
    ...basePatient,
    age: calculateAge(birthDate),
    status: randomItem(statuses),
    departmentId: random(1, 10),
    departmentName: randomItem(departments),
    doctorId: random(1, 8),
    nurseId: random(1, 8),
    tags: [],
    createdAt: new Date(Date.now() - random(0, 365 * 24 * 60 * 60 * 1000)).toISOString(),
    updatedAt: new Date().toISOString()
  }
}

// 生成完整的患者列表
export function generateFullPatientList(count: number): Patient[] {
  return Array.from({ length: count }, (_, i) => generateFullPatient(i))
}

// 打印到控制台的工具函数
export function logTestPatients(count: number = 10) {
  const patients = generateFullPatientList(count)
  console.log(`%c========== ${count} 条测试患者数据 ==========`, 'color: #10B981; font-weight: bold; font-size: 14px')
  console.table(patients.map(p => ({
    病历号: p.patientNo,
    姓名: p.name,
    性别: p.gender === 'male' ? '男' : '女',
    年龄: p.age,
    手机: p.phone,
    风险等级: p.riskLevel,
    状态: p.status,
    过敏史: p.allergies?.join(', ') || '-'
  })))
  console.log('%cJSON 数据:', 'color: #3B82F6; font-weight: bold')
  console.log(JSON.stringify(patients, null, 2))
  return patients
}

// 在浏览器控制台快速生成
export function setupConsoleHelper() {
  ;(window as any).testPatients = {
    // 生成并显示测试数据
    show: (count: number = 10) => logTestPatients(count),

    // 生成 JSON 数据
    json: (count: number = 10) => {
      const patients = generateFullPatientList(count)
      console.log(JSON.stringify(patients, null, 2))
      return patients
    },

    // 生成单条数据
    one: () => logTestPatients(1),

    // 复制到剪贴板
    copy: async (count: number = 10) => {
      const patients = generateFullPatientList(count)
      const json = JSON.stringify(patients, null, 2)
      try {
        await navigator.clipboard.writeText(json)
        console.log(`%c✓ ${count} 条患者数据已复制到剪贴板`, 'color: #10B981; font-weight: bold')
      } catch {
        console.log('复制失败，请手动复制以下数据:')
        console.log(json)
      }
      return patients
    }
  }
  console.log('%c✓ 测试数据工具已加载！输入 testPatients.show() 查看示例', 'color: #10B981; font-weight: bold')
  console.log('%c  testPatients.show(20)  - 显示 20 条测试数据', 'color: #64748B')
  console.log('%c  testPatients.json(10)  - 输出 10 条 JSON 数据', 'color: #64748B')
  console.log('%c  testPatients.copy(5)   - 复制 5 条到剪贴板', 'color: #64748B')
}

export default {
  generatePatient,
  generatePatientList,
  generateFullPatient,
  generateFullPatientList,
  logTestPatients,
  setupConsoleHelper
}
