package lol.blazezroyale.command;

public final class ChunkKey {
   private ChunkKey() {
   }

   public static long chunkKey(int var0, int var1) {
      return (long)var0 << 32 ^ (long)var1 & 4294967295L;
   }
}
