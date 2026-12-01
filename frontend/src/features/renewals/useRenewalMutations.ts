import { type QueryClient, useMutation, useQueryClient } from '@tanstack/react-query';
import { queryKeys } from '../../api/queryKeys';
import {
  cancelRenewal,
  createRenewal,
  type CreateRenewalInput,
  generateDocument,
  signRenewal,
} from '../../api/renewalsApi';
import type { Renewal } from '../../types/renewal';

function applyRenewalChange(queryClient: QueryClient, renewal: Renewal) {
  queryClient.setQueryData(queryKeys.renewals.details(renewal.id), renewal);
  void queryClient.invalidateQueries({
    queryKey: queryKeys.customers.details(renewal.customer.id),
  });
  void queryClient.invalidateQueries({
    queryKey: queryKeys.customers.eligibility(renewal.customer.id),
  });
  void queryClient.invalidateQueries({ queryKey: queryKeys.renewals.lists });
  void queryClient.invalidateQueries({ queryKey: queryKeys.dashboard.all });
}

export function useCreateRenewal() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (input: CreateRenewalInput) => createRenewal(input),
    onSuccess: (renewal) => applyRenewalChange(queryClient, renewal),
  });
}

export function useGenerateDocument() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (renewalId: number) => generateDocument(renewalId),
    onSuccess: (renewal) => applyRenewalChange(queryClient, renewal),
  });
}

export function useSignRenewal() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (renewalId: number) => signRenewal(renewalId),
    onSuccess: (renewal) => applyRenewalChange(queryClient, renewal),
  });
}

export function useCancelRenewal() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ renewalId, reason }: { renewalId: number; reason: string }) =>
      cancelRenewal(renewalId, reason),
    onSuccess: (renewal) => applyRenewalChange(queryClient, renewal),
  });
}
