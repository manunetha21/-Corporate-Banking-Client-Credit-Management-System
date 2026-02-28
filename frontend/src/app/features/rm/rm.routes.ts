import type { Routes } from "@angular/router"

export const RM_ROUTES: Routes = [
  {
    path: "",
    loadComponent: () => import("./rm-dashboard/rm-dashboard.component").then((m) => m.RmDashboardComponent),
    children: [
      {
        path: "",
        redirectTo: "clients",
        pathMatch: "full",
      },
      {
        path: "clients",
        loadComponent: () => import("./client-list/client-list.component").then((m) => m.ClientListComponent),
      },
      {
        path: "clients/create",
        loadComponent: () => import("./client-form/client-form.component").then((m) => m.ClientFormComponent),
      },
      {
        path: "clients/:id/edit",
        loadComponent: () => import("./client-form/client-form.component").then((m) => m.ClientFormComponent),
      },
      {
        path: "credit-requests",
        loadComponent: () =>
          import("./credit-request-list/credit-request-list.component").then((m) => m.CreditRequestListComponent),
      },
      {
        path: "credit-requests/create",
        loadComponent: () =>
          import("./credit-request-form/credit-request-form.component").then((m) => m.CreditRequestFormComponent),
      },
    ],
  },
]
