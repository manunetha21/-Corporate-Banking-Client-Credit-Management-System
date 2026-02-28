import { inject } from "@angular/core"
import { Router, type CanActivateFn, type ActivatedRouteSnapshot } from "@angular/router"
import { AuthService } from "../services/auth.service"

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const authService = inject(AuthService)
  const router = inject(Router)

  const requiredRole = route.data["role"]

  if (authService.hasRole(requiredRole)) {
    return true
  }

  router.navigate(["/login"])
  return false
}
