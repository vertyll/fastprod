import { signal } from '@angular/core';
import { fieldErrorsOf, Message, messageOf } from '../core/errors/api-error';

/** Why the back end refused what a form sent: what is wrong with each field, or else one message for the whole form. */
export class Refusal {
  private readonly fields = signal<Record<string, string>>({});
  private readonly whole = signal<Message | undefined>(undefined);

  /** What is wrong when it is not about the fields. */
  readonly failure = this.whole.asReadonly();

  /** The key of what is wrong with a field. */
  of(field: string): string | undefined {
    return this.fields()[field];
  }

  take(error: unknown, fields = fieldErrorsOf(error)): void {
    this.fields.set(fields);
    this.whole.set(Object.keys(fields).length ? undefined : messageOf(error));
  }

  clear(): void {
    this.fields.set({});
    this.whole.set(undefined);
  }
}
