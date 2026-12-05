package lol.blazezroyale.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.party.GameMode;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ModeAliases {
   private static final Map<String, String> ALIASES = Map.of(
      "solo", "solo", "duo", "duos", "duos", "duos", "trio", "trios", "trios", "trios", "squad", "squads", "squads", "squads"
   );
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, DuelChallenge> pending = new ConcurrentHashMap<>();

   public ModeAliases(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @NotNull
   public List<String> modeNames() {
      ArrayList var1 = new ArrayList<>(List.of("solo", "duo", "trio", "squad"));
      var1.removeIf(var1x -> this.royalePlugin.modes().get(ALIASES.get(var1x)) == null);
      return var1;
   }

   @Nullable
   public GameMode mode(@NotNull String var1) {
      String var2 = ALIASES.get(var1.toLowerCase(Locale.ROOT));
      return var2 == null ? null : this.royalePlugin.modes().get(var2);
   }

   public void challenge(@NotNull Player var1, @NotNull Player var2, @NotNull GameMode var3) {
      if (var1.equals(var2)) {
         this.royalePlugin.messages().send(var1, "duel-self");
      } else if (this.royalePlugin.game().state() != MatchPhase.IDLE) {
         this.royalePlugin.messages().send(var1, "duel-busy");
      } else {
         long var4 = System.currentTimeMillis() + (long)this.royalePlugin.config().getInt("duel.expire-seconds", 60) * 1000L;
         this.pending.put(var2.getUniqueId(), new DuelChallenge(var1.getUniqueId(), var3.id(), var4));
         this.royalePlugin.messages().send(var1, "duel-sent", "{player}", var2.getName(), "{mode}", var3.name());
         String var6 = this.royalePlugin.messages().prefix()
            + this.royalePlugin.messages().raw("duel-received", "{player}", var1.getName(), "{mode}", var3.name());
         Component var7 = TextCodec.component(var6)
            .clickEvent(ClickEvent.runCommand("/duel accept " + var1.getName()))
            .hoverEvent(HoverEvent.showText(TextCodec.component(this.royalePlugin.messages().raw("duel-hover", "{player}", var1.getName()))));
         var2.sendMessage(var7);
         Effects.sound(var2, "minecraft:block.note_block.chime", 1.0F, 1.2F);
      }
   }

   public void accept(@NotNull Player var1, @Nullable String var2) {
      DuelChallenge var3 = this.pending.get(var1.getUniqueId());
      Player var4 = var3 == null ? null : Bukkit.getPlayer(var3.challenger());
      if (var3 != null && var3.expires() >= System.currentTimeMillis() && var4 != null && (var2 == null || var4.getName().equalsIgnoreCase(var2))) {
         GameMode var5 = this.royalePlugin.modes().get(var3.modeId());
         if (var5 == null) {
            this.pending.remove(var1.getUniqueId());
            this.royalePlugin.messages().send(var1, "duel-none");
         } else if (this.royalePlugin.game().hostDuel(var4, var1, var5)) {
            this.pending.remove(var1.getUniqueId());
            this.royalePlugin.messages().send(var4, "duel-accepted", "{player}", var1.getName());
            this.royalePlugin.messages().send(var1, "duel-started", "{player}", var4.getName());
         }
      } else {
         this.pending.remove(var1.getUniqueId());
         this.royalePlugin.messages().send(var1, "duel-none");
      }
   }

   public void deny(@NotNull Player var1) {
      DuelChallenge var2 = this.pending.remove(var1.getUniqueId());
      if (var2 == null) {
         this.royalePlugin.messages().send(var1, "duel-none");
      } else {
         Player var3 = Bukkit.getPlayer(var2.challenger());
         this.royalePlugin.messages().send(var1, "duel-denied-self");
         if (var3 != null) {
            this.royalePlugin.messages().send(var3, "duel-denied", "{player}", var1.getName());
         }
      }
   }

   public void cancel(@NotNull Player var1) {
      boolean var2 = this.pending.values().removeIf(var1x -> var1x.challenger().equals(var1.getUniqueId()));
      this.royalePlugin.messages().send(var1, "duel-cancelled");
   }

   @NotNull
   public List<String> challengers(@NotNull Player var1) {
      DuelChallenge var2 = this.pending.get(var1.getUniqueId());
      Player var3 = var2 == null ? null : Bukkit.getPlayer(var2.challenger());
      return var3 == null ? List.of() : List.of(var3.getName());
   }

   public void remove(@NotNull UUID var1) {
      this.pending.remove(var1);
      this.pending.values().removeIf(var1x -> var1x.challenger().equals(var1));
   }
}
