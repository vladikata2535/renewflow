export type ContractStatus = 'ACTIVE' | 'EXPIRED' | 'TERMINATED' | 'REPLACED';

export interface Contract {
  id: number;
  planCode: string;
  planName: string;
  startDate: string;
  endDate: string;
  status: ContractStatus;
  monthlyPrice: number;
}
