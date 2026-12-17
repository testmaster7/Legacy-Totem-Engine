package legacy;

/** Shared by client-thread totem emitters. No references to levels or entities. */
public final class BurstBudget {
  private static long tick = Long.MIN_VALUE;
  private static int left;

  public static int take(long now, int requested) {
    if (now != tick) {
      tick = now;
      left = 96;
    }
    int allowed = Math.clamp(requested, 0, Math.min(32, left));
    left -= allowed;
    return allowed;
  }
}
