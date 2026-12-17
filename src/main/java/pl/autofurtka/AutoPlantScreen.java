package pl.autofurtka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AutoPlantScreen extends Screen {
    private int page = 0;
    public AutoPlantScreen() { super(Text.literal("AutoFurtka | AutoPlant")); }

    @Override protected void init() {
        int cx = width / 2, y = height / 2 - 72;
        clearChildren();
        addDrawableChild(ButtonWidget.builder(Text.literal("AutoPlant: " + (AutoPlant.enabled ? "ON" : "OFF")), b -> {
            AutoPlant.enabled = !AutoPlant.enabled; b.setMessage(Text.literal("AutoPlant: " + (AutoPlant.enabled ? "ON" : "OFF")));
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Nasiona: " + seedName()), b -> {
            AutoPlant.selectedSeed = (AutoPlant.selectedSeed + 1) % 6; b.setMessage(Text.literal("Nasiona: " + seedName()));
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Silent Rotations: " + onOff(AutoPlant.silentRotations)), b -> {
            AutoPlant.silentRotations = !AutoPlant.silentRotations; b.setMessage(Text.literal("Silent Rotations: " + onOff(AutoPlant.silentRotations)));
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("AutoSelect: " + onOff(AutoPlant.autoSelect)), b -> {
            AutoPlant.autoSelect = !AutoPlant.autoSelect; b.setMessage(Text.literal("AutoSelect: " + onOff(AutoPlant.autoSelect)));
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("AntiBreak: " + onOff(AutoPlant.antiBreak)), b -> {
            AutoPlant.antiBreak = !AutoPlant.antiBreak; b.setMessage(Text.literal("AntiBreak: " + onOff(AutoPlant.antiBreak)));
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Delay: " + AutoPlant.delayTicks + " tick(s)"), b -> {
            AutoPlant.delayTicks = AutoPlant.delayTicks >= 10 ? 1 : AutoPlant.delayTicks + 1;
            b.setMessage(Text.literal("Delay: " + AutoPlant.delayTicks + " tick(s)"));
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close()).dimensions(cx - 105, y, 210, 20).build());
    }

    private String seedName() {
        return switch (AutoPlant.selectedSeed) { case 1 -> "Dynia"; case 2 -> "Pszenica"; case 3 -> "Buraki"; case 4 -> "Marchew"; case 5 -> "Ziemniaki"; default -> "Melon"; };
    }
    private String onOff(boolean v) { return v ? "ON" : "OFF"; }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 100, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}
