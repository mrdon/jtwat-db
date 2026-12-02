package TWHelp;


import java.io.Serializable;
import java.util.Vector;
import java.util.StringTokenizer;

public class Bubble 
{
    public Sector door;
    public Vector sectors;

    public Bubble()
    {
        door = null;
        sectors = new Vector();
    }
    

    public Bubble(Sector d, Vector s)
    {
        door = d;
        sectors = s;
    }
	
	public void setDoor(Sector d)
	{
		door = d;
	}

	public Sector getDoor()
	{
		return door;
	}


	public void addSector(Sector s)
	{
		sectors.addElement(s);
	}
	
	public Vector getSectors()
	{
		return sectors;
	}
	
	
	public int getSize()
	{
		return sectors.size() + 1;
	}
	
	public Vector getDeadEnds()
    {
        Vector result = new Vector();
        for (int counter = 0; counter < sectors.size(); counter++)
        {
            Sector s = (Sector) sectors.elementAt(counter);
            if (s.isDeadEnd())
            {
                result.addElement(new Integer(s.number));
            }
        }            
        
        return result;
    }
    
	public String toString()
	{
		String output;
		output = "fd~" + Integer.toString(door.number) + "~";
		output += "sa~" + Integer.toString(sectors.size()) + "~";
		output += "as~";
		for (int i = 0; i < sectors.size(); i++)
		{
			output += Integer.toString(((Sector)sectors.elementAt(i)).number) + "~";
		}  
		return output;
	}
	
	
	public static Bubble fromString(String a)
	{
	    
		Bubble result;
        
        StringTokenizer tokenizer = new StringTokenizer(a, "~", false);
        
        String temp = tokenizer.nextToken();      
   
        TWInfo info = TWSession.getCurrentSession().getInfo();
   
        if (!temp.equals("fd"))
            return null;
        
		result = new Bubble();
		result.setDoor(info.getSector(Integer.parseInt(tokenizer.nextToken())));
		temp = tokenizer.nextToken();
		if (temp.equals("sa"))
		{
            int sectorSize = Integer.parseInt(tokenizer.nextToken());
            temp = tokenizer.nextToken();
            if (temp.equals("as"))
            {
            	for (int i = 0; i < sectorSize; i++)
            	{
            		result.addSector(info.getSector(Integer.parseInt(tokenizer.nextToken())));
            	}
            }
            else
                return null;
		}
        else
            return null;
	  	
		return result;
	}
}
