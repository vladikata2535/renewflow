import type { Contract } from './contract';
import type { RenewalSummary } from './renewal';

export type CustomerSegment = 'CONSUMER' | 'SOHO';

export interface CustomerSummary {
  id: number;
  customerNumber: string;
  firstName: string;
  lastName: string;
  phoneNumber: string;
  email: string;
  segment: CustomerSegment;
  hasUnpaidBalance: boolean;
}

export interface CustomerDetails {
  customer: CustomerSummary;
  contracts: Contract[];
  renewals: RenewalSummary[];
}
