/**
 * API 服务统一导出
 */
import auth from './auth'
import patient from './patient'
import followup from './followup'
import questionnaire from './questionnaire'
import cdr from './cdr'
import ai from './ai'
import specialDisease from './special-disease'
import notification from './notification'

export default {
  auth,
  patient,
  followup,
  questionnaire,
  cdr,
  ai,
  specialDisease,
  notification
}
