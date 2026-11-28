package net.liquidbounce.client.gui;

import net.liquidbounce.client.LiquidBounceClient;
import net.liquidbounce.client.config.LiquidConfig;
import net.liquidbounce.client.render.DynamicTextureManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class LiquidMainScreen extends Screen {
    public enum Tab {
        TEXTURES("Текстуры"),
        PARTICLES("3D Частицы"),
        VISUALS("Визуал / Себя"),
        UTILITIES("Утилиты"),
        RP("RP"),
        COMBAT("Combat");

        final String title;
        Tab(String title) { this.title = title; }
    }

    private Tab currentTab = Tab.TEXTURES;
    private final int[][] canvasPixels = new int[16][16];
    private int selectedColor = 0xCC00A8FF;

    public LiquidMainScreen() {
        super(Text.literal("LiquidBounce 8.12 Beta"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        LiquidConfig cfg = LiquidConfig.get();

        int tabX = 20;
        for (Tab tab : Tab.values()) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(tab.title), btn -> {
                this.currentTab = tab;
                this.init();
            }).dimensions(tabX, 15, 82, 20).build());
            tabX += 86;
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Клавиша: " + getKeyName(cfg.menuKeyCode)), btn -> {
            int next = switch (cfg.menuKeyCode) {
                case GLFW.GLFW_KEY_RIGHT_SHIFT -> GLFW.GLFW_KEY_RIGHT_CONTROL;
                case GLFW.GLFW_KEY_RIGHT_CONTROL -> GLFW.GLFW_KEY_RIGHT_ALT;
                default -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            };
            LiquidBounceClient.updateMenuKey(next);
            this.init();
        }).dimensions(this.width - 140, 15, 125, 20).build());

        int contentY = 55;

        switch (currentTab) {
            case TEXTURES -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Загрузить .PNG на предмет в руке"), btn -> {
                    String path = TinyFileDialogs.tinyfd_openFileDialog("Выберите PNG текстуру", "", null, "PNG Images", false);
                    if (path != null) DynamicTextureManager.applyPngToHeldItem(path);
                }).dimensions(210, contentY, 210, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Применить рисунок с холста"), btn -> {
                    DynamicTextureManager.applyCanvasToHeldItem(canvasPixels);
                }).dimensions(210, contentY + 26, 210, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Цвет: Синий полупрозрачный"), btn -> selectedColor = 0x881E90FF)
                        .dimensions(210, contentY + 56, 210, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Ластик (Прозрачный 0%)"), btn -> selectedColor = 0x00000000)
                        .dimensions(210, contentY + 82, 210, 20).build());
            }

            case PARTICLES -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("3D Частицы: " + (cfg.particles3DEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.particles3DEnabled = !cfg.particles3DEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Режим падения: " + cfg.particleFallMode), btn -> {
                    cfg.particleFallMode = switch (cfg.particleFallMode) {
                        case "FLOAT" -> "GRAVITY";
                        case "GRAVITY" -> "RISE";
                        case "RISE" -> "BOUNCE";
                        default -> "FLOAT";
                    };
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 26, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Кол-во +5 (" + cfg.particleCount + ")"), btn -> {
                    cfg.particleCount = Math.min(200, cfg.particleCount + 5);
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 52, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Загрузить модель Bonfie (.obj)"), btn -> {
                    String path = TinyFileDialogs.tinyfd_openFileDialog("Выберите .obj модель", "", null, "OBJ Models", false);
                    if (path != null) {
                        cfg.particleModelPath = path;
                        LiquidConfig.save();
                    }
                }).dimensions(25, contentY + 78, 210, 20).build());
            }

            case VISUALS -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("WaterMark Капля: " + (cfg.watermarkEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.watermarkEnabled = !cfg.watermarkEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("BetterNear: " + (cfg.betterNearEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.betterNearEnabled = !cfg.betterNearEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 26, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Своя модель игрока: " + (cfg.customPlayerModelEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.customPlayerModelEnabled = !cfg.customPlayerModelEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 52, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Загрузить свой скин (.png)"), btn -> {
                    String path = TinyFileDialogs.tinyfd_openFileDialog("Выберите скин PNG", "", null, "PNG Images", false);
                    if (path != null) {
                        cfg.customSkinPath = path;
                        DynamicTextureManager.loadCustomPlayerSkin(path);
                        LiquidConfig.save();
                    }
                }).dimensions(25, contentY + 78, 180, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Звук крита (.ogg/.wav)"), btn -> {
                    String path = TinyFileDialogs.tinyfd_openFileDialog("Выберите звук крита", "", null, "Audio Files", false);
                    if (path != null) {
                        cfg.customCritSoundPath = path;
                        LiquidConfig.save();
                    }
                }).dimensions(25, contentY + 104, 180, 20).build());
            }

            case UTILITIES -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("FastUse: " + (cfg.fastUseEnabled ? "ВКЛ" : "ВЫКЛ") + " (" + cfg.fastUseTicks + " тиков)"), btn -> {
                    cfg.fastUseEnabled = !cfg.fastUseEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY, 210, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("FastUse Тики +1 (0..100)"), btn -> {
                    cfg.fastUseTicks = (cfg.fastUseTicks + 1) % 101;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(245, contentY, 160, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("FastBreak: " + (cfg.fastBreakEnabled ? "ВКЛ" : "ВЫКЛ") + " (" + cfg.fastBreakTicks + " тиков)"), btn -> {
                    cfg.fastBreakEnabled = !cfg.fastBreakEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 26, 210, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("FastBreak Тики +1 (0..100)"), btn -> {
                    cfg.fastBreakTicks = (cfg.fastBreakTicks + 1) % 101;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(245, contentY + 26, 160, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("NoSignGUI: " + (cfg.noSignGuiEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.noSignGuiEnabled = !cfg.noSignGuiEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 68, 210, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("VirtualKeyboard: " + (cfg.virtualKeyboardEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.virtualKeyboardEnabled = !cfg.virtualKeyboardEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 94, 210, 20).build());
            }

            case RP -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("RPSpoofer: " + (cfg.rpSpooferEnabled ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.rpSpooferEnabled = !cfg.rpSpooferEnabled;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY, 220, 20).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Загрузка RP без окна MOJANG: " + (cfg.asyncRpLoadWithoutMojang ? "ВКЛ" : "ВЫКЛ")), btn -> {
                    cfg.asyncRpLoadWithoutMojang = !cfg.asyncRpLoadWithoutMojang;
                    LiquidConfig.save();
                    this.init();
                }).dimensions(25, contentY + 42, 250, 20).build());
            }

            case COMBAT -> {}
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xCC0D1117);
        super.render(context, mouseX, mouseY, delta);

        if (currentTab == Tab.TEXTURES) {
            int startX = 25;
            int startY = 55;
            int cell = 10;
            context.fill(startX - 1, startY - 1, startX + 16 * cell + 1, startY + 16 * cell + 1, 0xFFFFFFFF);
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    int bg = ((x + y) % 2 == 0) ? 0xFF333333 : 0xFF555555;
                    context.fill(startX + x * cell, startY + y * cell, startX + (x + 1) * cell, startY + (y + 1) * cell, bg);
                    int px = canvasPixels[x][y];
                    if ((px >>> 24) > 0) {
                        context.fill(startX + x * cell, startY + y * cell, startX + (x + 1) * cell, startY + (y + 1) * cell, px);
                    }
                }
            }
        } else if (currentTab == Tab.UTILITIES) {
            context.drawTextWithShadow(
                    this.textRenderer,
                    "где запрещено не использовать а где разрешено уточняйте у администрации раз в сколько тиков.",
                    25, 106, 0xFFFFD166
            );
        } else if (currentTab == Tab.RP) {
            context.drawTextWithShadow(
                    this.textRenderer,
                    "Не использовать можно лишь если не загружает сервер ресурс пак",
                    25, 80, 0xFFFF7B72
            );
        } else if (currentTab == Tab.COMBAT) {
            Text warning = Text.literal("Придурок куда лезешь это визуал а не чит").formatted(Formatting.BOLD);
            var matrices = context.getMatrices();
            matrices.push();
            float scale = 1.6f;
            matrices.scale(scale, scale, 1.0f);
            int w = this.textRenderer.getWidth(warning);
            int cx = (int) ((this.width / 2.0f / scale) - (w / 2.0f));
            int cy = (int) (this.height / 2.0f / scale);
            context.drawTextWithShadow(this.textRenderer, warning, cx, cy, 0xFFFF2222);
            matrices.pop();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (currentTab == Tab.TEXTURES) paintPixel(mouseX, mouseY);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (currentTab == Tab.TEXTURES) paintPixel(mouseX, mouseY);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private void paintPixel(double mouseX, double mouseY) {
        int px = (int) ((mouseX - 25) / 10);
        int py = (int) ((mouseY - 55) / 10);
        if (px >= 0 && px < 16 && py >= 0 && py < 16) {
            canvasPixels[px][py] = selectedColor;
        }
    }

    private String getKeyName(int code) {
        return switch (code) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RShift";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCtrl";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RAlt";
            default -> "Key " + code;
        };
    }
}
