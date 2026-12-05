package lol.blazezroyale.game;

public record ChestKey(int x, int y, int z, int tier) {
   public long key() {
      return GameMap.pack(this.x, this.y, this.z);
   }
}
