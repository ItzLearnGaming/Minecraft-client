package net.client.module.impl.visuals;

import net.client.module.Category;
import net.client.module.Module;
import net.client.module.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

/**
 * Reduces or completely removes the camera tilt/shake when taking damage.
 * Leaves the death camera rotation intact.
 */
public class NoHurtCamModule extends Module {

    private final NumberSetting intensity = addSetting(
            new NumberSetting("Intensity", "Hurt camera shake multiplier (0 = off, 1 = vanilla)", 0.0D, 0.0D, 1.0D, 0.05D));

    public NoHurtCamModule() {
        super("NoHurtCam", "Removes or reduces camera shake when taking damage",
                Category.VISUALS, Keyboard.KEY_NONE, true);
    }

    public float getIntensity() {
        return this.intensity.getFloat();
    }
}
