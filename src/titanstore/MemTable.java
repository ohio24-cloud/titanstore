package titanstore;

import java.util.TreeMap;

public class MemTable {
    public static final String TOMBSTONE = "__TOMBSTONE__";
    private final TreeMap<String, String> data = new TreeMap<>();

    public void put(String key, String value) {
        data.put(key, value);
    }

    public void delete(String key) {
        data.put(key, TOMBSTONE);
    }

    public String get(String key) {
        String value = data.get(key);
        if (TOMBSTONE.equals(value)) {
            return null;
        }
        return value;
    }

    public int size() {
        return data.size();
    }

}