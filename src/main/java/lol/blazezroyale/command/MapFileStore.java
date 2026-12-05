package lol.blazezroyale.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import lol.blazezroyale.game.MapMeta;
import lol.blazezroyale.van.FontBytes;
import lol.blazezroyale.world.ImageTiles;
import org.jetbrains.annotations.NotNull;

public final class MapFileStore {
   private MapFileStore() {
   }

   public static void store(@NotNull File var0, @NotNull MapMeta var1) throws IOException {
      File var2 = new File(var0, var1.id());
      Files.createDirectories(var2.toPath());
      ImageIO.write(var1.tab(), "png", new File(var2, "tab.png"));
      ImageIO.write(var1.mini(), "png", new File(var2, "mini.png"));
      Files.writeString(new File(var2, "meta.json").toPath(), var1.meta().toString(), StandardCharsets.UTF_8);
   }

   @NotNull
   public static byte[] merge(@NotNull byte[] var0, @NotNull File var1) {
      File[] var2 = var1.listFiles(File::isDirectory);
      if (var2 != null && var2.length != 0) {
         LinkedHashMap var3 = new LinkedHashMap();

         ZipEntry var5;
         try (ZipInputStream var4 = new ZipInputStream(new ByteArrayInputStream(var0))) {
            while ((var5 = var4.getNextEntry()) != null) {
               if (!var5.isDirectory()) {
                  var3.put(var5.getName(), var4.readAllBytes());
               }
            }
         } catch (IOException var20) {
            return var0;
         }

         JsonElement var21 = null;

         for (Entry var6 : (java.util.Collection<Entry>) (var3.entrySet())) {
            if (((String)var6.getKey()).startsWith("assets/royale/font/map_") && ((String)var6.getKey()).endsWith("_tab.json")) {
               JsonObject var7 = JsonParser.parseString(new String((byte[])var6.getValue(), StandardCharsets.UTF_8)).getAsJsonObject();
               var21 = var7.getAsJsonArray("providers").get(0);
               break;
            }
         }

         if (var21 == null) {
            return var0;
         } else {
            for (File var9 : var2) {
               String var10 = var9.getName();
               if (!var3.containsKey("assets/royale/maps/" + var10 + ".json")) {
                  try {
                     BufferedImage var11 = ImageIO.read(new File(var9, "tab.png"));
                     BufferedImage var12 = ImageIO.read(new File(var9, "mini.png"));
                     JsonObject var13 = JsonParser.parseString(Files.readString(new File(var9, "meta.json").toPath(), StandardCharsets.UTF_8))
                        .getAsJsonObject();
                     var3.put("assets/royale/textures/hud/map/" + var10 + "_tab.png", ImageTiles.tiles(var11, 1));
                     var3.put("assets/royale/textures/hud/map/" + var10 + "_mini.png", ImageTiles.tiles(var12, 2));
                     var3.put("assets/royale/font/map_" + var10 + "_tab.json", FontBytes.font(var21, var10, "tab"));
                     var3.put("assets/royale/font/map_" + var10 + "_mini.json", FontBytes.font(var21, var10, "mini"));
                     var13.addProperty("grid", 6);
                     var13.addProperty("tile", 192);
                     var13.addProperty("char", 58368);
                     var3.put("assets/royale/maps/" + var10 + ".json", var13.toString().getBytes(StandardCharsets.UTF_8));
                  } catch (RuntimeException | IOException var16) {
                  }
               }
            }

            ByteArrayOutputStream var24 = new ByteArrayOutputStream();

            try (ZipOutputStream var26 = new ZipOutputStream(var24)) {
               for (Entry var28 : (java.util.Collection<Entry>) (var3.entrySet())) {
                  ZipEntry var29 = new ZipEntry((String)var28.getKey());
                  var29.setTime(0L);
                  var26.putNextEntry(var29);
                  var26.write((byte[])var28.getValue());
                  var26.closeEntry();
               }
            } catch (IOException var18) {
               return var0;
            }

            return var24.toByteArray();
         }
      } else {
         return var0;
      }
   }
}
