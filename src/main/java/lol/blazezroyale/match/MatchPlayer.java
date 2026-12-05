package lol.blazezroyale.match;

import java.util.UUID;
import lol.blazezroyale.player.Team;
import org.bukkit.Location;

public final class MatchPlayer {
   private final UUID uuid;
   private final String name;
   private Team team;
   private boolean alive = true;
   private boolean quit;
   private boolean disconnected;
   private Location lastLocation;
   private boolean airborne;
   private int kills;
   private int armorLevel;
   private int killsTowardUpgrade;
   private int pops;
   private int coins;
   private int ratingChange;
   private boolean rewarded;
   private boolean returned;
   private boolean thanked;
   private boolean kitGiven;
   private int xpEarned;
   private UUID lastAttacker;
   private long lastAttackTime;
   private long fallProtectionUntil;
   private long pearlsBlockedUntil;
   private int rebooted;

   public MatchPlayer(UUID var1, String var2) {
      this.uuid = var1;
      this.name = var2;
   }

   public UUID uuid() {
      return this.uuid;
   }

   public String name() {
      return this.name;
   }

   public Team team() {
      return this.team;
   }

   public void team(Team var1) {
      this.team = var1;
   }

   public boolean alive() {
      return this.alive;
   }

   public void alive(boolean var1) {
      this.alive = var1;
   }

   public boolean quit() {
      return this.quit;
   }

   public void quit(boolean var1) {
      this.quit = var1;
   }

   public boolean disconnected() {
      return this.disconnected;
   }

   public void disconnected(boolean var1) {
      this.disconnected = var1;
   }

   public Location lastLocation() {
      return this.lastLocation;
   }

   public void lastLocation(Location var1) {
      this.lastLocation = var1;
   }

   public boolean airborne() {
      return this.airborne;
   }

   public void airborne(boolean var1) {
      this.airborne = var1;
   }

   public int kills() {
      return this.kills;
   }

   public void addKill() {
      int var1 = this.kills;
      this.kills = (var1 ^ 1) + ((var1 & 1) << 1);
   }

   public int armorLevel() {
      return this.armorLevel;
   }

   public void armorLevel(int var1) {
      this.armorLevel = var1;
   }

   public int killsTowardUpgrade() {
      return this.killsTowardUpgrade;
   }

   public void killsTowardUpgrade(int var1) {
      this.killsTowardUpgrade = var1;
   }

   public int pops() {
      return this.pops;
   }

   public void addPop() {
      int var1 = this.pops;
      this.pops = (var1 | 1) + (var1 & 1);
   }

   public int coins() {
      return this.coins;
   }

   public void addCoins(int var1) {
      int var2 = this.coins;
      this.coins = (var2 ^ var1) + ((var2 & var1) << 1);
   }

   public int ratingChange() {
      return this.ratingChange;
   }

   public void ratingChange(int var1) {
      this.ratingChange = var1;
   }

   public boolean rewarded() {
      return this.rewarded;
   }

   public void rewarded(boolean var1) {
      this.rewarded = var1;
   }

   public boolean returned() {
      return this.returned;
   }

   public void returned(boolean var1) {
      this.returned = var1;
   }

   public boolean kitGiven() {
      return this.kitGiven;
   }

   public void kitGiven(boolean var1) {
      this.kitGiven = var1;
   }

   public boolean thanked() {
      return this.thanked;
   }

   public void thanked(boolean var1) {
      this.thanked = var1;
   }

   public int xpEarned() {
      return this.xpEarned;
   }

   public void addXp(int var1) {
      int var2 = this.xpEarned;
      this.xpEarned = (var2 ^ var1) + ((var2 & var1) << 1);
   }

   public UUID lastAttacker(long var1, long var3) {
      if (this.lastAttacker != null) {
         if (var1 - this.lastAttackTime <= var3) {
            return this.lastAttacker;
         }
      }

      return null;
   }

   public void attackedBy(UUID var1, long var2) {
      this.lastAttacker = var1;
      this.lastAttackTime = var2;
   }

   public boolean fallProtected(long var1) {
      return var1 < this.fallProtectionUntil;
   }

   public void protectFall(long var1) {
      this.fallProtectionUntil = Math.max(this.fallProtectionUntil, var1);
   }

   public boolean pearlsBlocked(long var1) {
      return var1 < this.pearlsBlockedUntil;
   }

   public long pearlsBlockedUntil() {
      return this.pearlsBlockedUntil;
   }

   public void blockPearls(long var1) {
      this.pearlsBlockedUntil = Math.max(this.pearlsBlockedUntil, var1);
   }

   public int rebooted() {
      return this.rebooted;
   }

   public void addRebooted() {
      int var1 = this.rebooted;
      this.rebooted = (var1 | 1) + (var1 & 1);
   }
}
