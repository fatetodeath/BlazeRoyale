package lol.blazezroyale.server;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import org.jetbrains.annotations.NotNull;

public final class JsonMapReader {
   private JsonMapReader() {
   }

   @NotNull
   public static Map<String, Object> read(@NotNull File var0) throws IOException {
      Map var2;
      try (DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(var0))))) {
         if (var1.readUnsignedByte() != 10) {
            return Map.of();
         }

         var1.readUTF();
         var2 = CompoundReader.compound(var1);
      }

      return var2;
   }

   @NotNull
   public static Map<String, Object> child(@NotNull Map<String, Object> var0, @NotNull String var1) {
      return var0.get(var1) instanceof Map var2 ? var2 : Map.of();
   }

   public static double number(@NotNull Map<String, Object> var0, @NotNull String var1, double var2) {
      return var0.get(var1) instanceof Number var4 ? var4.doubleValue() : var2;
   }
}
