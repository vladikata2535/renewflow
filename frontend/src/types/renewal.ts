import type { Contract } from './contract';
import type { CustomerSegment } from './customer';
import type { Offer } from './offer';

export type RenewalStatus = 'DRAFT' | 'PENDING_SIGNATURE' | 'SIGNED' | 'CANCELLED';

export type RenewalAction = 'GENERATE_DOCUMENT' | 'SIGN' | 'CANCEL';

export interface RenewalCustomer {
  id: number;
  customerNumber: string;
  fullName: string;
  phoneNumber: string;
  email: string;
  segment: CustomerSegment;
}

export interface Renewal {
  id: number;
  status: RenewalStatus;
  customer: RenewalCustomer;
  previousContract: Contract;
  offer: Offer;
  createdByUsername: string;
  createdByName: string;
  createdAt: string;
  contractNumber: string | null;
  documentAvailable: boolean;
  documentGeneratedAt: string | null;
  signedAt: string | null;
  cancelledAt: string | null;
  cancelReason: string | null;
  newContract: Contract | null;
  allowedActions: RenewalAction[];
}

export interface RenewalSummary {
  id: number;
  status: RenewalStatus;
  customerId: number;
  customerNumber: string;
  customerName: string;
  offerName: string;
  createdByName: string;
  createdAt: string;
  contractNumber: string | null;
}
