import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline';
import {
  Alert,
  AlertTitle,
  Box,
  Button,
  CircularProgress,
  Paper,
  Skeleton,
  Stack,
  Step,
  StepLabel,
  Stepper,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { Link as RouterLink, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { errorMessage } from '../../api/errors';
import { ErrorState } from '../../components/ErrorState';
import { NotFound } from '../../components/NotFound';
import { OfferOptions } from '../../components/OfferOptions';
import { PageHeader } from '../../components/PageHeader';
import { useToast } from '../../hooks/useToast';
import type { CustomerSummary } from '../../types/customer';
import type { Eligibility } from '../../types/eligibility';
import type { Renewal } from '../../types/renewal';
import { formatDate, formatMoney } from '../../utils/format';
import { useCustomerDetails, useEligibility } from '../customers/useCustomerQueries';
import { CancelRenewalDialog } from './CancelRenewalDialog';
import { DocumentPreview } from './DocumentPreview';
import { RenewalOverview } from './RenewalOverview';
import { SignatureDialog } from './SignatureDialog';
import {
  useCancelRenewal,
  useCreateRenewal,
  useGenerateDocument,
  useSignRenewal,
} from './useRenewalMutations';
import { useRenewal } from './useRenewalQueries';

export const WIZARD_STEPS = ['Choose offer', 'Review', 'Contract', 'Signature'] as const;

const CHOOSE_OFFER = 0;
const REVIEW = 1;
const CONTRACT = 2;
const SIGNATURE = 3;

function positiveNumber(value: string | null | undefined): number | null {
  const parsed = Number(value);
  return Number.isInteger(parsed) && parsed > 0 ? parsed : null;
}

export function RenewalWizardPage() {
  const customerId = positiveNumber(useParams().customerId);
  if (customerId === null) {
    return <NotFound />;
  }
  return <RenewalWizard customerId={customerId} />;
}

function RenewalWizard({ customerId }: { customerId: number }) {
  const navigate = useNavigate();
  const toast = useToast();
  const [searchParams, setSearchParams] = useSearchParams();
  const renewalId = positiveNumber(searchParams.get('renewalId'));
  const [selectedOfferId, setSelectedOfferId] = useState(() =>
    positiveNumber(searchParams.get('offerId')),
  );
  const [chosenStep, setChosenStep] = useState<number | null>(null);
  const [cancelOpen, setCancelOpen] = useState(false);
  const [signatureOpen, setSignatureOpen] = useState(false);

  const customer = useCustomerDetails(customerId);
  const eligibility = useEligibility(customerId);
  const renewalQuery = useRenewal(renewalId);
  const createRenewal = useCreateRenewal();
  const generateDocument = useGenerateDocument();
  const signRenewal = useSignRenewal();
  const cancelRenewal = useCancelRenewal();

  const renewal = renewalQuery.data;
  const backToCustomer = `/customers/${customerId}`;
  const activeStep = chosenStep ?? (renewal ? CONTRACT : CHOOSE_OFFER);
  const selectedOffer = eligibility.data?.offers.find((offer) => offer.id === selectedOfferId);
  const finished = renewal?.status === 'SIGNED' || renewal?.status === 'CANCELLED';

  const notifyError = (error: unknown) => toast.showError(errorMessage(error));

  const create = () => {
    if (selectedOfferId === null) {
      return;
    }
    createRenewal.mutate(
      { customerId, offerId: selectedOfferId },
      {
        onSuccess: (created) => {
          setSearchParams({ renewalId: String(created.id) }, { replace: true });
          setChosenStep(CONTRACT);
          toast.showSuccess('Renewal created');
        },
        onError: notifyError,
      },
    );
  };

  const generate = (target: Renewal) =>
    generateDocument.mutate(target.id, {
      onSuccess: () => toast.showSuccess('Contract generated'),
      onError: notifyError,
    });

  const sign = (target: Renewal) =>
    signRenewal.mutate(target.id, {
      onSuccess: () => {
        setSignatureOpen(false);
        toast.showSuccess('Renewal signed and new contract activated');
      },
      onError: notifyError,
    });

  const cancel = (reason: string) => {
    if (!renewal) {
      return;
    }
    cancelRenewal.mutate(
      { renewalId: renewal.id, reason },
      {
        onSuccess: () => {
          setCancelOpen(false);
          toast.showSuccess('Renewal cancelled');
          navigate(backToCustomer);
        },
        onError: notifyError,
      },
    );
  };

  const requestCancel = () => (renewal ? setCancelOpen(true) : navigate(backToCustomer));

  if (customer.isError || eligibility.isError || renewalQuery.isError) {
    return <ErrorState error={customer.error ?? eligibility.error ?? renewalQuery.error} />;
  }
  if (!customer.data || !eligibility.data || (renewalId !== null && !renewal)) {
    return <Skeleton variant="rounded" height={360} />;
  }

  const summary = customer.data.customer;
  const fullName = `${summary.firstName} ${summary.lastName}`;

  return (
    <>
      <PageHeader
        title="Renew contract"
        subtitle={`${fullName} · ${summary.customerNumber}`}
        actions={
          !finished && (
            <Button color="inherit" onClick={requestCancel}>
              Cancel
            </Button>
          )
        }
      />
      <Paper variant="outlined" sx={{ p: { xs: 2, md: 3 } }}>
        <Stepper
          activeStep={finished ? WIZARD_STEPS.length : activeStep}
          alternativeLabel
          sx={{ mb: 4 }}
        >
          {WIZARD_STEPS.map((label) => (
            <Step key={label}>
              <StepLabel>{label}</StepLabel>
            </Step>
          ))}
        </Stepper>

        {renewal?.status === 'SIGNED' && (
          <SignedState renewal={renewal} customerPath={backToCustomer} />
        )}
        {renewal?.status === 'CANCELLED' && (
          <Alert severity="info">
            <AlertTitle>This renewal was cancelled</AlertTitle>
            {renewal.cancelReason}
          </Alert>
        )}

        {!finished && activeStep === CHOOSE_OFFER && (
          <ChooseOfferStep
            eligibility={eligibility.data}
            selectedOfferId={selectedOfferId}
            onSelect={setSelectedOfferId}
            onNext={() => setChosenStep(REVIEW)}
            customerPath={backToCustomer}
          />
        )}

        {!finished && activeStep === REVIEW && selectedOffer && (
          <Stack spacing={3}>
            <RenewalOverview
              customerName={fullName}
              customerNumber={summary.customerNumber}
              currentContract={eligibility.data.contractInScope}
              offer={selectedOffer}
            />
            <Typography color="text.secondary">
              Creating the renewal reserves this offer for {summary.firstName}. The contract can be
              generated in the next step.
            </Typography>
            <StepActions
              onBack={() => setChosenStep(CHOOSE_OFFER)}
              primaryLabel="Create renewal"
              onPrimary={create}
              busy={createRenewal.isPending}
            />
          </Stack>
        )}

        {!finished && renewal && activeStep === CONTRACT && (
          <ContractStep
            renewal={renewal}
            customer={summary}
            generating={generateDocument.isPending}
            onGenerate={() => generate(renewal)}
            onNext={() => setChosenStep(SIGNATURE)}
          />
        )}

        {!finished && renewal && activeStep === SIGNATURE && (
          <Stack spacing={3}>
            <RenewalOverview
              customerName={fullName}
              customerNumber={summary.customerNumber}
              currentContract={renewal.previousContract}
              offer={renewal.offer}
            />
            <Alert severity="info">
              Print contract {renewal.contractNumber}, have {summary.firstName} sign it, then
              confirm the signature here.
            </Alert>
            <StepActions
              onBack={() => setChosenStep(CONTRACT)}
              primaryLabel="Confirm signature"
              onPrimary={() => setSignatureOpen(true)}
              busy={signRenewal.isPending}
            />
          </Stack>
        )}
      </Paper>

      {renewal && (
        <>
          <SignatureDialog
            open={signatureOpen}
            customerName={fullName}
            contractNumber={renewal.contractNumber}
            submitting={signRenewal.isPending}
            onClose={() => setSignatureOpen(false)}
            onConfirm={() => sign(renewal)}
          />
          <CancelRenewalDialog
            open={cancelOpen}
            submitting={cancelRenewal.isPending}
            onClose={() => setCancelOpen(false)}
            onConfirm={cancel}
          />
        </>
      )}
    </>
  );
}

interface ChooseOfferStepProps {
  eligibility: Eligibility;
  selectedOfferId: number | null;
  onSelect: (offerId: number) => void;
  onNext: () => void;
  customerPath: string;
}

function ChooseOfferStep({
  eligibility,
  selectedOfferId,
  onSelect,
  onNext,
  customerPath,
}: ChooseOfferStepProps) {
  if (!eligibility.eligible) {
    return (
      <Alert
        severity="warning"
        action={
          <Button component={RouterLink} to={customerPath} color="inherit" size="small">
            Back to customer
          </Button>
        }
      >
        <AlertTitle>The customer is not eligible for a renewal</AlertTitle>
        {eligibility.reasons.map((reason) => reason.message).join(' ')}
      </Alert>
    );
  }
  return (
    <Stack spacing={3}>
      <Typography color="text.secondary">Select the offer the customer agreed to.</Typography>
      <OfferOptions
        offers={eligibility.offers}
        selectedOfferId={selectedOfferId}
        onSelect={onSelect}
      />
      <StepActions
        primaryLabel="Next"
        onPrimary={onNext}
        primaryDisabled={!eligibility.offers.some((offer) => offer.id === selectedOfferId)}
      />
    </Stack>
  );
}

interface ContractStepProps {
  renewal: Renewal;
  customer: CustomerSummary;
  generating: boolean;
  onGenerate: () => void;
  onNext: () => void;
}

function ContractStep({ renewal, customer, generating, onGenerate, onNext }: ContractStepProps) {
  return (
    <Stack spacing={3}>
      {renewal.documentAvailable ? (
        <>
          <Typography color="text.secondary">
            Contract {renewal.contractNumber} is ready. Review it with {customer.firstName} and
            print it for signing.
          </Typography>
          <DocumentPreview renewal={renewal} />
        </>
      ) : (
        <Alert severity="info">
          Generate the contract document for {renewal.offer.name}. The PDF opens here for review.
        </Alert>
      )}
      <StepActions
        secondaryLabel={renewal.documentAvailable ? 'Regenerate' : undefined}
        onSecondary={onGenerate}
        primaryLabel={renewal.documentAvailable ? 'Next' : 'Generate contract'}
        onPrimary={renewal.documentAvailable ? onNext : onGenerate}
        busy={generating}
      />
    </Stack>
  );
}

function SignedState({ renewal, customerPath }: { renewal: Renewal; customerPath: string }) {
  const contract = renewal.newContract;
  return (
    <Stack spacing={2} alignItems="center" sx={{ py: 4, textAlign: 'center' }}>
      <CheckCircleOutlineIcon color="success" sx={{ fontSize: 56 }} />
      <Typography variant="h5" component="h2">
        Renewal completed
      </Typography>
      {contract && (
        <Typography color="text.secondary">
          The new {contract.planName} contract runs from {formatDate(contract.startDate)} to{' '}
          {formatDate(contract.endDate)} at {formatMoney(contract.monthlyPrice)} per month.
        </Typography>
      )}
      <Stack direction="row" spacing={1}>
        <Button component={RouterLink} to={customerPath} variant="contained">
          Back to customer
        </Button>
        <Button component={RouterLink} to={`/renewals/${renewal.id}`}>
          View renewal
        </Button>
      </Stack>
    </Stack>
  );
}

interface StepActionsProps {
  primaryLabel: string;
  onPrimary: () => void;
  primaryDisabled?: boolean;
  onBack?: () => void;
  secondaryLabel?: string;
  onSecondary?: () => void;
  busy?: boolean;
}

function StepActions({
  primaryLabel,
  onPrimary,
  primaryDisabled = false,
  onBack,
  secondaryLabel,
  onSecondary,
  busy = false,
}: StepActionsProps) {
  return (
    <Box sx={{ display: 'flex', gap: 1, justifyContent: 'flex-end', flexWrap: 'wrap' }}>
      {onBack && (
        <Button onClick={onBack} disabled={busy}>
          Back
        </Button>
      )}
      {secondaryLabel && onSecondary && (
        <Button variant="outlined" onClick={onSecondary} disabled={busy}>
          {secondaryLabel}
        </Button>
      )}
      <Button
        variant="contained"
        onClick={onPrimary}
        disabled={primaryDisabled || busy}
        startIcon={busy ? <CircularProgress size={16} color="inherit" /> : undefined}
      >
        {primaryLabel}
      </Button>
    </Box>
  );
}
