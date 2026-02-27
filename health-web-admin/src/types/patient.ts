export interface Patient {
  id: string
  name: string
  gender: string
  birthDate: string
  phone: string
  idCard: string
  address: string
  emergencyContact: string
  emergencyPhone: string
  medicalHistory: string
  allergies: string[]
  createdAt: string
  updatedAt: string
}

export interface PatientQuery {
  page: number
  size: number
  name?: string
  phone?: string
  idCard?: string
  gender?: string
  startDate?: string
  endDate?: string
}

export interface PageResult<T> {
  data: T[]
  total: number
  page: number
  size: number
  totalPages: number
}
