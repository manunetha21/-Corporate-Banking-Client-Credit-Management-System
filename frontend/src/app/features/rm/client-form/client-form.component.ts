import { Component, type OnInit } from "@angular/core"
import { CommonModule } from "@angular/common"
import { FormBuilder, type FormGroup, ReactiveFormsModule, Validators } from "@angular/forms"
import { ActivatedRoute, Router, RouterModule } from "@angular/router"
import { MatCardModule } from "@angular/material/card"
import { MatFormFieldModule } from "@angular/material/form-field"
import { MatInputModule } from "@angular/material/input"
import { MatButtonModule } from "@angular/material/button"
import { MatCheckboxModule } from "@angular/material/checkbox"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import { MatIconModule } from "@angular/material/icon"
import { ClientService } from "../../../core/services/client.service"

@Component({
  selector: "app-client-form",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCheckboxModule,
    MatProgressSpinnerModule,
    MatIconModule,
  ],
  templateUrl: "./client-form.component.html",
  styleUrls: ["./client-form.component.scss"],
})
export class ClientFormComponent implements OnInit {
  clientForm!: FormGroup
  loading = false
  isEditMode = false
  clientId: string | null = null
  errorMessage = ""

  constructor(
    private fb: FormBuilder,
    private clientService: ClientService,
    private router: Router,
    private route: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.clientId = this.route.snapshot.paramMap.get("id")
    this.isEditMode = !!this.clientId

    this.clientForm = this.fb.group({
      companyName: ["", Validators.required],
      industry: ["", Validators.required],
      address: ["", Validators.required],
      primaryContact: this.fb.group({
        name: ["", Validators.required],
        email: ["", [Validators.required, Validators.email]],
        phone: ["", Validators.required],
      }),
      annualTurnover: ["", [Validators.required, Validators.min(0)]],
      documentsSubmitted: [false],
    })

    if (this.isEditMode && this.clientId) {
      this.loadClient(this.clientId)
    }
  }

  loadClient(id: string): void {
    this.loading = true
    this.clientService.getClientById(id).subscribe({
      next: (client) => {
        this.clientForm.patchValue(client)
        this.loading = false
      },
      error: () => {
        this.loading = false
        this.errorMessage = "Failed to load client data"
      },
    })
  }

  onSubmit(): void {
    if (this.clientForm.valid) {
      this.loading = true
      this.errorMessage = ""

      const request =
        this.isEditMode && this.clientId
          ? this.clientService.updateClient(this.clientId, this.clientForm.value)
          : this.clientService.createClient(this.clientForm.value)

      request.subscribe({
        next: () => {
          this.loading = false
          this.router.navigate(["/rm/clients"])
        },
        error: (error) => {
          this.loading = false
          this.errorMessage = error.error?.message || "Operation failed"
        },
      })
    }
  }

  onCancel(): void {
    this.router.navigate(["/rm/clients"])
  }
}
