/**
 * User interface — represents an authenticated user (customer or admin).
 * Maps to the AuthResponse DTO from the backend.
 */
export interface User {
  id: number;
  firstname: string;
  lastname: string;
  email: string;
  role: string;
}

/**
 * LoginRequest — sent to POST /api/auth/login.
 */
export interface LoginRequest {
  email: string;
  password: string;
}

/**
 * RegisterRequest — sent to POST /api/auth/register.
 */
export interface RegisterRequest {
  firstname: string;
  lastname: string;
  email: string;
  password: string;
}

/**
 * AuthResponse — received from /api/auth/login and /api/auth/register.
 * Matches the backend AuthResponse DTO.
 */
export interface AuthResponse {
  id: number;
  firstname: string;
  lastname: string;
  email: string;
  role: string;
}

/**
 * AuthCredentials — legacy interface kept for backward compatibility.
 * @deprecated Use LoginRequest instead.
 */
export interface AuthCredentials {
  username: string;
  password: string;
}
