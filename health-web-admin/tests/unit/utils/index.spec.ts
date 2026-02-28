import { describe, it, expect, beforeEach } from 'vitest'

describe('Date Utils', () => {
  describe('日期格式化', () => {
    it('应该正确格式化日期', () => {
      const date = new Date('2024-01-15')
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      
      expect(`${year}-${month}-${day}`).toBe('2024-01-15')
    })

    it('应该处理不同的日期格式', () => {
      const dates = [
        '2024-01-01',
        '2024-12-31',
        '2024-06-15'
      ]
      
      dates.forEach(dateStr => {
        const date = new Date(dateStr)
        expect(date).toBeInstanceOf(Date)
        expect(date.getTime()).not.toBeNaN()
      })
    })

    it('应该计算日期差', () => {
      const date1 = new Date('2024-01-01')
      const date2 = new Date('2024-01-10')
      
      const diffTime = Math.abs(date2.getTime() - date1.getTime())
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
      
      expect(diffDays).toBe(9)
    })
  })

  describe('时间计算', () => {
    it('应该计算年龄', () => {
      const birthDate = new Date('1990-01-01')
      const today = new Date()
      
      let age = today.getFullYear() - birthDate.getFullYear()
      const monthDiff = today.getMonth() - birthDate.getMonth()
      
      if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
        age--
      }
      
      expect(age).toBeGreaterThan(0)
      expect(age).toBeLessThan(150)
    })

    it('应该判断是否为今天', () => {
      const today = new Date()
      const date = new Date(today.getFullYear(), today.getMonth(), today.getDate())
      
      const isToday = 
        date.getFullYear() === today.getFullYear() &&
        date.getMonth() === today.getMonth() &&
        date.getDate() === today.getDate()
      
      expect(isToday).toBe(true)
    })
  })
})

describe('String Utils', () => {
  describe('字符串处理', () => {
    it('应该截断字符串', () => {
      const str = '这是一段很长的文本需要截断'
      const maxLength = 10
      
      const truncated = str.length > maxLength 
        ? str.substring(0, maxLength) + '...' 
        : str
      
      expect(truncated.length).toBeLessThanOrEqual(maxLength + 3)
    })

    it('应该验证邮箱格式', () => {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      
      const validEmails = [
        'test@example.com',
        'user.name@example.co.jp',
        'admin@health.com'
      ]
      
      const invalidEmails = [
        'invalid',
        '@example.com',
        'user@',
        ''
      ]
      
      validEmails.forEach(email => {
        expect(emailRegex.test(email)).toBe(true)
      })
      
      invalidEmails.forEach(email => {
        expect(emailRegex.test(email)).toBe(false)
      })
    })

    it('应该验证手机号格式', () => {
      const phoneRegex = /^1[3-9]\d{9}$/
      
      const validPhones = [
        '13800138000',
        '15912345678',
        '18800001111'
      ]
      
      const invalidPhones = [
        '12345678901',
        '1380013800',
        '138001380001',
        ''
      ]
      
      validPhones.forEach(phone => {
        expect(phoneRegex.test(phone)).toBe(true)
      })
      
      invalidPhones.forEach(phone => {
        expect(phoneRegex.test(phone)).toBe(false)
      })
    })

    it('应该验证身份证号格式', () => {
      const idCardRegex = /^[1-9]\d{5}(19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
      
      const validIdCards = [
        '110101199001011234',
        '310105200012312345',
        '440304198812120012'
      ]
      
      const invalidIdCards = [
        '123456789012345678',
        '11010119900101',
        '',
        'abcdefghijklmnop'
      ]
      
      validIdCards.forEach(idCard => {
        expect(idCardRegex.test(idCard)).toBe(true)
      })
      
      invalidIdCards.forEach(idCard => {
        expect(idCardRegex.test(idCard)).toBe(false)
      })
    })
  })

  describe('数据转换', () => {
    it('应该将对象转换为查询字符串', () => {
      const obj = { page: 1, size: 10, name: 'test' }
      
      const queryString = Object.entries(obj)
        .map(([key, value]) => `${key}=${encodeURIComponent(value as string)}`)
        .join('&')
      
      expect(queryString).toContain('page=1')
      expect(queryString).toContain('size=10')
      expect(queryString).toContain('name=test')
    })

    it('应该解析查询字符串', () => {
      const queryString = 'page=1&size=10&name=test'
      
      const params = Object.fromEntries(
        queryString.split('&').map(pair => {
          const [key, value] = pair.split('=')
          return [key, decodeURIComponent(value)]
        })
      )
      
      expect(params.page).toBe('1')
      expect(params.size).toBe('10')
      expect(params.name).toBe('test')
    })
  })
})

describe('Array Utils', () => {
  describe('数组操作', () => {
    it('应该去重数组', () => {
      const arr = [1, 2, 2, 3, 3, 3, 4, 4, 4, 4]
      
      const unique = [...new Set(arr)]
      
      expect(unique).toEqual([1, 2, 3, 4])
    })

    it('应该按属性分组', () => {
      const arr = [
        { type: 'A', value: 1 },
        { type: 'B', value: 2 },
        { type: 'A', value: 3 }
      ]
      
      const grouped = arr.reduce((acc, item) => {
        const key = item.type
        if (!acc[key]) {
          acc[key] = []
        }
        acc[key].push(item)
        return acc
      }, {} as Record<string, typeof arr>)
      
      expect(grouped.A).toHaveLength(2)
      expect(grouped.B).toHaveLength(1)
    })

    it('应该安全访问嵌套属性', () => {
      const obj = {
        user: {
          profile: {
            name: 'Test'
          }
        }
      }
      
      const name = obj?.user?.profile?.name
      const invalid = obj?.invalid?.property
      
      expect(name).toBe('Test')
      expect(invalid).toBeUndefined()
    })

    it('应该深度克隆对象', () => {
      const obj = {
        name: 'Test',
        nested: {
          value: 123
        },
        arr: [1, 2, 3]
      }
      
      const cloned = JSON.parse(JSON.stringify(obj))
      
      expect(cloned).toEqual(obj)
      expect(cloned).not.toBe(obj)
      expect(cloned.nested).not.toBe(obj.nested)
    })
  })
})

describe('Number Utils', () => {
  describe('数字处理', () => {
    it('应该格式化数字', () => {
      const num = 1234567.89
      
      const formatted = num.toLocaleString('zh-CN', {
        style: 'currency',
        currency: 'CNY'
      })
      
      expect(formatted).toContain('¥')
    })

    it('应该四舍五入到指定小数位', () => {
      const num = 3.14159265
      
      expect(Math.round(num * 100) / 100).toBe(3.14)
      expect(Math.round(num * 1000) / 1000).toBe(3.142)
    })

    it('应该生成随机数', () => {
      const min = 1
      const max = 100
      
      for (let i = 0; i < 100; i++) {
        const random = Math.floor(Math.random() * (max - min + 1)) + min
        expect(random).toBeGreaterThanOrEqual(min)
        expect(random).toBeLessThanOrEqual(max)
      }
    })

    it('应该计算百分比', () => {
      const value = 75
      const total = 100
      
      const percentage = (value / total) * 100
      
      expect(percentage).toBe(75)
    })
  })
})

describe('Validation Utils', () => {
  describe('数据验证', () => {
    it('应该验证必填字段', () => {
      const validateRequired = (value: any) => {
        if (value === null || value === undefined || value === '') {
          return false
        }
        return true
      }
      
      expect(validateRequired('test')).toBe(true)
      expect(validateRequired(123)).toBe(true)
      expect(validateRequired('')).toBe(false)
      expect(validateRequired(null)).toBe(false)
      expect(validateRequired(undefined)).toBe(false)
    })

    it('应该验证字符串长度', () => {
      const validateLength = (str: string, min: number, max: number) => {
        return str.length >= min && str.length <= max
      }
      
      expect(validateLength('test', 2, 10)).toBe(true)
      expect(validateLength('a', 2, 10)).toBe(false)
      expect(validateLength('verylongstring', 2, 10)).toBe(false)
    })

    it('应该验证数字范围', () => {
      const validateRange = (num: number, min: number, max: number) => {
        return num >= min && num <= max
      }
      
      expect(validateRange(5, 1, 10)).toBe(true)
      expect(validateRange(0, 1, 10)).toBe(false)
      expect(validateRange(11, 1, 10)).toBe(false)
    })

    it('应该验证枚举值', () => {
      const validateEnum = (value: string, enumValues: string[]) => {
        return enumValues.includes(value)
      }
      
      const genders = ['男', '女', '其他']
      
      expect(validateEnum('男', genders)).toBe(true)
      expect(validateEnum('女', genders)).toBe(true)
      expect(validateEnum('未知', genders)).toBe(false)
    })
  })
})
