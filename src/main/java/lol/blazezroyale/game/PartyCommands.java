package lol.blazezroyale.game;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.PartyMenu;
import lol.blazezroyale.mapart.PartyInviteSender;
import lol.blazezroyale.mapart.PartyReport;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.player.Menu;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PartyCommands {
   private PartyCommands() {
   }

   public static void invite(RoyalePlugin var0, Player var1, Player var2) {
      if (var2 == null) {
         var0.messages().send(var1, "unknown-player");
      } else if (var0.game().optedOut(var2.getUniqueId())) {
         var0.messages().send(var1, "unknown-player");
      } else if (var0.parties().invited(var1.getUniqueId(), var2.getUniqueId())) {
         accept(var0, var1, var2.getUniqueId());
      } else if (PartyReport.report(var0, var1, var0.parties().invite(var1, var2), var2.getName())) {
         var0.messages().send(var1, "team-invite-sent", "{player}", var2.getName());
         PartyInviteSender.sendInvite(var0, var2, var1.getName());
         Effects.sound(var2, "minecraft:block.note_block.chime", 1.0F, 1.2F);
         Menu.refresh(PartyMenu.class);
      }
   }

   public static void accept(RoyalePlugin var0, Player var1, UUID var2) {
      OfflinePlayer var3 = Bukkit.getOfflinePlayer(var2);
      String var4 = var3.getName() == null ? "?" : var3.getName();
      LinkedHashSet var5 = new LinkedHashSet<>(var0.parties().members(var1.getUniqueId()));
      if (PartyReport.report(var0, var1, var0.parties().accept(var1, var2), var4)) {
         var0.messages().send(var1, "team-you-joined", "{player}", var4, "{team}", String.valueOf(var0.parties().number(var1.getUniqueId())));

         for (UUID var7 : var0.parties().members(var1.getUniqueId())) {
            var5.add(var7);
            Player var8 = Bukkit.getPlayer(var7);
            if (var8 != null && !var8.equals(var1)) {
               var0.messages().send(var8, "team-joined", "{player}", var1.getName());
               Effects.sound(var8, "minecraft:entity.player.levelup", 0.6F, 1.6F);
            }
         }

         refreshHotbars(var0, var5);
         Menu.refresh(PartyMenu.class);
      }
   }

   public static void deny(RoyalePlugin var0, Player var1, UUID var2) {
      OfflinePlayer var3 = Bukkit.getOfflinePlayer(var2);
      String var4 = var3.getName() == null ? "?" : var3.getName();
      if (PartyReport.report(var0, var1, var0.parties().deny(var1, var2), var4)) {
         var0.messages().send(var1, "team-denied", "{player}", var4);
         Menu.refresh(PartyMenu.class);
      }
   }

   public static void leave(RoyalePlugin var0, Player var1) {
      if (var0.parties().party(var1.getUniqueId()) == null) {
         var0.messages().send(var1, "team-none");
      } else {
         LinkedHashSet var2 = new LinkedHashSet<>(var0.parties().members(var1.getUniqueId()));
         var0.parties().leave(var1.getUniqueId(), true);
         var0.messages().send(var1, "team-you-left");
         refreshHotbars(var0, var2);
         Menu.refresh(PartyMenu.class);
      }
   }

   public static void kick(RoyalePlugin var0, Player var1, UUID var2) {
      OfflinePlayer var3 = Bukkit.getOfflinePlayer(var2);
      String var4 = var3.getName() == null ? "?" : var3.getName();
      LinkedHashSet var5 = new LinkedHashSet<>(var0.parties().members(var1.getUniqueId()));
      if (PartyReport.report(var0, var1, var0.parties().kick(var1, var2), var4)) {
         Player var6 = Bukkit.getPlayer(var2);
         if (var6 != null) {
            var0.messages().send(var6, "team-kicked", "{player}", var1.getName());
         }

         var0.messages().send(var1, "team-you-kicked", "{player}", var4);
         refreshHotbars(var0, var5);
         Menu.refresh(PartyMenu.class);
      }
   }

   public static void refreshHotbars(@NotNull RoyalePlugin var0, @NotNull Collection<UUID> var1) {
      for (UUID var3 : var1) {
         Player var4 = Bukkit.getPlayer(var3);
         if (var4 != null && !var0.game().isMatchWorld(var4.getWorld())) {
            var0.game().giveLobbyItems(var4);
         }
      }
   }
}
