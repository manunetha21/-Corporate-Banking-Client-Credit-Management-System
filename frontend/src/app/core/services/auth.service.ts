import { Injectable, signal } from "@angular/core"
import { HttpClient } from "@angular/common/http"
import { Router } from "@angular/router"
import { type Observable, tap } from "rxjs"
import type { AuthResponse, LoginRequest, RegisterRequest, User } from "../models/user.model"
import { environment } from "../../../environments/environment"

@Injectable({
  providedIn: "root",
})
export class AuthService {
  private readonly API_URL = `${environment.apiUrl}/api/auth`
  private readonly TOKEN_KEY = "auth_token"

  currentUser = signal<User | null>(null)
  isAuthenticated = signal<boolean>(false)

  constructor(
    private http: HttpClient,
    private router: Router,
  ) {
    this.checkAuth()
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, credentials).pipe(
      tap((response) => {
        this.setToken(response.token)
        this.isAuthenticated.set(true)
        this.loadCurrentUser()
      }),
    )
  }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/register`, data)
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY)
    this.currentUser.set(null)
    this.isAuthenticated.set(false)
    this.router.navigate(["/login"])
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY)
  }

  private setToken(token: string): void {
    localStorage.setItem(this.TOKEN_KEY, token)
  }

  private checkAuth(): void {
    const token = this.getToken()
    if (token) {
      this.isAuthenticated.set(true)
      this.loadCurrentUser()
    }
  }

  private loadCurrentUser(): void {
    this.http.get<User>(`${this.API_URL}/me`).subscribe({
      next: (user) => {
        this.currentUser.set(user)
      },
      error: () => {
        this.logout()
      },
    })
  }

  hasRole(role: string): boolean {
    return this.currentUser()?.role === role
  }
}
