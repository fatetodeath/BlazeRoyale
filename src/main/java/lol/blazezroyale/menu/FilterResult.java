package lol.blazezroyale.menu;

import org.jetbrains.annotations.NotNull;

public record FilterResult(boolean flagged, @NotNull String censored) {
}
