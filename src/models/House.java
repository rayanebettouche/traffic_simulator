package models;

public class House extends Mapelement{
    public House(int x, int y){
        super(x, y);
    }

    @Override
    public String gettype(){
        return "HOUSE";
    }
}