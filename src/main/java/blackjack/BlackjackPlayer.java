package blackjack;

public class BlackjackPlayer {
    private String name;
    private Hand hand;
    private int money;
    private int bet;
    private boolean standing;

    public BlackjackPlayer(String name, int money) {
        this.name = name;
        this.money = money;
        this.bet = 0;
        this.hand = new Hand();
        this.standing = false;
    }

    public void resetHand() {
        hand.clear();
        bet = 0;
        standing = false;
    }

    public void placeBet(int amount) {
        if (amount > money) {
            bet = money;
        } else {
            bet = amount;
        }
    }

    public void winBet() {
        money += bet;
    }

    public void loseBet() {
        money -= bet;
    }

    public void pushBet() {
        // Tie, no money changes
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public int getMoney() {
        return money;
    }

    public int getBet() {
        return bet;
    }

    public boolean isStanding() {
        return standing;
    }

    // Used for simple save/load support
    public void setMoney(int money) {
        this.money = money;
    }

    // Used for simple save/load support (expects a valid bet)
    public void setBet(int bet) {
        this.bet = bet;
    }

    public void stand() {
        standing = true;
    }

    public boolean isBust() {
        return hand.isBust();
    }
}