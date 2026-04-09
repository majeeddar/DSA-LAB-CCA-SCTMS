package datastructures;


public class CustomHashMap<K, V> {
    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private Entry<K, V>[] table;
    private int size;
    private int capacity;

    private static class Entry<K, V> {
        K key;
        V value;
        boolean isDeleted;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
            this.isDeleted = false;
        }
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        this.capacity = DEFAULT_CAPACITY;
        this.size = 0;
        this.table = new Entry[capacity];
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity) {
        this.capacity = initialCapacity;
        this.size = 0;
        this.table = new Entry[capacity];
    }

    
    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        if ((double) size / capacity >= LOAD_FACTOR) {
            resize();
        }

        int index = findIndex(key);
        if (table[index] != null && !table[index].isDeleted && table[index].key.equals(key)) {
            
            table[index].value = value;
        } else {
            
            table[index] = new Entry<>(key, value);
            size++;
        }
    }

    
    public V get(K key) {
        if (key == null) {
            return null;
        }

        int hash = hash(key);
        int index = hash % capacity;
        int probeCount = 0;

        while (probeCount < capacity) {
            if (table[index] == null) {
                return null;
            }
            if (!table[index].isDeleted && table[index].key.equals(key)) {
                return table[index].value;
            }
            index = (index + 1) % capacity;
            probeCount++;
        }
        return null;
    }

    
    public V remove(K key) {
        if (key == null) {
            return null;
        }

        int hash = hash(key);
        int index = hash % capacity;
        int probeCount = 0;

        while (probeCount < capacity) {
            if (table[index] == null) {
                return null;
            }
            if (!table[index].isDeleted && table[index].key.equals(key)) {
                V value = table[index].value;
                table[index].isDeleted = true;
                size--;
                return value;
            }
            index = (index + 1) % capacity;
            probeCount++;
        }
        return null;
    }

    
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    
    public int size() {
        return size;
    }

    
    public boolean isEmpty() {
        return size == 0;
    }

    
    public void clear() {
        for (int i = 0; i < capacity; i++) {
            table[i] = null;
        }
        size = 0;
    }

    /**
     * Get all keys
     */
    public LinkedList<K> keys() {
        LinkedList<K> keys = new LinkedList<>();
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null && !table[i].isDeleted) {
                keys.add(table[i].key);
            }
        }
        return keys;
    }

    
    public LinkedList<V> values() {
        LinkedList<V> values = new LinkedList<>();
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null && !table[i].isDeleted) {
                values.add(table[i].value);
            }
        }
        return values;
    }

    
    private int findIndex(K key) {
        int hash = hash(key);
        int index = hash % capacity;
        int probeCount = 0;

        while (probeCount < capacity) {
            if (table[index] == null || table[index].isDeleted) {
                return index;
            }
            if (table[index].key.equals(key)) {
                return index;
            }
            index = (index + 1) % capacity;
            probeCount++;
        }
        return index;
    }

    
    private int hash(K key) {
        return Math.abs(key.hashCode());
    }

    
    @SuppressWarnings("unchecked")
    private void resize() {
        int oldCapacity = capacity;
        capacity *= 2;
        Entry<K, V>[] oldTable = table;
        table = new Entry[capacity];
        size = 0;

        for (int i = 0; i < oldCapacity; i++) {
            if (oldTable[i] != null && !oldTable[i].isDeleted) {
                put(oldTable[i].key, oldTable[i].value);
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null && !table[i].isDeleted) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(table[i].key).append("=").append(table[i].value);
                first = false;
            }
        }
        sb.append("}");
        return sb.toString();
    }
}
