public class Move{
    private String name;
    private String description;
    private Integer power;
    private String type;
    private Integer accuracy;

    public String getName() {return name;}

    public String getDescription() {return description;}

    public int getPower() {return power;}

    public String getType() {return type;}

    public int getAccuracy() {return accuracy;}

    public void setName(String name) {this.name = name;}

    public void setDescription(String description) {this.description = description;}

    public void setPower(int power) {this.power = power;}

    public void setType(String type) {this.type = type;}

    public void setAccuracy(int accuracy) {this.accuracy = accuracy;}
}