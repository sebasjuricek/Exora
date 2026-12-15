package exora.core.client;

import static exora.core.MenuFields.scale;

import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Drawing conventions shared by the machine faceplates. */
public final class MachinePanel {
    public static final int INK = 0xff30271f;
    public static final int CREAM = 0xfff4e4c6;
    public static final int ENERGY = 0xffd88f53;
    public static final int WATER = 0xff65b9c6;
    public static final int STEAM = 0xffe4dcc1;
    public static final int LIVE = 0xff92c48a;
    public static final int CAUTION = 0xffb87745;
    public static final int FAULT = 0xffb85848;
    private static final int WELL = 0xff282929;
    private static final int RIM = 0xff79644e;
    private static final NumberFormat NUMBERS = NumberFormat.getIntegerInstance(Locale.ROOT);

    private MachinePanel() {}

    public enum Role {
        INPUT(0xff776a57), FITTING(0xff847851), FUEL(0xff765947), OUTPUT(0xff9a6847),
        BYPRODUCT(0xff706059), SERVICE(0xff607775), INVENTORY(0xff807465);

        private final int rim;
        Role(int rim) { this.rim = rim; }
    }

    public static void slot(GuiGraphics graphics, int x, int y, Role role) {
        graphics.fill(x - 2, y - 2, x + 18, y + 18, role.rim);
        graphics.fill(x - 1, y - 1, x + 17, y + 17, WELL);
        graphics.fill(x, y, x + 16, y + 16, 0xffc2b297);
    }

    public static void gauge(GuiGraphics graphics, int x, int y, int width, int height, int amount, int capacity,
            int tint) {
        graphics.fill(x, y, x + width, y + height, RIM);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, WELL);
        int filled = scale(width - 2, amount, capacity);
        if (filled > 0) graphics.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, tint);
        for (int part = 1; part < 5; part++) {
            int mark = x + part * width / 5;
            graphics.fill(mark, y + height - 2, mark + 1, y + height - 1, RIM);
        }
    }

    public static void mark(GuiGraphics graphics, int x, int y, int width, int height, int amount, int capacity) {
        int marker = x + 1 + scale(width - 3, amount, capacity);
        graphics.fill(marker, y + 1, marker + 1, y + height - 1, CREAM);
    }

    /** Preserve every digit of a large value without overrunning neighboring controls. */
    public static void reading(GuiGraphics graphics, Font font, Component value, int x, int y, int width, int color) {
        int length = font.width(value);
        if (length <= width) {
            graphics.drawString(font, value, x - length / 2, y, color, false);
            return;
        }
        float factor = (float) width / length;
        graphics.pose().pushPose();
        graphics.pose().translate(x - width / 2.0F, y + (1 - factor) * 4, 0);
        graphics.pose().scale(factor, factor, 1);
        graphics.drawString(font, value, 0, 0, color, false);
        graphics.pose().popPose();
    }

    public static void status(GuiGraphics graphics, Font font, Component status, int y, int color) {
        graphics.fill(14, y + 1, 20, y + 7, WELL);
        graphics.fill(15, y + 2, 19, y + 6, color);
        graphics.drawString(font, status, 25, y, INK, false);
    }

    /** Mechanized enclosure, retaining the Electrical tray, inventory and port coordinates. */
    public static void industrial(GuiGraphics g) {
        g.fill(0, 0, 192, 202, 0xff141b22);
        g.fill(1, 1, 191, 201, 0xff596773);
        g.fill(2, 2, 190, 200, 0xff242b32);
        g.fill(3, 3, 189, 22, 0xffe27532);
        for (int x : new int[] {6, 10}) g.fill(x, 6, x + 2, 19, 0xff363e45);
        g.fill(4, 22, 188, 104, 0xffccdbdf);
        g.fill(4, 105, 188, 197, 0xff929da3);
        for (int row = 0; row < 4; row++) {
            int y = row == 3 ? 178 : 120 + row * 18;
            for (int col = 0; col < 9; col++) {
                int x = 15 + 18 * col;
                g.fill(x, y, x + 18, y + 18, 0xff363e45);
                g.fill(x + 1, y + 1, x + 17, y + 17, 0xffb1c0c6);
            }
        }
    }

    public static void ports(GuiGraphics graphics, Font font) {
        Component text = Component.translatable("machine.exora.ports");
        graphics.fill(151, 7, 181, 20, WELL);
        graphics.drawString(font, text, 166 - font.width(text) / 2, 10, CREAM, false);
    }

    public static void tooltip(GuiGraphics graphics, Font font, Component text, int mouseX, int mouseY) {
        graphics.renderTooltip(font, font.split(text, 160), mouseX, mouseY);
    }

    public static String number(int value) {
        return NUMBERS.format(value);
    }

    public static Component energy(int amount, int capacity) {
        return Component.translatable("machine.exora.energy", number(amount), number(capacity));
    }

    public static Component rate(int amount, int maximum) {
        return Component.translatable("machine.exora.rate", number(amount), number(maximum));
    }
}
