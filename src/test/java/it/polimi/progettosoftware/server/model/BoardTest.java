package it.polimi.progettosoftware.server.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class BoardTest {
    Board board;
    User user;

    @BeforeEach
    public void setUp() throws IOException {
        board = new Board();
        user = new User(0);

        board.placeLapillus(new Lapillus(0, "black"), 1);
        board.placeLapillus(new Lapillus(0, "black"), 2);
        board.placeLapillus(new Lapillus(0, "black"), 3);
    }

    @Test
    void testHasPlayerWon() {
        Assertions.assertTrue(board.hasPlayerWon(user));
    }

}