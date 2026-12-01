import type { Page } from '../types/common';
import type { Renewal, RenewalStatus, RenewalSummary } from '../types/renewal';
import { apiClient } from './client';

export interface RenewalListParams {
  status?: RenewalStatus;
  page: number;
  size: number;
}

export interface CreateRenewalInput {
  customerId: number;
  offerId: number;
}

export async function createRenewal(input: CreateRenewalInput): Promise<Renewal> {
  const { data } = await apiClient.post<Renewal>('/renewals', input);
  return data;
}

export async function fetchRenewal(renewalId: number): Promise<Renewal> {
  const { data } = await apiClient.get<Renewal>(`/renewals/${renewalId}`);
  return data;
}

export async function fetchRenewals(params: RenewalListParams): Promise<Page<RenewalSummary>> {
  const { data } = await apiClient.get<Page<RenewalSummary>>('/renewals', { params });
  return data;
}

export async function generateDocument(renewalId: number): Promise<Renewal> {
  const { data } = await apiClient.post<Renewal>(`/renewals/${renewalId}/document`);
  return data;
}

export async function fetchDocument(renewalId: number): Promise<Blob> {
  const { data } = await apiClient.get<Blob>(`/renewals/${renewalId}/document`, {
    responseType: 'blob',
  });
  return data;
}

export async function signRenewal(renewalId: number): Promise<Renewal> {
  const { data } = await apiClient.post<Renewal>(`/renewals/${renewalId}/sign`);
  return data;
}

export async function cancelRenewal(renewalId: number, reason: string): Promise<Renewal> {
  const { data } = await apiClient.post<Renewal>(`/renewals/${renewalId}/cancel`, { reason });
  return data;
}
