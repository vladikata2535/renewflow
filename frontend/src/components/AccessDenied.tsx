import { Alert, AlertTitle } from '@mui/material';

export function AccessDenied() {
  return (
    <Alert severity="warning" variant="outlined">
      <AlertTitle>Access denied</AlertTitle>
      This page is available to administrators only.
    </Alert>
  );
}
