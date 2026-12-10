package titanstore;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

public record LogEntry(byte type, String key, String value) {

    public static final byte TYPE_PUT = 1;
    public static final byte TYPE_DELETE = 2;

    public static LogEntry put(String key, String value) {
        return new LogEntry(TYPE_PUT, key, value);
    }

    public static LogEntry delete(String key) {
        return new LogEntry(TYPE_DELETE, key, "");
    }

    public ByteBuffer toBytes() {
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        byte[] valBytes = (value == null) ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);

        int totalSize = 4 + 1 + 4 + keyBytes.length + 4 + valBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalSize);

        buffer.position(4);
        buffer.put(type);
        buffer.putInt(keyBytes.length);
        buffer.put(keyBytes);
        buffer.putInt(valBytes.length);
        buffer.put(valBytes);

        int crc = computeCrc(buffer.array(), 4, totalSize - 4);
        buffer.putInt(0, crc);

        buffer.flip();
        return buffer;
    }

    public static int computeCrc(byte[] data, int offset, int length) {
        CRC32 crc = new CRC32();
        crc.update(data, offset, length);
        return (int) crc.getValue();
    }
}