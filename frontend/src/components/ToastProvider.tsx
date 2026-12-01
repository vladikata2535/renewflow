import { Alert, Snackbar } from '@mui/material';
import { type ReactNode, useCallback, useMemo, useState } from 'react';
import { ToastContext, type ToastContextValue } from './ToastContext';

interface Toast {
  id: number;
  message: string;
  severity: 'success' | 'error';
}

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toast, setToast] = useState<Toast | null>(null);

  const show = useCallback((message: string, severity: Toast['severity']) => {
    setToast({ id: Date.now(), message, severity });
  }, []);

  const value = useMemo<ToastContextValue>(
    () => ({
      showSuccess: (message) => show(message, 'success'),
      showError: (message) => show(message, 'error'),
    }),
    [show],
  );

  const close = () => setToast(null);

  return (
    <ToastContext.Provider value={value}>
      {children}
      <Snackbar
        key={toast?.id}
        open={toast !== null}
        autoHideDuration={5000}
        onClose={close}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
      >
        <Alert onClose={close} severity={toast?.severity ?? 'success'} variant="filled">
          {toast?.message}
        </Alert>
      </Snackbar>
    </ToastContext.Provider>
  );
}
