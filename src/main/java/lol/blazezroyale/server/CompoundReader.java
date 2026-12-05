package lol.blazezroyale.server;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

public final class CompoundReader {
   private CompoundReader() {
   }

   @NotNull
   public static Map<String, Object> compound(@NotNull DataInputStream var0) throws IOException {
      HashMap var1 = new HashMap();

      while (true) {
         int var2 = var0.readUnsignedByte();
         String var3 = var0.readUTF();
         Object var4 = TagValueReader.value(var0, var2);
         if (var4 != null) {
            var1.put(var3, var4);
         }
      }
   }
}
