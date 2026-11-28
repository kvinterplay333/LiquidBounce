package net.liquidbounce.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;

public class LiquidConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "liquidbounce.json");
    private static LiquidConfig instance = new LiquidConfig();

    public boolean firstLaunchCompleted = false;
    public int menuKeyCode = GLFW.GLFW_KEY_RIGHT_SHIFT;

    public boolean watermarkEnabled = true;
    public boolean showServer = true;
    public boolean showFps = true;
    public boolean showTps = true;
    public boolean showCps = true;
    public boolean showPing = true;
    public boolean showSpeed = true;
    public int watermarkX = 10;
    public int watermarkY = 10;

    public boolean targetHudEnabled = true;
    public int targetHudX = 320;
    public int targetHudY = 220;

    public boolean boardEnabled = true;
    public int boardOffsetX = 0;
    public int boardOffsetY = 0;

    public boolean virtualKeyboardEnabled = false;
    public int vkX = 10;
    public int vkY = 120;

    public boolean handEnabled = true;
    public float handX = 0.0f;
    public float handY = 0.0f;
    public float handZ = 0.0f;
    public float handScale = 1.0f;

    public boolean betterNearEnabled = false;
    public float betterNearRange = 24.0f;

    public boolean customPlayerModelEnabled = false;
    public String customModelPath = "";
    public String customSkinPath = "";
    public String customCritSoundPath = "";

    public boolean particles3DEnabled = false;
    public int particleCount = 15;
    public String particleFallMode = "FLOAT";
    public String particleModelPath = "";

    public boolean fastUseEnabled = false;
    public int fastUseTicks = 4;
    public boolean fastBreakEnabled = false;
    public int fastBreakTicks = 5;
    public boolean noSignGuiEnabled = false;

    public boolean rpSpooferEnabled = false;
    public boolean asyncRpLoadWithoutMojang = true;

    public Map<Integer, String> macros = new HashMap<>();

    public static LiquidConfig get() {
        return instance;
    }

    public static void load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                LiquidConfig loaded = GSON.fromJson(reader, LiquidConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(instance, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
