package lol.blazezroyale.world;

import java.util.List;
import java.util.Map;
import org.bukkit.Material;

public record EventDefinition(
   String id,
   String name,
   WorldKind kind,
   Material icon,
   String accent,
   List<String> description,
   int freezeSeconds,
   int graceSeconds,
   boolean dropItems,
   boolean heads,
   boolean ranked,
   List<Map<?, ?>> phases
) {
   public boolean royale() {
      return this.kind == WorldKind.ROYALE;
   }
}
