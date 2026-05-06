import { apiClient } from './client'

export interface AccountResponse {
  accountId: string
  accountNumber: string
  accountType: 'CHECKING' | 'SAVINGS'
  balance: number
  currency: string
  status: 'ACTIVE' | 'INACTIVE' | 'FROZEN'
  createdAt: string
  updatedAt: string
}

export const accountApi = {
  getAccounts: async (): Promise<AccountResponse[]> => {
    const response = await apiClient.get<{ data: AccountResponse[] }>('/accounts')
    return response.data.data
  },

  getAccountDetails: async (accountId: string): Promise<AccountResponse> => {
    const response = await apiClient.get<{ data: AccountResponse }>(`/accounts/${accountId}`)
    return response.data.data
  },

  createAccount: async (type: 'CHECKING' | 'SAVINGS'): Promise<AccountResponse> => {
    const response = await apiClient.post<{ data: AccountResponse }>('/accounts', {
      accountType: type,
      currency: 'VND' // Hardcoded for this iteration based on DESIGN.md
    })
    return response.data.data
  },

  deposit: async (accountId: string, amount: string): Promise<AccountResponse> => {
    const response = await apiClient.post<{ data: AccountResponse }>(`/accounts/${accountId}/deposit`, { amount })
    return response.data.data
  },

  withdraw: async (accountId: string, amount: string): Promise<AccountResponse> => {
    const response = await apiClient.post<{ data: AccountResponse }>(`/accounts/${accountId}/withdraw`, { amount })
    return response.data.data
  }
}
