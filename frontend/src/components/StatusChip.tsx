import { Chip, type ChipProps } from '@mui/material';
import type { ContractStatus } from '../types/contract';
import type { RenewalStatus } from '../types/renewal';
import { formatEnum } from '../utils/format';

type ChipColor = ChipProps['color'];

const COLORS: Record<ContractStatus | RenewalStatus, ChipColor> = {
  ACTIVE: 'success',
  EXPIRED: 'warning',
  TERMINATED: 'default',
  REPLACED: 'default',
  DRAFT: 'info',
  PENDING_SIGNATURE: 'warning',
  SIGNED: 'success',
  CANCELLED: 'default',
};

interface StatusChipProps {
  status: ContractStatus | RenewalStatus;
}

export function StatusChip({ status }: StatusChipProps) {
  return <Chip label={formatEnum(status)} color={COLORS[status]} size="small" variant="outlined" />;
}
