package lol.blazezroyale.server;

import java.io.DataInputStream;
import java.io.IOException;
import org.jetbrains.annotations.NotNull;

public final class TagValueReader {
   private TagValueReader() {
   }

   public static Object value(@NotNull DataInputStream var0, int var1) throws IOException {
      switch (var1) {
         case 1:
            return var0.readByte();
         case 2:
            return var0.readShort();
         case 3:
            return var0.readInt();
         case 4:
            return var0.readLong();
         case 5:
            return var0.readFloat();
         case 6:
            return var0.readDouble();
         case 7:
            var0.skipNBytes((long)var0.readInt());
            return null;
         case 8:
            return var0.readUTF();
         case 9:
            int var2 = var0.readUnsignedByte();
            int var3 = var0.readInt();

            for (int var4 = 0; var4 < var3; var4++) {
               value(var0, var2);
            }

            return null;
         case 10:
            return CompoundReader.compound(var0);
         case 11:
            var0.skipNBytes((long)var0.readInt() * 4L);
            return null;
         case 12:
            var0.skipNBytes((long)var0.readInt() * 8L);
            return null;
         default:
            throw new IOException("Unknown NBT tag " + var1);
      }
   }
}
