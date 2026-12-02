package TWHelp;

class Planet
{
    public int number;
    public int sector;
    public String name;
    public String type;
    
    //0 = fuel, 1 = organics, 2 = equipment, 3 = fighters
    public int state[][];
    
    public Planet(int p)
    {
        number = p;
        state = new int[4][6];
        for (int x = 0; x < 4; x++)
            for (int y = 0; y < 6; y++)
                state[x][y] = 0;   
    }
    
    public int getColonistAmount(int product) {return state[product][0];}
    public void setColonistAmount(int product, int a) {state[product][0] = a;}
    public int getColonistPerUnit(int product) {return state[product][1];}
    public int getDailyAmount(int product) {return state[product][2];}
    public int getProductAmount(int product) {return state[product][3];}
    public void setProductAmount(int product, int a) {state[product][3] = a;}
    public int getProductMaximum(int product) {return state[product][5];}
    
    public String toString()
    {
        String result = "p " + Integer.toString(number) + " " + Integer.toString(sector) + " " + name + " " + type + " " + " {";
  
        for (int x = 0; x < 4; x++)
        {
            result += "{";
            for (int y = 0; y < 6; y++)
            {
                result += Integer.toString(state[x][y]) + " ";
            }
            result += "}";
        }
        result += "}";
        
        return result;
    }

}
            


    