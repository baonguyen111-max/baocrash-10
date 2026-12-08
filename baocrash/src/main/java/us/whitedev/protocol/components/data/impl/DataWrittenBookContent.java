package us.whitedev.protocol.components.data.impl;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtElement;
import us.whitedev.protocol.components.ComponentsCodec;
import us.whitedev.protocol.components.data.DataComponent;
import us.whitedev.protocol.packets.PacketCodec;

import java.util.List;
import java.util.Map;

public class DataWrittenBookContent implements DataComponent {
    private final Filterable<String> title;
    private final String author;
    private final int generation;
    private final List<Filterable<NbtElement>> pages;
    private final boolean resolved;

    public DataWrittenBookContent(Filterable<String> title, String author, int generation,
                                  List<Filterable<NbtElement>> pages, boolean resolved) {
        this.title = title;
        this.author = author;
        this.generation = generation;
        this.pages = pages;
        this.resolved = resolved;
    }

    @Override
    public Map<Integer, Integer> getIds() {
        return Map.of(766, 34, 767, 34, 768, 44, 769, 44, 770, 44);
    }

    @Override
    public void write(ByteBuf buf) {
        this.title.write(buf, string -> PacketCodec.writeUtf(buf, string));
        PacketCodec.writeUtf(buf, this.author);
        PacketCodec.writeVarInt(buf, this.generation);
        PacketCodec.writeVarInt(buf, this.pages.size());
        for (Filterable<NbtElement> page : this.pages) {
            page.write(buf, tag -> ComponentsCodec.writeTag(buf, tag));
        }
        buf.writeBoolean(this.resolved);
    }
}
