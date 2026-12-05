package lol.blazezroyale.match;

import org.bukkit.entity.BlockDisplay;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record DisplayTransform(BlockDisplay display, Vector3f translation, Quaternionf rotation, Vector3f scale) {
}
