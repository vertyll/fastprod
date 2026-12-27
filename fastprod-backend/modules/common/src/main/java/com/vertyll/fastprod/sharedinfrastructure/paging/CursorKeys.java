package com.vertyll.fastprod.sharedinfrastructure.paging;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/** Writes a cursor as bytes, each value with its type, and reads it back. */
final class CursorKeys {

    private static final char TEXT = 'T';
    private static final char NUMBER = 'N';
    private static final char DATE_TIME = 'D';

    private CursorKeys() {
    }

    static byte[] write(PageCursor cursor) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeBoolean(cursor.backward());
            out.writeByte(cursor.keys().size());
            for (Map.Entry<String, Object> key : cursor.keys().entrySet()) {
                out.writeUTF(key.getKey());
                out.writeChar(typeOf(key.getValue()));
                out.writeUTF(key.getValue().toString());
            }
        }
        return bytes.toByteArray();
    }

    static PageCursor read(byte[] bytes) throws IOException {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes))) {
            boolean backward = in.readBoolean();
            int count = in.readByte();
            Map<String, Object> keys = HashMap.newHashMap(count);
            for (int i = 0; i < count; i++) {
                String name = in.readUTF();
                keys.put(name, parse(in.readChar(), in.readUTF()));
            }
            return new PageCursor(backward, keys);
        }
    }

    private static char typeOf(Object value) {
        return switch (value) {
            case String _ -> TEXT;
            case Long _ -> NUMBER;
            case LocalDateTime _ -> DATE_TIME;
            default -> throw new IllegalArgumentException("A list cannot be sorted by " + value.getClass());
        };
    }

    private static Object parse(char type, String text) {
        return switch (type) {
            case TEXT -> text;
            case NUMBER -> Long.valueOf(text);
            case DATE_TIME -> LocalDateTime.parse(text);
            default -> throw new IllegalArgumentException("Not a type of a value: " + type);
        };
    }
}
