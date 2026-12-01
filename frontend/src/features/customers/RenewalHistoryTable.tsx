import {
  Card,
  CardContent,
  Link,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import { EmptyState } from '../../components/EmptyState';
import { StatusChip } from '../../components/StatusChip';
import type { RenewalSummary } from '../../types/renewal';
import { formatDateTime } from '../../utils/format';

export function RenewalHistoryTable({ renewals }: { renewals: RenewalSummary[] }) {
  return (
    <Card>
      <CardContent>
        <Typography variant="h6" component="h2" gutterBottom>
          Renewal history
        </Typography>
        {renewals.length === 0 ? (
          <EmptyState
            title="No renewals"
            description="No renewal has been started for this customer."
          />
        ) : (
          <TableContainer>
            <Table size="small" aria-label="Renewal history">
              <TableHead>
                <TableRow>
                  <TableCell>Created</TableCell>
                  <TableCell>Offer</TableCell>
                  <TableCell>Contract number</TableCell>
                  <TableCell>Agent</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {renewals.map((renewal) => (
                  <TableRow key={renewal.id}>
                    <TableCell>
                      <Link component={RouterLink} to={`/renewals/${renewal.id}`} underline="hover">
                        {formatDateTime(renewal.createdAt)}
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
            </Table>
          </TableContainer>
        )}
      </CardContent>
    </Card>
  );
}
