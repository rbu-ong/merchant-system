public class Item {
    private String id;
    private String name;
    private String description;
    private int price;
    private double stock;

    public Item(String id, String name, String description, int price, double stock){
        this.id = id; this.name = name; this.description = description; this.price = price; this.stock = stock;
    }

    public String getItemID(){ return id; }
    public String getName(){ return name; }
    public String getDescription(){ return description; }
    public int getPrice(){ return price; }
    public double getStock(){ return stock; }

    public void setItemID(String id){ this.id = id; }
    public void setName(String n){ this.name = n; }
    public void setDescription(String d){ this.description = d; }
    public void setPrice(int q){ this.price = q; }
    public void setStock(double p){ this.stock = p; }

    public String getDetails(){
        return id + " - " + name;
    }
}