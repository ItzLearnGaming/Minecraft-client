package net.client.module.impl.movement;

import net.client.Client;
import net.client.event.EventListener;
import net.client.event.impl.KeyInputEvent;
import net.client.event.impl.TickEvent;
import net.client.module.Category;
import net.client.module.Module;
import net.client.module.setting.BooleanSetting;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * Smooth ToggleSprint and ToggleSneak module.
 * Uses KeyInputEvent (only fired when no GUI screen is open) so typing in chat
 * or menus never accidentally flips sprint or sneak states.
 */
public class ToggleSprintModule extends Module {

    private final BooleanSetting toggleSprint = addSetting(
            new BooleanSetting("Toggle Sprint", "Toggle sprint instead of holding the sprint key", true));
    private final BooleanSetting toggleSneak = addSetting(
            new BooleanSetting("Toggle Sneak", "Toggle sneak instead of holding the sneak key", false));
    private final BooleanSetting keepSprintOnDisable = addSetting(
            new BooleanSetting("Reset On Disable", "Clear toggled sprint/sneak state when module is disabled", true));

    private boolean sprintToggled = true;
    private boolean sneakToggled;

    private final EventListener<KeyInputEvent> keyListener = new EventListener<KeyInputEvent>() {
        @Override
        public void onEvent(KeyInputEvent event) {
            if (mc.thePlayer == null || mc.currentScreen != null) {
                return;
            }
            int key = event.getKeyCode();
            if (toggleSprint.isEnabled() && key == mc.gameSettings.keyBindSprint.getKeyCode()) {
                sprintToggled = !sprintToggled;
                if (!sprintToggled) {
                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
                }
            }
            if (toggleSneak.isEnabled() && key == mc.gameSettings.keyBindSneak.getKeyCode()) {
                sneakToggled = !sneakToggled;
            }
        }
    };

    private final EventListener<TickEvent> tickListener = new EventListener<TickEvent>() {
        @Override
        public void onEvent(TickEvent event) {
            if (event.getPhase() != TickEvent.Phase.PRE || mc.thePlayer == null) {
                return;
            }
            // Don't force sprint while in a GUI screen (e.g. typing or inventory)
            if (mc.currentScreen != null) {
                if (toggleSprint.isEnabled()) {
                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
                }
                return;
            }

            if (toggleSprint.isEnabled()) {
                int sprintKey = mc.gameSettings.keyBindSprint.getKeyCode();
                KeyBinding.setKeyBindState(sprintKey, sprintToggled);
                if (sprintToggled && mc.thePlayer.moveForward > 0.0F
                        && !mc.thePlayer.isSneaking()
                        && !mc.thePlayer.isCollidedHorizontally
                        && !mc.thePlayer.isUsingItem()
                        && (mc.thePlayer.getFoodStats().getFoodLevel() > 6 || mc.thePlayer.capabilities.allowFlying)) {
                    mc.thePlayer.setSprinting(true);
                }
            }
        }
    };

    public ToggleSprintModule() {
        super("ToggleSprint", "Smoothly toggle sprint and sneak without holding keys",
                Category.MOVEMENT, Keyboard.KEY_NONE, true);
    }

    @Override
    public void onEnable() {
        Client.getInstance().getEventBus().subscribe(KeyInputEvent.class, this.keyListener);
        Client.getInstance().getEventBus().subscribe(TickEvent.class, this.tickListener);
    }

    @Override
    public void onDisable() {
        Client.getInstance().getEventBus().unsubscribe(KeyInputEvent.class, this.keyListener);
        Client.getInstance().getEventBus().unsubscribe(TickEvent.class, this.tickListener);
        if (this.keepSprintOnDisable.isEnabled()) {
            this.sprintToggled = false;
            this.sneakToggled = false;
            if (mc.gameSettings != null) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
            }
        }
    }

    public boolean isSprintToggled() {
        return this.toggleSprint.isEnabled() && this.sprintToggled;
    }

    public boolean isSneakActive() {
        return this.toggleSneak.isEnabled() && this.sneakToggled && mc.currentScreen == null;
    }
}
