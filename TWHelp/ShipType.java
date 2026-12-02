package TWHelp;

import java.util.StringTokenizer;

public class ShipType
{
    public String className;
	public int number;
	public String catalog;
	
	public float offense;
	public float defense;
	
	public int fighters;
	public int shields;
	public int turnsPerWarp;
	public int fightersPerAttack;
	public int startHolds;
	public int maxHolds;
	
	public boolean transwarp;
	public boolean longRangeScanners;
	
	public int transportRange;
	public boolean photonMissles;
	
	public  String toString()
	{
		
		String output = "cn~" + className + "~";
        output += "n~" + number + "~";
        output += "ca~" + catalog + "~";
		output += "o~" + offense + "~";
		output += "d~" + defense + "~";
		output += "f~" +fighters + "~";
		output += "s~" + shields + "~";
		output += "t~" + turnsPerWarp + "~";
		output += "fa~" + fightersPerAttack + "~";
		output += "sh~" + startHolds + "~";
		output += "mh~" + maxHolds + "~";
		output += "tw~" + transwarp + "~";
		output += "lr~" + longRangeScanners + "~";
		output += "tr~" + transportRange + "~";
		output += "pm~" + photonMissles + "~";
		
		return output;
	}
	
	
	public static ShipType fromString(String a)
	{
	    ShipType result;
        StringTokenizer tokenizer = new StringTokenizer(a, "~", false);
        
        String temp = tokenizer.nextToken();
        
   
        if (!temp.equals("cn"))
            return null;
        
		result = new ShipType();
        result.className = tokenizer.nextToken();
		
		temp = tokenizer.nextToken();
		if (temp.equals("n"))
	        result.number = Integer.parseInt(tokenizer.nextToken());
		
        temp = tokenizer.nextToken();
        if (temp.equals("ca"))
		{
			result.catalog = tokenizer.nextToken();
		}
		temp = tokenizer.nextToken();
        if (temp.equals("o"))
			result.offense = Float.parseFloat(tokenizer.nextToken());
		
		temp = tokenizer.nextToken();
        if (temp.equals("d"))
			result.defense = Float.parseFloat(tokenizer.nextToken());
		
		temp = tokenizer.nextToken();
        if (temp.equals("f"))
			result.fighters = Integer.parseInt(tokenizer.nextToken());
		
		temp = tokenizer.nextToken();
		if (temp.equals("s"))
			result.shields = Integer.parseInt(tokenizer.nextToken());
		
		
		
		temp = tokenizer.nextToken();
        if (temp.equals("t"))
			result.turnsPerWarp = Integer.parseInt(tokenizer.nextToken());
				
		temp = tokenizer.nextToken();
        if (temp.equals("fa"))
			result.fightersPerAttack = Integer.parseInt(tokenizer.nextToken());

		temp = tokenizer.nextToken();
        if (temp.equals("sh"))
			result.startHolds = Integer.parseInt(tokenizer.nextToken());


		temp = tokenizer.nextToken();
        if (temp.equals("mh"))
			result.maxHolds = Integer.parseInt(tokenizer.nextToken());

		temp = tokenizer.nextToken();
        if (temp.equals("tw"))
		{	
	        if (tokenizer.nextToken().equalsIgnoreCase("true"))
	        {
	            result.transwarp= true;
	        }
	        else
	        {
	            result.transwarp = false;
	        }
		}        
		
        temp = tokenizer.nextToken();
        if (temp.equals("lr"))
		{	
	        if (tokenizer.nextToken().equalsIgnoreCase("true"))
	        {
	            result.longRangeScanners = true;
	        }
	        else
	        {
	            result.longRangeScanners = false;
	        }
		}   
              
		temp = tokenizer.nextToken();
        if (temp.equals("tr"))
			result.transportRange = Integer.parseInt(tokenizer.nextToken());

		temp = tokenizer.nextToken();
        if (temp.equals("pm"))
		{	
	        if (tokenizer.nextToken().equalsIgnoreCase("true"))
	        {
	            result.photonMissles = true;
	        }
	        else
	        {
	            result.photonMissles = false;
	        }
		}    		  
	  
	  
        return result;
		
	}
	
}