package lol.blazezroyale.npc;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.util.ReferenceCountUtil;
import org.jetbrains.annotations.NotNull;

public final class PacketWriter extends ChannelOutboundHandlerAdapter {
   public PacketWriter() {
   }

   public void write(@NotNull ChannelHandlerContext var1, @NotNull Object var2, @NotNull ChannelPromise var3) {
      ReferenceCountUtil.release(var2);
      var3.trySuccess();
   }
}
