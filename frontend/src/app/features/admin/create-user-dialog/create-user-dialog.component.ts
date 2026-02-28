import { Component } from "@angular/core"
import { CommonModule } from "@angular/common"
import { FormBuilder, type FormGroup, ReactiveFormsModule, Validators } from "@angular/forms"
import { MatDialogModule, MatDialogRef } from "@angular/material/dialog"
import { MatFormFieldModule } from "@angular/material/form-field"
import { MatInputModule } from "@angular/material/input"
import { MatSelectModule } from "@angular/material/select"
import { MatButtonModule } from "@angular/material/button"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import { AuthService } from "../../../core/services/auth.service"

@Component({
  selector: "app-create-user-dialog",
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: "./create-user-dialog.component.html",
  styleUrls: ["./create-user-dialog.component.scss"],
})
export class CreateUserDialogComponent {
  userForm: FormGroup
  loading = false
  errorMessage = ""

  roles = [
    { value: "ADMIN", label: "Admin" },
    { value: "RM", label: "Relationship Manager" },
    { value: "ANALYST", label: "Analyst" },
  ]

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    public dialogRef: MatDialogRef<CreateUserDialogComponent>,
  ) {
    this.userForm = this.fb.group({
      username: ["", Validators.required],
      email: ["", [Validators.required, Validators.email]],
      password: ["", [Validators.required, Validators.minLength(6)]],
      role: ["", Validators.required],
    })
  }

  onSubmit(): void {
    if (this.userForm.valid) {
      this.loading = true
      this.errorMessage = ""

      this.authService.register(this.userForm.value).subscribe({
        next: () => {
          this.loading = false
          this.dialogRef.close(true)
        },
        error: (error) => {
          this.loading = false
          this.errorMessage = error.error?.message || "Failed to create user"
        },
      })
    }
  }

  onCancel(): void {
    this.dialogRef.close()
  }
}
