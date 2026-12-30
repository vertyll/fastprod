/** A page of a list that can grow, as the back end sends it, with the address of each page one can go to from it. */
export interface PageOf<T> {
  items: T[];
  self: string;
  first: string;
  /** None on the first page. */
  prev?: string;
  /** None on the last page. */
  next?: string;
  last: string;
}

/** A page of a list that was asked for with {@link WITH_TOTAL}. */
export interface CountedPageOf<T> extends PageOf<T> {
  /** How many entries the whole list has. */
  total: number;
}

/** The header that asks how many entries the list has, which the back end counts only for who shows it. */
export const WITH_TOTAL = { Prefer: 'return=total-count' };
