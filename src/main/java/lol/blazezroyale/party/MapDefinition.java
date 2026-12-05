package lol.blazezroyale.party;

import java.io.File;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;

public record MapDefinition(
   @NotNull String name, @NotNull MapSource kind, @NotNull File file, int width, int length, int height, double centerX, double centerZ, int detectedRadius
) {
   @NotNull
   public String id() {
      return this.name.toLowerCase(Locale.ROOT).replace(' ', '_');
   }
}
