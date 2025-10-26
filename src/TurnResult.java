/**
 * Immutable result summary of a player's turn.
 */
public class TurnResult {
    private final boolean ok;
    private final String message;
    private final int pointsGained;

    /**
     * Create a new turn result.
     * @param ok true if action succeeded
     * @param message human-readable feedback
     * @param pointsGained points earned this turn (0 on failure/pass)
     */
    public TurnResult(boolean ok, String message, int pointsGained) {
        this.ok = ok;
        this.message = message;
        this.pointsGained = pointsGained;
    }

    /**
     * @return true if the turn action succeeded
     */
    public boolean isOk() { return ok; }

    /**
     * @return feedback message (error or success)
     */
    public String getMessage() { return message; }

    /**
     * @return points earned this turn (0 if none)
     */
    public int getPointsGained() { return pointsGained; }
}
