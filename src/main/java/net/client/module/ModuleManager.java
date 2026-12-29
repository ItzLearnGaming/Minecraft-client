package net.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.client.module.impl.hud.CpsHudModule;
import net.client.module.impl.hud.FpsHudModule;
import net.client.module.impl.hud.KeystrokesHudModule;
import net.client.module.impl.movement.ToggleSprintModule;
import net.client.module.impl.visuals.FullbrightModule;
import net.client.module.impl.visuals.NoHurtCamModule;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Central registry for all client modules and HUD overlays.
 * Uses flat indexed arrays/lists for fast zero-allocation iteration in hot paths.
 */
public final class ModuleManager {

    private final List<Module> modules = new ArrayList<Module>();
    private final List<Module> modulesView = Collections.unmodifiableList(this.modules);
    private final List<HUDModule> hudModules = new ArrayList<HUDModule>();
    private final List<HUDModule> hudModulesView = Collections.unmodifiableList(this.hudModules);
    private final Map<Class<? extends Module>, Module> byClass = new IdentityHashMap<Class<? extends Module>, Module>();

    private Module[] moduleArray = new Module[0];
    private HUDModule[] hudArray = new HUDModule[0];

    public void init() {
        register(new ToggleSprintModule());
        register(new FpsHudModule());
        register(new CpsHudModule());
        register(new KeystrokesHudModule());
        register(new FullbrightModule());
        register(new NoHurtCamModule());

        this.moduleArray = this.modules.toArray(new Module[this.modules.size()]);
        this.hudArray = this.hudModules.toArray(new HUDModule[this.hudModules.size()]);
    }

    private void register(Module module) {
        this.modules.add(module);
        this.byClass.put(module.getClass(), module);
        if (module instanceof HUDModule) {
            this.hudModules.add((HUDModule) module);
        }
    }

    public void syncInitialStates() {
        for (int i = 0; i < this.moduleArray.length; i++) {
            this.moduleArray[i].syncInitialState();
        }
    }

    public List<Module> getModules() {
        return this.modulesView;
    }

    public List<HUDModule> getHudModules() {
        return this.hudModulesView;
    }

    public List<Module> getModulesByCategory(Category category) {
        List<Module> result = new ArrayList<Module>();
        for (int i = 0; i < this.moduleArray.length; i++) {
            if (this.moduleArray[i].getCategory() == category) {
                result.add(this.moduleArray[i]);
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        return (T) this.byClass.get(clazz);
    }

    public Module getModuleByName(String name) {
        for (int i = 0; i < this.moduleArray.length; i++) {
            if (this.moduleArray[i].getName().equalsIgnoreCase(name)) {
                return this.moduleArray[i];
            }
        }
        return null;
    }

    public void onKeyPress(int keyCode) {
        if (keyCode == 0) {
            return;
        }
        for (int i = 0; i < this.moduleArray.length; i++) {
            Module module = this.moduleArray[i];
            if (module.getKeyCode() == keyCode) {
                module.toggle();
            }
        }
    }

    public void renderHud(ScaledResolution scaledResolution, float partialTicks) {
        int sw = scaledResolution.getScaledWidth();
        int sh = scaledResolution.getScaledHeight();
        for (int i = 0; i < this.hudArray.length; i++) {
            HUDModule hud = this.hudArray[i];
            if (hud.isToggled()) {
                hud.clampToScreen(sw, sh);
                hud.render(scaledResolution, partialTicks);
            }
        }
    }
}
