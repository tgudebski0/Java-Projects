public class Bear {
    private double x;
    private double y;
    private double size; //set size, depending on image

    public Bear(double x, double y){
        this.x = x;
        this.y = y;
        size = 50;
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
        StdDraw.picture(getX(), getY(), "Images/bear.png", size, size*1.5);
    }
}
