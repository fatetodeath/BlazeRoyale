package lol.blazezroyale.command;

import java.util.List;
import java.util.function.Supplier;
import lol.blazezroyale.party.TitleTiming;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class TitleSequence {
   private TitleSequence() {
   }

   public static void play(
      Plugin plugin,
      Supplier<List<Player>> viewers,
      List<Component> frames,
      Supplier<Component> subtitle,
      int interval,
      TitleTiming first,
      TitleTiming mid,
      TitleTiming last,
      Runnable onFinish
   ) {
      new BukkitRunnable() {
         public int frame;

         @Override
         public void run() {
            if (this.frame >= frames.size()) {
               if (onFinish != null) {
                  onFinish.run();
               }

               this.cancel();
            } else {
               TitleTiming timing;
               if (this.frame == 0) {
                  timing = first;
               } else {
                  timing = this.frame == frames.size() - 1 ? last : mid;
               }

               Component title = frames.get(this.frame);
               Component sub = subtitle.get();

               for (Player player : viewers.get()) {
                  player.showTitle(Title.title(Branding.forViewer(player, title), Branding.forViewer(player, sub), timing.toAdventure()));
               }

               this.frame++;
            }
         }
      }.runTaskTimer(plugin, 0L, (long)interval);
   }
}
