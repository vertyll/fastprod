package com.vertyll.fastprod.sharedinfrastructure.paging;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.LongSupplier;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.Window;

/**
 * A page of a list.
 *
 * @param total
 *     how many entries the whole list has, or {@code null} when the request does not ask for it
 * @param self
 *     where this page starts
 * @param prev
 *     where the page before it starts, or {@code null} when this is the first
 * @param next
 *     where the page after it starts, or {@code null} when this is the last
 */
public record CursorPage<T>(
    List<T> items,
    @Nullable Long total,
    PageCursor self,
    @Nullable PageCursor prev,
    @Nullable PageCursor next
) {

    public CursorPage {
        items = List.copyOf(items);
    }

    /** Reads the entries from a place in the list, so many at the most. */
    @FunctionalInterface
    public interface Reader<T> {
        Window<T> read(KeysetScrollPosition from, int limit);
    }

    /** Reads a page of a list whose entries {@code count} counts, which it does only when it has to. */
    public static <T> CursorPage<T> read(PageRequest request, LongSupplier count, Reader<T> reader) {
        PageCursor from = request.from();
        if (from.equals(PageCursor.LAST)) {
            // As many as remain after the pages before it, so that the number of pages is right.
            long all = count.getAsLong();
            int remainder = Math.toIntExact(all % request.limit());
            Window<T> read = reader.read(from.position(), remainder == 0 ? request.limit() : remainder);
            return new CursorPage<>(read.getContent(), request.counted() ? all : null, from, previous(read), null);
        }
        Long total = request.counted() ? count.getAsLong() : null;
        return read(request, total, reader);
    }

    private static <T> CursorPage<T> read(PageRequest request, @Nullable Long total, Reader<T> reader) {
        PageCursor from = request.from();
        Window<T> read = reader.read(from.position(), request.limit());
        if (from.backward()) {
            // Fewer than fit are left before the entry, so the page is filled from the start of the list.
            return read.size() < request.limit() ? read(first(request), total, reader)
                    : new CursorPage<>(read.getContent(), total, from, previous(read), following(read));
        }
        PageCursor next = read.hasNext() ? following(read) : null;
        if (from.equals(PageCursor.FIRST)) {
            return new CursorPage<>(read.getContent(), total, from, null, next);
        }
        // All the entries after that place may be gone by now; the page before is then the last there is.
        PageCursor prev = read.isEmpty() ? PageCursor.LAST : PageCursor.before(keys(read, 0));
        return new CursorPage<>(read.getContent(), total, from, prev, next);
    }

    public <R> CursorPage<R> map(Function<? super T, ? extends R> view) {
        return new CursorPage<>(items.stream().<R>map(view).toList(), total, self, prev, next);
    }

    private static PageRequest first(PageRequest request) {
        return new PageRequest(PageCursor.FIRST, request.limit(), request.counted(), request.sort());
    }

    private static @Nullable PageCursor previous(Window<?> read) {
        return read.hasNext() ? PageCursor.before(keys(read, 0)) : null;
    }

    private static PageCursor following(Window<?> read) {
        return PageCursor.after(keys(read, read.size() - 1));
    }

    private static Map<String, Object> keys(Window<?> read, int index) {
        return ((KeysetScrollPosition) read.positionAt(index)).getKeys();
    }
}
