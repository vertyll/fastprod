/** A page of a list that can grow, as the back end sends it, with the address of each page one can go to from it. */
export interface PageOf<T> {
  items: T[];
  /** How many entries the whole list has. */
  total: number;
  self: string;
  first: string;
  /** None on the first page. */
  prev?: string;
  /** None on the last page. */
  next?: string;
  last: string;
}
