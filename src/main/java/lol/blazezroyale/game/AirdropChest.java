package lol.blazezroyale.game;

import org.bukkit.block.data.BlockData;
import org.bukkit.entity.TextDisplay;

public final class AirdropChest {
   public final int x;
   public final int y;
   public final int z;
   public final int tier;
   public int generation = -1;
   public boolean looted;
   public boolean opened;
   public boolean airdrop;
   public boolean scattered;
   public TextDisplay hologram;
   public BlockData removedData;
   public int idle;

   public AirdropChest(int var1, int var2, int var3, int var4) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
      this.tier = var4;
   }
}
