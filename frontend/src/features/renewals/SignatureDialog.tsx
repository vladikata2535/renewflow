import {
  Button,
  Checkbox,
  Dialog,
  DialogActions,
  DialogContent,
  DialogContentText,
  DialogTitle,
  FormControlLabel,
} from '@mui/material';
import { useState } from 'react';

interface SignatureDialogProps {
  open: boolean;
  customerName: string;
  contractNumber: string | null;
  submitting: boolean;
  onClose: () => void;
  onConfirm: () => void;
}

export function SignatureDialog({
  open,
  customerName,
  contractNumber,
  submitting,
  onClose,
  onConfirm,
}: SignatureDialogProps) {
  const [confirmed, setConfirmed] = useState(false);

  const close = () => {
    setConfirmed(false);
    onClose();
  };

  return (
    <Dialog open={open} onClose={close} fullWidth maxWidth="sm">
      <DialogTitle>Confirm signature</DialogTitle>
      <DialogContent>
        <DialogContentText>
          Signing replaces the current contract and activates the new one. Confirm only after the
          customer has signed contract {contractNumber ?? ''} in the store.
        </DialogContentText>
        <FormControlLabel
          sx={{ mt: 2 }}
          control={
            <Checkbox
              checked={confirmed}
              onChange={(event) => setConfirmed(event.target.checked)}
            />
          }
          label={`${customerName} has signed the printed contract`}
        />
      </DialogContent>
      <DialogActions>
        <Button onClick={close}>Back</Button>
        <Button variant="contained" disabled={!confirmed || submitting} onClick={onConfirm}>
          Confirm signature
        </Button>
      </DialogActions>
    </Dialog>
  );
}
