package persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryRepository<T> {
    private final Map<Integer, T> entries = new LinkedHashMap<>();

    public void add(int id, T item) {
        if (id <= 0 || item == null) {
            throw new IllegalArgumentException("Repository item needs a positive ID and a value");
        }
        if (entries.containsKey(id)) {
            throw new IllegalArgumentException("ID already exists");
        }
        entries.put(id, item);
    }

    public T get(int id) {
        T item = entries.get(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + id);
        }
        return item;
    }

    public List<T> all() { return new ArrayList<>(entries.values()); }
}
