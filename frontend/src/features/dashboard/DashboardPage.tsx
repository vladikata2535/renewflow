import { Button, ButtonGroup, Grid, Paper, Skeleton, Stack, TextField } from '@mui/material';
import { useState } from 'react';
import { EmptyState } from '../../components/EmptyState';
import { ErrorState } from '../../components/ErrorState';
import { PageHeader } from '../../components/PageHeader';
import { toIsoDate } from '../../utils/format';
import { RenewalsPerDayChart, RenewalsPerOfferChart } from './DashboardCharts';
import { KpiCard } from './KpiCard';
import { useDashboard } from './useDashboard';

const PRESETS = [7, 30, 90] as const;

function lastDays(days: number) {
  const to = new Date();
  const from = new Date(to);
  from.setDate(to.getDate() - (days - 1));
  return { from: toIsoDate(from), to: toIsoDate(to) };
}

export function DashboardPage() {
  const [period, setPeriod] = useState(() => lastDays(30));
  const rangeInvalid = period.to < period.from;
  const dashboard = useDashboard(period, !rangeInvalid);
  const totals = dashboard.data?.totals;

  return (
    <>
      <PageHeader title="Dashboard" subtitle="Renewal activity across all stores." />
      <Paper variant="outlined" sx={{ p: 2, mb: 3 }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} alignItems={{ md: 'center' }}>
          <ButtonGroup size="small" aria-label="Period presets">
            {PRESETS.map((days) => (
              <Button key={days} onClick={() => setPeriod(lastDays(days))}>
                Last {days} days
              </Button>
            ))}
          </ButtonGroup>
          <Stack direction="row" spacing={2}>
            <TextField
              label="From"
              type="date"
              size="small"
              value={period.from}
              onChange={(event) =>
                setPeriod((current) => ({ ...current, from: event.target.value }))
              }
              slotProps={{ inputLabel: { shrink: true } }}
            />
            <TextField
              label="To"
              type="date"
              size="small"
              value={period.to}
              error={rangeInvalid}
              helperText={rangeInvalid ? 'Before the start date' : undefined}
              onChange={(event) => setPeriod((current) => ({ ...current, to: event.target.value }))}
              slotProps={{ inputLabel: { shrink: true } }}
            />
          </Stack>
        </Stack>
      </Paper>
      {dashboard.isError && (
        <ErrorState error={dashboard.error} onRetry={() => void dashboard.refetch()} />
      )}
      <Grid container spacing={3}>
        <Grid size={{ xs: 6, md: 3 }}>
          {totals ? (
            <KpiCard
              label="Renewals this period"
              value={String(totals.created)}
              hint={`${totals.open} still open`}
            />
          ) : (
            <Skeleton variant="rounded" height={120} />
          )}
        </Grid>
        <Grid size={{ xs: 6, md: 3 }}>
          {totals ? (
            <KpiCard label="Signed" value={String(totals.signed)} />
          ) : (
            <Skeleton variant="rounded" height={120} />
          )}
        </Grid>
        <Grid size={{ xs: 6, md: 3 }}>
          {totals ? (
            <KpiCard label="Cancelled" value={String(totals.cancelled)} />
          ) : (
            <Skeleton variant="rounded" height={120} />
          )}
        </Grid>
        <Grid size={{ xs: 6, md: 3 }}>
          {totals ? (
            <KpiCard
              label="Conversion"
              value={`${totals.conversionPercent.toFixed(1)}%`}
              hint="Signed out of signed and cancelled"
            />
          ) : (
            <Skeleton variant="rounded" height={120} />
          )}
        </Grid>
        <Grid size={{ xs: 12, lg: 7 }}>
          {dashboard.data ? (
            <RenewalsPerDayChart data={dashboard.data.perDay} />
          ) : (
            <Skeleton variant="rounded" height={360} />
          )}
        </Grid>
        <Grid size={{ xs: 12, lg: 5 }}>
          {dashboard.data && dashboard.data.perOffer.length > 0 && (
            <RenewalsPerOfferChart data={dashboard.data.perOffer} />
          )}
          {dashboard.data?.perOffer.length === 0 && (
            <Paper variant="outlined">
              <EmptyState title="No renewals in this period" />
            </Paper>
          )}
          {!dashboard.data && <Skeleton variant="rounded" height={360} />}
        </Grid>
      </Grid>
    </>
  );
}
