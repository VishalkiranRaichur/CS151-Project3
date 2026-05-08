package blackjack;

public class ComputerPlayer extends BlackjackPlayer {
    private BlackjackStrategy strategy;

    public ComputerPlayer(String name, int money, BlackjackStrategy strategy) {
        super(name, money);
        this.strategy = strategy;
    }

    public boolean shouldHit() {
        if (strategy == null) {
            // Default behavior if no strategy was assigned
            return getHand().getValue() < 16;
        }
        return strategy.shouldHit(this);
    }

    public BlackjackStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(BlackjackStrategy strategy) {
        this.strategy = strategy;
    }
}

