public class Apple {
    private double x;
    private double y;
    private double size;

    public Apple(double x, double y){
        this.x = x;
        this.y = y;
        size = 30;
    }

    public double getX(){
        return x;
    }

    public double getY(){
        return y;
    }

    public void setX(double x){
        this.x = x;
    }

    public void setY(double y){
        this.y = y;
    }

    public void draw(){
        StdDraw.picture(getX(), getY(), "Images/apple.png", size, size);
    }

}
