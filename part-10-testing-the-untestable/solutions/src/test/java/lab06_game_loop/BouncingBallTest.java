package lab06_game_loop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BouncingBallTest {

    @Test
    void eachTickMovesTheBallByItsVelocity() {
        BouncingBall ball = new BouncingBall(100, 100, 10, 20, 3, 2);
        ball.tick();
        assertEquals(13, ball.x());
        assertEquals(22, ball.y());
        assertEquals(0, ball.bounces());
    }

    @Test
    void hittingTheRightWallReflectsTheBall() {
        BouncingBall ball = new BouncingBall(10, 100, 9, 50, 3, 0);
        ball.tick();                      // would reach 12: reflected to 8
        assertEquals(8, ball.x());
        assertEquals(1, ball.bounces());
        ball.tick();
        assertEquals(5, ball.x());        // now moving left
    }

    @Test
    void hittingTheTopWallReflectsTheBall() {
        BouncingBall ball = new BouncingBall(100, 100, 50, 1, 0, -3);
        ball.tick();
        assertEquals(2, ball.y());
        assertEquals(1, ball.bounces());
    }

    @Test
    void theBallNeverLeavesTheBox() {
        BouncingBall ball = new BouncingBall(380, 280, 50, 50, 3, 2);
        for (int i = 0; i < 10_000; i++) {
            ball.tick();
            assertTrue(ball.x() >= 0 && ball.x() <= 380, "x out of the box: " + ball.x());
            assertTrue(ball.y() >= 0 && ball.y() <= 280, "y out of the box: " + ball.y());
        }
    }

    @Test
    void shrinkingTheBoxMovesTheBallBackInside() {
        BouncingBall ball = new BouncingBall(380, 280, 300, 250, 3, 2);
        ball.resizeBox(200, 100);
        assertEquals(200, ball.x());
        assertEquals(100, ball.y());
    }

    @Test
    void growingTheBoxMovesTheWall() {
        BouncingBall ball = new BouncingBall(10, 100, 9, 50, 3, 0);
        ball.resizeBox(100, 100);
        ball.tick();                      // no wall at 10 any more
        assertEquals(12, ball.x());
        assertEquals(0, ball.bounces());
    }
}
