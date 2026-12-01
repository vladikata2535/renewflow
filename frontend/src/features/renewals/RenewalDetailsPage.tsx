import { Alert, Button, Card, CardContent, Skeleton, Stack, Typography } from '@mui/material';
import { useState } from 'react';
import { Link as RouterLink, useParams } from 'react-router-dom';
import { errorMessage } from '../../api/errors';
import { ErrorState } from '../../components/ErrorState';
import { NotFound } from '../../components/NotFound';
import { PageHeader } from '../../components/PageHeader';
import { StatusChip } from '../../components/StatusChip';
import { useToast } from '../../hooks/useToast';
import type { Renewal } from '../../types/renewal';
import { formatDateTime } from '../../utils/format';
import { CancelRenewalDialog } from './CancelRenewalDialog';
import { DocumentPreview } from './DocumentPreview';
import { RenewalOverview } from './RenewalOverview';
import { SignatureDialog } from './SignatureDialog';
import { useCancelRenewal, useGenerateDocument, useSignRenewal } from './useRenewalMutations';
import { useRenewal } from './useRenewalQueries';

export function RenewalDetailsPage() {
  const renewalId = Number(useParams().renewalId);
  if (!Number.isInteger(renewalId) || renewalId <= 0) {
    return <NotFound />;
  }
  return <RenewalDetails renewalId={renewalId} />;
}

function RenewalDetails({ renewalId }: { renewalId: number }) {
  const toast = useToast();
  const renewal = useRenewal(renewalId);
  const generateDocument = useGenerateDocument();
  const signRenewal = useSignRenewal();
  const cancelRenewal = useCancelRenewal();
  const [cancelOpen, setCancelOpen] = useState(false);
  const [signatureOpen, setSignatureOpen] = useState(false);

  if (renewal.isError) {
    return <ErrorState error={renewal.error} onRetry={() => void renewal.refetch()} />;
  }
  if (!renewal.data) {
    return <Skeleton variant="rounded" height={360} />;
  }

  const current = renewal.data;
  const can = (action: Renewal['allowedActions'][number]) =>
    current.allowedActions.includes(action);
  const notifyError = (error: unknown) => toast.showError(errorMessage(error));

  return (
    <>
      <PageHeader
        title={`Renewal #${current.id}`}
        subtitle={
          <Stack direction="row" spacing={1} alignItems="center" component="span">
            <StatusChip status={current.status} />
            {current.contractNumber && <span>Contract {current.contractNumber}</span>}
          </Stack>
        }
        actions={
          <>
            {can('CANCEL') && (
              <Button color="error" onClick={() => setCancelOpen(true)}>
                Cancel renewal
              </Button>
            )}
            {can('GENERATE_DOCUMENT') && (
              <Button
                variant={can('SIGN') ? 'outlined' : 'contained'}
                disabled={generateDocument.isPending}
                onClick={() =>
                  generateDocument.mutate(current.id, {
                    onSuccess: () => toast.showSuccess('Contract generated'),
                    onError: notifyError,
                  })
                }
              >
                {current.documentAvailable ? 'Regenerate contract' : 'Generate contract'}
              </Button>
            )}
            {can('SIGN') && (
              <Button variant="contained" onClick={() => setSignatureOpen(true)}>
                Confirm signature
              </Button>
            )}
          </>
        }
      />
      <Stack spacing={3}>
        <RenewalOverview
          customerName={current.customer.fullName}
          customerNumber={current.customer.customerNumber}
          currentContract={current.previousContract}
          offer={current.offer}
          newContract={current.newContract}
        />
        <Card>
          <CardContent>
            <Typography variant="h6" component="h2" gutterBottom>
              Timeline
            </Typography>
            <Stack spacing={1}>
              <TimelineEntry label={`Created by ${current.createdByName}`} at={current.createdAt} />
              <TimelineEntry label="Contract generated" at={current.documentGeneratedAt} />
              <TimelineEntry label="Signed" at={current.signedAt} />
              <TimelineEntry label="Cancelled" at={current.cancelledAt} />
            </Stack>
            {current.cancelReason && (
              <Alert severity="info" sx={{ mt: 2 }}>
                Cancellation reason: {current.cancelReason}
              </Alert>
            )}
          </CardContent>
        </Card>
        {current.documentAvailable && (
          <Card>
            <CardContent>
              <Typography variant="h6" component="h2" gutterBottom>
                Contract document
              </Typography>
              <DocumentPreview renewal={current} />
            </CardContent>
          </Card>
        )}
        <Stack direction="row">
          <Button component={RouterLink} to={`/customers/${current.customer.id}`}>
            Open customer
          </Button>
        </Stack>
      </Stack>
      <SignatureDialog
        open={signatureOpen}
        customerName={current.customer.fullName}
        contractNumber={current.contractNumber}
        submitting={signRenewal.isPending}
        onClose={() => setSignatureOpen(false)}
        onConfirm={() =>
          signRenewal.mutate(current.id, {
            onSuccess: () => {
              setSignatureOpen(false);
              toast.showSuccess('Renewal signed and new contract activated');
            },
            onError: notifyError,
          })
        }
      />
      <CancelRenewalDialog
        open={cancelOpen}
        submitting={cancelRenewal.isPending}
        onClose={() => setCancelOpen(false)}
        onConfirm={(reason) =>
          cancelRenewal.mutate(
            { renewalId: current.id, reason },
            {
              onSuccess: () => {
                setCancelOpen(false);
                toast.showSuccess('Renewal cancelled');
              },
              onError: notifyError,
            },
          )
        }
      />
    </>
  );
}

function TimelineEntry({ label, at }: { label: string; at: string | null }) {
  if (!at) {
    return null;
  }
  return (
    <Stack direction="row" spacing={2}>
      <Typography variant="body2" color="text.secondary" sx={{ minWidth: 170 }}>
        {formatDateTime(at)}
      </Typography>
      <Typography variant="body2">{label}</Typography>
    </Stack>
  );
}
