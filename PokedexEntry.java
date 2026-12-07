public class PokedexEntry {
    private int number;
    private String name;
    private byte[] normalSprite;
    private byte[] shinySprite;
    private boolean isSeen;
    private boolean isCaught;

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public byte[] getNormalSprite() {
        return normalSprite;
    }

    public void setNormalSprite(byte[] normalSprite) {
        this.normalSprite = normalSprite;
    }

    public byte[] getShinySprite() {
        return shinySprite;
    }

    public void setShinySprite(byte[] shinySprite) {
        this.shinySprite = shinySprite;
    }

    public boolean isSeen() {
        return isSeen;
    }

    public void setSeen(boolean seen) {
        isSeen = seen;
    }

    public boolean isCaught() {
        return isCaught;
    }

    public void setCaught(boolean caught) {
        isCaught = caught;
    }
}
