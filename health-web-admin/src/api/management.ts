import apiClient from './client'

export interface Patient {
  id: number
  patientNo: string
  name: string
  idCard?: string
  gender?: string
  birthDate?: string
  age?: number
  phone?: string
  emergencyContact?: string
  emergencyPhone?: string
  province?: string
  city?: string
  district?: string
  address?: string
  bloodType?: string
  allergies?: string[]
  medicalHistory?: string[]
  familyHistory?: string[]
  primaryDoctorId?: number
  primaryDoctorName?: string
  primaryNurseId?: number
  primaryNurseName?: string
  departmentId?: number
  departmentName?: string
  status: string
  riskLevel: string
  tags?: Tag[]
  createdAt: string
  updatedAt: string
}

export interface Tag {
  id: number
  code: string
  name: string
  color?: string
  icon?: string
  description?: string
  categoryName?: string
}

export interface ChronicDisease {
  id: number
  patientId: number
  patientName?: string
  diseaseTypeId?: number
  diseaseName?: string
  diagnosisDate?: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  severity?: string
  stage?: string
  complications?: string[]
  managementPlan?: string
  targetValues?: string
  followUpFrequency?: number
  nextFollowUp?: string
  medications?: Medication[]
  status: string
  createdAt: string
  updatedAt: string
  followUpCount?: number
  lastFollowUpDate?: string
}

export interface Medication {
  name: string
  dosage?: string
  frequency?: string
  notes?: string
}

export interface FollowUpRecord {
  id: number
  chronicRecordId: number
  patientId: number
  followUpType?: string
  followUpDate?: string
  followerId?: number
  symptoms?: string
  vitalSigns?: Record<string, any>
  medicationCompliance?: string
  lifestyle?: Record<string, any>
  labResults?: Record<string, any>
  conditionAssessment?: string
  intervention?: string
  nextPlan?: string
  attachments?: any[]
  createdAt: string
}

export interface Terminology {
  id: number
  categoryId: number
  code: string
  name: string
  englishName?: string
  abbreviation?: string
  definition?: string
  description?: string
  icdCode?: string
  snomedCtId?: string
  loincCode?: string
  synonyms?: string[]
  relatedTerms?: string[]
  attributes?: Record<string, any>
  isActive: boolean
  isStandard: boolean
  createdBy?: number
  createdAt: string
  updatedAt: string
}

export const managementApi = {
  getPatients: (params?: { 
    name?: string
    patientNo?: string
    phone?: string
    status?: string
    riskLevel?: string
    page?: number
    size?: number
  }) => apiClient.get('/management/patients/search', { params }),

  getPatient: (id: number) => 
    apiClient.get(`/management/patients/${id}`),

  createPatient: (data: Partial<Patient>) => 
    apiClient.post('/management/patients', data),

  updatePatient: (id: number, data: Partial<Patient>) => 
    apiClient.put(`/management/patients/${id}`, data),

  updatePatientStatus: (id: number, status: string) => 
    apiClient.patch(`/management/patients/${id}/status`, null, { params: { status } }),

  updatePatientRiskLevel: (id: number, riskLevel: string) => 
    apiClient.patch(`/management/patients/${id}/risk-level`, null, { params: { riskLevel } }),

  assignDoctor: (patientId: number, doctorId: number) => 
    apiClient.patch(`/management/patients/${patientId}/doctor/${doctorId}`),

  assignNurse: (patientId: number, nurseId: number) => 
    apiClient.patch(`/management/patients/${patientId}/nurse/${nurseId}`),

  addPatientTags: (patientId: number, tagIds: number[]) => 
    apiClient.post(`/management/patients/${patientId}/tags`, tagIds),

  removePatientTags: (patientId: number, tagIds: number[]) => 
    apiClient.delete(`/management/patients/${patientId}/tags`, { data: tagIds }),

  getPatientStatistics: () => 
    apiClient.get('/management/patients/statistics'),

  generatePatientNo: () => 
    apiClient.get('/management/patients/generate-no'),

  getChronicRecords: (patientId: number) => 
    apiClient.get(`/management/chronic/patient/${patientId}`),

  createChronicRecord: (data: Partial<ChronicDisease>) => 
    apiClient.post('/management/chronic', data),

  updateChronicRecord: (id: number, data: Partial<ChronicDisease>) => 
    apiClient.put(`/management/chronic/${id}`, data),

  getPendingFollowUps: (days?: number) => 
    apiClient.get('/management/chronic/follow-up/pending', { params: { days } }),

  createFollowUp: (chronicId: number, data: Partial<FollowUpRecord>) => 
    apiClient.post(`/management/chronic/${chronicId}/follow-ups`, data),

  getFollowUps: (chronicId: number) => 
    apiClient.get(`/management/chronic/${chronicId}/follow-ups`),

  getChronicStatistics: () => 
    apiClient.get('/management/chronic/statistics'),

  searchTerminologies: (params?: { 
    categoryId?: number
    keyword?: string
    isActive?: boolean
    page?: number
    size?: number
  }) => apiClient.get('/management/terminologies/search', { params }),

  createTerminology: (data: Partial<Terminology>) => 
    apiClient.post('/management/terminologies', data),

  updateTerminology: (id: number, data: Partial<Terminology>) => 
    apiClient.put(`/management/terminologies/${id}`, data),

  deleteTerminology: (id: number) => 
    apiClient.delete(`/management/terminologies/${id}`),

  getActiveTags: () => 
    apiClient.get('/management/tags/active'),

  getTagsByType: (entityType: string) => 
    apiClient.get(`/management/tags/applicable/${entityType}`),

  createTag: (data: Partial<Tag>) => 
    apiClient.post('/management/tags', data),

  updateTag: (id: number, data: Partial<Tag>) => 
    apiClient.put(`/management/tags/${id}`, data),

  deleteTag: (id: number) => 
    apiClient.delete(`/management/tags/${id}`),
}
