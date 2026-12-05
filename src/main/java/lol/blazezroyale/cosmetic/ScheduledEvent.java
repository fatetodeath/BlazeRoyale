package lol.blazezroyale.cosmetic;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record ScheduledEvent(
   @NotNull LocalTime time, @NotNull Set<DayOfWeek> days, @Nullable String event, @Nullable String mode, @Nullable String map, int countdown
) {
}
