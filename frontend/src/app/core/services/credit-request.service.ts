import { Injectable } from "@angular/core"
import { HttpClient } from "@angular/common/http"
import type { Observable } from "rxjs"
import type { CreditRequest, CreditRequestDto, UpdateStatusRequest } from "../models/credit-request.model"
import { environment } from "../../../environments/environment"

@Injectable({
  providedIn: "root",
})
export class CreditRequestService {
  private readonly API_URL = `${environment.apiUrl}/api/credit-requests`

  constructor(private http: HttpClient) {}

  createCreditRequest(request: CreditRequestDto): Observable<CreditRequest> {
    return this.http.post<CreditRequest>(this.API_URL, request)
  }

  getCreditRequests(): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(this.API_URL)
  }

  getCreditRequestById(id: string): Observable<CreditRequest> {
    return this.http.get<CreditRequest>(`${this.API_URL}/${id}`)
  }

  updateStatus(id: string, update: UpdateStatusRequest): Observable<CreditRequest> {
    return this.http.put<CreditRequest>(`${this.API_URL}/${id}`, update)
  }
}
