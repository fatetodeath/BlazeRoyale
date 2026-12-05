package lol.blazezroyale.party;

import lol.blazezroyale.van.DurationTicks;
import net.kyori.adventure.title.Title.Times;

public record TitleTiming(int fadeIn, int stay, int fadeOut) {
   public Times toAdventure() {
      return Times.times(DurationTicks.ticks(this.fadeIn), DurationTicks.ticks(this.stay), DurationTicks.ticks(this.fadeOut));
   }
}
