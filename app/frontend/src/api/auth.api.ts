import { apiClient } from './client';
import { ApiResponse } from '@/types/api.types';

export interface TokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  refreshToken: string;
}

export interface UserResponse {
  userId: string;
  email: string;
  fullName: string;
  createdAt?: string;
}

export const loginApi = async (email: string, password: string): Promise<TokenResponse> => {
  const { data } = await apiClient.post<ApiResponse<TokenResponse>>('/auth/login', { email, password });
  return data.data;
};

export const registerApi = async (fullName: string, email: string, password: string): Promise<UserResponse> => {
  const { data } = await apiClient.post<ApiResponse<UserResponse>>('/auth/register', { fullName, email, password });
  return data.data;
};
