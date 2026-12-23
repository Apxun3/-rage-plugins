package ru.rage.menu.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class MenuConfig {

    private final String id;
    private final String title;
    private final int size;
    private final Map<Integer, MenuItem> items = new LinkedHashMap<>();

    public MenuConfig(String id, String title, int size) {
        this.id = id;
        this.title = title;
        this.size = size;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public Map<Integer, MenuItem> getItems() {
        return items;
    }

    public void putItem(int slot, MenuItem item) {
        items.put(slot, item);
    }
}
