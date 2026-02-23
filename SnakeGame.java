import java.awt.*;

public class SnakeGame {
    //initialize variables
    int WIDTH = 500, HEIGHT = 550, NUMBOXES = 17, SPEED = 7;
    int xmin = 25, xmax = 475, ymin = 25, ymax = 475;
    double boxwidth = (xmax - xmin) / (double) NUMBOXES;

    int score = 0;

    //established games states
    boolean start = true;
    boolean lose = false;
    boolean win = false;

    //establish direction
    boolean right = false;
    boolean left = false;
    boolean up = false;
    boolean down = false;

    //timer to generate bear every 100 iterations of move or ~every 6-7 seconds
    int timer = 0;

    double[][][] xypositions = new double[NUMBOXES][NUMBOXES][2];

    //create boolean array to hold which places are filled by either snake or apple
    boolean[][] boolean_grid = new boolean[NUMBOXES][NUMBOXES];
    int[] oldapple;
    int[] oldbear;

    Snake snake;
    Apple apple;
    Bear bear;

    public SnakeGame(){
        //initialize all grid spaces as true(available)
        for (int i = 0; i < boolean_grid.length; i++) {
            for (int j = 0; j < boolean_grid.length; j++) {
                boolean_grid[i][j] = true;
            }
        }

        //set all the xy coordinates for each grid position
        for (int i = 0; i < xypositions.length; i++) {
            for (int j = 0; j < xypositions.length; j++) {
                xypositions[i][j][0] = xmin + (i * boxwidth) + boxwidth / 2.0;
                xypositions[i][j][1] = ymin + (j * boxwidth) + boxwidth / 2.0;
            }
        }
    }

    public void setup() {
        //create game start -- start snake, apples
        snake = new Snake(xypositions[4][8][0], xypositions[4][8][1], NUMBOXES * NUMBOXES);
        snake.draw();
        boolean_grid[4][8] = false;

        //spawn start apple
        apple = new Apple(xypositions[13][8][0], xypositions[13][8][1]);
        apple.draw();
        boolean_grid[13][8] = false;
        oldapple = new int[]{13,8};

        //spawn initial bear
        bear = new Bear(xypositions[1][1][0], xypositions[1][1][1]);
        bear.draw();
        boolean_grid[4][10] = false;
        oldbear = new int[]{4, 10};

        move();
    }

    public void move(){
        //game loop
        while (true) {
            timer++;
            if (start && StdDraw.isKeyPressed(32) && !lose && !left && !right && !up && !down && !win) {
                right = true;
                snake.setDirection(0, 1);
                start = false;
            }
            keyboardInput();

            //generate all possible x and y values into this array format for path method
            double[] xs = new double[NUMBOXES];
            double[] ys = new double[NUMBOXES];
            for (int i = 0; i < xs.length; i++) {
                xs[i] = xmin + (i * boxwidth) + boxwidth / 2.0;
                ys[i] = ymin + (i * boxwidth) + boxwidth / 2.0;
            }

            //move snake along grid path
            if (right) {
                //move until gets to next one
                snake.move(SPEED, 0);
                if (snake.getYDir() != 0) {
                    snake.setY(0, findPathY(ys, snake.getHead()[1], snake.getYDir()));
                }
                snake.setDirection(1, 0);
            }
            else if (left) {
                snake.move(-SPEED, 0);
                if (snake.getYDir() != 0) {
                    snake.setY(0, findPathY(ys, snake.getHead()[1], snake.getYDir()));
                }
                snake.setDirection(-1, 0);
            }

            else if (up) {
                snake.move(0, SPEED);
                if (snake.getXDir() != 0) {
                    snake.setX(0, findPathX(xs, snake.getHead()[0], snake.getXDir()));
                }
                snake.setDirection(0, 1);

            }
            else if (down) {
                snake.move(0, -SPEED);
                if (snake.getXDir() != 0) {
                    snake.setX(0, findPathX(xs, snake.getHead()[0], snake.getXDir()));
                }
                snake.setDirection(0, -1);
            }

            drawAll();
            collisions();

            //generate bear after certain amount of time(arbitrary number)
            if (timer >= 100 && !win && !lose && !start){
                double x = xypositions[genBearCoords()[0]][genBearCoords()[1]][0];
                double y = xypositions[genBearCoords()[0]][genBearCoords()[1]][1];
                bear.setX(x);
                bear.setY(y);
                boolean_grid[genBearCoords()[0]][genBearCoords()[1]] = false;
                boolean_grid[oldbear[0]][oldbear[1]] = true;
                oldbear[0] = genBearCoords()[0];
                oldbear[1] = genBearCoords()[1];
                bear.draw();
                timer = 0;
            }
            if (snake.checkCollisions()) {
                //stop snake motion and end game
                snake.move(0,0);
                snake.setX(snake.getX());
                up=false;
                down=false;
                left=false;
                right=false;
                lose = true;
            }
            //if snake fills the entire grid
            if (snake.getLength()>=NUMBOXES*NUMBOXES){
                //stop snake motion and end game
                snake.move(0,0);
                snake.setX(snake.getX());
                up=false;
                down=false;
                left=false;
                right=false;
                win = true;
            }
        }
    }

    public void drawBackground() {
        //draw outer grid
        Color darkGreen = new Color(74, 117, 44);
        StdDraw.setPenColor(darkGreen);
        StdDraw.filledRectangle(WIDTH / 2.0, HEIGHT / 2.0, WIDTH / 2.0, HEIGHT / 2.0);
        Color olive = new Color(87, 138, 52);
        StdDraw.setPenColor(olive);
        StdDraw.filledSquare(WIDTH / 2.0, HEIGHT / 2.0 - 25, WIDTH / 2.0);
        Color green = new Color(171, 215, 82);
        StdDraw.setPenColor(green);
        StdDraw.filledSquare(WIDTH / 2.0, HEIGHT / 2.0 - 25, WIDTH / 2.0 - 25);

        //score counter
        StdDraw.setPenColor(Color.white);
        StdDraw.text(65, 524, score + "");

        Apple scoreapple = new Apple(35, 527);
        scoreapple.draw();

        //draw inner grid
        Color lightgreen = new Color(162, 209, 74);
        StdDraw.setPenColor(lightgreen);
        Color darkerbox = new Color(171, 215, 82);
        for (int col = 0; col < NUMBOXES; col++) {
            for (int row = 0; row < NUMBOXES; row++) {
                double adjX = xmin + (row * boxwidth) + boxwidth / 2.0;
                double adjY = ymin + (col * boxwidth) + boxwidth / 2.0;

                //create grid pattern based on current row/col
                if ((col + row) % 2 == 0) {
                    StdDraw.setPenColor(lightgreen);
                } else {
                    StdDraw.setPenColor(darkerbox);
                }
                StdDraw.filledSquare(adjX, adjY, boxwidth / 2.0);
            }
        }

    }

    public void drawAll() {
        drawBackground();
        snake.draw();
        bear.draw();
        apple.draw();

        if (start && !left && !right && !up && !down && !win && !lose){
            StdDraw.setPenColor(Color.black);
            StdDraw.text(WIDTH/2., HEIGHT/2.-boxwidth,"Press space to begin." );
        }

        if (lose){
            StdDraw.setPenColor(Color.black);
            StdDraw.text(WIDTH/2., HEIGHT/2.-boxwidth, "GAME OVER");
        }

        if (win){
            StdDraw.setPenColor(Color.black);
            StdDraw.text(WIDTH/2., HEIGHT/2.-boxwidth, "YOU WIN!");
        }

        StdDraw.show();
        StdDraw.pause(50);
        StdDraw.clear();
    }

    //collisions between snake, apple, and bear
    public void collisions() {
        //check apple collisions
        if (snake.getHead()[0] <= apple.getX() + boxwidth/2 && snake.getHead()[0] >= apple.getX() - boxwidth/2 && snake.getHead()[1] >= apple.getY() - boxwidth/2 && snake.getHead()[1] <= apple.getY() + boxwidth/2) {
            score++;
            //generate new position
            double x = xypositions[genAppleCoords()[0]][genAppleCoords()[1]][0];
            double y = xypositions[genAppleCoords()[0]][genAppleCoords()[1]][1];
            apple.setX(x);
            apple.setY(y);
            boolean_grid[genAppleCoords()[0]][genAppleCoords()[1]] = false;
            boolean_grid[oldapple[0]][oldapple[1]] = true;
            oldapple[0] = genAppleCoords()[0];
            oldapple[1] = genAppleCoords()[1];
            apple.draw();
            snake.grow();
        }

        //check bear collisions
        if (snake.getHead()[0] <= bear.getX() + boxwidth/2 && snake.getHead()[0] >= bear.getX() - boxwidth/2 && snake.getHead()[1] >= bear.getY() - boxwidth/2 && snake.getHead()[1] <= bear.getY() + boxwidth/2) {
            //stop snake motion
            lose = true;
            left = false;
            right = false;
            up = false;
            down = false;
            snake.move(0,0);
            snake.setX(snake.getX());
            snake.setY(snake.getY());
        }
    }

    public int[] genAppleCoords() {
        //using recursion
        int x = ((int) (Math.random() * 17));
        int y = (int) (Math.random() * 17);
        if (boolean_grid[x][y]) {
            return new int[]{x, y};
        } else {
            return genAppleCoords();
        }
    }

    public int[] genBearCoords(){
        //recursion
        int x = ((int) (Math.random() * 17));
        int y = (int) (Math.random() * 17);
        if (boolean_grid[x][y]) {
            return new int[]{x, y};
        } else {
            return genBearCoords();
        }
    }

    public void keyboardInput(){
        if (StdDraw.isKeyPressed(38) && !down && !lose && !win) {  // Up
            if (snake.getYDir() == 0) {  // Only move up if not moving vertically before
                up = true;
                left = false;
                right = false;
                down = false;
            }
        } else if (StdDraw.isKeyPressed(40) && !up && !lose && !win) {  // Down
            if (snake.getYDir() == 0) {  // only move down if not moving vertically before
                down = true;
                left = false;
                right = false;
                up = false;
            }
        } else if (StdDraw.isKeyPressed(37) && !right && !lose && !win) {  // Left
            if (snake.getXDir() == 0) {  // only move left if not moving horizontally before
                left = true;
                up = false;
                down = false;
                right = false;
            }
        } else if (StdDraw.isKeyPressed(39) && !left && !lose && !win) {  // Right
            if (snake.getXDir() == 0) {  //only move right if not moving horizontally before
                right = true;
                up = false;
                down = false;
                left = false;
            }
        }
    }

    public double findPathX(double[] arr, double x, int dx){
        double closest = arr[0];

        if (dx>0){
            for (int i = 0; i < arr.length; i++) {
                    if (arr[i]>=x){
                        if (arr[i]-x >= x-arr[i-1]){
                            return arr[i-1];
                        }
                        return arr[i];
                    }
            }
        }
        if (dx<0){
            for (int i = arr.length-2; i >=0; i--) {
                if (arr[i]<=x){
                    if (x - arr[i] >= arr[i+1]-x) {
                        return arr[i+1];
                    }
                    else{
                        return arr[i];
                    }

                }
            }
        }
        return closest; //should never reach this
    }

    public double findPathY(double[] arr, double y, int dy){
        double closest = arr[0];
        if (dy>0){
            for (int i = 0; i < arr.length; i++) {
                if (arr[i]>=y){
                    return arr[i];
                }
            }
        }
        if (dy<0){
            for (int i = arr.length-1; i >0; i--) {
                if (arr[i]<=y){
                    return arr[i];
                }
            }
        }
        return closest; //should never reach this
    }
}