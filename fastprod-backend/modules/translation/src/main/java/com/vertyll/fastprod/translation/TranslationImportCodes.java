package com.vertyll.fastprod.translation;

/** The catalog keys of what an import may be refused for. */
final class TranslationImportCodes {
    static final String REJECTED = "errors.translation.import.rejected";
    static final String INVALID_FILE = "errors.translation.import.invalidFile";
    static final String INVALID_HEADER = "errors.translation.import.invalidHeader";
    static final String UNKNOWN_KEY = "errors.translation.import.unknownKey";
    static final String DUPLICATE_KEY = "errors.translation.import.duplicateKey";
    static final String LOCKED_KEY = "errors.translation.import.lockedKey";
    static final String EMPTY_MESSAGE = "errors.translation.import.emptyMessage";
    static final String TOO_LONG = "errors.translation.import.tooLong";
    static final String INVALID_MESSAGE = "errors.translation.import.invalidMessage";
    static final String PLURAL_FORMS = "errors.translation.import.pluralForms";
    static final String UNKNOWN_PLACEHOLDERS = "errors.translation.import.unknownPlaceholders";

    private TranslationImportCodes() {
    }
}
