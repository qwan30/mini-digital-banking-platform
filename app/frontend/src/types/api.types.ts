export interface ApiResponse<T> {
  data: T
  meta: { requestId: string; timestamp: string }
}

export interface PaginatedResponse<T> {
  data:       T[]
  pagination: { page: number; size: number; totalElements: number; totalPages: number }
  meta:       { requestId: string; timestamp: string }
}

export interface ApiError {
  error: {
    code:    string
    message: string
    details: Array<{ field: string; message: string }>
  }
  meta: { requestId: string; timestamp: string }
}
