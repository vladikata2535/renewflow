import {
  Link,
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
} from '@mui/material';
import { useState } from 'react';
import { Link as RouterLink, useNavigate, useSearchParams } from 'react-router-dom';
import { EmptyState } from '../../components/EmptyState';
import { ErrorState } from '../../components/ErrorState';
import { PageHeader } from '../../components/PageHeader';
import { StatusChip } from '../../components/StatusChip';
import { TableSkeleton } from '../../components/TableSkeleton';
import type { RenewalStatus } from '../../types/renewal';
import { formatDateTime, formatEnum } from '../../utils/format';
import { useRenewalList } from './useRenewalQueries';

const STATUSES: readonly RenewalStatus[] = ['DRAFT', 'PENDING_SIGNATURE', 'SIGNED', 'CANCELLED'];
const COLUMNS = 6;

function parseStatus(value: string | null): RenewalStatus | undefined {
  return STATUSES.find((status) => status === value);
}

export function RenewalsPage() {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const status = parseStatus(searchParams.get('status'));
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const renewals = useRenewalList({ status, page, size });

  const changeStatus = (value: string) => {
    setPage(0);
    setSearchParams(value ? { status: value } : {});
  };

  return (
    <>
      <PageHeader title="Renewals" subtitle="All renewal requests, newest first." />
      <TextField
        select
        label="Status"
        value={status ?? ''}
        onChange={(event) => changeStatus(event.target.value)}
        sx={{ mb: 2, minWidth: 220, bgcolor: 'background.paper' }}
        size="small"
      >
        <MenuItem value="">All statuses</MenuItem>
        {STATUSES.map((option) => (
          <MenuItem key={option} value={option}>
            {formatEnum(option)}
          </MenuItem>
        ))}
      </TextField>
      {renewals.isError ? (
        <ErrorState error={renewals.error} onRetry={() => void renewals.refetch()} />
      ) : (
        <Paper variant="outlined">
          <TableContainer>
            <Table size="small" aria-label="Renewals">
              <TableHead>
                <TableRow>
                  <TableCell>Created</TableCell>
                  <TableCell>Customer</TableCell>
                  <TableCell>Offer</TableCell>
                  <TableCell>Contract number</TableCell>
                  <TableCell>Agent</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              {renewals.isPending ? (
                <TableSkeleton columns={COLUMNS} />
              ) : (
                <TableBody>
                  {renewals.data.content.map((renewal) => (
                    <TableRow
                      key={renewal.id}
                      hover
                      sx={{ cursor: 'pointer' }}
                      onClick={() => navigate(`/renewals/${renewal.id}`)}
                    >
                      <TableCell>{formatDateTime(renewal.createdAt)}</TableCell>
                      <TableCell>
                        <Link
                          component={RouterLink}
                          to={`/customers/${renewal.customerId}`}
                          underline="hover"
                          onClick={(event) => event.stopPropagation()}
                        >
                          {renewal.customerName}
                        </Link>
                      </TableCell>
                      <TableCell>{renewal.offerName}</TableCell>
                      <TableCell>{renewal.contractNumber ?? '—'}</TableCell>
                      <TableCell>{renewal.createdByName}</TableCell>
                      <TableCell>
                        <StatusChip status={renewal.status} />
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              )}
            </Table>
          </TableContainer>
          {renewals.data?.content.length === 0 && (
            <EmptyState
              title="No renewals"
              description={status ? 'No renewal has this status.' : undefined}
            />
          )}
          <TablePagination
            component="div"
            count={renewals.data?.totalElements ?? 0}
            page={page}
            rowsPerPage={size}
            rowsPerPageOptions={[10, 20, 50]}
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
