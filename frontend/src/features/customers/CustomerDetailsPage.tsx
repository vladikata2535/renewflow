import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid,
  Skeleton,
  Stack,
  Typography,
} from '@mui/material';
import type { ReactNode } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { ErrorState } from '../../components/ErrorState';
import { NotFound } from '../../components/NotFound';
import { PageHeader } from '../../components/PageHeader';
import type { CustomerSummary } from '../../types/customer';
import type { RenewalSummary } from '../../types/renewal';
import { formatEnum } from '../../utils/format';
import { ContractsTable } from './ContractsTable';
import { EligibilityPanel } from './EligibilityPanel';
import { RenewalHistoryTable } from './RenewalHistoryTable';
import { useCustomerDetails, useEligibility } from './useCustomerQueries';

const OPEN_STATUSES = new Set(['DRAFT', 'PENDING_SIGNATURE']);

export function CustomerDetailsPage() {
  const customerId = Number(useParams().customerId);
  if (!Number.isInteger(customerId) || customerId <= 0) {
    return <NotFound />;
  }
  return <CustomerDetails customerId={customerId} />;
}

function CustomerDetails({ customerId }: { customerId: number }) {
  const navigate = useNavigate();
  const details = useCustomerDetails(customerId);
  const eligibility = useEligibility(customerId);

  if (details.isError) {
    return <ErrorState error={details.error} onRetry={() => void details.refetch()} />;
  }

  const customer = details.data?.customer;

  return (
    <>
      <PageHeader
        title={customer ? `${customer.firstName} ${customer.lastName}` : 'Customer'}
        subtitle={customer?.customerNumber}
        actions={
          <Button component={RouterLink} to="/customers" startIcon={<ArrowBackIcon />}>
            Customers
          </Button>
        }
      />
      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 4 }}>
          {customer ? (
            <CustomerInfo customer={customer} />
          ) : (
            <Skeleton variant="rounded" height={220} />
          )}
        </Grid>
        <Grid size={{ xs: 12, md: 8 }}>
          {eligibility.isError && (
            <ErrorState error={eligibility.error} onRetry={() => void eligibility.refetch()} />
          )}
          {eligibility.isPending && <Skeleton variant="rounded" height={220} />}
          {eligibility.data && (
            <EligibilityPanel
              eligibility={eligibility.data}
              openRenewalId={openRenewalId(details.data?.renewals ?? [])}
              onStartRenewal={(offerId) =>
                navigate(`/customers/${customerId}/renew?offerId=${offerId}`)
              }
            />
          )}
        </Grid>
        <Grid size={12}>
          {details.data ? (
            <ContractsTable contracts={details.data.contracts} />
          ) : (
            <Skeleton variant="rounded" height={160} />
          )}
        </Grid>
        <Grid size={12}>
          {details.data ? (
            <RenewalHistoryTable renewals={details.data.renewals} />
          ) : (
            <Skeleton variant="rounded" height={160} />
          )}
        </Grid>
      </Grid>
    </>
  );
}

function CustomerInfo({ customer }: { customer: CustomerSummary }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="h6" component="h2" gutterBottom>
          Customer
        </Typography>
        <Stack spacing={1.5}>
          <InfoRow label="Phone" value={customer.phoneNumber} />
          <InfoRow label="Email" value={customer.email} />
          <InfoRow label="Segment" value={formatEnum(customer.segment)} />
          <InfoRow
            label="Balance"
            value={
              customer.hasUnpaidBalance ? (
                <Chip label="Unpaid balance" color="error" size="small" variant="outlined" />
              ) : (
                <Chip label="No debt" color="success" size="small" variant="outlined" />
              )
            }
          />
        </Stack>
      </CardContent>
    </Card>
  );
}

function InfoRow({ label, value }: { label: string; value: ReactNode }) {
  return (
    <Box>
      <Typography variant="caption" color="text.secondary" component="div">
        {label}
      </Typography>
      <Typography component="div" sx={{ wordBreak: 'break-word' }}>
        {value}
      </Typography>
    </Box>
  );
}

function openRenewalId(renewals: RenewalSummary[]): number | null {
  return renewals.find((renewal) => OPEN_STATUSES.has(renewal.status))?.id ?? null;
}
