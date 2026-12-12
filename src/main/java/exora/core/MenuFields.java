package exora.core;

import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

/** One logical signed int per field. Keep both halves in the wire's signed range for change detection. */
public final class MenuFields {
    private final int size;
    private final ContainerData words;

    public MenuFields(int size) {
        this.size = size;
        words = new SimpleContainerData(2 * size);
    }

    public ContainerData words() { return words; }

    public void set(int index, int value) {
        words.set(index, (short) value);
        words.set(index + size, value >> 16);
    }

    public int get(int index) {
        return (words.get(index) & 0xffff) | (words.get(index + size) << 16);
    }

    public static int scale(int span, int value, int maximum) {
        return maximum <= 0 ? 0 : (int) ((long) Math.clamp(value, 0, maximum) * span / maximum);
    }
}
