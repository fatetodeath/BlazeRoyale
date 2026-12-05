package lol.blazezroyale.party;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class PartyManager {
   private final RoyalePlugin plugin;
   private final Map<UUID, Party> parties = new HashMap<>();
   private final Map<UUID, Map<UUID, Long>> invites = new HashMap<>();
   private int nextNumber = 1;

   public PartyManager(RoyalePlugin var1) {
      this.plugin = var1;
   }

   private int size() {
      MatchManager var1 = this.plugin.game();
      return var1.mode() == null ? 1 : var1.mode().teamSize();
   }

   private boolean m54() {
      MatchPhase var1 = this.plugin.game().state();
      return var1 == MatchPhase.COUNTDOWN || var1 == MatchPhase.TEAM_SELECT;
   }

   public Party party(UUID var1) {
      return this.parties.get(var1);
   }

   public List<UUID> members(UUID var1) {
      Party var2 = this.parties.get(var1);
      return (List<UUID>)(var2 == null ? List.of(var1) : new ArrayList<>(var2.members));
   }

   public boolean isLeader(UUID var1) {
      Party var2 = this.parties.get(var1);
      return var2 == null || var2.leader.equals(var1);
   }

   public PartyStatus invite(Player var1, Player var2) {
      if (!this.m54()) {
         return PartyStatus.CLOSED;
      } else if (this.size() <= 1) {
         return PartyStatus.SOLO;
      } else if (var1.equals(var2)) {
         return PartyStatus.SELF;
      } else {
         Party var3 = this.parties.get(var1.getUniqueId());
         if (var3 != null && var3.members.contains(var2.getUniqueId())) {
            return PartyStatus.ALREADY;
         } else if (var3 != null && var3.members.size() >= this.size()) {
            return PartyStatus.FULL;
         } else {
            long var4 = System.currentTimeMillis() + (long)this.plugin.config().getInt("teams.invite-expire", 60) * 1000L;
            this.invites.computeIfAbsent(var2.getUniqueId(), var0 -> new LinkedHashMap<>()).put(var1.getUniqueId(), var4);
            return PartyStatus.OK;
         }
      }
   }

   public PartyStatus accept(Player var1, UUID var2) {
      if (!this.m54()) {
         return PartyStatus.CLOSED;
      } else if (this.size() <= 1) {
         return PartyStatus.SOLO;
      } else {
         Map var3 = this.invites.get(var1.getUniqueId());
         Long var4 = var3 == null ? null : (Long)var3.get(var2);
         if (var4 != null && var4 >= System.currentTimeMillis() && Bukkit.getPlayer(var2) != null) {
            Party var5 = this.parties.get(var2);
            if (var5 != null) {
               if (var5.members.contains(var1.getUniqueId())) {
                  var3.remove(var2);
                  return PartyStatus.ALREADY;
               }
            }

            if (var5 != null && var5.members.size() >= this.size()) {
               return PartyStatus.FULL;
            } else {
               var3.remove(var2);
               this.leave(var1.getUniqueId(), false);
               if (var5 == null) {
                  int var6;
                  int var10003 = var6 = this.nextNumber;
                  this.nextNumber = (var6 | 1) + (var6 & 1);
                  var5 = new Party(var2, var10003);
                  this.parties.put(var2, var5);
               }

               var5.members.add(var1.getUniqueId());
               this.parties.put(var1.getUniqueId(), var5);
               return PartyStatus.OK;
            }
         } else {
            if (var3 != null) {
               var3.remove(var2);
            }

            return PartyStatus.NO_INVITE;
         }
      }
   }

   public PartyStatus deny(Player var1, UUID var2) {
      Map var3 = this.invites.get(var1.getUniqueId());
      return var3 != null && var3.remove(var2) != null ? PartyStatus.OK : PartyStatus.NO_INVITE;
   }

   public PartyStatus kick(Player var1, UUID var2) {
      if (!this.m54()) {
         return PartyStatus.CLOSED;
      } else {
         Party var3 = this.parties.get(var1.getUniqueId());
         if (var3 != null && var3.members.contains(var2)) {
            if (!var3.leader.equals(var1.getUniqueId())) {
               return PartyStatus.NOT_LEADER;
            } else {
               this.leave(var2, true);
               return PartyStatus.OK;
            }
         } else {
            return PartyStatus.NONE;
         }
      }
   }

   public List<UUID> leave(UUID var1, boolean var2) {
      Party var3 = this.parties.remove(var1);
      if (var3 == null) {
         return List.of();
      } else {
         var3.members.remove(var1);
         ArrayList var4 = new ArrayList<>(var3.members);
         if (var3.members.size() <= 1) {
            for (UUID var6 : var3.members) {
               this.parties.remove(var6);
            }
         } else if (var3.leader.equals(var1)) {
            var3.leader = var3.members.iterator().next();
         }

         Player var10 = Bukkit.getPlayer(var1);
         String var11 = var10 == null ? "?" : var10.getName();

         for (UUID var8 : (java.util.Collection<UUID>) (var4)) {
            Player var9 = Bukkit.getPlayer(var8);
            if (var9 != null) {
               this.plugin.messages().send(var9, "team-left", "{player}", var11);
            }
         }

         return var4;
      }
   }

   public boolean invited(UUID var1, UUID var2) {
      Map var3 = this.invites.get(var1);
      Long var4 = var3 == null ? null : (Long)var3.get(var2);
      if (var4 != null) {
         if (var4 >= System.currentTimeMillis()) {
            if (Bukkit.getPlayer(var2) != null) {
               return true;
            }
         }
      }

      return false;
   }

   public int number(UUID var1) {
      Party var2 = this.parties.get(var1);
      return var2 == null ? 0 : var2.number;
   }

   public int highestNumber() {
      int var1 = this.nextNumber;
      return var1 + -2 + 1;
   }

   public List<UUID> inviters(UUID var1) {
      Map<UUID, Long> var2 = this.invites.get(var1);
      if (var2 == null) {
         return List.of();
      } else {
         long var3 = System.currentTimeMillis();
         var2.entrySet().removeIf(entry -> entry.getValue() < var3 || Bukkit.getPlayer(entry.getKey()) == null);
         return new ArrayList<>(var2.keySet());
      }
   }

   public void quit(UUID var1) {
      this.leave(var1, true);
      this.invites.remove(var1);

      for (Map var3 : this.invites.values()) {
         var3.remove(var1);
      }
   }

   public void trim(int var1) {
      for (Party var3 : new ArrayList<>(new LinkedHashSet<>(this.parties.values()))) {
         while (var3.members.size() > var1) {
            UUID var4 = null;

            for (UUID var6 : var3.members) {
               var4 = var6;
            }

            if (var4 == null) {
               break;
            }

            this.leave(var4, false);
         }
      }
   }

   public void retain(Set<UUID> var1) {
      for (UUID var3 : new ArrayList<>(this.parties.keySet())) {
         if (!var1.contains(var3)) {
            this.leave(var3, false);
         }
      }
   }

   public List<Set<UUID>> groups() {
      ArrayList<Party> var1 = new ArrayList<>(new LinkedHashSet<>(this.parties.values()));
      var1.sort((var0, var1x) -> Integer.compare(var0.number, var1x.number));
      ArrayList<Set<UUID>> var2 = new ArrayList<>();

      for (Party var4 : var1) {
         var2.add(new LinkedHashSet<>(var4.members));
      }

      return var2;
   }

   public void clear() {
      this.parties.clear();
      this.invites.clear();
      this.nextNumber = 1;
   }
}
