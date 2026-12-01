import type { Contract } from './contract';
import type { Offer } from './offer';

export type ReasonCode =
  | 'NO_RENEWABLE_CONTRACT'
  | 'CONTRACT_NOT_IN_RENEWAL_WINDOW'
  | 'CONTRACT_EXPIRED_TOO_LONG_AGO'
  | 'UNPAID_BALANCE'
  | 'RENEWAL_IN_PROGRESS';

export interface IneligibilityReason {
  code: ReasonCode;
  message: string;
}

export interface Eligibility {
  eligible: boolean;
  reasons: IneligibilityReason[];
  contractInScope: Contract | null;
  offers: Offer[];
}
