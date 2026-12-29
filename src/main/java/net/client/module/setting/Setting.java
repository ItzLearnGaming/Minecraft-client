package net.client.module.setting;

import com.google.gson.JsonElement;

/**
 * Base class for configurable module settings.
 */
public abstract class Setting<T> {

    private final String name;
    private final String description;
    protected T value;
    private final T defaultValue;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public T getValue() {
        return this.value;
    }

    public T getDefaultValue() {
        return this.defaultValue;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public void reset() {
        this.value = this.defaultValue;
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement element);
}
