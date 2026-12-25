package exora.energy.client;

import exora.core.client.MachinePanel;
import exora.energy.DynamoEntity;
import exora.energy.DynamoMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DynamoScreen extends ElectricalPanel<DynamoMenu> {
    private static final String[] STATUS = {"empty", "sending", "disconnected", "oversized", "idle"};

    public DynamoScreen(DynamoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 125);
    }

    @Override protected Component status() {
        if (menu.condition() == 0 && menu.outputLimit() > DynamoEntity.RATE)
            return Component.translatable("dynamo.exora.status.cold");
        return Component.translatable("dynamo.exora.status." + STATUS[menu.condition()]);
    }

    @Override protected Component routing() { return Component.translatable("machine.exora.ports_dynamo"); }

    @Override protected void instruments(GuiGraphics g) {
        g.fill(8, 41, 184, 97, SLATE);
        g.fill(12, 46, 79, 92, INK);
        g.fill(14, 48, 77, 90, PAPER);
        for (int mark = 0; mark <= 10; mark++) {
            double angle = (mark-5)*.2;
            for (int r = mark % 5 == 0 ? 26 : 29; r <= 31; r++) {
                int x = 45 + (int)Math.round(Math.sin(angle)*r);
                int y = 84 - (int)Math.round(Math.cos(angle)*r);
                g.fill(x, y, x+1, y+1, INK);
            }
        }
        double angle = menu.stored() * 2.0 / DynamoEntity.CAPACITY - 1;
        for (int r = 0; r <= 25; r++) {
            int x = 45 + (int)Math.round(Math.sin(angle)*r);
            int y = 84 - (int)Math.round(Math.cos(angle)*r);
            g.fill(x, y, x+2, y+2, 0xffa83620);
        }
        g.fill(42, 82, 50, 87, INK);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        line(g, Component.translatable("dynamo.exora.bank"), 131, 46, 96, FAINT);
        line(g, MachinePanel.energy(menu.stored(), DynamoEntity.CAPACITY), 131, 57, 96, PAPER);
        line(g, Component.translatable("dynamo.exora.rear"), 131, 72, 96, FAINT);
        line(g, MachinePanel.rate(menu.output(), menu.outputLimit()), 131, 83, 96, LIVE);
        boolean steam = menu.outputLimit() > DynamoEntity.RATE;
        if (ports) {
            g.drawWordWrap(font, routing(), 12, 101, 169, PAPER);
        } else {
            line(g, Component.translatable("dynamo.exora.drive." + (steam ? "coupled" : "manual")), 96, 100, 172, PAPER);
            line(g, Component.translatable(steam ? "dynamo.exora.steam" : "dynamo.exora.turn"), 96, 111, 172, LIVE);
        }
    }
}
