import { apiClient } from './client';

export interface AuthResponse {
  token: string;
  user: {
    userId: string;
    email: string;
    fullName: string;
  };
}

export const loginApi = async (email: string, password: string): Promise<AuthResponse> => {
  const { data } = await apiClient.post<AuthResponse>('/auth/login', { email, password });
  return data;
};

export const registerApi = async (fullName: string, email: string, password: string): Promise<AuthResponse> => {
  const { data } = await apiClient.post<AuthResponse>('/auth/register', { fullName, email, password });
  return data;
};
