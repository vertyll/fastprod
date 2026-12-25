/** A page of a list, as the back end sends it; the first is 0. */
export interface PageOf<T> {
  items: T[];
  totalElements: number;
  totalPages: number;
}
