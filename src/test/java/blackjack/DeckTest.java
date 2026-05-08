package blackjack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeckTest {

    @Test
    void deckStartsWith52Cards() {
        Deck deck = new Deck();
        deck.reset();
        assertEquals(52, deck.cardsLeft());
    }

    @Test
    void drawCardReducesCardCount() {
        Deck deck = new Deck();
        deck.reset();

        int before = deck.cardsLeft();
        deck.drawCard();
        int after = deck.cardsLeft();

        assertEquals(before - 1, after);
    }
}

