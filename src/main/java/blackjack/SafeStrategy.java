package blackjack;

public class SafeStrategy implements BlackjackStrategy {
    @Override
    public boolean shouldHit(BlackjackPlayer player) {
        // Simple: stop earlier to avoid busting
        return player.getHand().getValue() < 16;
    }
}

