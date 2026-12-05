package lol.blazezroyale.core;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.cosmetic.CosmeticItem;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.minigame.EntityAnimation;
import lol.blazezroyale.player.PlayerAccount;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HatEffects {
   public static final String HAT_TAG = "hat";
   private final RoyalePlugin plugin;
   private final Map<DeathAnimation, EntityAnimation> animations = new EnumMap<>(DeathAnimation.class);

   public HatEffects(RoyalePlugin var1) {
      this.plugin = var1;
   }

   private CosmeticItem m53(Player var1, CosmeticCategory var2) {
      PlayerAccount var3 = this.plugin.data().get(var1);
      String var4 = var3.selected(var2.id());
      CosmeticItem var5 = this.plugin.cosmetics().get(var2, var4);
      if (var5 == null) {
         return null;
      } else {
         return !var3.owns(var2.id(), var5.id()) && !var5.free(var1) ? null : var5;
      }
   }

   @Nullable
   public ItemStack hat(@NotNull Player var1) {
      CosmeticItem var2 = this.m53(var1, CosmeticCategory.HATS);
      if (var2 == null) {
         var2 = this.plugin.cosmetics().get(CosmeticCategory.HATS, this.plugin.config().getString("loadout.default-hat", ""));
      }

      if (var2 == null) {
         return null;
      } else {
         ItemStack var3 = var2.stack();
         ItemMeta var4 = var3.getItemMeta();
         if (var4 != null) {
            var4.displayName(TextCodec.item(this.plugin.menus().getString("cosmetics.hat-name", "&#FF5693{name}").replace("{name}", var2.name())));
            var3.setItemMeta(var4);
         }

         this.m228(var3);
         return ItemFactory.tagged(var3, this.plugin.keys().item(), "hat");
      }
   }

   private void m228(@NotNull ItemStack var1) {
      if (this.plugin.config().getBoolean("loadout.hat-armor.enabled", true) && !this.plugin.game().emptyStart()) {
         ItemMeta var2 = var1.getItemMeta();
         if (var2 != null) {
            this.m61(var2, Attribute.ARMOR, "hat_armor", this.plugin.config().getDouble("loadout.hat-armor.armor", 3.0));
            this.m61(var2, Attribute.ARMOR_TOUGHNESS, "hat_toughness", this.plugin.config().getDouble("loadout.hat-armor.toughness", 3.0));
            this.m61(var2, Attribute.KNOCKBACK_RESISTANCE, "hat_knockback", this.plugin.config().getDouble("loadout.hat-armor.knockback-resistance", 0.1));

            for (String var4 : this.plugin.config().getStringList("loadout.hat-armor.enchants")) {
               String[] var5 = var4.split(":");
               Enchantment var6 = (Enchantment)Registry.ENCHANTMENT.get(NamespacedKey.minecraft(var5[0].trim().toLowerCase(Locale.ROOT)));
               if (var6 != null) {
                  var2.addEnchant(var6, var5.length > 1 ? ItemFactory.parseInt(var5[1], 1) : 1, true);
               }
            }

            if (!var2.hasEnchantmentGlintOverride()) {
               var2.setEnchantmentGlintOverride(false);
            }

            var2.setUnbreakable(true);
            var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ATTRIBUTES});
            var1.setItemMeta(var2);
         }
      }
   }

   private void m61(@NotNull ItemMeta var1, @NotNull Attribute var2, @NotNull String var3, double var4) {
      if (var4 != 0.0) {
         var1.addAttributeModifier(var2, new AttributeModifier(new NamespacedKey(this.plugin, var3), var4, Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD));
      }
   }

   public boolean isHat(ItemStack var1) {
      return "hat".equals(ItemFactory.tag(var1, this.plugin.keys().item()));
   }

   public void kill(@Nullable Player var1, @Nullable Player var2, @NotNull Location var3) {
      CosmeticItem var4 = var1 == null ? null : this.m53(var1, CosmeticCategory.KILL_EFFECTS);
      if (var4 != null && var3.getWorld() != null) {
         DeathAnimation var5 = DeathAnimation.getByName(var4.effect());
         if (var5 == null) {
            Effects.particle(var3.getWorld(), var4.effect(), var3.clone().add(0.0, 1.0, 0.0), 30, 0.4, 0.05);
         } else {
            this.animations.computeIfAbsent(var5, var1x -> var1x.createAnimation(this.plugin)).play(var3, var2);
         }
      }
   }

   public void victory(final Player var1) {
      CosmeticItem var2 = this.m53(var1, CosmeticCategory.VICTORY_EFFECTS);
      final String var3 = var2 == null ? "FIREWORKS" : var2.effect().toUpperCase(Locale.ROOT);
      (new BukkitRunnable() {
         public int runs = 0;

         public void run() {
            if (var1.isOnline()) {
               int var6;
               int var10000 = var6 = this.runs;
               this.runs = (var6 | 1) + (var6 & 1);
               if (var10000 < 8) {
                  Location var1x = var1.getLocation();
                  ThreadLocalRandom var2 = ThreadLocalRandom.current();
                  Location var3x = var1x.clone().add(var2.nextDouble(-4.0, 4.0), 0.0, var2.nextDouble(-4.0, 4.0));
                  String var4 = var3;
                  switch (var4) {
                     case "LIGHTNING":
                        var1x.getWorld().strikeLightningEffect(var3x);
                        break;
                     case "DRAGON":
                        Effects.particle(var1x.getWorld(), "DRAGON_BREATH", var1x.clone().add(0.0, 1.0, 0.0), 60, 1.5, 0.02);
                        if (this.runs == 1) {
                           Effects.sound(var1x, "minecraft:entity.ender_dragon.growl", 2.0F, 1.0F);
                        }
                        break;
                     default:
                        HatEffects.this.firework(var3x);
                  }

                  return;
               }
            }

            this.cancel();
         }
      }).runTaskTimer(this.plugin, 0L, 10L);
   }

   private void firework(Location var1) {
      if (var1.getWorld() != null) {
         Firework var2 = (Firework)var1.getWorld()
            .spawn(
               var1,
               Firework.class,
               var1x -> {
                  FireworkMeta var2x = var1x.getFireworkMeta();
                  ThreadLocalRandom var3 = ThreadLocalRandom.current();
                  var2x.addEffect(
                     FireworkEffect.builder()
                        .with(Type.values()[var3.nextInt(Type.values().length)])
                        .withColor(new Color[]{Color.fromRGB(var3.nextInt(16777215)), Color.fromRGB(11032055)})
                        .withFade(Color.WHITE)
                        .trail(true)
                        .flicker(var3.nextBoolean())
                        .build()
                  );
                  var2x.setPower(1);
                  var1x.setFireworkMeta(var2x);
                  var1x.getPersistentDataContainer().set(this.plugin.keys().item(), PersistentDataType.STRING, "cosmetic");
               }
            );
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (var2.isValid()) {
               var2.detonate();
            }
         }, 18L);
      }
   }
}
