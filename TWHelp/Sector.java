package TWHelp;

import java.util.Vector;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.Enumeration;
import java.util.StringTokenizer;

public class Sector implements Serializable
{
	public static int FIG_TYPE_NONE = 0;
	public static int FIG_TYPE_OFFENSE = 1;
	public static int FIG_TYPE_DEFENSE = 2;
	public static int FIG_TYPE_TOLL = 3;		

	public int number;

	boolean visited = false;
	String note = new String();
	public Port port = null;

	String beacon = null;
	public String getBeacon() {return beacon;}
    public void setBeacon(String b) {beacon = b;}
    
	Vector warps;
	
	int navhaz = 0;

	public int warpTrace = -1;
	public boolean inBubble = false;
	public boolean bubbleChecked = false;

	public boolean checkTrace(int s)
	{
		TWInfo info = TWSession.getCurrentSession().getInfo();
		boolean result = false;

		if (s == 1) return true;
		
		Sector warpTo = this;
		if (warpTrace != -1)
		{
			while (!result && warpTo.warpTrace != 1)
			{
				if (warpTo.warpTrace == s)
				   result = true;
				warpTo = info.getSector(warpTo.warpTrace);
			}
		}

		return result;
	}
	   
    public Sector()
    {
        warps = new Vector();
    }            

	public Sector(int n)
	{
        number = n;
		warps = new Vector();
	}

	public void addWarp(Sector s)
	{
        addWarp(s.number);
	}


	public void addWarp(int snum)
	{
		Enumeration e = warps.elements();
		
		while (e.hasMoreElements())
		{
			if (((Integer) e.nextElement()).intValue() == snum)
				return;
		}

		warps.addElement(new Integer(snum));
	}
	
    public boolean equals(Sector s)
    {
        if (this.number == s.number)
            return true;
        return false;
    }    
    
    public void setVisited(boolean v) {visited = v;}
    public boolean getVisited() {return visited;}        

    //this is set when ZTM finishes an unknown sector
    boolean complete = false;
    public void setComplete(boolean c) {complete = c;}
    public boolean getComplete() { return complete;}
    

	String area = new String();
    public void setArea(String a) {area = a;}
    public String getArea() {return area;}

	public String toString()
	{
		String output = "s~" + Integer.toString(number) + "~";

        output += "v~" + visited + "~";
        
		output += "w~" + Integer.toString(warps.size()) + "~";
		for (int counter = 0; counter < warps.size(); counter++)
		{
		    output += ((Integer) warps.elementAt(counter)).intValue() + "~";
		}
        
        if (area != null && area.length() > 0) 
            output += "a~" + area + "~";
            
		if (beacon != null)
		{
			output += "b~" + beacon + "~"; 
		}

		if (navhaz > 0)
		{
			output += "n~" + Integer.toString(navhaz) + "~";
		}
		
		if (planetCount > 0)
		{
			output += "pc~" + Integer.toString(planetCount) + "~";	
		}
		
		if (numFighters > 0)
		{
			output += "f~" + Integer.toString(numFighters) + "~" + Integer.toString(fighterType) + "~";
  		}
			
        if (getNote() != null && getNote().length() > 0)
        {
            output += "sn~" + getNote() + "~";
        }

        //NEW STUFF  -- ANYTHING ADDED GOES HERE
        output += "c~" + (new Boolean(getComplete())).toString() + "~";
        
        
		return output;
	}

	static public Sector fromString(String a)
	{
	    Sector result;
        
        StringTokenizer tokenizer = new StringTokenizer(a, "~", false);
        
        String temp = tokenizer.nextToken();
        
   
        if (!temp.equals("s"))
            return null;
        
        result = new Sector(Integer.parseInt(tokenizer.nextToken()));
        
        temp = tokenizer.nextToken();
        if (!temp.equals("v"))
            return null;
        
        if (tokenizer.nextToken().equalsIgnoreCase("true"))
        {
            result.setVisited(true);
        }
        else
        {
            result.setVisited(false);
        }
        
        temp = tokenizer.nextToken();
        if (!temp.equals("w"))
            return null;      
        
        int numwarps = Integer.parseInt(tokenizer.nextToken());
        for (int counter = 0; counter < numwarps; counter++)
        {
            result.addWarp(Integer.parseInt(tokenizer.nextToken()));
        }
                
        
        if (tokenizer.hasMoreTokens()) 
            temp = tokenizer.nextToken();
        else
            return result;    
        
        if (temp.equals("a"))
        {
            result.area = tokenizer.nextToken();
            if (tokenizer.hasMoreTokens()) 
                temp = tokenizer.nextToken();
            else
                return result;    
        }
      
        if (temp.equals("b"))
        {
            result.beacon = tokenizer.nextToken();
            if (tokenizer.hasMoreTokens()) 
                temp = tokenizer.nextToken();
            else
                return result;    
        }

        if (temp.equals("n"))
        {
            result.setNavHaz(Integer.parseInt(tokenizer.nextToken()));
            if (tokenizer.hasMoreTokens()) 
                temp = tokenizer.nextToken();
            else
                return result;    
        }
		
		if (temp.equals("pc"))
        {
            result.setPlanetCount(Integer.parseInt(tokenizer.nextToken()));
            if (tokenizer.hasMoreTokens()) 
                temp = tokenizer.nextToken();
            else
                return result;    
        }
        
        if (temp.equals("f"))
        {
            result.setNumFighters(Integer.parseInt(tokenizer.nextToken()));
            result.setFighterType(Integer.parseInt(tokenizer.nextToken()));            
            if (tokenizer.hasMoreTokens()) 
                temp = tokenizer.nextToken();
            else
                return result;    
        }

        if (temp.equals("sn"))
        {
            result.setNote(tokenizer.nextToken());
            if (tokenizer.hasMoreTokens())         
                temp = tokenizer.nextToken();
            else
                return result;    
        }

        //ANYTHING NEW GOES HERE
        
        if (temp.equals("c"))
        {
            Boolean.valueOf(tokenizer.nextToken()).booleanValue();
            if (tokenizer.hasMoreTokens())         
                temp = tokenizer.nextToken();
            else
                return result;                
        }


        return result;

	}


    public void setNavHaz(int tnav)
	{
		navhaz = tnav;
	}
	public int getNavHaz()
	{
		return navhaz;
	} 
	
	private Vector planetNum;
	
	private int firstPlanetNum  = 0;
	public void setFirstPlanetNum(int num) 
	{ 
		planetNum = new Vector();
		planetNum.add(new Integer(num));
	}
	public void addPlanetNum(int num)
	{
		planetNum.add(new Integer(num));
	}
	public int getPlanetNum(int index)
	{
		Integer i = (Integer)planetNum.elementAt(index-1);
		return i.intValue();
	}
	public int getPlanetNumSize()
	{
		return planetNum.size();
	}
	
	private boolean hasPlanet = false;
	public void setHasPlanet(boolean b){hasPlanet = b;}
	public boolean getHasPlanet(){return hasPlanet;}
	
	private int planetCount;//based on holoscan
	public void setPlanetCount(int num){planetCount = num;}
	public int getPlanetCount(){return planetCount;}
	//add to save stuff
	
	private boolean hasAnom = false;
	public void setHasAnom(boolean b){hasAnom = b;}
	public boolean getHasAnom(){return hasAnom;}
	
	private int numFighters = 0;
	public int getNumFighters() { return numFighters;}
	public void setNumFighters(int f) { numFighters = f;}

	private int fighterType = FIG_TYPE_NONE;
	public int getFighterType() { return fighterType;}
	public void setFighterType (int f) {fighterType = f;}

	private String fighterOwner = "";
	private boolean fighterFriendly = false;
	public void setFighterOwner(String owner) 
	{
		if (owner.equals("yours") || owner.equals("belong to your Corp"))
		{
			fighterFriendly = true;
		} 
		else
		{
			fighterFriendly = false;
		}
		fighterOwner = owner;
	}
	
	public String getFighterOwner() { return fighterOwner;}
	public boolean getFighterFriendly() { return fighterFriendly;}
	
	int densityScan = 0;
	public void setDensityScan(int ds){densityScan = ds;}
	public int getDensityScan(){return densityScan;}
	public boolean getSafeDensity()
	{	//if not fedspace/Stardock?//navhaz!!
		if ((densityScan == 0 || densityScan == 100) && navhaz == 0)
		{
			return true;
		}
		else
		{
			//Hrmm why don't that compile. Its late and my head hurts:(
			/*Sector sda = info.getSector(info.getSD());        
			int sec = info.getSD();
			*/
			
			if((number > 0 && number < 11))
			{
				return true;//fedspace
			}
			else
			{
				return false;
			}
		}
	} 

	
    public Vector getWarps()
    {
        return getWarps(TWSession.getCurrentSession().getInfo(), true);
    } 

    public Vector getWarps(boolean includeOneWay)
    {
        return getWarps(TWSession.getCurrentSession().getInfo(), includeOneWay);
    }	

    public Vector getWarps(TWInfo info)
    {
	    return getWarps(info, true);
    }    
    public Vector getWarps(TWInfo info, boolean includeOneWay) 
    {
        Vector result = new Vector();
        for (int counter = 0; counter < warps.size(); counter++)
        {
	    Sector s = info.getSector(((Integer)warps.elementAt(counter)).intValue());
	    if (includeOneWay || !Sector.isOneWayWarp(this, s))	
	            result.addElement(s);
        }
        
        return result;
    }            
	
	public void setNote(String noteInfo)
	{
		note = noteInfo + "\n";
	}
	
	public void clearNote()
	{
		note = "";
	}
	
	public void appendNote(String noteInfo)
	{
		note = note + "\n" + noteInfo;
	}
	
	public String getNote()
	{
		return new String(note);
	}
	
	String deadendNote = "";
	public void setDeadendNote(String den)
	{
		deadendNote = den;
	}
	public void appendDeadendNote(String den)
	{
		deadendNote =deadendNote + "\n" + den;
	}
	public String getDeadendNote()
	{
		return new String(deadendNote);
	}

    static public boolean isOneWayWarp(Sector from, Sector to)
    {
        Vector w = to.getWarps();
        boolean result = true;
        
        for (int counter = 0; counter < w.size() && result; counter++)
        {
           result = (!((Sector) w.elementAt(counter)).equals(from));
        }

        return result;
    }

    public boolean isDeadEnd()
    {
        //this function can change if getWarps(false) returns "true" one way warps
        Vector w = getWarps();
        for (int counter = 0; counter < w.size(); counter++)
        {
            Sector t = (Sector) w.elementAt(counter);
            if (isOneWayWarp(this, t) && (t.getVisited() || t.getComplete()))
            {
                w.removeElementAt(counter);
                counter--;
            }
        }

        return ((getVisited() || getComplete()) && w.size() == 1);
    }
}