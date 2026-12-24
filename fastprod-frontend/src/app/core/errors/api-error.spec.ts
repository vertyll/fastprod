import { HttpErrorResponse } from '@angular/common/http';
import { fieldErrorsOf, isNotFound, messageOf } from './api-error';

const failure = (status: number, error?: unknown) => new HttpErrorResponse({ status, error });

describe('messageOf', () => {
  it('is what the back end says', () => {
    const problem = { code: 'errors.translation.invalidMessage', args: { language: 'pl' }, title: 'Bad Request' };

    expect(messageOf(failure(400, problem))).toEqual({ code: problem.code, args: problem.args });
  });

  it('is told by the status when something in front of the back end answered', () => {
    expect(messageOf(failure(413, '<html></html>')).code).toBe('errors.common.fileTooLarge');
    expect(messageOf(failure(502)).code).toBe('errors.common.unavailable');
    expect(messageOf(failure(500)).code).toBe('errors.common.unexpected');
    expect(messageOf(new Error('No network')).code).toBe('errors.common.unexpected');
  });
});

describe('fieldErrorsOf', () => {
  it('has the first error of each field that is wrong, and none otherwise', () => {
    const errors = { email: ['validation.email.required', 'validation.email.invalid'] };

    expect(fieldErrorsOf(failure(400, { code: 'errors.common.validationFailed', errors }))).toEqual({
      email: 'validation.email.required',
    });
    expect(fieldErrorsOf(failure(500))).toEqual({});
  });
});

describe('isNotFound', () => {
  it('knows a missing thing from another failure', () => {
    expect([failure(404), failure(500), null].map(isNotFound)).toEqual([true, false, false]);
  });
});
