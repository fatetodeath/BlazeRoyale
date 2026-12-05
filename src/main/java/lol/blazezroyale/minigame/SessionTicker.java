package lol.blazezroyale.minigame;

import lol.blazez.royale.RoyalePlugin;
import org.jetbrains.annotations.NotNull;

public final class SessionTicker implements Runnable {
   private final RoyalePlugin royalePlugin;

   public SessionTicker(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Override
   public void run() {
      this.royalePlugin.getLobbyService().tick();
   }
}
