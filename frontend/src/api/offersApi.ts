import type { Page } from '../types/common';
import type { Offer, OfferInput, Plan } from '../types/offer';
import { apiClient } from './client';

export interface OfferListParams {
  page: number;
  size: number;
}

export async function fetchOffers(params: OfferListParams): Promise<Page<Offer>> {
  const { data } = await apiClient.get<Page<Offer>>('/admin/offers', { params });
  return data;
}

export async function fetchPlans(): Promise<Plan[]> {
  const { data } = await apiClient.get<Plan[]>('/admin/plans');
  return data;
}

export async function createOffer(input: OfferInput): Promise<Offer> {
  const { data } = await apiClient.post<Offer>('/admin/offers', input);
  return data;
}

export async function updateOffer(offerId: number, input: OfferInput): Promise<Offer> {
  const { data } = await apiClient.put<Offer>(`/admin/offers/${offerId}`, input);
  return data;
}

export async function setOfferActive(offerId: number, active: boolean): Promise<Offer> {
  const { data } = await apiClient.patch<Offer>(`/admin/offers/${offerId}/active`, { active });
  return data;
}
