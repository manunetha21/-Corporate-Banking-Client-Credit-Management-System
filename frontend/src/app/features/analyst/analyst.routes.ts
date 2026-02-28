import type { Routes } from "@angular/router"

export const ANALYST_ROUTES: Routes = [
  {
    path: "",
    loadComponent: () =>
      import("./analyst-dashboard/analyst-dashboard.component").then((m) => m.AnalystDashboardComponent),
    children: [
      {
        path: "",
        redirectTo: "credit-requests",
        pathMatch: "full",
      },
      {
        path: "credit-requests",
        loadComponent: () =>
          import("./credit-request-review/credit-request-review.component").then((m) => m.CreditRequestReviewComponent),
      },
    ],
  },
]
