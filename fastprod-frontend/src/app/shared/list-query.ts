import { computed, effect, linkedSignal, Signal, untracked, WritableSignal } from '@angular/core';
import { querySignal } from '@vertyll/ui/router';
import { UiSort } from '@vertyll/ui/table';
import { storedSignal } from '@vertyll/ui/utilities';
import { CountedPageOf } from './page-of';

/** How many rows a page of a list may have. */
export const PAGE_SIZES: readonly number[] = [5, 10, 20, 50, 100];

export interface PageQuery {
  /** The page shown, from 1. */
  readonly page: Signal<number>;
  readonly set: (page: number) => void;
  /** How many rows a page has. */
  readonly size: WritableSignal<number>;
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
  };
}

export interface CursorQuery extends PageQuery {
  /** The page as the back end takes it. */
  readonly params: Signal<{ limit: number; cursor?: string }>;
}

/**
 * The page of a list the back end gives by pages. The address keeps the cursor from the link that led to it, which
 * says where it starts, and the number shown for it.
 *
 * @param shown - the page that is loaded, whose links lead to the others
 */
export function cursorQuery(shown: () => CountedPageOf<unknown> | undefined): CursorQuery {
  const { page: number, set: setNumber, size } = pageQuery();
  const cursor = querySignal('cursor');
  const pages = computed(() => Math.max(1, Math.ceil((shown()?.total ?? 0) / size())));
  // The number belongs to the links: while another page loads, both stay those of the page shown, and lead from it. The
  // list may have changed since the number was counted, but its first and its last page are known by having no link.
  const numberOfShown = linkedSignal<CountedPageOf<unknown> | undefined, number | undefined>({
    source: shown,
    computation: links => {
      if (!links) {
        return undefined;
      }
      if (!links.prev) {
        return 1;
      }
      return links.next ? untracked(number) : untracked(pages);
    },
  });
  const page = computed(() => {
    const shownNumber = numberOfShown();
    return shownNumber === undefined ? number() : Math.min(shownNumber, pages());
  });
  const go = (to: number, link: string | undefined): void => {
    cursor.set(link ? cursorOf(link) : '');
    setNumber(to);
  };
  const leaveEmptyPage = (links: CountedPageOf<unknown> | undefined): void => {
    if (links?.items.length === 0 && links.prev) {
      go(pages(), links.prev);
    }
  };
  // All that was on the page may be gone, such as after its last entry was deleted.
  effect(() => leaveEmptyPage(shown()));
  return {
    page,
    set: to => {
      const links = shown();
      if (to <= 1) {
        go(1, undefined);
      } else if (to === page() + 1) {
        go(to, links?.next);
      } else {
        go(to, to === page() - 1 ? links?.prev : links?.last);
      }
    },
    size,
    params: computed(() => ({ limit: size(), ...(cursor() && { cursor: cursor() }) })),
  };
}

function cursorOf(link: string): string {
  return new URL(link).searchParams.get('cursor') ?? '';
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
