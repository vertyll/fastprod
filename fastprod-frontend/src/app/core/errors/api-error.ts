import { HttpErrorResponse, HttpStatusCode } from '@angular/common/http';

export type MessageArgs = Record<string, string | number>;

/** A text of the catalogue with what goes in it. */
export interface Message {
  code: string;
  args?: MessageArgs;
}

interface ProblemDetail extends Message {
  /** The keys of what is wrong with each field. */
  errors?: Record<string, string[]>;
}

/** What failed, as the back end says it, or as the status tells when something in front of it answered. */
export function messageOf(error: unknown): Message {
  const problem = problemOf(error);
  if (problem) {
    return { code: problem.code, args: problem.args };
  }
  switch (error instanceof HttpErrorResponse && error.status) {
    case HttpStatusCode.PayloadTooLarge:
      return { code: 'errors.common.fileTooLarge' };
    case HttpStatusCode.BadGateway:
    case HttpStatusCode.ServiceUnavailable:
    case HttpStatusCode.GatewayTimeout:
      return { code: 'errors.common.unavailable' };
    default:
      return { code: 'errors.common.unexpected' };
  }
}

/** What is wrong with each field of a form, by the field's name; empty when the failure is not about the fields. */
export function fieldErrorsOf(error: unknown): Record<string, string> {
  return Object.fromEntries(
    Object.entries(problemOf(error)?.errors ?? {}).map(([field, codes]) => [field, codes[0] ?? 'validation.invalid']),
  );
}

export function isNotFound(error: unknown): boolean {
  return error instanceof HttpErrorResponse && error.status === HttpStatusCode.NotFound;
}

function problemOf(error: unknown): ProblemDetail | null {
  const body: unknown = error instanceof HttpErrorResponse ? error.error : null;
  return typeof body === 'object' && body !== null && 'code' in body ? (body as ProblemDetail) : null;
}
