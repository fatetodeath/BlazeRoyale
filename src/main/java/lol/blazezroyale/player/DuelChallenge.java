package lol.blazezroyale.player;

import java.util.UUID;

public record DuelChallenge(UUID challenger, String modeId, long expires) {
}
