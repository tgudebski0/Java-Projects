import java.awt.*;

public class Snake {
    //initialize instance variables
    private int length;
    private double[] x;
    private double[] y;
    private int dx; //for direction
    private int dy;

    private int WIDTH = 450, HEIGHT = 450, NUMBOXES = 17;
    private int XMIN = 25, XMAX = 475, YMIN = 25, YMAX = 475;
    private double boxwidth = (double)WIDTH/NUMBOXES-1; //must scale

    //constructor
    public Snake(double startx, double starty, int maxlength){
        x = new double[maxlength];
        y = new double[maxlength];
        x[0] = startx;
        y[0] = starty;
        this.length = 1;
        dx = 1; //move right across grid to start
        dy = 0;
    }

    public double[] getX(){
        return x;
    }

    public double getX(int idx){
        return x[idx];
    }

    //entire array
    public void setX(double[] newx){
        this.x = newx;
    }

    // based on idx
    public void setX(int idx, double value) {
        if (idx >= 0 && idx < x.length) {
            this.x[idx] = value;
        }
    }

    // entire array
    public void setY(double[] newy) {
        this.y = newy;
    }

    // idx based
    public void setY(int i, double newx) {
        this.y[i] = newx;
    }

    public double[] getY(){
        return y;
    }

    public double getY(int idx){
        return y[idx];
    }

    public void setDirection(int ndx, int ndy) {
        this.dx = ndx;
        this.dy = ndy;
    }

    public int getXDir(){
       return this.dx;
    }

    public int getYDir(){
        return this.dy;
    }

    //position of snake head
    public double[] getHead(){
        return new double[]{x[0], y[0]};
    }

    public int getLength(){
        return this.length;
    }

    public boolean checkCollisions(){
        //collision with wall
        if (x[0]+boxwidth/2 >= XMAX || x[0]-boxwidth/2 <= XMIN || y[0]>=YMAX-boxwidth/2 || y[0]<= YMIN+boxwidth/2){
            return true;
        }
        //collision with tail
        for (int i = length-1; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]){
                return true;
            }
        }
        return false;
    }

    public void move(int xvel, int yvel){
        for (int i = 0; i < x.length; i++) {
            setX(i, x[i]+xvel);
            setY(i, y[i]+yvel);
        }
        double[] tempX = new double[length];
        double[] tempY = new double[length];
        for (int i = 0; i < tempX.length; i++) {
            tempX[i] = x[i];
            tempY[i] = y[i];
        }

        //move down one
        x[0] = getHead()[0];
        y[0] = getHead()[1];
        for (int i = 1; i < length; i++) {
            x[i] = tempX[i-1]-dx * boxwidth;
            y[i] = tempY[i-1]-dy * boxwidth;
        }
    }

    public void grow(){
        this.length++;

        //dx should be of the TAIL not head
        double[] tempX = new double[length];
        double[] tempY = new double[length];
        for (int i = 0; i < tempX.length; i++) {
            tempX[i] = x[i];
            tempY[i] = y[i];
        }

        //move down one
        x[0] = getHead()[0];
        y[0] = getHead()[1];
        for (int i = 1; i < length; i++) {
            x[i] = tempX[i-1]-dx * boxwidth;
            y[i] = tempY[i-1]-dy * boxwidth;
        }
    }

    public void draw(){
        for (int i = 0; i < length; i++) {
            StdDraw.setPenColor(Color.blue);
            StdDraw.filledRectangle(x[i], y[i], boxwidth/2, boxwidth/2);
            if (i == 0){
                StdDraw.filledRectangle(x[i], y[i], boxwidth/2, boxwidth/2);
                //eyes -- shift position depending on direction of snake
                if (this.getXDir() ==1&& this.getYDir() ==0){
                    //eyes
                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]+boxwidth/4, y[0]+boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]+boxwidth/3.6, y[0]+boxwidth/4, 3);

                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]+boxwidth/4, y[0]-boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]+boxwidth/3.6, y[0]-boxwidth/4, 3);
                }
                else if (this.getXDir() == -1 && this.getYDir() ==0){
                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]-boxwidth/4, y[0]-boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]-boxwidth/3.6, y[0]-boxwidth/4, 3);

                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]-boxwidth/4, y[0]+boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]-boxwidth/3.6, y[0]+boxwidth/4, 3);
                }

                else if (this.getYDir() == -1 && this.getXDir() ==0){ //going down
                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]-boxwidth/4, y[0]-boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]-boxwidth/3.6, y[0]-boxwidth/4, 3);

                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]+boxwidth/4, y[0]-boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]+boxwidth/3.6, y[0]-boxwidth/4, 3);
                }
                else if (this.getYDir() == 1 && this.getXDir() ==0){
                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]-boxwidth/4, y[0]+boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]-boxwidth/3.6, y[0]+boxwidth/4, 3);

                    StdDraw.setPenColor(Color.white);
                    StdDraw.filledCircle(x[0]+boxwidth/4, y[0]+boxwidth/4, 6);
                    StdDraw.setPenColor(Color.black);
                    StdDraw.filledCircle(x[0]+boxwidth/3.6, y[0]+boxwidth/4, 3);
                }


            }

        }
    }
}

