import axios from 'axios'
import type { ApiError } from '@/types/api.types'

export interface ParsedError {
  code:    string
  message: string
  details: Array<{ field: string; message: string }>
  status:  number
}

export function parseApiError(error: unknown): ParsedError {
  if (axios.isAxiosError(error) && error.response) {
    const data = error.response.data as ApiError
    return {
      code:    data.error?.code    ?? 'UNKNOWN_ERROR',
      message: data.error?.message ?? 'An unexpected error occurred.',
      details: data.error?.details ?? [],
      status:  error.response.status,
    }
  }
  return {
    code: 'NETWORK_ERROR',
    message: 'No connection. Please check your network.',
    details: [],
    status: 0,
  }
}

export const ERROR_MESSAGES: Record<string, string> = {
  INSUFFICIENT_BALANCE:      "You don't have enough balance for this transaction.",
  ACCOUNT_NOT_ACTIVE:        "This account is currently unavailable.",
  SELF_TRANSFER_NOT_ALLOWED: "You can't transfer money to the same account.",
  NOT_FOUND:                 "Account not found. Please check the number.",
  DUPLICATE_EMAIL:           "This email is already registered.",
  INVALID_CREDENTIALS:       "Email or password is incorrect.",
  UNAUTHORIZED:              "Your session has expired. Please sign in again.",
  FORBIDDEN:                 "You don't have access to this resource.",
  VALIDATION_ERROR:          "Please check your input and try again.",
  NETWORK_ERROR:             "Connection failed. Please check your network.",
  INTERNAL_ERROR:            "Something went wrong on our end. Please try again.",
}

export function getUserMessage(code: string): string {
  return ERROR_MESSAGES[code] ?? ERROR_MESSAGES['INTERNAL_ERROR']
}
