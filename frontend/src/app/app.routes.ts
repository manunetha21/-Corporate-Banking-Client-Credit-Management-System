import type { Routes } from "@angular/router"
import { authGuard } from "./core/guards/auth.guard"
import { roleGuard } from "./core/guards/role.guard"

export const routes: Routes = [
  {
    path: "login",
    loadComponent: () => import("./features/auth/login/login.component").then((m) => m.LoginComponent),
  },
  {
    path: "rm",
    canActivate: [authGuard, roleGuard],
    data: { role: "RM" },
    loadChildren: () => import("./features/rm/rm.routes").then((m) => m.RM_ROUTES),
  },
  {
    path: "analyst",
    canActivate: [authGuard, roleGuard],
    data: { role: "ANALYST" },
    loadChildren: () => import("./features/analyst/analyst.routes").then((m) => m.ANALYST_ROUTES),
  },
  {
    path: "admin",
    canActivate: [authGuard, roleGuard],
    data: { role: "ADMIN" },
    loadChildren: () => import("./features/admin/admin.routes").then((m) => m.ADMIN_ROUTES),
  },
  {
    path: "",
    redirectTo: "login",
    pathMatch: "full",
  },
  {
    path: "**",
    redirectTo: "login",
  },
]
