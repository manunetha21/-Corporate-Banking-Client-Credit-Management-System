import { Component, type OnInit } from "@angular/core"
import { CommonModule } from "@angular/common"
import { FormBuilder, type FormGroup, ReactiveFormsModule, Validators } from "@angular/forms"
import { Router } from "@angular/router"
import { MatCardModule } from "@angular/material/card"
import { MatFormFieldModule } from "@angular/material/form-field"
import { MatInputModule } from "@angular/material/input"
import { MatButtonModule } from "@angular/material/button"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import { MatIconModule } from "@angular/material/icon"
import { AuthService } from "../../../core/services/auth.service"

@Component({
  selector: "app-login",
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatIconModule,
  ],
  templateUrl: "./login.component.html",
  styleUrls: ["./login.component.scss"],
})
export class LoginComponent implements OnInit {
  loginForm!: FormGroup
  loading = false
  errorMessage = ""

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      this.navigateToDashboard()
    }

    this.loginForm = this.fb.group({
      username: ["", [Validators.required]],
      password: ["", [Validators.required]],
    })
  }

  onSubmit(): void {
    if (this.loginForm.valid) {
      this.loading = true
      this.errorMessage = ""

      this.authService.login(this.loginForm.value).subscribe({
        next: (response) => {
          this.loading = false
          this.navigateToDashboard()
        },
        error: (error) => {
          this.loading = false
          this.errorMessage = error.error?.message || "Login failed. Please check your credentials."
        },
      })
    }
  }

  private navigateToDashboard(): void {
    const user = this.authService.currentUser()
    if (user) {
      switch (user.role) {
        case "ADMIN":
          this.router.navigate(["/admin"])
          break
        case "RM":
          this.router.navigate(["/rm"])
          break
        case "ANALYST":
          this.router.navigate(["/analyst"])
          break
        default:
          this.router.navigate(["/login"])
      }
    }
  }
}
