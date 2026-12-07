import java.util.List;

public class PokedexEntry {
    private int number;
    private String name;
    private byte[] normalSprite;
    private byte[] shinySprite;
    private boolean isSeen;
    private boolean isCaught;
    private String description;
    private String height;
    private int weight;
    private List<String> types;

    public int getNumber() {return number;}

    public void setNumber(int number) {this.number = number;}

    public String getName() {return name;}

    public void setName(String name) {this.name = name;}

    public byte[] getNormalSprite() {return normalSprite;}

    public void setNormalSprite(byte[] normalSprite) {this.normalSprite = normalSprite;}

    public byte[] getShinySprite() {return shinySprite;}

    public void setShinySprite(byte[] shinySprite) {this.shinySprite = shinySprite;}

    public boolean isSeen() {return isSeen;}

    public void setSeen(boolean seen) {isSeen = seen;}

    public boolean isCaught() {return isCaught;}

    public void setCaught(boolean caught) {isCaught = caught;}

    public String getDescription() {return description;}

    public void setDescription(String description) {this.description = description;}

    public String getHeight() {return height;}

    public void setHeight(String height) {this.height = height;}

    public int getWeight() {return weight;}

    public void setWeight(int weight) {this.weight = weight;}

    public List<String> getTypes() {return types;}

    public void setTypes(List<String> types) {this.types = types;}
}
