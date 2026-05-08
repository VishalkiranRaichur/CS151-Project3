package blackjack;

import java.util.ArrayList;

public class BlackjackGame {

    private Deck deck;
    private ArrayList<BlackjackPlayer> players;
    private BlackjackPlayer dealer;
    private int currentTurn;
    private boolean roundOver;

    private static final String SAVE_PREFIX = "BJ_SAVE_V1";

    public BlackjackGame() {
        deck = new Deck();
        players = new ArrayList<>();

        players.add(new BlackjackPlayer("Human Player", 1000));
        players.add(new ComputerPlayer("Computer 1", 1000, new SafeStrategy()));
        players.add(new ComputerPlayer("Computer 2", 1000, new RiskyStrategy()));

        dealer = new BlackjackPlayer("Dealer", 0);

        currentTurn = 0;
        roundOver = true;
    }

    // Format (student-friendly, delimiter based):
    // BJ_SAVE_V1|roundOver=0|P0:money=1000,bet=50,cards=A:Spades,10:Hearts|P1:money=...|P2:money=...|D:cards=K:Clubs,7:Diamonds
    public String saveState() {
        StringBuilder sb = new StringBuilder();
        sb.append(SAVE_PREFIX);
        sb.append("|roundOver=").append(roundOver ? "1" : "0");

        for (int i = 0; i < players.size(); i++) {
            BlackjackPlayer p = players.get(i);
            sb.append("|P").append(i).append(":");
            sb.append("money=").append(p.getMoney()).append(",");
            sb.append("bet=").append(p.getBet()).append(",");
            sb.append("cards=").append(encodeCards(p.getHand()));
        }

        sb.append("|D:");
        sb.append("cards=").append(encodeCards(dealer.getHand()));

        return sb.toString();
    }

    public void loadState(String save) {
        if (save == null) {
            throw new IllegalArgumentException("Save string is null");
        }

        String trimmed = save.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Save string is empty");
        }

        String[] parts = trimmed.split("\\|");
        if (parts.length < 3) {
            throw new IllegalArgumentException("Save string is too short");
        }

        if (!SAVE_PREFIX.equals(parts[0])) {
            throw new IllegalArgumentException("Save string version not recognized");
        }

        Boolean loadedRoundOver = null;
        int[] loadedMoney = new int[players.size()];
        int[] loadedBet = new int[players.size()];
        Hand[] loadedHands = new Hand[players.size()];
        for (int i = 0; i < players.size(); i++) {
            loadedHands[i] = new Hand();
        }

        Hand loadedDealerHand = new Hand();

        for (int i = 1; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.startsWith("roundOver=")) {
                String val = part.substring("roundOver=".length()).trim();
                loadedRoundOver = "1".equals(val) || "true".equalsIgnoreCase(val);
                continue;
            }

            if (part.startsWith("P")) {
                int colonIndex = part.indexOf(':');
                if (colonIndex == -1) {
                    continue;
                }

                String playerId = part.substring(0, colonIndex); // like P0
                int playerIndex = parsePlayerIndex(playerId);
                if (playerIndex < 0 || playerIndex >= players.size()) {
                    continue;
                }

                String payload = part.substring(colonIndex + 1);
                parsePlayerPayload(payload, loadedHands[playerIndex], playerIndex, loadedMoney, loadedBet);
                continue;
            }

            if (part.startsWith("D:")) {
                String payload = part.substring(2);
                parseDealerPayload(payload, loadedDealerHand);
            }
        }

        if (loadedRoundOver == null) {
            throw new IllegalArgumentException("Missing roundOver in save string");
        }

        // Apply loaded state
        roundOver = loadedRoundOver;
        currentTurn = 0;

        for (int i = 0; i < players.size(); i++) {
            BlackjackPlayer p = players.get(i);
            p.resetHand();
            p.setMoney(loadedMoney[i]);
            p.setBet(loadedBet[i]);
            copyHand(loadedHands[i], p.getHand());
        }

        dealer.resetHand();
        copyHand(loadedDealerHand, dealer.getHand());

        // The deck is reset so the game can continue safely after loading.
        deck.reset();
    }

    private int parsePlayerIndex(String playerId) {
        try {
            return Integer.parseInt(playerId.substring(1));
        } catch (Exception e) {
            return -1;
        }
    }

    private void parsePlayerPayload(String payload, Hand targetHand, int idx, int[] loadedMoney, int[] loadedBet) {
        String[] fields = payload.split(",");
        for (String field : fields) {
            String f = field.trim();
            if (f.startsWith("money=")) {
                loadedMoney[idx] = Integer.parseInt(f.substring("money=".length()).trim());
            } else if (f.startsWith("bet=")) {
                loadedBet[idx] = Integer.parseInt(f.substring("bet=".length()).trim());
            } else if (f.startsWith("cards=")) {
                String cardsStr = f.substring("cards=".length()).trim();
                decodeCards(cardsStr, targetHand);
            }
        }
    }

    private void parseDealerPayload(String payload, Hand targetHand) {
        String[] fields = payload.split(",");
        for (String field : fields) {
            String f = field.trim();
            if (f.startsWith("cards=")) {
                String cardsStr = f.substring("cards=".length()).trim();
                decodeCards(cardsStr, targetHand);
            }
        }
    }

    private String encodeCards(Hand hand) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hand.getCards().size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(hand.getCards().get(i).toSaveToken());
        }
        return sb.toString();
    }

    private void decodeCards(String cardsStr, Hand targetHand) {
        targetHand.clear();

        if (cardsStr == null || cardsStr.isEmpty()) {
            return;
        }

        String[] cardTokens = cardsStr.split(",");
        for (String token : cardTokens) {
            String t = token.trim();
            if (!t.isEmpty()) {
                targetHand.addCard(Card.fromSaveToken(t));
            }
        }
    }

    private void copyHand(Hand from, Hand to) {
        to.clear();
        for (Card c : from.getCards()) {
            to.addCard(new Card(c.getRank(), c.getSuit()));
        }
    }

    public void startRound(int humanBet) {
        deck.reset();

        for (BlackjackPlayer player : players) {
            player.resetHand();
            player.placeBet(100);
        }

        players.get(0).placeBet(humanBet);
        dealer.resetHand();

        for (int i = 0; i < 2; i++) {
            for (BlackjackPlayer player : players) {
                player.getHand().addCard(deck.drawCard());
            }

            dealer.getHand().addCard(deck.drawCard());
        }

        currentTurn = 0;
        roundOver = false;
    }

    public void humanHit() {
        BlackjackPlayer human = players.get(0);

        if (currentTurn == 0 && !roundOver) {
            human.getHand().addCard(deck.drawCard());

            if (human.isBust()) {
                human.stand();
                currentTurn++;
                playComputerTurns();
            }
        }
    }

    public void humanStand() {
        if (currentTurn == 0 && !roundOver) {
            players.get(0).stand();
            currentTurn++;
            playComputerTurns();
        }
    }

    private void playComputerTurns() {
        while (currentTurn == 1 || currentTurn == 2) {
            BlackjackPlayer computer = players.get(currentTurn);

            while (shouldComputerHit(computer, currentTurn)) {
                computer.getHand().addCard(deck.drawCard());

                if (computer.isBust()) {
                    break;
                }
            }

            computer.stand();
            currentTurn++;
        }

        playDealerTurn();
        finishRound();
    }

    private boolean shouldComputerHit(BlackjackPlayer computer, int playerIndex) {
        if (computer == null) {
            return false;
        }

        if (computer instanceof ComputerPlayer cp) {
            return cp.shouldHit();
        }

        // Fallback: old behavior, in case a normal BlackjackPlayer is used.
        int limit = (playerIndex == 1) ? 16 : 17;
        return computer.getHand().getValue() < limit;
    }

    private void playDealerTurn() {
        while (dealer.getHand().getValue() <= 17) {
            dealer.getHand().addCard(deck.drawCard());

            if (dealer.isBust()) {
                break;
            }
        }
    }

    private void finishRound() {
        int dealerValue = dealer.getHand().getValue();
        boolean dealerBust = dealer.isBust();

        for (BlackjackPlayer player : players) {
            int playerValue = player.getHand().getValue();

            if (player.isBust()) {
                player.loseBet();
            } else if (dealerBust) {
                player.winBet();
            } else if (playerValue > dealerValue) {
                player.winBet();
            } else if (playerValue < dealerValue) {
                player.loseBet();
            } else {
                player.pushBet();
            }
        }

        roundOver = true;
    }

    public ArrayList<BlackjackPlayer> getPlayers() {
        return players;
    }

    public BlackjackPlayer getDealer() {
        return dealer;
    }

    public boolean isRoundOver() {
        return roundOver;
    }

    public String getTurnMessage() {
        if (roundOver) {
            return "Round is over. Start a new round.";
        }

        if (currentTurn == 0) {
            return "Human Player's turn.";
        }

        return "Computer players are taking their turns.";
    }
}