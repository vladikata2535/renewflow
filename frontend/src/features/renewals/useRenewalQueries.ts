import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { queryKeys } from '../../api/queryKeys';
import {
  fetchDocument,
  fetchRenewal,
  fetchRenewals,
  type RenewalListParams,
} from '../../api/renewalsApi';
import type { Renewal } from '../../types/renewal';

export function useRenewal(renewalId: number | null) {
  return useQuery({
    queryKey: queryKeys.renewals.details(renewalId ?? 0),
    queryFn: () => fetchRenewal(renewalId ?? 0),
    enabled: renewalId !== null,
  });
}

export function useRenewalList(params: RenewalListParams) {
  return useQuery({
    queryKey: queryKeys.renewals.list(params),
    queryFn: () => fetchRenewals(params),
    placeholderData: keepPreviousData,
  });
}

export function useRenewalDocumentUrl(renewal: Renewal | undefined) {
  const document = useQuery({
    queryKey: queryKeys.renewals.document(renewal?.id ?? 0, renewal?.documentGeneratedAt ?? null),
    queryFn: () => fetchDocument(renewal?.id ?? 0),
    enabled: Boolean(renewal?.documentAvailable),
    staleTime: Infinity,
  });
  const [url, setUrl] = useState<string | null>(null);

  useEffect(() => {
    if (!document.data) {
      setUrl(null);
      return;
    }
    const objectUrl = URL.createObjectURL(document.data);
    setUrl(objectUrl);
    return () => URL.revokeObjectURL(objectUrl);
  }, [document.data]);

  return { url, isLoading: document.isLoading, error: document.error };
}
