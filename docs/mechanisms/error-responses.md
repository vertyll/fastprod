# Error responses

What the back-end answers when it refuses a call, and how the front-end turns that into text.

The back-end never sends a sentence a person reads. Every refusal is an RFC 9457 problem document
(`application/problem+json`):

| Field    | Holds                                                                                                                              |
|----------|------------------------------------------------------------------------------------------------------------------------------------|
| `type`   | the address of what the kind of problem means, in [Problems](../problems.md); `about:blank`, or none, where the status says it all |
| `title`  | the name of that kind, or of the status                                                                                            |
| `status` | the HTTP status                                                                                                                    |
| `code`   | a key of the translation catalog, e.g. `errors.common.validationFailed`                                                            |
| `args`   | the ICU arguments for that key                                                                                                     |
| `errors` | in a validation error, the message keys of each invalid field                                                                      |

A refusal of the security filter chain, which no controller sees, is the same document: `401` with
`errors.auth.authenticationRequired` and `403` with `errors.auth.forbidden`.
They also carry the challenge RFC 6750 asks for, `WWW-Authenticate: Bearer`, with `error="invalid_token"` when a token
was sent and refused and `error="insufficient_scope"` when a valid token lacks the permission.

The catalog is the back-end's: it ships in `fastprod-backend/modules/translation/src/main/resources/i18n`
(`pl.json`, `en.json`, ICU MessageFormat), an admin can override any message, and `GET /translations/{language}`
serves it.

The front-end renders it. `CatalogueLoader` loads the catalog for the chosen language, and `IcuMessageCompiler` formats
a key with its arguments. In `core/errors/api-error.ts`, `messageOf(error)` is the problem's `{ code, args }`, and
`fieldErrorsOf(error)` has the message key for each field. An answer without a problem document, such as one of
nginx's, becomes `errors.common.fileTooLarge` or `errors.common.unavailable` by its status, and
`errors.common.unexpected` otherwise. The same catalog holds every label, so a new error or a new label is a new key,
never a sentence in the code: [Translation
catalog](../../fastprod-backend/docs/mechanisms/translation-catalog.md).

## The id of a request

Every response, a refusal included, returns the id its request was followed by in `X-Flow-ID`, and every line logged for
the request has it, so whoever reports a fault can say which request it was. The id is the one the caller sent, if it is
1 to 128 letters, digits and `/`, `+`, `_`, `-` or `=`, and a new UUID otherwise. `FlowIdFilter` takes it before
every other filter, and `logging.pattern.correlation` prints it before the name of the logger.
