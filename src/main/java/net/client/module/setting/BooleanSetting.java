package net.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, Boolean.valueOf(defaultValue));
    }

    public boolean isEnabled() {
        return this.value.booleanValue();
    }

    public void toggle() {
        this.value = Boolean.valueOf(!this.value.booleanValue());
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
            this.value = Boolean.valueOf(element.getAsBoolean());
        }
    }
}
