package lol.blazezroyale.game;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.BlockVector;

public final class GameMap {
   private final String id;
   private String world;
   private double centerX;
   private double centerZ;
   private int radius;
   private int busHeight;
   private final List<Zone> pois = new ArrayList<>();
   private final Map<Long, ChestKey> chests = new LinkedHashMap<>();
   private final List<BlockVector> vans = new ArrayList<>();
   private final List<EntityLocation> spawns = new ArrayList<>();
   private final List<String> events = new ArrayList<>();
   private String preview = "";
   private SpawnPoint prelobby;
   private MapWall picker;

   public GameMap(String var1, String var2, double var3, double var5, int var7) {
      this.id = var1.toLowerCase(Locale.ROOT);
      this.world = var2;
      this.centerX = var3;
      this.centerZ = var5;
      this.radius = var7;
   }

   public static long pack(int var0, int var1, int var2) {
      return (long)(var0 & 67108863) << 38 | (long)(var2 + 67108863 - (var2 | 67108863)) << 12 | (long)(var1 + 4095 - (var1 | 4095));
   }

   public String id() {
      return this.id;
   }

   public String world() {
      return this.world;
   }

   public void world(String var1) {
      this.world = var1;
   }

   public double centerX() {
      return this.centerX;
   }

   public double centerZ() {
      return this.centerZ;
   }

   public void center(double var1, double var3) {
      this.centerX = var1;
      this.centerZ = var3;
      this.preview = "";
   }

   public int radius() {
      return this.radius;
   }

   public void radius(int var1) {
      this.radius = Math.max(16, var1);
      this.preview = "";
   }

   public int busHeight() {
      return this.busHeight;
   }

   public void busHeight(int var1) {
      this.busHeight = var1;
   }

   public List<Zone> pois() {
      return this.pois;
   }

   public Zone poi(String var1) {
      for (Zone var3 : this.pois) {
         if (var3.name().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   public Collection<ChestKey> chests() {
      return this.chests.values();
   }

   public ChestKey chest(int var1, int var2, int var3) {
      return this.chests.get(pack(var1, var2, var3));
   }

   public void putChest(ChestKey var1) {
      this.chests.put(var1.key(), var1);
   }

   public ChestKey removeChest(int var1, int var2, int var3) {
      return this.chests.remove(pack(var1, var2, var3));
   }

   public List<BlockVector> vans() {
      return this.vans;
   }

   public List<EntityLocation> spawns() {
      return this.spawns;
   }

   public List<String> events() {
      return this.events;
   }

   public boolean supports(String var1) {
      return this.events.isEmpty() || this.events.contains(var1);
   }

   public SpawnPoint prelobby() {
      return this.prelobby;
   }

   public void prelobby(SpawnPoint var1) {
      this.prelobby = var1;
   }

   public MapWall picker() {
      return this.picker;
   }

   public void picker(MapWall var1) {
      this.picker = var1;
   }

   public String preview() {
      return this.preview;
   }

   public void preview(String var1) {
      this.preview = var1 == null ? "" : var1;
   }

   public Location center(World var1, double var2) {
      return new Location(var1, this.centerX, var2, this.centerZ);
   }
}
