package net.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting<String> {

    private final String[] modes;
    private int index;

    public ModeSetting(String name, String description, String defaultMode, String... modes) {
        super(name, description, defaultMode);
        this.modes = modes;
        this.index = findIndex(defaultMode);
        if (this.index < 0 && modes.length > 0) {
            this.index = 0;
            this.value = modes[0];
        }
    }

    public String[] getModes() {
        return this.modes;
    }

    public int getIndex() {
        return this.index;
    }

    public void cycleForward() {
        if (this.modes.length == 0) {
            return;
        }
        this.index = (this.index + 1) % this.modes.length;
        this.value = this.modes[this.index];
    }

    public void cycleBackward() {
        if (this.modes.length == 0) {
            return;
        }
        this.index = (this.index - 1 + this.modes.length) % this.modes.length;
        this.value = this.modes[this.index];
    }

    public boolean is(String mode) {
        return this.value != null && this.value.equalsIgnoreCase(mode);
    }

    @Override
    public void setValue(String value) {
        int found = findIndex(value);
        if (found >= 0) {
            this.index = found;
            this.value = this.modes[found];
        }
    }

    private int findIndex(String mode) {
        if (mode == null) {
            return -1;
        }
        for (int i = 0; i < this.modes.length; i++) {
            if (this.modes[i].equalsIgnoreCase(mode)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            setValue(element.getAsString());
        }
    }
}
