export type OfferSegment = 'CONSUMER' | 'SOHO' | 'ALL';

export interface Offer {
  id: number;
  name: string;
  planId: number;
  planCode: string;
  planName: string;
  dataGb: number;
  minutes: number;
  durationMonths: number;
  monthlyPrice: number;
  discountPercent: number;
  effectiveMonthlyPrice: number;
  segment: OfferSegment;
  active: boolean;
  validFrom: string;
  validTo: string;
}

export interface OfferInput {
  planId: number;
  name: string;
  durationMonths: number;
  monthlyPrice: number;
  discountPercent: number;
  segment: OfferSegment;
  active: boolean;
  validFrom: string;
  validTo: string;
}

export interface Plan {
  id: number;
  code: string;
  name: string;
  monthlyPrice: number;
  dataGb: number;
  minutes: number;
  description: string;
}
