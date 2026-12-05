package lol.blazezroyale.game;

import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import org.jetbrains.annotations.NotNull;

public record MapMeta(@NotNull String id, @NotNull BufferedImage tab, @NotNull BufferedImage mini, @NotNull JsonObject meta) {
}
