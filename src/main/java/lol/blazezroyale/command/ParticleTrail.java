package lol.blazezroyale.command;

import java.util.ArrayList;
import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.minigame.EntityAnimation;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public final class ParticleTrail extends EntityAnimation {
   public ParticleTrail(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.GRAVESTONE);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1);
      var3.setPitch(0.0F);
      ArrayList var4 = new ArrayList();
      var4.add(this.block(var3, Material.POLISHED_ANDESITE, -0.4F, -1.35F, -0.6F, 0.8F, 1.05F, 0.18F));
      var4.add(this.block(var3, Material.POLISHED_ANDESITE, -0.3F, -0.30000007F, -0.6F, 0.6F, 0.14F, 0.18F));
      var4.add(this.block(var3, Material.MOSSY_COBBLESTONE, -0.48F, -1.35F, -0.66F, 0.96F, 0.16F, 0.3F));
      BlockDisplay var5 = this.block(var3, Material.COARSE_DIRT, -0.45F, 0.0F, -0.42F, 0.9F, 0.001F, 1.25F);
      TextDisplay var6 = (TextDisplay)var3.getWorld()
         .spawn(
            var3,
            TextDisplay.class,
            var1x -> {
               var1x.text(
                  ((TextComponent)Component.text("R.I.P", NamedTextColor.DARK_GRAY, new TextDecoration[]{TextDecoration.BOLD}).append(Component.newline()))
                     .append(Component.text(var2 == null ? "" : var2.getName(), NamedTextColor.GRAY))
               );
               var1x.setBillboard(Billboard.FIXED);
               var1x.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
               var1x.setShadowed(false);
               var1x.setPersistent(false);
               var1x.setTransformation(
                  new Transformation(new Vector3f(0.0F, -0.90000004F, -0.415F), new AxisAngle4f(), new Vector3f(0.55F, 0.55F, 0.55F), new AxisAngle4f())
               );
            }
         );
      this.track(var6);
      var4.add(var6);
      this.later(1L, () -> {
         this.m64(var4, 1.35F, 22);
         animate(var5, transformation(-0.45F, 0.0F, -0.42F, 0.9F, 0.16F, 1.25F, 0.0F), 22);
      });

      for (byte var7 = 0; var7 < 22; var7 += 3) {
         this.later((long)((var7 ^ 1) + ((var7 & 1) << 1)), () -> {
            blockBurst(var3.clone().add(0.0, 0.2, -0.5), Material.COARSE_DIRT, 10, 0.3);
            sound(var3, "minecraft:block.rooted_dirt.break", 0.8F, 0.7F);
         });
      }

      this.later(24L, () -> sound(var3, "minecraft:block.bell.use", 1.2F, 0.5F));
      this.later(110L, () -> {
         this.m64(var4, -1.35F, 20);
         animate(var5, transformation(-0.45F, 0.0F, -0.42F, 0.9F, 0.001F, 1.25F, 0.0F), 20);
         sound(var3, "minecraft:block.rooted_dirt.break", 0.8F, 0.5F);
      });
      this.later(131L, () -> {
         this.remove(var4);
         this.remove(new Entity[]{var5});
      });
   }

   private void m64(@NotNull List<Display> var1, float var2, int var3) {
      for (Display var5 : var1) {
         Transformation var6 = var5.getTransformation();
         Vector3f var7 = new Vector3f(var6.getTranslation()).add(0.0F, var2, 0.0F);
         var5.setInterpolationDelay(0);
         var5.setInterpolationDuration(var3);
         var5.setTransformation(new Transformation(var7, var6.getLeftRotation(), var6.getScale(), var6.getRightRotation()));
      }
   }
}
