import { Component } from "@angular/core"
import { CommonModule } from "@angular/common"
import { Router } from "@angular/router"
import { RouterModule } from "@angular/router"
import { MatToolbarModule } from "@angular/material/toolbar"
import { MatButtonModule } from "@angular/material/button"
import { MatIconModule } from "@angular/material/icon"
import { MatSidenavModule } from "@angular/material/sidenav"
import { MatListModule } from "@angular/material/list"
import { MatTooltipModule } from "@angular/material/tooltip"
import { AuthService } from "../../../core/services/auth.service"

@Component({
  selector: "app-analyst-dashboard",
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatSidenavModule,
    MatListModule,
    MatTooltipModule,
  ],
  templateUrl: "./analyst-dashboard.component.html",
  styleUrls: ["./analyst-dashboard.component.scss"],
})
export class AnalystDashboardComponent {
  constructor(
    private authService: AuthService,
    private router: Router,
  ) {}

  get currentUser() {
    return this.authService.currentUser()
  }

  logout(): void {
    this.authService.logout()
  }
}
