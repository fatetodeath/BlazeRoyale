package lol.blazezroyale.mapart;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Set;

public final class MapFileOps {
   private static final Set<String> SKIPPED = Set.of("session.lock", "uid.dat", "metadata.dat");

   private MapFileOps() {
   }

   public static void copy(File var0, File var1) throws IOException {
      final Path var2 = var0.toPath();
      final Path var3 = var1.toPath();
      Files.walkFileTree(var2, new SimpleFileVisitor<Path>() {
         public FileVisitResult preVisitDirectory(Path var1, BasicFileAttributes var2x) throws IOException {
            Files.createDirectories(var3.resolve(var2.relativize(var1).toString()));
            return FileVisitResult.CONTINUE;
         }

         public FileVisitResult visitFile(Path var1, BasicFileAttributes var2x) throws IOException {
            if (!MapFileOps.SKIPPED.contains(var1.getFileName().toString())) {
               Files.copy(var1, var3.resolve(var2.relativize(var1).toString()), StandardCopyOption.REPLACE_EXISTING);
            }

            return FileVisitResult.CONTINUE;
         }
      });
   }

   public static void delete(File var0) throws IOException {
      if (var0 != null && var0.exists()) {
         Files.walkFileTree(var0.toPath(), new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path var1, BasicFileAttributes var2) throws IOException {
               Files.deleteIfExists(var1);
               return FileVisitResult.CONTINUE;
            }

            public FileVisitResult postVisitDirectory(Path var1, IOException var2) throws IOException {
               Files.deleteIfExists(var1);
               return FileVisitResult.CONTINUE;
            }
         });
      }
   }
}
