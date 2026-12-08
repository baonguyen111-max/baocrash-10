package us.whitedev.protocol.components.data.impl;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtCompound;
import us.whitedev.protocol.components.ComponentsCodec;
import us.whitedev.protocol.components.data.DataComponent;

import java.util.Map;

public class DataCustomName implements DataComponent {
    private final NbtCompound compoundTag;

    public DataCustomName(NbtCompound compoundTag) {
        this.compoundTag = compoundTag;
    }

    @Override
    public Map<Integer, Integer> getIds() {
        return Map.of(766, 5, 767, 5, 768, 5, 769, 5, 770, 5);
    }

    @Override
    public void write(ByteBuf buf) {
        ComponentsCodec.writeTag(buf, compoundTag);
    }
}
