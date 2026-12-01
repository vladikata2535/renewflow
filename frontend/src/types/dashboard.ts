import type { RenewalStatus } from './renewal';

export interface DashboardTotals {
  created: number;
  signed: number;
  cancelled: number;
  open: number;
  conversionPercent: number;
}

export interface DailyCount {
  date: string;
  created: number;
  signed: number;
  cancelled: number;
}

export interface OfferCount {
  offerName: string;
  count: number;
}

export interface StatusCount {
  status: RenewalStatus;
  count: number;
}

export interface Dashboard {
  from: string;
  to: string;
  totals: DashboardTotals;
  perDay: DailyCount[];
  perOffer: OfferCount[];
  perStatus: StatusCount[];
}
