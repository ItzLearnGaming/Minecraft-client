package net.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double increment;

    public NumberSetting(String name, String description, double defaultValue, double min, double max, double increment) {
        super(name, description, Double.valueOf(clampAndSnap(defaultValue, min, max, increment)));
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public double getIncrement() {
        return this.increment;
    }

    public double getDouble() {
        return this.value.doubleValue();
    }

    public float getFloat() {
        return this.value.floatValue();
    }

    public int getInt() {
        return (int) Math.round(this.value.doubleValue());
    }

    @Override
    public void setValue(Double value) {
        if (value != null) {
            this.value = Double.valueOf(clampAndSnap(value.doubleValue(), this.min, this.max, this.increment));
        }
    }

    public void setNormalized(double progress) {
        if (progress < 0.0D) {
            progress = 0.0D;
        } else if (progress > 1.0D) {
            progress = 1.0D;
        }
        setValue(Double.valueOf(this.min + (this.max - this.min) * progress));
    }

    public double getNormalized() {
        if (this.max <= this.min) {
            return 0.0D;
        }
        return (this.value.doubleValue() - this.min) / (this.max - this.min);
    }

    public String getDisplayValue() {
        if (this.increment >= 1.0D) {
            return String.valueOf(getInt());
        }
        return String.format("%.2f", this.value);
    }

    private static double clampAndSnap(double value, double min, double max, double increment) {
        if (value < min) {
            value = min;
        } else if (value > max) {
            value = max;
        }
        if (increment > 0.0D) {
            double steps = Math.round((value - min) / increment);
            value = min + steps * increment;
            // Avoid trailing IEEE-754 drift
            value = Math.round(value * 10000.0D) / 10000.0D;
            if (value < min) {
                value = min;
            } else if (value > max) {
                value = max;
            }
        }
        return value;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            setValue(Double.valueOf(element.getAsDouble()));
        }
    }
}
