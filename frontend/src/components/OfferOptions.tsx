import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import {
  Box,
  Card,
  CardActionArea,
  CardContent,
  Chip,
  Grid,
  Stack,
  Typography,
} from '@mui/material';
import type { Offer } from '../types/offer';
import { formatMoney } from '../utils/format';

interface OfferOptionsProps {
  offers: Offer[];
  selectedOfferId: number | null;
  onSelect: (offerId: number) => void;
}

export function OfferOptions({ offers, selectedOfferId, onSelect }: OfferOptionsProps) {
  return (
    <Grid container spacing={2} role="radiogroup" aria-label="Available offers">
      {offers.map((offer) => {
        const selected = offer.id === selectedOfferId;
        return (
          <Grid key={offer.id} size={{ xs: 12, sm: 6, lg: 4 }}>
            <Card
              sx={{
                height: '100%',
                borderColor: selected ? 'primary.main' : 'divider',
                borderWidth: selected ? 2 : 1,
              }}
            >
              <CardActionArea
                role="radio"
                aria-checked={selected}
                aria-label={offer.name}
                onClick={() => onSelect(offer.id)}
                sx={{ height: '100%' }}
              >
                <CardContent>
                  <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                    <Box>
                      <Typography fontWeight={600}>{offer.name}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {offer.planName} · {offer.dataGb} GB · {offer.minutes} min
                      </Typography>
                    </Box>
                    {selected && <CheckCircleIcon color="primary" aria-hidden />}
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="baseline" sx={{ mt: 2 }}>
                    <Typography variant="h6" component="span">
                      {formatMoney(offer.effectiveMonthlyPrice)}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      / month
                    </Typography>
                    {offer.discountPercent > 0 && (
                      <Typography
                        variant="body2"
                        color="text.secondary"
                        sx={{ textDecoration: 'line-through' }}
                      >
                        {formatMoney(offer.monthlyPrice)}
                      </Typography>
                    )}
                  </Stack>
                  <Stack direction="row" spacing={1} sx={{ mt: 1.5 }}>
                    <Chip label={`${offer.durationMonths} months`} size="small" />
                    {offer.discountPercent > 0 && (
                      <Chip
                        label={`-${offer.discountPercent}%`}
                        size="small"
                        color="primary"
                        variant="outlined"
                      />
                    )}
                  </Stack>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        );
      })}
    </Grid>
  );
}
