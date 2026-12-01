import {
  Box,
  Button,
  Chip,
  type ChipProps,
  Grid,
  MenuItem,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { EmptyState } from '../../components/EmptyState';
import { ErrorState } from '../../components/ErrorState';
import { PageHeader } from '../../components/PageHeader';
import { TableSkeleton } from '../../components/TableSkeleton';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import { AUDIT_ACTIONS, type AuditAction, type AuditEvent } from '../../types/audit';
import { formatDateTime, formatEnum } from '../../utils/format';
import { useAuditEvents } from './useAuditEvents';

const COLUMNS = 5;
const ACTOR_DELAY_MS = 300;

const ACTION_COLORS: Record<AuditAction, ChipProps['color']> = {
  USER_LOGGED_IN: 'default',
  RENEWAL_CREATED: 'info',
  RENEWAL_DOCUMENT_GENERATED: 'info',
  RENEWAL_SIGNED: 'success',
  RENEWAL_CANCELLED: 'warning',
  OFFER_CREATED: 'primary',
  OFFER_UPDATED: 'primary',
  OFFER_ACTIVATED: 'primary',
  OFFER_DEACTIVATED: 'default',
};

interface Filters {
  actor: string;
  action: AuditAction | '';
  from: string;
  to: string;
}

const EMPTY_FILTERS: Filters = { actor: '', action: '', from: '', to: '' };

export function AuditLogPage() {
  const [filters, setFilters] = useState<Filters>(EMPTY_FILTERS);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const actor = useDebouncedValue(filters.actor.trim(), ACTOR_DELAY_MS);
  const rangeInvalid = Boolean(filters.from && filters.to && filters.to < filters.from);
  const events = useAuditEvents(
    {
      actor: actor || undefined,
      action: filters.action || undefined,
      from: filters.from || undefined,
      to: filters.to || undefined,
      page,
      size,
    },
    !rangeInvalid,
  );

  const update = (change: Partial<Filters>) => {
    setFilters((current) => ({ ...current, ...change }));
    setPage(0);
  };

  return (
    <>
      <PageHeader
        title="Audit log"
        subtitle="Every sign-in, renewal transition and offer change."
      />
      <Paper variant="outlined" sx={{ p: 2, mb: 2 }}>
        <Grid container spacing={2} alignItems="center">
          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <TextField
              label="Actor"
              size="small"
              fullWidth
              value={filters.actor}
              onChange={(event) => update({ actor: event.target.value })}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <TextField
              select
              label="Action"
              size="small"
              fullWidth
              value={filters.action}
              onChange={(event) => update({ action: event.target.value as AuditAction | '' })}
            >
              <MenuItem value="">All actions</MenuItem>
              {AUDIT_ACTIONS.map((action) => (
                <MenuItem key={action} value={action}>
                  {formatEnum(action)}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 6, md: 2 }}>
            <TextField
              label="From"
              type="date"
              size="small"
              fullWidth
              value={filters.from}
              onChange={(event) => update({ from: event.target.value })}
              slotProps={{ inputLabel: { shrink: true } }}
            />
          </Grid>
          <Grid size={{ xs: 6, md: 2 }}>
            <TextField
              label="To"
              type="date"
              size="small"
              fullWidth
              value={filters.to}
              error={rangeInvalid}
              helperText={rangeInvalid ? 'Before the start date' : undefined}
              onChange={(event) => update({ to: event.target.value })}
              slotProps={{ inputLabel: { shrink: true } }}
            />
          </Grid>
          <Grid size={{ xs: 12, md: 2 }}>
            <Button fullWidth onClick={() => update(EMPTY_FILTERS)}>
              Clear filters
            </Button>
          </Grid>
        </Grid>
      </Paper>
      {events.isError ? (
        <ErrorState error={events.error} onRetry={() => void events.refetch()} />
      ) : (
        <Paper variant="outlined">
          <TableContainer>
            <Table size="small" aria-label="Audit events">
              <TableHead>
                <TableRow>
                  <TableCell>Time</TableCell>
                  <TableCell>Actor</TableCell>
                  <TableCell>Action</TableCell>
                  <TableCell>Entity</TableCell>
                  <TableCell>Details</TableCell>
                </TableRow>
              </TableHead>
              {events.isPending ? (
                <TableSkeleton columns={COLUMNS} />
              ) : (
                <TableBody>
                  {events.data.content.map((event) => (
                    <TableRow key={event.id}>
                      <TableCell sx={{ whiteSpace: 'nowrap' }}>
                        {formatDateTime(event.occurredAt)}
                      </TableCell>
                      <TableCell>{event.actor}</TableCell>
                      <TableCell>
                        <Chip
                          label={formatEnum(event.action)}
                          color={ACTION_COLORS[event.action]}
                          size="small"
                          variant="outlined"
                        />
                      </TableCell>
                      <TableCell sx={{ whiteSpace: 'nowrap' }}>
                        {formatEnum(event.entityType)}
                        {event.entityId && ` #${event.entityId}`}
                      </TableCell>
                      <TableCell>
                        <AuditDetails details={event.details} />
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              )}
            </Table>
          </TableContainer>
          {events.data?.content.length === 0 && (
            <EmptyState title="No events" description="No audit events match these filters." />
          )}
          <TablePagination
            component="div"
            count={events.data?.totalElements ?? 0}
            page={page}
            rowsPerPage={size}
            rowsPerPageOptions={[10, 20, 50, 100]}
            onPageChange={(_, nextPage) => setPage(nextPage)}
            onRowsPerPageChange={(event) => {
              setSize(Number(event.target.value));
              setPage(0);
            }}
          />
        </Paper>
      )}
    </>
  );
}

function AuditDetails({ details }: { details: AuditEvent['details'] }) {
  const entries = Object.entries(details);
  if (entries.length === 0) {
    return (
      <Typography variant="body2" color="text.secondary">
        —
      </Typography>
    );
  }
  return (
    <Box sx={{ display: 'flex', flexWrap: 'wrap', columnGap: 2, rowGap: 0.25 }}>
      {entries.map(([key, value]) => (
        <Typography key={key} variant="body2" component="span">
          <Box component="span" sx={{ color: 'text.secondary' }}>
            {key}:
          </Box>{' '}
          {String(value)}
        </Typography>
      ))}
    </Box>
  );
}
