import { Component, type OnInit } from "@angular/core"
import { CommonModule } from "@angular/common"
import { Router, RouterModule } from "@angular/router"
import { MatCardModule } from "@angular/material/card"
import { MatButtonModule } from "@angular/material/button"
import { MatIconModule } from "@angular/material/icon"
import { MatTableModule } from "@angular/material/table"
import { MatFormFieldModule } from "@angular/material/form-field"
import { MatInputModule } from "@angular/material/input"
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner"
import { MatTooltipModule } from "@angular/material/tooltip"
import { FormBuilder, FormGroup } from "@angular/forms"
import { ReactiveFormsModule } from "@angular/forms"
import type { Client } from "../../../core/models/client.model"
import { ClientService } from "../../../core/services/client.service"

@Component({
  selector: "app-client-list",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatTooltipModule,
  ],
  templateUrl: "./client-list.component.html",
  styleUrls: ["./client-list.component.scss"],
})
export class ClientListComponent implements OnInit {
  clients: Client[] = []
  loading = false
  displayedColumns: string[] = ["companyName", "industry", "annualTurnover", "primaryContact", "actions"]
  searchForm: FormGroup

  constructor(
    private clientService: ClientService,
    private router: Router,
    private fb: FormBuilder,
  ) {
    this.searchForm = this.fb.group({
      companyName: [""],
      industry: [""],
    })
  }

  ngOnInit(): void {
    this.loadClients()
  }

  loadClients(): void {
    this.loading = true
    const { companyName, industry } = this.searchForm.value
    this.clientService.getClients(companyName, industry).subscribe({
      next: (clients) => {
        this.clients = clients
        this.loading = false
      },
      error: () => {
        this.loading = false
      },
    })
  }

  onSearch(): void {
    this.loadClients()
  }

  onClear(): void {
    this.searchForm.reset()
    this.loadClients()
  }

  createClient(): void {
    this.router.navigate(["/rm/clients/create"])
  }

  editClient(id: string): void {
    this.router.navigate([`/rm/clients/${id}/edit`])
  }

  createCreditRequest(clientId: string): void {
    this.router.navigate(["/rm/credit-requests/create"], { queryParams: { clientId } })
  }
}
