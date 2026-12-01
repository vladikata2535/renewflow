export type AuditAction =
  | 'USER_LOGGED_IN'
  | 'RENEWAL_CREATED'
  | 'RENEWAL_DOCUMENT_GENERATED'
  | 'RENEWAL_SIGNED'
  | 'RENEWAL_CANCELLED'
  | 'OFFER_CREATED'
  | 'OFFER_UPDATED'
  | 'OFFER_ACTIVATED'
  | 'OFFER_DEACTIVATED';

export const AUDIT_ACTIONS: readonly AuditAction[] = [
  'USER_LOGGED_IN',
  'RENEWAL_CREATED',
  'RENEWAL_DOCUMENT_GENERATED',
  'RENEWAL_SIGNED',
  'RENEWAL_CANCELLED',
  'OFFER_CREATED',
  'OFFER_UPDATED',
  'OFFER_ACTIVATED',
  'OFFER_DEACTIVATED',
];

export type AuditDetailValue = string | number | boolean | null;

export interface AuditEvent {
  id: number;
  actor: string;
  action: AuditAction;
  entityType: string;
  entityId: string | null;
  details: Record<string, AuditDetailValue>;
  occurredAt: string;
}

export interface AuditFilter {
  actor?: string;
  action?: AuditAction;
  from?: string;
  to?: string;
  page: number;
  size: number;
}
