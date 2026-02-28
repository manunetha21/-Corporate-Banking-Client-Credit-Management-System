export interface CreditRequest {
  id: string
  clientId: string
  submittedBy: string
  requestAmount: number
  tenureMonths: number
  purpose: string
  status: "PENDING" | "APPROVED" | "REJECTED"
  remarks: string
  createdAt: string
}

export interface CreditRequestDto {
  clientId: string
  requestAmount: number
  tenureMonths: number
  purpose: string
}

export interface UpdateStatusRequest {
  status: "PENDING" | "APPROVED" | "REJECTED"
  remarks: string
}
