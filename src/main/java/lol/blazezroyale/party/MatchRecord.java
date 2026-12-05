package lol.blazezroyale.party;

import java.util.List;

public record MatchRecord(int id, long time, String event, String mode, String map, int durationSeconds, List<TeamResult> entries) {
}
