export interface User {
  id: string
  username: string
  email: string
  role: "ADMIN" | "RM" | "ANALYST"
  active: boolean
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
  role: "ADMIN" | "RM" | "ANALYST"
}

export interface AuthResponse {
  token: string
  username: string
  email: string
  role: string
  userId: string
}
