import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
  type QueryClient,
} from '@tanstack/react-query';
import {
  createOffer,
  fetchOffers,
  fetchPlans,
  type OfferListParams,
  setOfferActive,
  updateOffer,
} from '../../api/offersApi';
import { queryKeys } from '../../api/queryKeys';
import type { OfferInput } from '../../types/offer';

function refreshOfferViews(queryClient: QueryClient) {
  void queryClient.invalidateQueries({ queryKey: queryKeys.offers.all });
  void queryClient.invalidateQueries({ queryKey: queryKeys.customers.all });
}

export function useOfferList(params: OfferListParams) {
  return useQuery({
    queryKey: queryKeys.offers.list(params),
    queryFn: () => fetchOffers(params),
    placeholderData: keepPreviousData,
  });
}

export function usePlans() {
  return useQuery({
    queryKey: queryKeys.offers.plans,
    queryFn: fetchPlans,
    staleTime: Infinity,
  });
}

export function useSaveOffer() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ offerId, input }: { offerId: number | null; input: OfferInput }) =>
      offerId === null ? createOffer(input) : updateOffer(offerId, input),
    onSuccess: () => refreshOfferViews(queryClient),
  });
}

export function useSetOfferActive() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ offerId, active }: { offerId: number; active: boolean }) =>
      setOfferActive(offerId, active),
    onSuccess: () => refreshOfferViews(queryClient),
  });
}
