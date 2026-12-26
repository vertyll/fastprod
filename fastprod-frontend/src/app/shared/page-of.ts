/** Where a page stands in the whole list: after how many entries it begins, and how many it may have. */
export interface Pagination {
  total: number;
  offset: number;
  limit: number;
}

/** A page of a list that can grow, as the back end sends it. */
export interface PageOf<T> {
  items: T[];
  pagination: Pagination;
}
