import { keepPreviousData, useQuery } from '@tanstack/react-query';
import {
  type CustomerSearchParams,
  fetchCustomer,
  fetchEligibility,
  searchCustomers,
} from '../../api/customersApi';
import { queryKeys } from '../../api/queryKeys';

export function useCustomerSearch(params: CustomerSearchParams) {
  return useQuery({
    queryKey: queryKeys.customers.search(params),
    queryFn: () => searchCustomers(params),
    placeholderData: keepPreviousData,
  });
}

export function useCustomerDetails(customerId: number) {
  return useQuery({
    queryKey: queryKeys.customers.details(customerId),
    queryFn: () => fetchCustomer(customerId),
  });
}

export function useEligibility(customerId: number) {
  return useQuery({
    queryKey: queryKeys.customers.eligibility(customerId),
    queryFn: () => fetchEligibility(customerId),
  });
}
