import { Box, Card, CardContent, Grid, Stack, Typography } from '@mui/material';
import type { ReactNode } from 'react';
import { StatusChip } from '../../components/StatusChip';
import type { Contract } from '../../types/contract';
import type { Offer } from '../../types/offer';
import { formatDate, formatMoney } from '../../utils/format';

interface RenewalOverviewProps {
  customerName: string;
  customerNumber: string;
  currentContract: Contract | null;
  offer: Offer;
  newContract?: Contract | null;
}

export function RenewalOverview({
  customerName,
  customerNumber,
  currentContract,
  offer,
  newContract,
}: RenewalOverviewProps) {
  return (
    <Grid container spacing={2}>
      <Grid size={{ xs: 12, md: 4 }}>
        <OverviewCard title="Customer">
          <Typography fontWeight={600}>{customerName}</Typography>
          <Typography variant="body2" color="text.secondary">
            {customerNumber}
          </Typography>
        </OverviewCard>
      </Grid>
      <Grid size={{ xs: 12, md: 4 }}>
        <OverviewCard title="Current contract">
          {currentContract ? (
            <>
              <Stack direction="row" spacing={1} alignItems="center">
                <Typography fontWeight={600}>{currentContract.planName}</Typography>
                <StatusChip status={currentContract.status} />
              </Stack>
              <Typography variant="body2" color="text.secondary">
                {formatDate(currentContract.startDate)} – {formatDate(currentContract.endDate)}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {formatMoney(currentContract.monthlyPrice)} per month
              </Typography>
            </>
          ) : (
            <Typography color="text.secondary">No contract in scope</Typography>
          )}
        </OverviewCard>
      </Grid>
      <Grid size={{ xs: 12, md: 4 }}>
        <OverviewCard title={newContract ? 'New contract' : 'Selected offer'}>
          <Typography fontWeight={600}>{offer.name}</Typography>
          <Typography variant="body2" color="text.secondary">
            {offer.planName} · {offer.dataGb} GB · {offer.minutes} min · {offer.durationMonths}{' '}
            months
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {formatMoney(offer.effectiveMonthlyPrice)} per month
            {offer.discountPercent > 0 && ` (${offer.discountPercent}% off)`}
          </Typography>
          {newContract && (
            <Typography variant="body2" color="text.secondary">
              {formatDate(newContract.startDate)} – {formatDate(newContract.endDate)}
            </Typography>
          )}
        </OverviewCard>
      </Grid>
    </Grid>
  );
}

function OverviewCard({ title, children }: { title: string; children: ReactNode }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography variant="overline" color="text.secondary">
          {title}
        </Typography>
        <Box sx={{ mt: 0.5 }}>{children}</Box>
      </CardContent>
    </Card>
  );
}
