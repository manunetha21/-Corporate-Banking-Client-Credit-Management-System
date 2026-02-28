import { Component, type OnInit } from "@angular/core"
import { CommonModule } from "@angular/common"
import { FormBuilder, type FormGroup, ReactiveFormsModule, Validators } from "@angular/forms"
import { ActivatedRoute, Router, RouterModule } from "@angular/router"
import { MatCardModule } from "@angular/material/card"
import { MatFormFieldModule } from "@angular/material/form-field"
import { MatInputModule } from "@angular/material/input"
import { MatSelectModule } from "@angular/material/select"
import { MatButtonModule } from "@angular/material/button"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import { MatIconModule } from "@angular/material/icon"
import type { Client } from "../../../core/models/client.model"
import { ClientService } from "../../../core/services/client.service"
import { CreditRequestService } from "../../../core/services/credit-request.service"

@Component({
  selector: "app-credit-request-form",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatIconModule,
  ],
  templateUrl: "./credit-request-form.component.html",
  styleUrls: ["./credit-request-form.component.scss"],
})
export class CreditRequestFormComponent implements OnInit {
  creditRequestForm!: FormGroup
  clients: Client[] = []
  loading = false
  errorMessage = ""

  constructor(
    private fb: FormBuilder,
    private clientService: ClientService,
    private creditRequestService: CreditRequestService,
    private router: Router,
    private route: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.creditRequestForm = this.fb.group({
      clientId: ["", Validators.required],
      requestAmount: ["", [Validators.required, Validators.min(1)]],
      tenureMonths: ["", [Validators.required, Validators.min(1)]],
      purpose: ["", Validators.required],
    })

    this.loadClients()

    const clientId = this.route.snapshot.queryParamMap.get("clientId")
    if (clientId) {
      this.creditRequestForm.patchValue({ clientId })
    }
  }

  loadClients(): void {
    this.clientService.getClients().subscribe({
      next: (clients) => {
        this.clients = clients
      },
      error: () => {
        this.errorMessage = "Failed to load clients"
      },
    })
  }

  onSubmit(): void {
    if (this.creditRequestForm.valid) {
      this.loading = true
      this.errorMessage = ""

      this.creditRequestService.createCreditRequest(this.creditRequestForm.value).subscribe({
        next: () => {
          this.loading = false
          this.router.navigate(["/rm/credit-requests"])
        },
        error: (error) => {
          this.loading = false
          this.errorMessage = error.error?.message || "Failed to create credit request"
        },
      })
    }
  }

  onCancel(): void {
    this.router.navigate(["/rm/credit-requests"])
  }
}
