package lol.blazezroyale.player;

import org.bukkit.GameRule;

public final class GameRuleLookup {
   private GameRuleLookup() {
   }

   public static GameRule<?> find(String... patterns) {
      GameRule<?>[] rules;
      try {
         rules = GameRule.values();
      } catch (Throwable failure) {
         return null;
      }

      for (GameRule<?> rule : rules) {
         try {
            if (GlobMatch.matches(rule.getName(), patterns)) {
               return rule;
            }
         } catch (Throwable failure) {
            // a single broken rule must not abort the whole lookup
         }
      }

      return null;
   }
}
