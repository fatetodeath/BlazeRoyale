package lol.blazezroyale.game;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.jetbrains.annotations.NotNull;

public record FakeIdentity(@NotNull String originalName, @NotNull String fakeName, @NotNull PlayerProfile originalProfile) {
}
