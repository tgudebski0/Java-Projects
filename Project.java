public class Project {
    public static void main(String[] args) {
        //set image boundaries
        StdDraw.enableDoubleBuffering();
        StdDraw.setCanvasSize(500, 550);
        StdDraw.setXscale(0, 500);
        StdDraw.setYscale(0, 550);

        //initialize game
        SnakeGame game = new SnakeGame();
        game.setup();

    }
}
