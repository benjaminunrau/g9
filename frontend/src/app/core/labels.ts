// Persisted enum values stay language-neutral; the UI translates them here.
export const PROPERTY_TYPE_LABELS = {
  HOUSE: 'Casa',
  APARTMENT: 'Departamento',
  LAND: 'Terreno',
  COMMERCIAL: 'Comercial',
} as const;

export const OPERATION_LABELS = { SALE: 'Venta', RENT: 'Alquiler' } as const;

export const PROPERTY_STATUS_LABELS = {
  AVAILABLE: 'Disponible',
  RESERVED: 'Reservado',
  SOLD: 'Vendido',
  RENTED: 'Alquilado',
} as const;

export const INQUIRY_STATUS_LABELS = {
  NEW: 'Nueva',
  CONTACTED: 'Contactado',
  VISIT_SCHEDULED: 'Visita agendada',
  CLOSED: 'Cerrada',
} as const;

export const ROLE_LABELS = { ADMIN: 'Administrador', AGENT: 'Agente' } as const;

export function entries<T extends Record<string, string>>(labels: T): { value: keyof T & string; label: string }[] {
  return Object.entries(labels).map(([value, label]) => ({ value: value as keyof T & string, label }));
}
