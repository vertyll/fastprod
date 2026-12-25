/** Where a page stands in the whole list; the first page is 0. */
export interface Pagination {
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
  hasMore: boolean;
}

/** A page of a list that can grow, as the back end sends it. */
export interface PageOf<T> {
  items: T[];
  pagination: Pagination;
}
