export interface Client {
  id: string
  companyName: string
  industry: string
  address: string
  primaryContact: PrimaryContact
  annualTurnover: number
  documentsSubmitted: boolean
  rmId: string
}

export interface PrimaryContact {
  name: string
  email: string
  phone: string
}

export interface ClientRequest {
  companyName: string
  industry: string
  address: string
  primaryContact: PrimaryContact
  annualTurnover: number
  documentsSubmitted: boolean
}
