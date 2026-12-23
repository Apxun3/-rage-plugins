package ru.rage.menu.model;

public class MenuAction {

    private final Type type;
    private final String value;

    public MenuAction(Type type, String value) {
        this.type = type;
        this.value = value;
    }

    public Type getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public enum Type {
        COMMAND, CONSOLE, MESSAGE, OPEN_MENU, CLOSE, SOUND
    }
}
