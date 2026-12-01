import axios from 'axios';
import type { ProblemDetail } from '../types/common';

const FALLBACK_MESSAGE = 'Something went wrong. Please try again.';

export function problemOf(error: unknown): ProblemDetail | undefined {
  if (!axios.isAxiosError<ProblemDetail>(error)) {
    return undefined;
  }
  const data = error.response?.data;
  return data && typeof data === 'object' ? data : undefined;
}

export function errorMessage(error: unknown, fallback = FALLBACK_MESSAGE): string {
  const problem = problemOf(error);
  if (problem?.violations?.length) {
    return problem.violations
      .map((violation) => `${violation.field} ${violation.message}`)
      .join('; ');
  }
  return problem?.detail ?? fallback;
}
