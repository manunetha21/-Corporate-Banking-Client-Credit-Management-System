import { Component, type OnInit } from "@angular/core"
import { CommonModule } from "@angular/common"
import { Router, RouterModule } from "@angular/router"
import { MatCardModule } from "@angular/material/card"
import { MatButtonModule } from "@angular/material/button"
import { MatIconModule } from "@angular/material/icon"
import { MatTableModule } from "@angular/material/table"
import { MatChipsModule } from "@angular/material/chips"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import type { CreditRequest } from "../../../core/models/credit-request.model"
import { CreditRequestService } from "../../../core/services/credit-request.service"

@Component({
  selector: "app-credit-request-list",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: "./credit-request-list.component.html",
  styleUrls: ["./credit-request-list.component.scss"],
})
export class CreditRequestListComponent implements OnInit {
  creditRequests: CreditRequest[] = []
  loading = false
  displayedColumns: string[] = ["requestAmount", "tenureMonths", "purpose", "status", "createdAt"]

  constructor(
    private creditRequestService: CreditRequestService,
    private router: Router,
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

  createCreditRequest(): void {
    this.router.navigate(["/rm/credit-requests/create"])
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
