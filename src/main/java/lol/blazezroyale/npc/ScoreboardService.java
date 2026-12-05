package lol.blazezroyale.npc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public final class ScoreboardService {
   public final Scoreboard scoreboard;
   public final Objective sidebar;
   public final Objective list;
   public final List<String> lines = new ArrayList<>();
   public final Map<String, Team> teams = new HashMap<>();
   public final Map<String, String> applied = new HashMap<>();
   public final Map<String, String> scores = new HashMap<>();
   public final Set<UUID> hidden = new HashSet<>();
   public String title = "";

   public ScoreboardService(Scoreboard var1, Objective var2, Objective var3) {
      this.scoreboard = var1;
      this.sidebar = var2;
      this.list = var3;
   }
}