import DownloadIcon from '@mui/icons-material/Download';
import { Box, Button, Skeleton, Stack } from '@mui/material';
import { ErrorState } from '../../components/ErrorState';
import type { Renewal } from '../../types/renewal';
import { useRenewalDocumentUrl } from './useRenewalQueries';

export function DocumentPreview({ renewal }: { renewal: Renewal }) {
  const document = useRenewalDocumentUrl(renewal);

  if (document.error) {
    return <ErrorState error={document.error} />;
  }
  if (!document.url) {
    return <Skeleton variant="rounded" height={480} />;
  }

  return (
    <Stack spacing={1.5}>
      <Box
        component="iframe"
        src={document.url}
        title={`Contract ${renewal.contractNumber ?? ''}`}
        sx={{
          width: '100%',
          height: { xs: 420, md: 640 },
          border: 1,
          borderColor: 'divider',
          borderRadius: 1,
          bgcolor: 'grey.100',
        }}
      />
      <Box>
        <Button
          component="a"
          href={document.url}
          download={`${renewal.contractNumber ?? 'contract'}.pdf`}
          startIcon={<DownloadIcon />}
          variant="outlined"
        >
          Download PDF
        </Button>
      </Box>
    </Stack>
  );
}
