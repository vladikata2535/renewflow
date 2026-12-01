import type { AuditFilter } from '../types/audit';
import type { CustomerSearchParams } from './customersApi';
import type { DashboardPeriod } from './dashboardApi';
import type { OfferListParams } from './offersApi';
import type { RenewalListParams } from './renewalsApi';

export const queryKeys = {
  currentUser: ['current-user'] as const,
  customers: {
    all: ['customers'] as const,
    search: (params: CustomerSearchParams) => ['customers', 'search', params] as const,
    details: (customerId: number) => ['customers', customerId] as const,
    eligibility: (customerId: number) => ['customers', customerId, 'eligibility'] as const,
  },
  renewals: {
    lists: ['renewals', 'list'] as const,
    list: (params: RenewalListParams) => ['renewals', 'list', params] as const,
    details: (renewalId: number) => ['renewals', renewalId] as const,
    document: (renewalId: number, generatedAt: string | null) =>
      ['renewals', renewalId, 'document', generatedAt] as const,
  },
  offers: {
    all: ['offers'] as const,
    list: (params: OfferListParams) => ['offers', 'list', params] as const,
    plans: ['plans'] as const,
  },
  audit: {
    list: (filter: AuditFilter) => ['audit-events', filter] as const,
  },
  dashboard: {
    all: ['dashboard'] as const,
    period: (period: DashboardPeriod) => ['dashboard', period] as const,
  },
};
