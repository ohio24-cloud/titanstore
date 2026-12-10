package titanstore;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class TitanStore implements AutoCloseable {

    private final MemTable memTable = new MemTable();
    private final WriteAheadLog wal;

    public TitanStore() throws IOException {
        this(Path.of("data", "wal.log"));
    }

    public TitanStore(Path walPath) throws IOException {
        this.wal = new WriteAheadLog(walPath);
        recoverFromWal();
    }

    private void recoverFromWal() throws IOException {
        List<LogEntry> entries = wal.recover();
        for (LogEntry entry : entries) {
            if (entry.type() == LogEntry.TYPE_PUT) {
                memTable.put(entry.key(), entry.value());
            } else if (entry.type() == LogEntry.TYPE_DELETE) {
                memTable.delete(entry.key());
            }
        }
        System.out.println("[TitanStore] Recovered " + entries.size() + " WAL entries into MemTable.");
    }

    public void put(String key, String value) throws IOException {
        validateKey(key);
        if (value == null) {
            throw new IllegalArgumentException("value shouldn't be null");
        }
        wal.append(LogEntry.put(key, value));
        memTable.put(key, value);
    }

    public String get(String key) {
        validateKey(key);
        return memTable.get(key);
    }

    public void delete(String key) throws IOException {
        validateKey(key);
        wal.append(LogEntry.delete(key));
        memTable.delete(key);
    }

    private void validateKey(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("key shouldn't be empty");
        }
    }

    @Override
    public void close() throws IOException {
        wal.close();
    }
}