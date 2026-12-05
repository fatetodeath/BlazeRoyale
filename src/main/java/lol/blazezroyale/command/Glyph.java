package lol.blazezroyale.command;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.TextColor;

public record Glyph(Key font, String character, String fallback, TextColor color) {
}
