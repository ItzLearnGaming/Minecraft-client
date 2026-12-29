package net.client;

import net.client.config.ConfigManager;
import net.client.event.EventBus;
import net.client.event.EventListener;
import net.client.event.impl.KeyInputEvent;
import net.client.event.impl.MouseInputEvent;
import net.client.event.impl.PacketEvent;
import net.client.event.impl.Render2DEvent;
import net.client.event.impl.TickEvent;
import net.client.module.ModuleManager;
import net.client.module.impl.movement.ToggleSprintModule;
import net.client.module.impl.visuals.FullbrightModule;
import net.client.module.impl.visuals.NoHurtCamModule;
import net.client.ui.clickgui.GuiClickGUI;
import net.client.ui.hud.GuiHudEditor;
import net.client.util.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.network.Packet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

/**
 * Singleton entry point for PvPClient.
 * Initialized during {@code Minecraft.startGame()} and torn down in {@code Minecraft.shutdownMinecraftApplet()}.
 */
public final class Client {

    public static final String NAME = "PvPClient";
    public static final String VERSION = "1.0.0";
    public static final String MC_VERSION = "1.8.9";
    public static final int CLICK_GUI_KEY = Keyboard.KEY_RSHIFT;

    private static final Logger LOGGER = LogManager.getLogger(NAME);
    private static final Client INSTANCE = new Client();

    private final EventBus eventBus = new EventBus();
    private final ModuleManager moduleManager = new ModuleManager();
    private final CpsTracker cpsTracker = new CpsTracker();

    private ConfigManager configManager;
    private FullbrightModule fullbrightModule;
    private NoHurtCamModule noHurtCamModule;
    private ToggleSprintModule toggleSprintModule;
    private GuiClickGUI clickGui;

    private boolean initialized;

    private final EventListener<KeyInputEvent> keyListener = new EventListener<KeyInputEvent>() {
        @Override
        public void onEvent(KeyInputEvent event) {
            int keyCode = event.getKeyCode();
            if (keyCode == CLICK_GUI_KEY) {
                Minecraft mc = Minecraft.getMinecraft();
                if (mc.currentScreen == null) {
                    mc.displayGuiScreen(getClickGui());
                }
                return;
            }
            moduleManager.onKeyPress(keyCode);
        }
    };

    private final EventListener<MouseInputEvent> mouseListener = new EventListener<MouseInputEvent>() {
        @Override
        public void onEvent(MouseInputEvent event) {
            cpsTracker.recordClick(event.getButton());
        }
    };

    private final EventListener<Render2DEvent> hudRenderListener = new EventListener<Render2DEvent>() {
        @Override
        public void onEvent(Render2DEvent event) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.gameSettings.showDebugInfo) {
                return;
            }
            if (mc.currentScreen instanceof GuiHudEditor) {
                return;
            }
            moduleManager.renderHud(event.getScaledResolution(), event.getPartialTicks());
        }
    };

    private Client() {
    }

    public static Client getInstance() {
        return INSTANCE;
    }

    public void init() {
        if (this.initialized) {
            return;
        }
        this.initialized = true;
        LOGGER.info("Initializing {} v{} for Minecraft {}", NAME, VERSION, MC_VERSION);

        try {
            Display.setTitle(NAME + " " + VERSION + " - Minecraft " + MC_VERSION);
        } catch (Throwable ignored) {
        }

        this.moduleManager.init();
        this.fullbrightModule = this.moduleManager.getModule(FullbrightModule.class);
        this.noHurtCamModule = this.moduleManager.getModule(NoHurtCamModule.class);
        this.toggleSprintModule = this.moduleManager.getModule(ToggleSprintModule.class);

        this.configManager = new ConfigManager(NAME);
        this.configManager.load(this.moduleManager);
        this.moduleManager.syncInitialStates();

        this.eventBus.subscribe(KeyInputEvent.class, this.keyListener);
        this.eventBus.subscribe(MouseInputEvent.class, this.mouseListener);
        this.eventBus.subscribe(Render2DEvent.class, this.hudRenderListener);

        LOGGER.info("{} initialized with {} modules", NAME, Integer.valueOf(this.moduleManager.getModules().size()));
    }

    public void shutdown() {
        if (!this.initialized) {
            return;
        }
        LOGGER.info("Shutting down {}...", NAME);
        if (this.configManager != null) {
            this.configManager.save(this.moduleManager);
        }
        this.eventBus.clear();
        this.initialized = false;
    }

    public void saveConfig() {
        if (this.configManager != null) {
            this.configManager.save(this.moduleManager);
        }
    }

    public void onTick(TickEvent.Phase phase) {
        if (!this.initialized) {
            return;
        }
        this.eventBus.post(TickEvent.INSTANCE.set(phase));
    }

    public void onRender2D(ScaledResolution scaledResolution, float partialTicks) {
        if (!this.initialized) {
            return;
        }
        this.eventBus.post(Render2DEvent.INSTANCE.set(scaledResolution, partialTicks));
    }

    public void onKeyInput(int keyCode) {
        if (!this.initialized) {
            return;
        }
        this.eventBus.post(KeyInputEvent.INSTANCE.set(keyCode));
    }

    public void onMouseInput(int button) {
        if (!this.initialized) {
            return;
        }
        this.eventBus.post(MouseInputEvent.INSTANCE.set(button));
    }

    public PacketEvent onPacket(Packet<?> packet, PacketEvent.Direction direction) {
        if (!this.initialized || packet == null) {
            return null;
        }
        return this.eventBus.post(new PacketEvent(packet, direction));
    }

    /**
     * Used directly from {@code EntityRenderer.updateLightmap(float)} for flicker-free fullbright
     * without mutating the user's saved options.txt gamma value.
     */
    public float getEffectiveGamma(float vanillaGamma) {
        if (this.fullbrightModule != null && this.fullbrightModule.isToggled()) {
            return this.fullbrightModule.getTargetGamma();
        }
        return vanillaGamma;
    }

    /**
     * Used directly from {@code EntityRenderer.hurtCameraEffect(float)}.
     * Returns 1.0F for vanilla shake or the configured multiplier when NoHurtCam is enabled.
     */
    public float getHurtCamScale() {
        if (this.noHurtCamModule != null && this.noHurtCamModule.isToggled()) {
            return this.noHurtCamModule.getIntensity();
        }
        return 1.0F;
    }

    public boolean shouldForceSneak() {
        return this.toggleSprintModule != null
                && this.toggleSprintModule.isToggled()
                && this.toggleSprintModule.isSneakActive();
    }

    public EventBus getEventBus() {
        return this.eventBus;
    }

    public ModuleManager getModuleManager() {
        return this.moduleManager;
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public CpsTracker getCpsTracker() {
        return this.cpsTracker;
    }

    public GuiClickGUI getClickGui() {
        if (this.clickGui == null) {
            this.clickGui = new GuiClickGUI();
        }
        return this.clickGui;
    }
}
