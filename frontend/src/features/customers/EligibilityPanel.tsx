import {
  Alert,
  AlertTitle,
  Box,
  Button,
  Card,
  CardContent,
  Link,
  Stack,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { OfferOptions } from '../../components/OfferOptions';
import type { Eligibility } from '../../types/eligibility';
import { formatDate } from '../../utils/format';

interface EligibilityPanelProps {
  eligibility: Eligibility;
  openRenewalId: number | null;
  onStartRenewal: (offerId: number) => void;
}

export function EligibilityPanel({
  eligibility,
  openRenewalId,
  onStartRenewal,
}: EligibilityPanelProps) {
  const [selectedOfferId, setSelectedOfferId] = useState<number | null>(null);
  const contract = eligibility.contractInScope;

  return (
    <Card>
      <CardContent>
        <Typography variant="h6" component="h2" gutterBottom>
          Renewal eligibility
        </Typography>
        {eligibility.eligible ? (
          <Stack spacing={2}>
            <Alert severity="success">
              <AlertTitle>Eligible</AlertTitle>
              {contract &&
                `The ${contract.planName} contract ${
                  contract.status === 'EXPIRED' ? 'expired' : 'ends'
                } on ${formatDate(contract.endDate)}.`}{' '}
              Choose one of the {eligibility.offers.length} available offers.
            </Alert>
            {eligibility.offers.length > 0 ? (
              <>
                <OfferOptions
                  offers={eligibility.offers}
                  selectedOfferId={selectedOfferId}
                  onSelect={setSelectedOfferId}
                />
                <Box>
                  <Button
                    variant="contained"
                    disabled={selectedOfferId === null}
                    onClick={() => selectedOfferId !== null && onStartRenewal(selectedOfferId)}
                  >
                    Start renewal
                  </Button>
                </Box>
              </>
            ) : (
              <Typography color="text.secondary">
                There are no active offers for this customer segment right now.
              </Typography>
            )}
          </Stack>
        ) : (
          <Alert severity="warning">
            <AlertTitle>Not eligible</AlertTitle>
            <Box component="ul" sx={{ m: 0, pl: 2.5 }}>
              {eligibility.reasons.map((reason) => (
                <li key={reason.code}>{reason.message}</li>
              ))}
            </Box>
            {openRenewalId !== null && (
              <Link
                component={RouterLink}
                to={`/renewals/${openRenewalId}`}
                sx={{ mt: 1, display: 'inline-block' }}
              >
                Continue the open renewal
              </Link>
            )}
          </Alert>
        )}
      </CardContent>
    </Card>
  );
}
