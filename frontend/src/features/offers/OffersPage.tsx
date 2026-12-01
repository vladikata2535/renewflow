import AddIcon from '@mui/icons-material/Add';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import {
  Button,
  Chip,
  IconButton,
  Paper,
  Stack,
  Switch,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  Tooltip,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { errorMessage } from '../../api/errors';
import { EmptyState } from '../../components/EmptyState';
import { ErrorState } from '../../components/ErrorState';
import { PageHeader } from '../../components/PageHeader';
import { TableSkeleton } from '../../components/TableSkeleton';
import { useToast } from '../../hooks/useToast';
import type { Offer } from '../../types/offer';
import { formatDate, formatEnum, formatMoney, toIsoDate } from '../../utils/format';
import { OfferFormDialog } from './OfferFormDialog';
import type { OfferFormValues } from './offerSchema';
import { useOfferList, usePlans, useSaveOffer, useSetOfferActive } from './useOfferQueries';

const COLUMNS = 8;

interface EditorState {
  open: boolean;
  offer: Offer | null;
}

export function OffersPage() {
  const toast = useToast();
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [editor, setEditor] = useState<EditorState>({ open: false, offer: null });
  const offers = useOfferList({ page, size });
  const plans = usePlans();
  const saveOffer = useSaveOffer();
  const setActive = useSetOfferActive();
  const today = toIsoDate(new Date());

  const openEditor = (offer: Offer | null) => {
    saveOffer.reset();
    setEditor({ open: true, offer });
  };

  const submit = (values: OfferFormValues) =>
    saveOffer.mutate(
      { offerId: editor.offer?.id ?? null, input: values },
      {
        onSuccess: (saved) => {
          setEditor({ open: false, offer: null });
          toast.showSuccess(`Offer "${saved.name}" saved`);
        },
      },
    );

  const toggle = (offer: Offer) =>
    setActive.mutate(
      { offerId: offer.id, active: !offer.active },
      {
        onSuccess: (saved) =>
          toast.showSuccess(`Offer "${saved.name}" ${saved.active ? 'activated' : 'deactivated'}`),
        onError: (error) => toast.showError(errorMessage(error)),
      },
    );

  return (
    <>
      <PageHeader
        title="Offers"
        subtitle="Renewal offers shown to agents when a customer is eligible."
        actions={
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            disabled={!plans.data}
            onClick={() => openEditor(null)}
          >
            New offer
          </Button>
        }
      />
      {offers.isError ? (
        <ErrorState error={offers.error} onRetry={() => void offers.refetch()} />
      ) : (
        <Paper variant="outlined">
          <TableContainer>
            <Table size="small" aria-label="Offers">
              <TableHead>
                <TableRow>
                  <TableCell>Offer</TableCell>
                  <TableCell>Segment</TableCell>
                  <TableCell>Duration</TableCell>
                  <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                    Monthly price
                  </TableCell>
                  <TableCell align="right">Discount</TableCell>
                  <TableCell>Valid</TableCell>
                  <TableCell>Active</TableCell>
                  <TableCell />
                </TableRow>
              </TableHead>
              {offers.isPending ? (
                <TableSkeleton columns={COLUMNS} />
              ) : (
                <TableBody>
                  {offers.data.content.map((offer) => (
                    <TableRow key={offer.id} hover>
                      <TableCell>
                        <Typography variant="body2" fontWeight={600}>
                          {offer.name}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          {offer.planName}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        {offer.segment === 'ALL' ? 'All' : formatEnum(offer.segment)}
                      </TableCell>
                      <TableCell sx={{ whiteSpace: 'nowrap' }}>
                        {offer.durationMonths} months
                      </TableCell>
                      <TableCell align="right" sx={{ whiteSpace: 'nowrap' }}>
                        {formatMoney(offer.effectiveMonthlyPrice)}
                        {offer.discountPercent > 0 && (
                          <Typography
                            variant="caption"
                            color="text.secondary"
                            component="div"
                            sx={{ textDecoration: 'line-through' }}
                          >
                            {formatMoney(offer.monthlyPrice)}
                          </Typography>
                        )}
                      </TableCell>
                      <TableCell align="right">{offer.discountPercent}%</TableCell>
                      <TableCell>
                        <Stack direction="row" spacing={1} alignItems="center">
                          <span>
                            {formatDate(offer.validFrom)} – {formatDate(offer.validTo)}
                          </span>
                          {offer.validTo < today && (
                            <Chip label="Expired" size="small" color="warning" variant="outlined" />
                          )}
                        </Stack>
                      </TableCell>
                      <TableCell>
                        <Switch
                          checked={offer.active}
                          disabled={setActive.isPending}
                          onChange={() => toggle(offer)}
                          slotProps={{ input: { 'aria-label': `Active: ${offer.name}` } }}
                        />
                      </TableCell>
                      <TableCell align="right">
                        <Tooltip title="Edit offer">
                          <span>
                            <IconButton
                              aria-label={`Edit ${offer.name}`}
                              disabled={!plans.data}
                              onClick={() => openEditor(offer)}
                            >
                              <EditOutlinedIcon fontSize="small" />
                            </IconButton>
                          </span>
                        </Tooltip>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              )}
            </Table>
          </TableContainer>
          {offers.data?.content.length === 0 && (
            <EmptyState title="No offers yet" description="Create the first renewal offer." />
          )}
          <TablePagination
            component="div"
            count={offers.data?.totalElements ?? 0}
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
      {plans.data && (
        <OfferFormDialog
          open={editor.open}
          offer={editor.offer}
          plans={plans.data}
          submitting={saveOffer.isPending}
          submitError={saveOffer.isError ? errorMessage(saveOffer.error) : null}
          onClose={() => setEditor({ open: false, offer: null })}
          onSubmit={submit}
        />
      )}
    </>
  );
}
