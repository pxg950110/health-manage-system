// Common types
export interface PaginationParams {
  skip?: number
  limit?: number
}

export interface ApiResponse<T> {
  data: T
  message?: string
}

export interface ApiError {
  detail: string
}
