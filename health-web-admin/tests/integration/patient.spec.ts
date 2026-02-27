import { describe, it, expect, beforeAll, afterAll } from 'vitest'
import request from 'supertest'
import { app } from '@/app'
import { setupTestDB, teardownTestDB, clearTestDB } from '../helpers/database'

describe('Patient API Integration Tests', () => {
  beforeAll(async () => {
    await setupTestDB()
  })

  afterAll(async () => {
    await teardownTestDB()
  })

  beforeEach(async () => {
    await clearTestDB()
  })

  describe('GET /api/patients', () => {
    it('应该返回患者列表', async () => {
      const response = await request(app)
        .get('/api/patients')
        .set('Authorization', 'Bearer valid-token')
        .expect(200)

      expect(response.body).toHaveProperty('data')
      expect(response.body.data).toHaveProperty('records')
      expect(response.body.data).toHaveProperty('total')
      expect(Array.isArray(response.body.data.records)).toBe(true)
    })

    it('应该支持分页', async () => {
      const response = await request(app)
        .get('/api/patients')
        .query({ page: 1, size: 10 })
        .set('Authorization', 'Bearer valid-token')
        .expect(200)

      expect(response.body.data.records.length).toBeLessThanOrEqual(10)
    })

    it('未授权应该返回401', async () => {
      await request(app)
        .get('/api/patients')
        .expect(401)
    })
  })

  describe('POST /api/patients', () => {
    it('应该创建新患者', async () => {
      const newPatient = {
        name: '测试患者',
        gender: '男',
        phone: '13800138000',
        idCard: '110101199001011234'
      }

      const response = await request(app)
        .post('/api/patients')
        .set('Authorization', 'Bearer valid-token')
        .send(newPatient)
        .expect(201)

      expect(response.body.data).toHaveProperty('id')
      expect(response.body.data.name).toBe(newPatient.name)
    })

    it('缺少必填字段应该返回400', async () => {
      const invalidPatient = {
        gender: '男'
      }

      await request(app)
        .post('/api/patients')
        .set('Authorization', 'Bearer valid-token')
        .send(invalidPatient)
        .expect(400)
    })
  })

  describe('GET /api/patients/:id', () => {
    it('应该返回患者详情', async () => {
      // 先创建一个患者
      const createResponse = await request(app)
        .post('/api/patients')
        .set('Authorization', 'Bearer valid-token')
        .send({
          name: '测试患者',
          gender: '男',
          phone: '13800138000'
        })

      const patientId = createResponse.body.data.id

      // 获取患者详情
      const response = await request(app)
        .get(`/api/patients/${patientId}`)
        .set('Authorization', 'Bearer valid-token')
        .expect(200)

      expect(response.body.data.id).toBe(patientId)
      expect(response.body.data.name).toBe('测试患者')
    })

    it('患者不存在应该返回404', async () => {
      await request(app)
        .get('/api/patients/nonexistent')
        .set('Authorization', 'Bearer valid-token')
        .expect(404)
    })
  })

  describe('PUT /api/patients/:id', () => {
    it('应该更新患者信息', async () => {
      // 先创建一个患者
      const createResponse = await request(app)
        .post('/api/patients')
        .set('Authorization', 'Bearer valid-token')
        .send({
          name: '原名称',
          gender: '男',
          phone: '13800138000'
        })

      const patientId = createResponse.body.data.id

      // 更新患者
      const response = await request(app)
        .put(`/api/patients/${patientId}`)
        .set('Authorization', 'Bearer valid-token')
        .send({ name: '新名称' })
        .expect(200)

      expect(response.body.data.name).toBe('新名称')
    })
  })

  describe('DELETE /api/patients/:id', () => {
    it('应该删除患者', async () => {
      // 先创建一个患者
      const createResponse = await request(app)
        .post('/api/patients')
        .set('Authorization', 'Bearer valid-token')
        .send({
          name: '待删除患者',
          gender: '男',
          phone: '13800138000'
        })

      const patientId = createResponse.body.data.id

      // 删除患者
      await request(app)
        .delete(`/api/patients/${patientId}`)
        .set('Authorization', 'Bearer valid-token')
        .expect(204)

      // 验证已删除
      await request(app)
        .get(`/api/patients/${patientId}`)
        .set('Authorization', 'Bearer valid-token')
        .expect(404)
    })
  })
})
