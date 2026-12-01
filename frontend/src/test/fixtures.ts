import type { CurrentUser } from '../types/auth';
import type { Contract } from '../types/contract';
import type { CustomerDetails } from '../types/customer';
import type { Eligibility } from '../types/eligibility';
import type { Offer } from '../types/offer';
import type { Renewal } from '../types/renewal';

export const agent: CurrentUser = { username: 'agent', fullName: 'Mira Dimova', role: 'AGENT' };

export const activeContract: Contract = {
  id: 1,
  planCode: 'NOVA_M',
  planName: 'Nova M',
  startDate: '2024-12-04',
  endDate: '2026-12-04',
  status: 'ACTIVE',
  monthlyPrice: 14.99,
};

export const loyaltyOffer: Offer = {
  id: 2,
  name: 'Nova L Loyalty 24',
  planId: 3,
  planCode: 'NOVA_L',
  planName: 'Nova L',
  dataGb: 50,
  minutes: 3000,
  durationMonths: 24,
  monthlyPrice: 19.99,
  discountPercent: 15,
  effectiveMonthlyPrice: 16.99,
  segment: 'CONSUMER',
  active: true,
  validFrom: '2026-10-01',
  validTo: '2027-03-31',
};

export const basicOffer: Offer = {
  ...loyaltyOffer,
  id: 5,
  name: 'Nova S Basic 12',
  planId: 1,
  planCode: 'NOVA_S',
  planName: 'Nova S',
  dataGb: 5,
  minutes: 300,
  durationMonths: 12,
  monthlyPrice: 9.99,
  discountPercent: 0,
  effectiveMonthlyPrice: 9.99,
  segment: 'ALL',
};

export const eligible: Eligibility = {
  eligible: true,
  reasons: [],
  contractInScope: activeContract,
  offers: [loyaltyOffer, basicOffer],
};

export const notEligible: Eligibility = {
  eligible: false,
  reasons: [
    {
      code: 'UNPAID_BALANCE',
      message: 'The customer has an unpaid balance that must be settled first',
    },
    { code: 'RENEWAL_IN_PROGRESS', message: 'The customer already has a renewal in progress' },
  ],
  contractInScope: activeContract,
  offers: [],
};

export const customerDetails: CustomerDetails = {
  customer: {
    id: 1,
    customerNumber: 'NT-100201',
    firstName: 'Ivan',
    lastName: 'Petrov',
    phoneNumber: '+359881048271',
    email: 'ivan.petrov@example.com',
    segment: 'CONSUMER',
    hasUnpaidBalance: false,
  },
  contracts: [activeContract],
  renewals: [],
};

export const draftRenewal: Renewal = {
  id: 14,
  status: 'DRAFT',
  customer: {
    id: 1,
    customerNumber: 'NT-100201',
    fullName: 'Ivan Petrov',
    phoneNumber: '+359881048271',
    email: 'ivan.petrov@example.com',
    segment: 'CONSUMER',
  },
  previousContract: activeContract,
  offer: loyaltyOffer,
  createdByUsername: 'agent',
  createdByName: 'Mira Dimova',
  createdAt: '2026-12-01T09:00:00Z',
  contractNumber: null,
  documentAvailable: false,
  documentGeneratedAt: null,
  signedAt: null,
  cancelledAt: null,
  cancelReason: null,
  newContract: null,
  allowedActions: ['GENERATE_DOCUMENT', 'CANCEL'],
};
