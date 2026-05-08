package blackjack;

public class Card {
    private String rank;
    private String suit;

    public Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public int getValue() {
        if (rank.equals("A")) {
            return 11;
        } else if (rank.equals("K") || rank.equals("Q") || rank.equals("J")) {
            return 10;
        } else {
            return Integer.parseInt(rank);
        }
    }

    public String getRank() {
        return rank;
    }

    public String getSuit() {
        return suit;
    }

    public String toString() {
        return rank + " of " + suit;
    }

    // Simple save/load helpers (no JSON, just delimiters)
    public String toSaveToken() {
        return rank + ":" + suit;
    }

    public static Card fromSaveToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty card token");
        }

        String[] parts = token.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Bad card token: " + token);
        }

        String rank = parts[0].trim();
        String suit = parts[1].trim();

        if (rank.isEmpty() || suit.isEmpty()) {
            throw new IllegalArgumentException("Bad card token: " + token);
        }

        return new Card(rank, suit);
    }
}