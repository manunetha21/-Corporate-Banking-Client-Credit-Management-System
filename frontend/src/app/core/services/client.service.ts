import { Injectable } from "@angular/core"
import { HttpClient } from "@angular/common/http"
import type { Observable } from "rxjs"
import type { Client, ClientRequest } from "../models/client.model"
import { environment } from "../../../environments/environment"

@Injectable({
  providedIn: "root",
})
export class ClientService {
  private readonly API_URL = `${environment.apiUrl}/api`

  constructor(private http: HttpClient) {}

  createClient(client: ClientRequest): Observable<Client> {
    return this.http.post<Client>(`${this.API_URL}/rm/clients`, client)
  }

  getClients(companyName?: string, industry?: string): Observable<Client[]> {
    let url = `${this.API_URL}/clients`
    const params = []

    if (companyName) params.push(`companyName=${encodeURIComponent(companyName)}`)
    if (industry) params.push(`industry=${encodeURIComponent(industry)}`)

    if (params.length > 0) {
      url += `?${params.join("&")}`
    }

    return this.http.get<Client[]>(url)
  }

  getClientById(id: string): Observable<Client> {
    return this.http.get<Client>(`${this.API_URL}/clients/${id}`)
  }

  updateClient(id: string, client: ClientRequest): Observable<Client> {
    return this.http.put<Client>(`${this.API_URL}/clients/${id}`, client)
  }
}
