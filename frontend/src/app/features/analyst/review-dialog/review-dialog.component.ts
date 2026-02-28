import { Component, Inject } from "@angular/core"
import { CommonModule } from "@angular/common"
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from "@angular/forms"
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from "@angular/material/dialog"
import { MatFormFieldModule } from "@angular/material/form-field"
import { MatInputModule } from "@angular/material/input"
import { MatSelectModule } from "@angular/material/select"
import { MatButtonModule } from "@angular/material/button"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import { CreditRequestService } from "../../../core/services/credit-request.service"

@Component({
  selector: "app-review-dialog",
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
  templateUrl: "./review-dialog.component.html",
  styleUrls: ["./review-dialog.component.scss"],
})
export class ReviewDialogComponent {
  reviewForm: FormGroup
  loading = false
  errorMessage = ""

  statuses = [
    { value: "PENDING", label: "Pending" },
    { value: "APPROVED", label: "Approved" },
    { value: "REJECTED", label: "Rejected" },
  ]

  constructor(
    private fb: FormBuilder,
    private creditRequestService: CreditRequestService,
    public dialogRef: MatDialogRef<ReviewDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {
    this.reviewForm = this.fb.group({
      status: [data.status, Validators.required],
      remarks: [data.remarks || ""],
    })
  }

  onSubmit(): void {
    if (this.reviewForm.valid) {
      this.loading = true
      this.errorMessage = ""

      this.creditRequestService
        .updateStatus(this.data.id, this.reviewForm.value)
        .subscribe({
          next: () => {
            this.loading = false
            this.dialogRef.close(true)
          },
          error: (error) => {
            this.loading = false
            this.errorMessage = error.error?.message || "Failed to update status"
          },
        })
    }
  }

  onCancel(): void {
    this.dialogRef.close()
  }
}
