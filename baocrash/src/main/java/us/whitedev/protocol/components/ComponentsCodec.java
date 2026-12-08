package us.whitedev.protocol.components;

import de.florianmichael.vialoadingbase.ViaLoadingBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtElement;
import us.whitedev.protocol.components.data.DataComponent;
import us.whitedev.protocol.components.data.DataComponents;
import us.whitedev.protocol.components.objects.HashStack;
import us.whitedev.protocol.components.objects.ItemStack;
import us.whitedev.protocol.packets.PacketCodec;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class ComponentsCodec {

    public static void writeItem(ByteBuf buf, ItemStack item) {
        int protocol = ViaLoadingBase.getInstance().getTargetVersion().getVersion();
        boolean empty = item == null || item.amount() <= 0;
        PacketCodec.writeVarInt(buf, !empty ? item.amount() : 0);
        if (!empty) {
            PacketCodec.writeVarInt(buf, item.id());
            writeDataComponents(buf, item.dataComponents(), protocol);
        }
    }

    public static void writeDataComponents(ByteBuf buf, DataComponents dataComponents, int protocol) {
        if (dataComponents != null) {
            PacketCodec.writeVarInt(buf, dataComponents.getDataComponents().size());
            PacketCodec.writeVarInt(buf, 0);
            for (DataComponent dc : dataComponents.getDataComponents()) {
                PacketCodec.writeVarInt(buf, dc.getIds().getOrDefault(protocol, 0));
                dc.write(buf);
            }
        } else {
            PacketCodec.writeVarInt(buf, 0);
            PacketCodec.writeVarInt(buf, 0);
        }
    }

    public static void writeTag(ByteBuf buf, NbtElement tag) {
        try {
            buf.writeByte(tag.getType());
            if (tag.getType() == NbtElement.END_TYPE) return;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            tag.write(dos);
            buf.writeBytes(baos.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void writeHashedStack(ByteBuf buf, HashStack hashedStack) {
        PacketCodec.writeVarInt(buf, 1);
        PacketCodec.writeVarInt(buf, 1);

        PacketCodec.writeVarInt(buf, hashedStack.compSize());
        for (int i = 0; i < hashedStack.compSize(); i++) {
            PacketCodec.writeVarInt(buf, 1);
            buf.writeInt(1);
        }

        PacketCodec.writeVarInt(buf, hashedStack.delCompSize());
        for (int i = 0; i < hashedStack.delCompSize(); i++) {
            PacketCodec.writeVarInt(buf, 1);
        }
    }
}
