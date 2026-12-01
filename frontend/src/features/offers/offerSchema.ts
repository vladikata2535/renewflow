import { z } from 'zod';

export const offerSchema = z
  .object({
    planId: z.number().int().positive('Select a plan'),
    name: z
      .string()
      .trim()
      .min(1, 'Enter the offer name')
      .max(100, 'Keep the name under 100 characters'),
    durationMonths: z.union([z.literal(12), z.literal(24)], {
      error: 'Choose 12 or 24 months',
    }),
    monthlyPrice: z
      .number({ error: 'Enter the monthly price' })
      .positive('The price must be greater than zero')
      .max(9999, 'The price is too high'),
    discountPercent: z
      .number({ error: 'Enter the discount' })
      .int('Use a whole number')
      .min(0, 'The discount cannot be negative')
      .max(100, 'The discount cannot exceed 100%'),
    segment: z.enum(['CONSUMER', 'SOHO', 'ALL']),
    active: z.boolean(),
    validFrom: z.string().min(1, 'Pick the first valid day'),
    validTo: z.string().min(1, 'Pick the last valid day'),
  })
  .refine((offer) => offer.validTo >= offer.validFrom, {
    path: ['validTo'],
    message: 'Must be on or after the first valid day',
  });

export type OfferFormValues = z.infer<typeof offerSchema>;
