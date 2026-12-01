import type { Page } from '../types/common';
import type { CustomerDetails, CustomerSummary } from '../types/customer';
import type { Eligibility } from '../types/eligibility';
import { apiClient } from './client';

export interface CustomerSearchParams {
  query?: string;
  page: number;
  size: number;
}

export async function searchCustomers(
  params: CustomerSearchParams,
): Promise<Page<CustomerSummary>> {
  const { data } = await apiClient.get<Page<CustomerSummary>>('/customers', { params });
  return data;
}

export async function fetchCustomer(customerId: number): Promise<CustomerDetails> {
  const { data } = await apiClient.get<CustomerDetails>(`/customers/${customerId}`);
  return data;
}

export async function fetchEligibility(customerId: number): Promise<Eligibility> {
  const { data } = await apiClient.get<Eligibility>(`/customers/${customerId}/eligibility`);
  return data;
}
