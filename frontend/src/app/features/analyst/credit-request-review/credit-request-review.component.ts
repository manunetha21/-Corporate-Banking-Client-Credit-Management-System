import { Component, type OnInit } from "@angular/core"
import { CommonModule } from "@angular/common"
import { RouterModule } from "@angular/router"
import { MatCardModule } from "@angular/material/card"
import { MatButtonModule } from "@angular/material/button"
import { MatIconModule } from "@angular/material/icon"
import { MatTableModule } from "@angular/material/table"
import { MatChipsModule } from "@angular/material/chips"
import { MatDialogModule, MatDialog } from "@angular/material/dialog"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import type { CreditRequest } from "../../../core/models/credit-request.model"
import { CreditRequestService } from "../../../core/services/credit-request.service"
import { ReviewDialogComponent } from "../review-dialog/review-dialog.component"

@Component({
  selector: "app-credit-request-review",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatDialogModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: "./credit-request-review.component.html",
  styleUrls: ["./credit-request-review.component.scss"],
})
export class CreditRequestReviewComponent implements OnInit {
  creditRequests: CreditRequest[] = []
  loading = false
  displayedColumns: string[] = ["requestAmount", "tenureMonths", "purpose", "status", "remarks", "actions"]

  constructor(
    private creditRequestService: CreditRequestService,
    private dialog: MatDialog,
  ) {}

  ngOnInit(): void {
    this.loadCreditRequests()
  }

  loadCreditRequests(): void {
    this.loading = true
    this.creditRequestService.getCreditRequests().subscribe({
      next: (requests) => {
        this.creditRequests = requests
        this.loading = false
      },
      error: () => {
        this.loading = false
      },
    })
  }

  openReviewDialog(request: CreditRequest): void {
    const dialogRef = this.dialog.open(ReviewDialogComponent, {
      width: "500px",
      data: request,
    })

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadCreditRequests()
      }
    })
  }

  getStatusColor(status: string): string {
    switch (status?.toUpperCase()) {
      case "APPROVED":
        return "success"
      case "REJECTED":
        return "error"
      case "PENDING":
        return "warning"
      default:
        return "info"
    }
  }
  
  getStatusIcon(status: string): string {
    switch (status?.toUpperCase()) {
      case "APPROVED":
        return "check_circle"
      case "REJECTED":
        return "cancel"
      case "PENDING":
        return "pending"
      default:
        return "info"
    }
  }
}
