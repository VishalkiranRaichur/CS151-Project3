package blackjack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BlackjackPlayerTest {

    @Test
    void placeBetWorks() {
        BlackjackPlayer player = new BlackjackPlayer("Test", 100);
        player.placeBet(40);
        assertEquals(40, player.getBet());

        // If bet is more than money, it should bet all money
        player.placeBet(200);
        assertEquals(100, player.getBet());
    }

    @Test
    void winBetIncreasesMoney() {
        BlackjackPlayer player = new BlackjackPlayer("Test", 100);
        player.placeBet(30);
        player.winBet();
        assertEquals(130, player.getMoney());
    }

    @Test
    void loseBetDecreasesMoney() {
        BlackjackPlayer player = new BlackjackPlayer("Test", 100);
        player.placeBet(30);
        player.loseBet();
        assertEquals(70, player.getMoney());
    }
}

