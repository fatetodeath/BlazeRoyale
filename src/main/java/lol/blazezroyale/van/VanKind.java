package lol.blazezroyale.van;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum VanKind {
   TEXT("text"),
   TOP("top");

   private final String name;

   private VanKind(@NotNull String var3) {
      this.name = var3;
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   @Nullable
   public static VanKind getByName(@Nullable String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.toLowerCase(Locale.ROOT);

         for (VanKind var5 : values()) {
            if (var5.getName().equals(var1)) {
               return var5;
            }
         }

         return null;
      }
   }
}
