package blackjack;

public class RiskyStrategy implements BlackjackStrategy {
    @Override
    public boolean shouldHit(BlackjackPlayer player) {
        // Simple: hit more aggressively
        return player.getHand().getValue() < 18;
    }
}

