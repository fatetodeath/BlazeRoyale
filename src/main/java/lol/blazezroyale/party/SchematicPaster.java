package lol.blazezroyale.party;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public final class SchematicPaster {
   private SchematicPaster() {
   }

   public static void paste(@NotNull File var0, @NotNull World var1, int var2) throws IOException {
      ClipboardFormat var3 = ClipboardFormats.findByFile(var0);
      if (var3 == null) {
         throw new IOException("Unknown schematic format.");
      } else {
         ClipboardReader var5 = var3.getReader(new FileInputStream(var0));

         Clipboard var4;
         try {
            var4 = var5.read();
         } catch (Throwable var15) {
            if (var5 != null) {
               try {
                  var5.close();
               } catch (Throwable var13) {
                  var15.addSuppressed(var13);
               }
            }

            throw var15;
         }

         if (var5 != null) {
            var5.close();
         }

         BlockVector3 var17 = var4.getMinimumPoint();
         BlockVector3 var6 = var4.getDimensions();
         BlockVector3 var7 = BlockVector3.at(-var6.x() / 2, var2, -var6.z() / 2);
         BlockVector3 var8 = var7.add(var4.getOrigin().subtract(var17));

         try {
            EditSession var9 = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(var1));

            try {
               Operation var10 = new ClipboardHolder(var4).createPaste(var9).to(var8).ignoreAirBlocks(false).build();
               Operations.complete(var10);
            } catch (Throwable var14) {
               if (var9 != null) {
                  try {
                     var9.close();
                  } catch (Throwable var12) {
                     var14.addSuppressed(var12);
                  }
               }

               throw var14;
            }

            if (var9 != null) {
               var9.close();
            }
         } catch (Exception var16) {
            throw new IOException(var16.getMessage(), var16);
         }
      }
   }
}
