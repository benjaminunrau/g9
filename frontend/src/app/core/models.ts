export type Role = 'ADMIN' | 'AGENT';
export type PropertyType = 'HOUSE' | 'APARTMENT' | 'LAND' | 'COMMERCIAL';
export type OperationType = 'SALE' | 'RENT';
export type PropertyStatus = 'AVAILABLE' | 'RESERVED' | 'SOLD' | 'RENTED';
export type InquiryStatus = 'NEW' | 'CONTACTED' | 'VISIT_SCHEDULED' | 'CLOSED';

export interface AuthUser {
  id: string;
  fullName: string;
  email: string;
  role: Role;
}

export interface Property {
  id: string;
  title: string;
  description: string;
  propertyType: PropertyType;
  operationType: OperationType;
  price: number;
  currency: string;
  city: string;
  status: PropertyStatus;
  agentId: string | null;
  createdAt: string;
  updatedAt: string;
}

export type PropertyInput = Omit<Property, 'id' | 'agentId' | 'createdAt' | 'updatedAt'>;

export interface Client {
  id: string;
  fullName: string;
  email: string | null;
  phone: string | null;
  notes: string;
  createdAt: string;
  updatedAt: string;
}

export interface ClientInput {
  fullName: string;
  email: string | null;
  phone: string | null;
  notes: string;
}

export interface Inquiry {
  id: string;
  propertyId: string;
  propertyTitle: string;
  clientId: string;
  clientName: string;
  assignedAgentId: string | null;
  status: InquiryStatus;
  notes: string;
  createdAt: string;
  updatedAt: string;
}

export interface InquiryInput {
  propertyId: string;
  clientId: string;
  notes: string;
}

export interface Agent {
  id: string;
  fullName: string;
  email: string;
}

export interface ManagedAgent {
  id: string;
  fullName: string;
  email: string;
  role: Role;
  active: boolean;
  createdAt: string;
}

export interface ApiError {
  status: number;
  message: string;
  fieldErrors?: Record<string, string>;
}
