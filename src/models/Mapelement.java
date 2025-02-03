package models;

public abstract class Mapelement {

    private final int x;
    private final int y;

    public Mapelement(int x, int y){
        this.x = x;
        this.y = y;
    }

    public int getX(){return x;}
    public int getY(){return y;}

    public abstract String gettype();
}