package TWHelp;

import java.io.Serializable;
import java.util.StringTokenizer;

public class Port implements Serializable
{
    static public int BUY = 0;
    static public int SELL = 1;
    static public int EITHER = 2;

    public Sector sector;
    public String name = new String();
	public int type = 0;
    private int credits = 0;
    private int trans[] = new int[3];
	public int state[][] = new int[3][4];
	
    private boolean visited = false;
    public boolean getVisited() {return visited;}
    public void setVisited(boolean v) {visited = v;}
    
    static private int productTable[][] = 
    {
        {-1, 0,0,1,1,1,0,1,0,-1},
        {-1, 0,1,0,1,0,1,1,0,-1},
        {-1, 1,0,0,0,1,1,1,0,-1}
    };
    
	public Port (Sector s)
    {
        sector = s;
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 4; y++)
                state[x][y] = 0;
    }
    
	public String toString()
    {
        String result = "p~" + sector.number + "~t~" + Integer.toString(type) + "~i~";                      
            
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                result += Integer.toString(state[x][y]) + "~";
        
        
        if (name != null && name.length() > 0)
        {
            result += "n~" + name + "~";
        }
        
        result += "v~" + visited + "~";
        
        
        return result;
    }    
    
    static public Port fromString(String source)
    {
        Port result = null;
        
        StringTokenizer tokenizer = new StringTokenizer(source, "~", false);
        
        if (!tokenizer.nextToken().equals("p"))
            return null;        
        result = new Port(TWSession.getCurrentSession().getInfo().getSector(Integer.parseInt(tokenizer.nextToken())));

        if (!tokenizer.nextToken().equals("t"))
            return null;
        result.setType(Integer.parseInt(tokenizer.nextToken()));
        
        if (!tokenizer.nextToken().equals("i"))
            return null;
            
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                result.state[x][y] = Integer.parseInt(tokenizer.nextToken());
    
        String temp;    
        if (tokenizer.hasMoreElements())    
            temp = tokenizer.nextToken();    
        else
            return result;
            
        if (temp.equals("n"))
        {
            result.name = tokenizer.nextToken();            
            if (tokenizer.hasMoreElements())    
                temp = tokenizer.nextToken();                
        }    
        
        if (temp.equals("v"))
        {
            result.visited = Boolean.getBoolean(tokenizer.nextToken());
        }        
        
        return result;
    }
    
	public boolean validOperation(int transtype, int product)
    {
        //0 for buy, 1 for sell
        //0=f, 1=o, 2=e
      
        //look up in the table;
        return (transtype == trans[product]);
    }
        
    public void setType(int o[])
    {
        trans = (int[]) o.clone();
        for (int x = 0; x < 10; x++)
        {
            if (o[0] == productTable[0][x] &&
            o[1] == productTable[1][x] &&
            o[2] == productTable[2][x])
            {
                type = x;
                break;
            }
        }
     }

    public void setType(int t)
    {
        type = t;
        trans = new int[3];
        trans[0] = productTable[0][t];
        trans[1] = productTable[1][t];
        trans[2] = productTable[2][t];        
    }
    
    public int getTransactionType(int product)
    {
        return trans[product];
    }
    
    public void setProductAmount(int product, int amount)
    {
        state[product][0] = amount;
    }
    
    public int getProductAmount(int product)
    {
        return state[product][0];
    }
    
    public void setProductPercentage(int product, int percentage)
    {
        state[product][1] = percentage;
    }
    
    public int getProductPercentage(int product)
    {
        return state[product][1];
    }
    
    public int getProductMaximum(int product)
    {
        return state[product][2];
    }

    public int getProductOnDock(int product)
    {
        return state[product][3];
    }   
    
    public void setProductOnDock(int product, int amount)
    {
        state[product][3] = amount;
    }

    public int getCredits () {return credits;}
    public void setCredits(int c) {credits = c;}
    
    public String getTypeString()
    {
        String result = ""; 
        
        if (type == 0 || type == 9)
        {
            result = "Class " + type;
        }
        else
        {
            for (int counter = 0; counter < 3; counter++)
            {

                if (getTransactionType(counter) == BUY)
                    result += "B";
                else 
                    result += "S";
            }    
        }
        
        return result;
    }
}
