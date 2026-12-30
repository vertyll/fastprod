package com.vertyll.fastprod.sharedinfrastructure.paging;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongSupplier;
import java.util.stream.LongStream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;

import static org.assertj.core.api.Assertions.assertThat;

class CursorPageTest {

    private static final int LIMIT = 3;

    private final List<Long> list = new ArrayList<>(LongStream.rangeClosed(1, 8).boxed().toList());

    @Test
    void theLinksLeadThroughTheWholeListAndBack() {
        CursorPage<Long> first = page(PageCursor.FIRST);
        CursorPage<Long> second = page(first.next());
        CursorPage<Long> last = page(second.next());

        assertThat(List.of(first.items(), second.items(), last.items()))
            .containsExactly(List.of(1L, 2L, 3L), List.of(4L, 5L, 6L), List.of(7L, 8L));
        assertThat(first.prev()).isNull();
        assertThat(last.next()).isNull();
        assertThat(page(last.prev()).items()).isEqualTo(second.items());
        assertThat(page(second.prev()).items()).isEqualTo(first.items());
        assertThat(page(second.prev()).prev()).isNull();
        assertThat(second.total()).isEqualTo(8);
    }

    @Test
    void theLastPageHasWhatRemainsAfterThoseBeforeIt() {
        CursorPage<Long> last = page(PageCursor.LAST);

        assertThat(last.items()).containsExactly(7L, 8L);
        assertThat(last.next()).isNull();
        assertThat(page(last.prev()).items()).containsExactly(4L, 5L, 6L);

        list.add(9L);
        assertThat(page(PageCursor.LAST).items()).containsExactly(7L, 8L, 9L);
    }

    @Test
    void nothingRepeatsOrIsLeftOutWhenTheListChanges() {
        PageCursor next = page(PageCursor.FIRST).next();

        list.addFirst(0L);
        assertThat(page(next).items()).containsExactly(4L, 5L, 6L);

        list.removeAll(List.of(1L, 3L));
        assertThat(page(next).items()).containsExactly(4L, 5L, 6L);
    }

    @Test
    void aPageBackWithTooFewEntriesIsTheFirst() {
        PageCursor prev = page(page(PageCursor.FIRST).next()).prev();
        list.remove(1L);

        CursorPage<Long> page = page(prev);

        assertThat(page.items()).containsExactly(2L, 3L, 4L);
        assertThat(page.prev()).isNull();
    }

    @Test
    void aPageWithNothingLeftLeadsToTheEndOfTheList() {
        PageCursor next = page(page(PageCursor.FIRST).next()).next();
        list.removeAll(List.of(7L, 8L));

        CursorPage<Long> page = page(next);

        assertThat(page.items()).isEmpty();
        assertThat(page(page.prev()).items()).containsExactly(4L, 5L, 6L);
    }

    @Test
    void anEmptyListHasOnePage() {
        list.clear();

        for (PageCursor end : List.of(PageCursor.FIRST, PageCursor.LAST)) {
            CursorPage<Long> page = page(end);
            assertThat(page.items()).isEmpty();
            assertThat(page.prev()).isNull();
            assertThat(page.next()).isNull();
        }
    }

    private CursorPage<Long> page(@Nullable PageCursor from) {
        if (from == null) {
            throw new AssertionError("There is no such page");
        }
        return CursorPage.read(new PageRequest(from, LIMIT, true, Sort.by("id")), list::size, this::read);
    }

    @Test
    void theEntriesAreCountedOnlyForWhoAsksOrToFindTheLastPage() {
        AtomicInteger counts = new AtomicInteger();
        LongSupplier count = () -> {
            counts.incrementAndGet();
            return list.size();
        };
        PageRequest first = new PageRequest(PageCursor.FIRST, LIMIT, false, Sort.by("id"));
        PageRequest last = new PageRequest(PageCursor.LAST, LIMIT, false, Sort.by("id"));

        assertThat(CursorPage.read(first, count, this::read).total()).isNull();
        assertThat(counts).hasValue(0);
        CursorPage<Long> end = CursorPage.read(last, count, this::read);
        assertThat(counts).hasValue(1);
        assertThat(end.items()).containsExactly(7L, 8L);
        assertThat(end.total()).isNull();
    }

    /** Reads as Spring Data does. */
    private Window<Long> read(KeysetScrollPosition from, int limit) {
        boolean backward = from.scrollsBackward();
        Long key = (Long) from.getKeys().get("id");
        List<Long> found = (backward ? list.reversed() : list).stream()
            .filter(id -> key == null || (backward ? id < key : id > key))
            .toList();
        List<Long> read = found.stream().limit(limit).toList();
        List<Long> shown = backward ? read.reversed() : read;
        return Window.from(
            shown,
            index -> ScrollPosition.of(Map.of("id", shown.get(index)), from.getDirection()),
            found.size() > limit
        );
    }
}
