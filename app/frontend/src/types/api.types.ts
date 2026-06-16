export interface ApiMeta {
  requestId: string
  timestamp: string
}

export interface Pagination {
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface ApiResponse<T> {
  data: T
  pagination?: Pagination
  meta: ApiMeta
}

export interface ApiError {
  error: {
    code:    string
    message: string
    details: Array<{ field: string; message: string }>
  }
  meta: ApiMeta
}
