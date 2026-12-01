import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fetchCustomer, fetchEligibility } from '../../api/customersApi';
import { createRenewal, fetchRenewal } from '../../api/renewalsApi';
import { agent, customerDetails, draftRenewal, eligible } from '../../test/fixtures';
import { renderWithProviders } from '../../test/renderWithProviders';
import { RenewalWizardPage } from './RenewalWizardPage';

vi.mock('../../api/customersApi');
vi.mock('../../api/renewalsApi');

function renderWizard(route = '/customers/1/renew') {
  renderWithProviders(
    <Routes>
      <Route path="/customers/:customerId/renew" element={<RenewalWizardPage />} />
      <Route path="/customers/:customerId" element={<p>Customer page</p>} />
    </Routes>,
    { route, auth: { status: 'authenticated', user: agent } },
  );
}

function activeStep() {
  return screen.getByText((_, element) =>
    Boolean(
      element?.classList.contains('MuiStepLabel-label') && element.classList.contains('Mui-active'),
    ),
  );
}

describe('RenewalWizardPage', () => {
  beforeEach(() => {
    vi.mocked(fetchCustomer).mockResolvedValue(customerDetails);
    vi.mocked(fetchEligibility).mockResolvedValue(eligible);
    vi.mocked(fetchRenewal).mockResolvedValue(draftRenewal);
    vi.mocked(createRenewal).mockResolvedValue(draftRenewal);
  });

  it('requires an offer before moving to the review step', async () => {
    renderWizard();

    const next = await screen.findByRole('button', { name: 'Next' });
    expect(activeStep()).toHaveTextContent('Choose offer');
    expect(next).toBeDisabled();

    await userEvent.click(screen.getByRole('radio', { name: 'Nova L Loyalty 24' }));
    await userEvent.click(next);

    expect(activeStep()).toHaveTextContent('Review');
    const summary = screen.getByText('Selected offer').closest('.MuiCard-root');
    expect(within(summary as HTMLElement).getByText('Nova L Loyalty 24')).toBeInTheDocument();
  });

  it('goes back from the review step to the offers', async () => {
    renderWizard('/customers/1/renew?offerId=2');

    await userEvent.click(await screen.findByRole('button', { name: 'Next' }));
    await userEvent.click(screen.getByRole('button', { name: 'Back' }));

    expect(activeStep()).toHaveTextContent('Choose offer');
    expect(screen.getByRole('radio', { name: 'Nova L Loyalty 24' })).toHaveAttribute(
      'aria-checked',
      'true',
    );
  });

  it('creates the renewal and continues to the contract step', async () => {
    renderWizard('/customers/1/renew?offerId=2');

    await userEvent.click(await screen.findByRole('button', { name: 'Next' }));
    await userEvent.click(screen.getByRole('button', { name: 'Create renewal' }));

    expect(createRenewal).toHaveBeenCalledWith({ customerId: 1, offerId: 2 });
    expect(await screen.findByRole('button', { name: 'Generate contract' })).toBeInTheDocument();
    expect(activeStep()).toHaveTextContent('Contract');
  });

  it('leaves the wizard without a dialog when nothing was created yet', async () => {
    renderWizard();

    await userEvent.click(await screen.findByRole('button', { name: 'Cancel' }));

    expect(screen.getByText('Customer page')).toBeInTheDocument();
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });
});
