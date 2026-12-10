package titanstore;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class WriteAheadLog implements AutoCloseable {

    private final FileChannel channel;

    public WriteAheadLog(Path filePath) throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        this.channel = FileChannel.open(
                filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.READ,
                StandardOpenOption.WRITE
        );
    }

    public synchronized void append(LogEntry entry) throws IOException {
        ByteBuffer buffer = entry.toBytes();
        channel.position(channel.size());

        while (buffer.hasRemaining()) {
            channel.write(buffer);
        }
          channel.force(true);
    }

    public synchronized List<LogEntry> recover() throws IOException {
        List<LogEntry> entries = new ArrayList<>();
        long fileSize = channel.size();
        long pos = 0;

        while (pos < fileSize) {

            ByteBuffer headerBuf = ByteBuffer.allocate(9);
            if (!readFully(headerBuf, pos)) {
                System.out.println("[WAL] Incomplete tail record mila, recovery yahin rok rahe hain.");
                break;
            }
            headerBuf.flip();

            int storedCrc = headerBuf.getInt();
            byte type = headerBuf.get();
            int keyLen = headerBuf.getInt();

            if (keyLen < 0 || keyLen > 10_000_000) {
                System.out.println("[WAL] Corrupt key length detect hui, stopping recovery.");
                break;
            }

            ByteBuffer keyAndValLenBuf = ByteBuffer.allocate(keyLen + 4);
            if (!readFully(keyAndValLenBuf, pos + 9)) {
                System.out.println("[WAL] Truncated key at offset " + pos);
                break;
            }
            keyAndValLenBuf.flip();

            byte[] keyBytes = new byte[keyLen];
            keyAndValLenBuf.get(keyBytes);
            int valLen = keyAndValLenBuf.getInt();

            if (valLen < 0 || valLen > 50_000_000) {
                System.out.println("[WAL] Corrupt value length detect hui, stopping recovery.");
                break;
            }

            ByteBuffer valBuf = ByteBuffer.allocate(valLen);
            if (!readFully(valBuf, pos + 9 + keyLen + 4)) {
                System.out.println("[WAL] Truncated value at offset " + pos);
                break;
            }
            valBuf.flip();

            byte[] valBytes = new byte[valLen];
            valBuf.get(valBytes);

            int payloadLen = 1 + 4 + keyLen + 4 + valLen;
            ByteBuffer payloadBuf = ByteBuffer.allocate(payloadLen);
            payloadBuf.put(type);
            payloadBuf.putInt(keyLen);
            payloadBuf.put(keyBytes);
            payloadBuf.putInt(valLen);
            payloadBuf.put(valBytes);

            int computedCrc = LogEntry.computeCrc(payloadBuf.array(), 0, payloadLen);
            if (computedCrc != storedCrc) {
                System.out.println("[WAL] CRC mismatch at offset " + pos + " (Corrupt tail ignored).");
                break;
            }

            String key = new String(keyBytes, StandardCharsets.UTF_8);
            String value = new String(valBytes, StandardCharsets.UTF_8);
            entries.add(new LogEntry(type, key, value));

            pos += 4 + payloadLen;
        }
        if (pos < fileSize) {
            channel.truncate(pos);
        }

        return entries;
    }

    private boolean readFully(ByteBuffer dst, long startPosition) throws IOException {
        long currentPos = startPosition;
        while (dst.hasRemaining()) {
            int bytesRead = channel.read(dst, currentPos);
            if (bytesRead == -1) {
                return false;
            }
            currentPos += bytesRead;
        }
        return true;
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}