import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { eligible, notEligible } from '../../test/fixtures';
import { renderWithProviders } from '../../test/renderWithProviders';
import { EligibilityPanel } from './EligibilityPanel';

describe('EligibilityPanel', () => {
  it('lists available offers and starts the renewal with the selected one', async () => {
    const onStartRenewal = vi.fn();
    renderWithProviders(
      <EligibilityPanel
        eligibility={eligible}
        openRenewalId={null}
        onStartRenewal={onStartRenewal}
      />,
    );

    expect(screen.getByText('Eligible')).toBeInTheDocument();
    expect(screen.getAllByRole('radio')).toHaveLength(2);
    const start = screen.getByRole('button', { name: 'Start renewal' });
    expect(start).toBeDisabled();

    await userEvent.click(screen.getByRole('radio', { name: 'Nova L Loyalty 24' }));

    expect(screen.getByRole('radio', { name: 'Nova L Loyalty 24' })).toHaveAttribute(
      'aria-checked',
      'true',
    );
    await userEvent.click(start);
    expect(onStartRenewal).toHaveBeenCalledWith(2);
  });

  it('explains every reason when the customer is not eligible', () => {
    renderWithProviders(
      <EligibilityPanel eligibility={notEligible} openRenewalId={14} onStartRenewal={vi.fn()} />,
    );

    expect(screen.getByText('Not eligible')).toBeInTheDocument();
    expect(
      screen.getByText('The customer has an unpaid balance that must be settled first'),
    ).toBeInTheDocument();
    expect(screen.getByText('The customer already has a renewal in progress')).toBeInTheDocument();
    expect(screen.queryByRole('radio')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Start renewal' })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Continue the open renewal' })).toHaveAttribute(
      'href',
      '/renewals/14',
    );
  });
});
