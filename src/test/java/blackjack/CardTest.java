package blackjack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CardTest {

    @Test
    void aceValueIs11() {
        Card ace = new Card("A", "Spades");
        assertEquals(11, ace.getValue());
    }

    @Test
    void faceCardsAre10() {
        assertEquals(10, new Card("K", "Hearts").getValue());
        assertEquals(10, new Card("Q", "Hearts").getValue());
        assertEquals(10, new Card("J", "Hearts").getValue());
    }

    @Test
    void numberCardsReturnTheirNumber() {
        assertEquals(2, new Card("2", "Clubs").getValue());
        assertEquals(10, new Card("10", "Clubs").getValue());
        assertEquals(9, new Card("9", "Diamonds").getValue());
    }
}

