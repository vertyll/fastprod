package com.vertyll.fastprod.translation;

import java.io.Serializable;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/** What is wrong with a row of a spreadsheet; without a language, it concerns the whole row. */
record RejectedTranslation(int row, String key, @Nullable String language, String code, Map<String, Serializable> args)
    implements
    Serializable {
}
