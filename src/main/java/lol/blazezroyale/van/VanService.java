package lol.blazezroyale.van;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.server.TextFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.BlockVector;

public final class VanService {
   private final RoyalePlugin plugin;
   private final Match match;
   private final World world;
   private final List<VanHint> vans = new ArrayList<>();
   private final Map<UUID, VanDrop> cards = new HashMap<>();
   private final Map<UUID, lol.blazezroyale.van.Van> channels = new HashMap<>();
   private final boolean enabled;
   private final int expireSeconds;
   private final int channelTicks;
   private final int cooldownSeconds;
   private final int disableAfterPhase;
   private final int zoneRadius;
   private final Material zoneBlock;

   public VanService(RoyalePlugin var1, Match var2, World var3, GameMap var4) {
      this.plugin = var1;
      this.match = var2;
      this.world = var3;
      this.enabled = var1.config().getBoolean("reboot.enabled", true);
      this.expireSeconds = Math.max(5, var1.config().getInt("reboot.card-expire", 90));
      this.channelTicks = Math.max(10, var1.config().getInt("reboot.channel-seconds", 5) * 20);
      this.cooldownSeconds = Math.max(0, var1.config().getInt("reboot.van-cooldown", 120));
      this.disableAfterPhase = var1.config().getInt("reboot.disable-after-phase", 5);
      this.zoneRadius = Math.max(2, var1.config().getInt("reboot.zone.radius", 5));
      this.zoneBlock = ItemFactory.block(var1.config().getString("reboot.zone.block", "LIGHT_BLUE_WOOL"), Material.LIGHT_BLUE_WOOL);
      if (this.enabled) {
         int var5 = 0;

         for (BlockVector var7 : var4.vans()) {
            this.vans.add(new VanHint(var5++, new Location(var3, (double)var7.getBlockX() + 0.5, (double)var7.getBlockY(), (double)var7.getBlockZ() + 0.5)));
         }
      }
   }

   public void spawnVans() {
      for (VanHint var2 : this.vans) {
         this.world.getChunkAtAsync(var2.location.getBlockX() >> 4, var2.location.getBlockZ() >> 4).thenAccept(var2x -> {
            if (!this.match.ended()) {
               var2x.addPluginChunkTicket(this.plugin);
               var2.chunk = var2x;
               this.spawn(var2);
            }
         });
      }
   }

   private void spawn(VanHint var1) {
      this.m262(var1);
      var1.hologram = (TextDisplay)this.world.spawn(var1.location.clone().add(0.0, 7.2, 0.0), TextDisplay.class, var2 -> {
         var2.setPersistent(false);
         var2.setBillboard(Billboard.CENTER);
         var2.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
         var2.setShadowed(true);
         var2.setViewRange(0.8F);
         var2.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, "van:" + var1.index);
      });
      this.m41(var1);
   }

   private void m262(VanHint var1) {
      if (this.zoneBlock != null && this.zoneBlock != Material.AIR) {
         int var2 = var1.location.getBlockX();
         int var3 = var1.location.getBlockZ();
         int var4 = var1.location.getBlockY();
         int var9 = this.zoneRadius;
         int var5 = var2 - var9;

         while (true) {
            var9 = this.zoneRadius;
            if (var5 > (var2 | var9) + (var2 & var9)) {
               return;
            }

            var9 = this.zoneRadius;
            int var6 = var3 + ~var9 + 1;

            while (true) {
               var9 = this.zoneRadius;
               if (var6 > (var3 | var9) + (var3 & var9)) {
                  var5++;
                  break;
               }

               if (Math.abs(var5 - var2) == this.zoneRadius || Math.abs(var6 - var3) == this.zoneRadius) {
                  Block var7 = this.m318(var5, var4, var6);
                  if (var7 != null) {
                     var7.setType(this.zoneBlock, false);
                  }
               }

               var6++;
            }
         }
      }
   }

   private Block m318(int var1, int var2, int var3) {
      for (int var4 = (var2 ^ 3) + ((var2 & 3) << 1); var4 >= var2 + -9 + 1; var4--) {
         Block var5 = this.world.getBlockAt(var1, var4, var3);
         if (var5.getType().isSolid()) {
            if (var5.getRelative(0, 1, 0).isPassable()) {
               return var5;
            }
         }
      }

      return null;
   }

   public boolean protects(Block var1) {
      if (this.enabled && var1.getWorld().equals(this.world)) {
         for (VanHint var3 : this.vans) {
            int var10000 = var1.getX();
            int var5 = var3.location.getBlockX();
            int var4 = var10000;
            if (Math.abs(var4 - var5) <= this.zoneRadius) {
               var10000 = var1.getZ();
               var5 = var3.location.getBlockZ();
               var4 = var10000;
               if (Math.abs(var4 - var5) <= this.zoneRadius) {
                  var10000 = var1.getY();
                  var4 = var3.location.getBlockY();
                  if (var10000 >= var4 + -11 + 1) {
                     var10000 = var1.getY();
                     var4 = var3.location.getBlockY();
                     if (var10000 <= (var4 ^ 12) + ((var4 & 12) << 1)) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private VanHint m221(Location var1) {
      for (VanHint var3 : this.vans) {
         if (Math.abs(var1.getX() - ((double)var3.location.getBlockX() + 0.5)) <= (double)this.zoneRadius + 0.3) {
            if (Math.abs(var1.getZ() - ((double)var3.location.getBlockZ() + 0.5)) <= (double)this.zoneRadius + 0.3
               && Math.abs(var1.getY() - var3.location.getY()) <= 6.0) {
               return var3;
            }
         }
      }

      return null;
   }

   public boolean active() {
      if (this.enabled) {
         if (!this.vans.isEmpty() && this.match.zone().phaseIndex() < this.disableAfterPhase) {
            return true;
         }
      }

      return false;
   }

   public void dropCard(MatchPlayer var1, Location var2) {
      if (this.active() && var1.team() != null && var1.team().alive()) {
         VanDrop var3 = new VanDrop(System.currentTimeMillis());
         this.cards.put(var1.uuid(), var3);
         this.m124(var1, var3, var2);
         this.m79(var1, var2);
      }
   }

   private void m79(MatchPlayer var1, Location var2) {
      String var3 = String.valueOf(var2.getBlockX());
      String var4 = String.valueOf(var2.getBlockY());
      String var5 = String.valueOf(var2.getBlockZ());

      for (MatchPlayer var7 : var1.team().members()) {
         Player var8 = Bukkit.getPlayer(var7.uuid());
         if (var8 != null && var7.alive()) {
            this.plugin.messages().send(var8, "card-dropped", "{player}", var1.name(), "{x}", var3, "{y}", var4, "{z}", var5);
         }
      }
   }

   private void m124(MatchPlayer var1, VanDrop var2, Location var3) {
      ItemStack var4 = this.plugin.customItems().card(var1.uuid(), var1.name());
      Item var5 = this.world.dropItem(var3.clone().add(0.0, 0.5, 0.0), var4);
      var5.setGlowing(true);
      var5.customName(
         TextCodec.component(TextFormat.replace(this.plugin.config().getString("reboot.card-name", "&#00C1FF&l♻ {player}"), "{player}", var1.name()))
      );
      var5.setCustomNameVisible(true);
      var5.setUnlimitedLifetime(true);
      var5.setInvulnerable(true);
      var2.entity = var5;
      var2.holder = null;
      var2.location = var5.getLocation();

      for (Player var7 : this.world.getPlayers()) {
         if (!this.m74(var7, var1)) {
            var7.hideEntity(this.plugin, var5);
         }
      }
   }

   private boolean m74(Player var1, MatchPlayer var2) {
      MatchPlayer var3 = this.match.player(var1.getUniqueId());
      if (var3 != null) {
         if (var3.team() != null) {
            if (var3.team() == var2.team()) {
               return true;
            }
         }
      }

      return false;
   }

   public void hideCardsFrom(Player var1) {
      for (Entry var3 : this.cards.entrySet()) {
         VanDrop var4 = (VanDrop)var3.getValue();
         MatchPlayer var5 = this.match.player((UUID)var3.getKey());
         if (var4.entity != null && var4.entity.isValid() && var5 != null) {
            if (!this.m74(var1, var5)) {
               var1.hideEntity(this.plugin, var4.entity);
            }
         }
      }
   }

   public void collect(Player var1, Item var2) {
      UUID var3 = this.plugin.customItems().owner(var2.getItemStack());
      if (var3 == null) {
         var2.remove();
      } else {
         MatchPlayer var4 = this.match.player(var3);
         MatchPlayer var5 = this.match.player(var1.getUniqueId());
         VanDrop var6 = this.cards.get(var3);
         if (var6 != null && !var6.expired) {
            if (var6.holder == null) {
               if (var4 != null) {
                  if (!var4.alive()) {
                     if (!var4.quit()) {
                        if (var5 != null && var5.alive() && var5.team() == var4.team()) {
                           var2.remove();
                           var6.entity = null;
                           var6.holder = var1.getUniqueId();
                           var6.location = null;
                           this.plugin.messages().send(var1, "card-collected", "{player}", var4.name());
                           Effects.sound(var1, "minecraft:block.note_block.chime", 1.0F, 1.4F);
                           return;
                        }

                        return;
                     }
                  }
               }
            }
         }

         var2.remove();
      }
   }

   public void dropHeld(UUID var1, Location var2) {
      for (Entry var4 : this.cards.entrySet()) {
         VanDrop var5 = (VanDrop)var4.getValue();
         MatchPlayer var6 = this.match.player((UUID)var4.getKey());
         if (var1.equals(var5.holder) && !var5.expired && var6 != null) {
            if (var6.team() != null && var6.team().alive()) {
               VanDrop var7 = new VanDrop(System.currentTimeMillis());
               var4.setValue(var7);
               this.m124(var6, var7, var2);
               this.m79(var6, var2);
            } else {
               var5.expired = true;
            }
         }
      }
   }

   public boolean holds(UUID var1, UUID var2) {
      VanDrop var3 = this.cards.get(var2);
      return var3 != null && !var3.expired && var1.equals(var3.holder);
   }

   public boolean held(UUID var1) {
      VanDrop var2 = this.cards.get(var1);
      return var2 != null && !var2.expired && var2.holder != null;
   }

   public Location droppedAt(UUID var1) {
      VanDrop var2 = this.cards.get(var1);
      if (var2 != null && !var2.expired && var2.holder == null && this.active()) {
         if (var2.entity != null && var2.entity.isValid()) {
            var2.location = var2.entity.getLocation();
         }

         return var2.location;
      } else {
         return null;
      }
   }

   private List<UUID> m80(Player var1, MatchPlayer var2) {
      ArrayList var3 = new ArrayList();

      for (Entry var5 : this.cards.entrySet()) {
         VanDrop var6 = (VanDrop)var5.getValue();
         MatchPlayer var7 = this.match.player((UUID)var5.getKey());
         if (!var6.expired && var1.getUniqueId().equals(var6.holder) && var7 != null && !var7.alive()) {
            if (!var7.quit()) {
               if (var7.team() == var2.team()) {
                  var3.add((UUID)var5.getKey());
               }
            }
         }
      }

      return var3;
   }

   public void interrupt(Player var1) {
      this.cancel(var1);
   }

   public void tick() {
      if (this.active()) {
         ArrayList var1 = new ArrayList();

         for (MatchPlayer var3 : this.match.players()) {
            if (var3.alive()) {
               Player var4 = Bukkit.getPlayer(var3.uuid());
               if (var4 != null && var4.getWorld().equals(this.world)) {
                  VanHint var5 = this.m221(var4.getLocation());
                  lol.blazezroyale.van.Van var6 = this.channels.get(var4.getUniqueId());
                  if (var5 == null) {
                     if (var6 != null) {
                        this.cancel(var4);
                     }
                  } else if (!this.m80(var4, var3).isEmpty()) {
                     long var7 = System.currentTimeMillis();
                     if (var5.readyAt > var7) {
                        if (var6 != null) {
                           this.cancel(var4);
                        }

                        int var20;
                        int var22 = var20 = var5.hintTicks;
                        var5.hintTicks = (var20 | 1) + (var20 & 1);
                        if (var22 % 20 == 0) {
                           var4.sendActionBar(
                              TextCodec.component(
                                 TextFormat.replace(
                                    this.plugin.config().getString("reboot.cooldown-bar", "&cThis van is ready in &f{time}"),
                                    "{time}",
                                    TextFormat.time((int)Math.ceil((double)(var5.readyAt - var7) / 1000.0))
                                 )
                              )
                           );
                        }
                     } else if (!var4.isSneaking()) {
                        if (var6 != null) {
                           this.cancel(var4);
                        } else {
                           int var19;
                           int var21 = var19 = var5.hintTicks;
                           var5.hintTicks = (var19 | 1) + (var19 & 1);
                           if (var21 % 20 == 0) {
                              var4.sendActionBar(
                                 TextCodec.component(this.plugin.config().getString("reboot.hint-bar", "&#00C1FFHold shift to reboot your teammate"))
                              );
                           }
                        }
                     } else {
                        if (var6 == null || var6.van != var5) {
                           var6 = new lol.blazezroyale.van.Van(var5);
                           this.channels.put(var4.getUniqueId(), var6);
                           Effects.sound(var4, "minecraft:block.beacon.ambient", 1.0F, 1.6F);
                        }

                        int var13 = var6.ticks;
                        var6.ticks = (var13 | 1) + (var13 & 1);
                        if (var6.ticks % 4 == 0) {
                           int var9 = (int)Math.round(10.0 * (double)var6.ticks / (double)this.channelTicks);
                           String var10000 = "▮".repeat(Math.max(0, var9));
                           int var17 = 10;
                           String var10 = "&#00C1FF" + var10000 + "&8" + "▮".repeat(Math.max(0, var17 + ~var9 + 1));
                           int var14 = var6.ticks;
                           var17 = this.channelTicks;
                           double var11 = Math.max(0.0, (double)(var17 - var14) / 20.0);
                           var4.sendActionBar(
                              TextCodec.component(
                                 TextFormat.replace(
                                    this.plugin.config().getString("reboot.channel-bar", "&#00C1FFRebooting {bar} &7{time}s"),
                                    "{bar}",
                                    var10,
                                    "{time}",
                                    String.format(Locale.ROOT, "%.1f", var11)
                                 )
                              )
                           );
                           Effects.particle(this.world, "END_ROD", var5.location.clone().add(0.0, 1.2, 0.0), 2, 0.4, 0.02);
                        }

                        if (var6.ticks >= this.channelTicks) {
                           this.channels.remove(var4.getUniqueId());
                           var1.add(var4);
                        }
                     }
                  }
               }
            }
         }

         this.channels.keySet().removeIf(var1x -> {
            MatchPlayer var2 = this.match.player(var1x);
            return var2 == null || !var2.alive() || Bukkit.getPlayer(var1x) == null;
         });

         for (Player var16 : (java.util.Collection<Player>) (var1)) {
            this.m153(var16);
         }
      }
   }

   private void cancel(Player var1) {
      lol.blazezroyale.van.Van var2 = this.channels.remove(var1.getUniqueId());
      if (var2 != null && var2.ticks > 0) {
         this.plugin.messages().send(var1, "reboot-cancelled");
         var1.sendActionBar(Component.empty());
      }
   }

   private void m153(Player var1) {
      MatchPlayer var2 = this.match.player(var1.getUniqueId());
      if (var2 != null) {
         VanHint var3 = null;
         double var4 = Double.MAX_VALUE;

         for (VanHint var7 : this.vans) {
            double var8 = var7.location.distanceSquared(var1.getLocation());
            if (var8 < var4) {
               var4 = var8;
               var3 = var7;
            }
         }

         if (var3 != null) {
            int var10 = 0;

            for (UUID var12 : this.m80(var1, var2)) {
               if (this.match.reboot(var12, var1, var3.location)) {
                  this.cards.remove(var12);
                  var10++;
               }
            }

            var1.sendActionBar(Component.empty());
            if (var10 > 0) {
               var3.readyAt = System.currentTimeMillis() + (long)this.cooldownSeconds * 1000L;
               this.m41(var3);
               Effects.sound(var3.location, "minecraft:block.beacon.power_select", 1.5F, 1.2F);
            }
         }
      }
   }

   public void second() {
      long var1 = System.currentTimeMillis();

      for (Entry var4 : this.cards.entrySet()) {
         VanDrop var5 = (VanDrop)var4.getValue();
         if (var5.holder == null && !var5.expired && (var1 - var5.droppedAt >= (long)this.expireSeconds * 1000L || !this.active())) {
            var5.expired = true;
            if (var5.entity != null && var5.entity.isValid()) {
               var5.entity.remove();
            }

            MatchPlayer var6 = this.match.player((UUID)var4.getKey());
            if (var6 != null && var6.team() != null) {
               for (MatchPlayer var8 : var6.team().members()) {
                  Player var9 = Bukkit.getPlayer(var8.uuid());
                  if (var9 != null && var8.alive()) {
                     this.plugin.messages().send(var9, "card-expired", "{player}", var6.name());
                  }
               }
            }
         }
      }

      for (VanHint var11 : this.vans) {
         this.m41(var11);
      }
   }

   public boolean waiting(UUID var1) {
      VanDrop var2 = this.cards.get(var1);
      return var2 != null && !var2.expired && this.active();
   }

   private void m41(VanHint var1) {
      if (var1.hologram != null && var1.hologram.isValid()) {
         long var2 = System.currentTimeMillis();
         String var4;
         if (!this.active()) {
            var4 = this.plugin.config().getString("reboot.hologram.offline", "&cOffline");
         } else if (var1.readyAt > var2) {
            var4 = TextFormat.replace(
               this.plugin.config().getString("reboot.hologram.cooldown", "&7Ready in &f{time}"),
               "{time}",
               TextFormat.time((int)Math.ceil((double)(var1.readyAt - var2) / 1000.0))
            );
         } else {
            var4 = this.plugin.config().getString("reboot.hologram.ready", "&fHold shift inside with a card");
         }

         var1.hologram.text(TextCodec.lines(List.of(this.plugin.config().getString("reboot.hologram.title", "&#00C1FF&lREBOOT VAN"), var4)));
      }
   }

   public void cleanup() {
      for (VanHint var2 : this.vans) {
         if (var2.hologram != null) {
            var2.hologram.remove();
         }

         if (var2.chunk != null) {
            try {
               var2.chunk.removePluginChunkTicket(this.plugin);
            } catch (Throwable var4) {
            }
         }
      }

      for (VanDrop var6 : this.cards.values()) {
         if (var6.entity != null && var6.entity.isValid()) {
            var6.entity.remove();
         }
      }

      this.cards.clear();
      this.channels.clear();
   }
}
