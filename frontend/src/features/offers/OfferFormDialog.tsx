import { zodResolver } from '@hookform/resolvers/zod';
import {
  Alert,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControlLabel,
  Grid,
  InputAdornment,
  MenuItem,
  Switch,
  TextField,
} from '@mui/material';
import { useEffect } from 'react';
import { Controller, useForm } from 'react-hook-form';
import type { Offer, Plan } from '../../types/offer';
import { formatEnum, formatMoney, toIsoDate } from '../../utils/format';
import { type OfferFormValues, offerSchema } from './offerSchema';

const DEFAULT_VALIDITY_DAYS = 90;

interface OfferFormDialogProps {
  open: boolean;
  offer: Offer | null;
  plans: Plan[];
  submitting: boolean;
  submitError: string | null;
  onClose: () => void;
  onSubmit: (values: OfferFormValues) => void;
}

function initialValues(offer: Offer | null, plans: Plan[]): OfferFormValues {
  if (offer) {
    return {
      planId: offer.planId,
      name: offer.name,
      durationMonths: offer.durationMonths === 12 ? 12 : 24,
      monthlyPrice: offer.monthlyPrice,
      discountPercent: offer.discountPercent,
      segment: offer.segment,
      active: offer.active,
      validFrom: offer.validFrom,
      validTo: offer.validTo,
    };
  }
  const today = new Date();
  const validTo = new Date(today);
  validTo.setDate(today.getDate() + DEFAULT_VALIDITY_DAYS);
  const plan = plans[0];
  return {
    planId: plan?.id ?? 0,
    name: '',
    durationMonths: 24,
    monthlyPrice: plan?.monthlyPrice ?? 0,
    discountPercent: 0,
    segment: 'ALL',
    active: true,
    validFrom: toIsoDate(today),
    validTo: toIsoDate(validTo),
  };
}

export function OfferFormDialog({
  open,
  offer,
  plans,
  submitting,
  submitError,
  onClose,
  onSubmit,
}: OfferFormDialogProps) {
  const {
    control,
    register,
    handleSubmit,
    reset,
    setValue,
    formState: { errors },
  } = useForm<OfferFormValues>({
    resolver: zodResolver(offerSchema),
    defaultValues: initialValues(offer, plans),
  });

  useEffect(() => {
    if (open) {
      reset(initialValues(offer, plans));
    }
  }, [open, offer, plans, reset]);

  const choosePlan = (planId: number) => {
    const plan = plans.find((candidate) => candidate.id === planId);
    if (plan && !offer) {
      setValue('monthlyPrice', plan.monthlyPrice);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
      <form noValidate onSubmit={handleSubmit(onSubmit)}>
        <DialogTitle>{offer ? 'Edit offer' : 'New offer'}</DialogTitle>
        <DialogContent>
          {submitError && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {submitError}
            </Alert>
          )}
          <Grid container spacing={2} sx={{ pt: 1 }}>
            <Grid size={12}>
              <TextField
                label="Name"
                fullWidth
                error={Boolean(errors.name)}
                helperText={errors.name?.message}
                {...register('name')}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="planId"
                control={control}
                render={({ field }) => (
                  <TextField
                    select
                    label="Plan"
                    fullWidth
                    value={field.value || ''}
                    onChange={(event) => {
                      const planId = Number(event.target.value);
                      field.onChange(planId);
                      choosePlan(planId);
                    }}
                    error={Boolean(errors.planId)}
                    helperText={errors.planId?.message}
                  >
                    {plans.map((plan) => (
                      <MenuItem key={plan.id} value={plan.id}>
                        {plan.name} · {formatMoney(plan.monthlyPrice)}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="segment"
                control={control}
                render={({ field }) => (
                  <TextField select label="Segment" fullWidth {...field}>
                    {(['ALL', 'CONSUMER', 'SOHO'] as const).map((segment) => (
                      <MenuItem key={segment} value={segment}>
                        {segment === 'ALL' ? 'All customers' : formatEnum(segment)}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="durationMonths"
                control={control}
                render={({ field }) => (
                  <TextField
                    select
                    label="Duration"
                    fullWidth
                    value={field.value}
                    onChange={(event) => field.onChange(Number(event.target.value))}
                    error={Boolean(errors.durationMonths)}
                    helperText={errors.durationMonths?.message}
                  >
                    <MenuItem value={12}>12 months</MenuItem>
                    <MenuItem value={24}>24 months</MenuItem>
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <TextField
                label="Monthly price"
                type="number"
                fullWidth
                error={Boolean(errors.monthlyPrice)}
                helperText={errors.monthlyPrice?.message}
                slotProps={{
                  htmlInput: { step: '0.01', min: 0 },
                  input: { startAdornment: <InputAdornment position="start">€</InputAdornment> },
                }}
                {...register('monthlyPrice', { valueAsNumber: true })}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <TextField
                label="Discount"
                type="number"
                fullWidth
                error={Boolean(errors.discountPercent)}
                helperText={errors.discountPercent?.message}
                slotProps={{
                  htmlInput: { step: 1, min: 0, max: 100 },
                  input: { endAdornment: <InputAdornment position="end">%</InputAdornment> },
                }}
                {...register('discountPercent', { valueAsNumber: true })}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Valid from"
                type="date"
                fullWidth
                error={Boolean(errors.validFrom)}
                helperText={errors.validFrom?.message}
                slotProps={{ inputLabel: { shrink: true } }}
                {...register('validFrom')}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Valid to"
                type="date"
                fullWidth
                error={Boolean(errors.validTo)}
                helperText={errors.validTo?.message}
                slotProps={{ inputLabel: { shrink: true } }}
                {...register('validTo')}
              />
            </Grid>
            <Grid size={12}>
              <Controller
                name="active"
                control={control}
                render={({ field }) => (
                  <FormControlLabel
                    control={
                      <Switch
                        checked={field.value}
                        onChange={(event) => field.onChange(event.target.checked)}
                      />
                    }
                    label="Active"
                  />
                )}
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={onClose}>Cancel</Button>
          <Button type="submit" variant="contained" disabled={submitting}>
            {offer ? 'Save changes' : 'Create offer'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}
