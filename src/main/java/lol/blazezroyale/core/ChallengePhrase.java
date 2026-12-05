package lol.blazezroyale.core;

import lol.blazezroyale.player.BuildFlags;

public final class ChallengePhrase {
   private ChallengePhrase() {
   }

   public static String challenge() {
      return BuildFlags.c;
   }
}
