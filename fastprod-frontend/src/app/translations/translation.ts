export interface LocalizedText {
  pl: string;
  en: string;
}

export interface Translation {
  key: string;
  messages: LocalizedText;
  defaults: LocalizedText;
  /** Whether an administrator has worded it differently from the default. */
  customized: boolean;
}

/** The translations whose key or either text contains what is searched, only the changed ones if asked. */
export function matching(translations: readonly Translation[], text: string, onlyChanged: boolean): Translation[] {
  const needle = text.trim().toLowerCase();
  return translations.filter(
    ({ key, messages, customized }) =>
      (customized || !onlyChanged) &&
      [key, messages.pl, messages.en].some(value => value.toLowerCase().includes(needle)),
  );
}
