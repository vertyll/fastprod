import { computed, Signal, WritableSignal } from '@angular/core';
import { querySignal } from '@vertyll/ui/router';
import { UiSort } from '@vertyll/ui/table';
import { storedSignal } from '@vertyll/ui/utilities';

/** How many rows a page of a list may have. */
export const PAGE_SIZES: readonly number[] = [5, 10, 20, 50, 100];

export interface PageQuery {
  /** The page shown, from 1. */
  readonly page: Signal<number>;
  readonly set: (page: number) => void;
  /** How many rows a page has. */
  readonly size: WritableSignal<number>;
  /** The page as the back end takes it. */
  readonly params: Signal<{ offset: number; limit: number }>;
}

/** The page of a list: its number is kept in the address, its size in the browser, the same for every list. */
export function pageQuery(): PageQuery {
  const query = querySignal('page', { isValid: value => /^[1-9]\d{0,6}$/.test(value) });
  const page = computed(() => Number(query() || 1));
  const size = storedSignal('page_size', 10, (value): value is number => PAGE_SIZES.includes(value as number));
  return {
    page,
    set: page => query.set(page === 1 ? '' : String(page)),
    size,
    params: computed(() => ({ offset: (page() - 1) * size(), limit: size() })),
  };
}

export interface SortQuery {
  readonly sort: Signal<UiSort | null>;
  readonly set: (sort: UiSort | null) => void;
}

/** The column a list is sorted by, kept in the address as `?sort=name`, or `?sort=-name` from the last to the first. */
export function sortQuery(columns: readonly string[]): SortQuery {
  const query = querySignal('sort', { isValid: value => columns.includes(value.replace(/^-/, '')) });
  return {
    sort: computed(() => parseSort(query())),
    set: sort => query.set(formatSort(sort)),
  };
}

export function parseSort(text: string): UiSort | null {
  if (!text) {
    return null;
  }
  return text.startsWith('-')
    ? { column: text.slice(1), direction: 'descending' }
    : { column: text, direction: 'ascending' };
}

export function formatSort(sort: UiSort | null): string {
  if (sort === null) {
    return '';
  }
  return sort.direction === 'descending' ? `-${sort.column}` : sort.column;
}
