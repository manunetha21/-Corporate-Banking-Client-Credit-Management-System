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
import type { User } from "../../../core/models/user.model"
import { UserService } from "../../../core/services/user.service"
import { CreateUserDialogComponent } from "../create-user-dialog/create-user-dialog.component"

@Component({
  selector: "app-user-management",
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
  templateUrl: "./user-management.component.html",
  styleUrls: ["./user-management.component.scss"],
})
export class UserManagementComponent implements OnInit {
  users: User[] = []
  loading = false
  displayedColumns: string[] = ["username", "email", "role", "active", "actions"]

  constructor(
    private userService: UserService,
    private dialog: MatDialog,
  ) {}

  ngOnInit(): void {
    this.loadUsers()
  }

  loadUsers(): void {
    this.loading = true
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.users = users
        this.loading = false
      },
      error: () => {
        this.loading = false
      },
    })
  }

  openCreateUserDialog(): void {
    const dialogRef = this.dialog.open(CreateUserDialogComponent, {
      width: "500px",
    })

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadUsers()
      }
    })
  }

  toggleUserStatus(user: User): void {
    const newStatus = !user.active
    this.userService.updateUserStatus(user.id, newStatus).subscribe({
      next: () => {
        this.loadUsers()
      },
      error: (error) => {
        console.error("Failed to update user status:", error)
      },
    })
  }
}
