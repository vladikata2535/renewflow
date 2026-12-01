import SearchIcon from '@mui/icons-material/Search';
import {
  Chip,
  InputAdornment,
  Link,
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
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { EmptyState } from '../../components/EmptyState';
import { ErrorState } from '../../components/ErrorState';
import { PageHeader } from '../../components/PageHeader';
import { TableSkeleton } from '../../components/TableSkeleton';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import { formatEnum } from '../../utils/format';
import { useCustomerSearch } from './useCustomerQueries';

const COLUMNS = 5;
const SEARCH_DELAY_MS = 300;

export function CustomersPage() {
  const navigate = useNavigate();
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const debouncedQuery = useDebouncedValue(query.trim(), SEARCH_DELAY_MS);
  const search = useCustomerSearch({ query: debouncedQuery || undefined, page, size });

  const onQueryChange = (value: string) => {
    setQuery(value);
    setPage(0);
  };

  return (
    <>
      <PageHeader
        title="Customers"
        subtitle="Find a customer by name, phone number or customer number."
      />
      <TextField
        fullWidth
        value={query}
        onChange={(event) => onQueryChange(event.target.value)}
        placeholder="For example: Petrov, 0881048271 or NT-100201"
        aria-label="Search customers"
        sx={{ mb: 2, bgcolor: 'background.paper' }}
        slotProps={{
          input: {
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon />
              </InputAdornment>
            ),
          },
        }}
      />
      {search.isError ? (
        <ErrorState error={search.error} onRetry={() => void search.refetch()} />
      ) : (
        <Paper variant="outlined">
          <TableContainer>
            <Table size="small" aria-label="Customers">
              <TableHead>
                <TableRow>
                  <TableCell>Customer number</TableCell>
                  <TableCell>Name</TableCell>
                  <TableCell>Phone</TableCell>
                  <TableCell>Segment</TableCell>
                  <TableCell>Balance</TableCell>
                </TableRow>
              </TableHead>
              {search.isPending ? (
                <TableSkeleton columns={COLUMNS} />
              ) : (
                <TableBody>
                  {search.data.content.map((customer) => (
                    <TableRow
                      key={customer.id}
                      hover
                      sx={{ cursor: 'pointer' }}
                      onClick={() => navigate(`/customers/${customer.id}`)}
                    >
                      <TableCell>{customer.customerNumber}</TableCell>
                      <TableCell>
                        <Link
                          component={RouterLink}
                          to={`/customers/${customer.id}`}
                          underline="hover"
                          onClick={(event) => event.stopPropagation()}
                        >
                          {customer.firstName} {customer.lastName}
                        </Link>
                      </TableCell>
                      <TableCell>{customer.phoneNumber}</TableCell>
                      <TableCell>{formatEnum(customer.segment)}</TableCell>
                      <TableCell>
                        {customer.hasUnpaidBalance ? (
                          <Chip label="Unpaid" color="error" size="small" variant="outlined" />
                        ) : (
                          <Chip label="Clear" size="small" variant="outlined" />
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              )}
            </Table>
          </TableContainer>
          {search.data?.content.length === 0 && (
            <EmptyState
              title="No customers found"
              description={
                debouncedQuery
                  ? `Nothing matches "${debouncedQuery}". Check the spelling or try a phone number.`
                  : undefined
              }
            />
          )}
          <TablePagination
            component="div"
            count={search.data?.totalElements ?? 0}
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
