package blackjack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HandTest {

    @Test
    void handTotalWorks() {
        Hand hand = new Hand();
        hand.addCard(new Card("10", "Hearts"));
        hand.addCard(new Card("7", "Clubs"));
        assertEquals(17, hand.getValue());
    }

    @Test
    void aceAdjustsFrom11To1WhenOver21() {
        Hand hand = new Hand();
        hand.addCard(new Card("A", "Spades"));   // 11
        hand.addCard(new Card("9", "Hearts"));   // 20
        hand.addCard(new Card("5", "Clubs"));    // would be 25, but Ace becomes 1 => 15
        assertEquals(15, hand.getValue());
        assertFalse(hand.isBust());
    }

    @Test
    void bustDetectionWorks() {
        Hand hand = new Hand();
        hand.addCard(new Card("10", "Hearts"));
        hand.addCard(new Card("10", "Clubs"));
        hand.addCard(new Card("5", "Diamonds"));
        assertTrue(hand.isBust());
    }
}

