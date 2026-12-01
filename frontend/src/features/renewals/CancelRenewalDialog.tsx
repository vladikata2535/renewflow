import { zodResolver } from '@hookform/resolvers/zod';
import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogContentText,
  DialogTitle,
  TextField,
} from '@mui/material';
import { useForm } from 'react-hook-form';
import { z } from 'zod';

const cancelSchema = z.object({
  reason: z
    .string()
    .trim()
    .min(1, 'Enter the reason for cancelling')
    .max(500, 'Keep the reason under 500 characters'),
});

type CancelForm = z.infer<typeof cancelSchema>;

interface CancelRenewalDialogProps {
  open: boolean;
  submitting: boolean;
  onClose: () => void;
  onConfirm: (reason: string) => void;
}

export function CancelRenewalDialog({
  open,
  submitting,
  onClose,
  onConfirm,
}: CancelRenewalDialogProps) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<CancelForm>({ resolver: zodResolver(cancelSchema), defaultValues: { reason: '' } });

  const close = () => {
    reset();
    onClose();
  };

  return (
    <Dialog open={open} onClose={close} fullWidth maxWidth="sm">
      <form noValidate onSubmit={handleSubmit(({ reason }) => onConfirm(reason))}>
        <DialogTitle>Cancel renewal</DialogTitle>
        <DialogContent>
          <DialogContentText sx={{ mb: 2 }}>
            The renewal will be closed and the customer keeps the current contract. This cannot be
            undone.
          </DialogContentText>
          <TextField
            label="Reason"
            multiline
            minRows={3}
            fullWidth
            autoFocus
            error={Boolean(errors.reason)}
            helperText={errors.reason?.message}
            {...register('reason')}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={close}>Keep renewal</Button>
          <Button type="submit" color="error" variant="contained" disabled={submitting}>
            Cancel renewal
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}
