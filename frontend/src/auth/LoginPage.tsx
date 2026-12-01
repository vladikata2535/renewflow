import { zodResolver } from '@hookform/resolvers/zod';
import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import { Alert, Box, Button, Card, CardContent, Stack, TextField, Typography } from '@mui/material';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Navigate, useLocation } from 'react-router-dom';
import { z } from 'zod';
import { errorMessage } from '../api/errors';
import { useAuth } from './useAuth';

const loginSchema = z.object({
  username: z.string().trim().min(1, 'Enter your username'),
  password: z.string().min(1, 'Enter your password'),
});

type LoginForm = z.infer<typeof loginSchema>;

interface RedirectState {
  from?: { pathname: string };
}

export function LoginPage() {
  const { user, login, logoutReason } = useAuth();
  const location = useLocation();
  const [submitError, setSubmitError] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
    defaultValues: { username: '', password: '' },
  });

  if (user) {
    const target = (location.state as RedirectState | null)?.from?.pathname ?? '/customers';
    return <Navigate to={target} replace />;
  }

  const onSubmit = handleSubmit(async (credentials) => {
    setSubmitError(null);
    try {
      await login(credentials);
    } catch (error) {
      setSubmitError(errorMessage(error, 'Sign in failed. Please try again.'));
    }
  });

  return (
    <Box
      component="main"
      sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', bgcolor: 'grey.100', p: 2 }}
    >
      <Card sx={{ width: '100%', maxWidth: 400 }}>
        <CardContent sx={{ p: 4 }}>
          <Stack spacing={3} component="form" noValidate onSubmit={onSubmit}>
            <Stack spacing={1} alignItems="center">
              <Box
                sx={{
                  width: 48,
                  height: 48,
                  borderRadius: '50%',
                  bgcolor: 'primary.main',
                  color: 'primary.contrastText',
                  display: 'grid',
                  placeItems: 'center',
                }}
              >
                <LockOutlinedIcon />
              </Box>
              <Typography variant="h5" component="h1">
                RenewFlow
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Sign in to manage NovaTel contract renewals
              </Typography>
            </Stack>
            {logoutReason === 'expired' && !submitError && (
              <Alert severity="info">Your session has expired. Please sign in again.</Alert>
            )}
            {submitError && <Alert severity="error">{submitError}</Alert>}
            <TextField
              label="Username"
              autoComplete="username"
              autoFocus
              error={Boolean(errors.username)}
              helperText={errors.username?.message}
              {...register('username')}
            />
            <TextField
              label="Password"
              type="password"
              autoComplete="current-password"
              error={Boolean(errors.password)}
              helperText={errors.password?.message}
              {...register('password')}
            />
            <Button type="submit" variant="contained" size="large" disabled={isSubmitting}>
              {isSubmitting ? 'Signing in…' : 'Sign in'}
            </Button>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
}
