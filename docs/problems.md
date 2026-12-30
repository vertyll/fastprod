# Problems

The kinds of problem the API answers with. The `type` of a problem document (RFC 9457) is the address of its section
here, its `title` is the heading, and its `code` is the key of the text a client shows: [Error
responses](mechanisms/error-responses.md).

A refusal that says no more than its status, such as a path that leads nowhere or a missing permission, has no
section: its type is `about:blank`, and the status says it all.

An address here is part of the API: a heading is never changed once released.

## Auth account disabled

**Status 403**, code `errors.auth.accountDisabled`. The account is turned off. Nothing to correct in the request: an
administrator turns accounts on.

## Auth account locked

**Status 403**, code `errors.auth.accountLocked`. The account is locked for now. Try again later.

## Auth invalid credentials

**Status 401**, code `errors.auth.invalidCredentials`. The email or the password is wrong. Sign in again.

## Employee already deleted

**Status 400**, code `errors.employee.alreadyDeleted`. The employee has been removed before. Nothing is left to do.

## Employee inactive

**Status 400**, code `errors.employee.inactive`. The employee has been removed, and is not changed any more. Add the
employee again.

## Employee not found

**Status 404**, code `errors.employee.notFound`. There is no such employee, or there is none any more. Read the list
of employees again and use an identifier from there.

## Identity unavailable

**Status 502**, code `errors.identity.unavailable`. Keycloak, which keeps the accounts, did not answer. Send the same
request later.

## Invalid

**Status 400**, code `validation.invalid`. A value of the request cannot be read, or is not one of those allowed, such
as a field to sort by. Use a value the description of the API lists.

## Picture crop invalid

**Status 400**, code `errors.picture.cropInvalid`. The area to keep reaches beyond the picture. Choose an area within
it.

## Picture required

**Status 400**, code `errors.picture.required`. The request has no picture. Send one.

## Picture unsupported

**Status 400**, code `errors.picture.unsupported`. The picture is not a readable JPEG or PNG file. Convert it to one
of those formats.

## Translation empty message

**Status 400**, code `errors.translation.emptyMessage`. The text for a language, `language` in the arguments, is
empty. Send a text, or remove the change to return to the default one.

## Translation import invalid file

**Status 400**, code `errors.translation.import.invalidFile`. The file cannot be read as an XLSX workbook. Export the
texts, change them in that file and send it.

## Translation import invalid header

**Status 400**, code `errors.translation.import.invalidHeader`. The first row of the sheet does not name the columns
in `expected` of the arguments. Keep the first row of the export as it is.

## Translation import rejected

**Status 400**, code `errors.translation.import.rejected`. The spreadsheet has errors, listed row by row, and nothing
was imported. Correct the rows and send the file again.

## Translation invalid message

**Status 400**, code `errors.translation.invalidMessage`. The text is not a valid ICU message. Correct its syntax,
such as an unclosed brace.

## Translation language not found

**Status 404**, code `errors.translation.languageNotFound`. The application is not translated into this language. Use
one of the languages the catalog is served in.

## Translation locked

**Status 409**, code `errors.translation.locked`. The text is one that cannot be changed. Leave it as it is.

## Translation not found

**Status 404**, code `errors.translation.notFound`. There is no such text in the catalog, or there is none any more.
Read the catalog again and use an identifier from there.

## Translation plural forms

**Status 400**, code `errors.translation.pluralForms`. A plural in the text lacks a form its language needs; `forms`
in the arguments names them all. Add the missing forms.

## Translation unknown placeholders

**Status 400**, code `errors.translation.unknownPlaceholders`. The text uses arguments its message is not given;
`placeholders` in the arguments names them. Use only the arguments of the default text.

## User email taken

**Status 400**, code `errors.user.emailTaken`. Another account has this email address. Use another address.

## User not found

**Status 404**, code `errors.user.notFound`. There is no such user, or there is none any more. Read the list the user
came from again and use an identifier from there.

## Validation failed

**Status 400**, code `errors.common.validationFailed`. Fields of the request are not valid; `errors` names each with
the keys of its texts. Correct those fields and send the request again.
