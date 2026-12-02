package TWHelp;

import java.util.Hashtable;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Date;



public class TWInfo extends TWObject
{
    Hashtable sectors;
    Hashtable ports;
    Hashtable planets;
    Vector ships;
    long timeDiff;
    public int stardock;
	int uniSize;
    public int turnlimit;
	
    private Sector cs;
    private Planet cp;
    public TraderInfo ti;
    
	Vector aliens;
	Vector playersPresent;
	Vector shipsPresent;
	Vector fedsPresent;
	Vector aliensPresent;
    Hashtable bubbles;
	
    public Vector currentPath;
    


    TWInfo()
    {    
        sectors = new Hashtable();
        ports = new Hashtable();
        planets = new Hashtable();
		bubbles = new Hashtable();
        ships = new Vector();
        timeDiff = 0;
        stardock = -1;
        aliens = new Vector();
    	playersPresent = new Vector();
		shipsPresent = new Vector();
		fedsPresent = new Vector();
		aliensPresent = new Vector();
	}


    //public static Object getPersistantInfo() 
    public void init()
    {
        ti = new TraderInfo();
        ti.init();
    }
    
    public static boolean isSingular() {return true;}
    public static String getName() {return "";}  
      

    public synchronized void setPersistantInfo(Object info) 
    {
        //kept for legacy sake...remove later on.
        //THIS CAN NEVER CHANGE.  IT ALWAYS HAS TO BE A HASHTABLE
		Hashtable arguments = (Hashtable) info;

		Hashtable sectorhash = (Hashtable) arguments.get("sectors");
        Hashtable porthash = (Hashtable) arguments.get("ports");
		Hashtable bubblehash = (Hashtable) arguments.get("bubbleHash");
		Hashtable shipTypesHash = (Hashtable) arguments.get("shipTypesHash");
		

        Enumeration e = sectorhash.keys();
        while (e.hasMoreElements())
        {
        
            String s = (String) sectorhash.get(e.nextElement());
            Sector t = Sector.fromString(s);
            if (t != null)
            {
                addSector(t);
            }
            else
            {
                System.out.println("BAD SECTOR STRING: " + s);
            }
        }

        e = porthash.keys();
        while (e.hasMoreElements())
        {
            String s = (String) porthash.get(e.nextElement());
            Port t = Port.fromString(s);
            if (t != null)
            {
                t.sector.port = t; //SHOULDN'T HAVE TO DO THIS
                addPort(t);
            }
            else
            {
                System.out.println("BAD PORT STRING: " + s);
            }
        }
    
		e = bubblehash.keys();
        while (e.hasMoreElements())
        {
            String s = (String) bubblehash.get(e.nextElement());
            Bubble b = Bubble.fromString(s);
            if (b != null)
            {
                addBubble(b);
            }
            else
            {
                System.out.println("BAD Bubble STRING: " + s);
            }
        }
		
		shipTypes = new Vector();
		if (shipTypesHash != null)
		{
			e = shipTypesHash.keys();
			System.out.println(shipTypesHash.size() + " size of hash");
	        while (e.hasMoreElements())
	        {
	            String s = (String) shipTypesHash.get(e.nextElement());
	            ShipType t = ShipType.fromString(s);
	            if (t != null)
	            {
	                shipTypes.add(t);
	            }
	            else
	            {
	                System.out.println("BAD SHIP TYPE: " + s);
	            }
	        }
		}
	}


    
    public synchronized Sector getCS() {return cs;}
    public synchronized void setCS(Sector c) 
    {
        Sector oldcs = cs;
        cs = c; 
        
        if (oldcs == null || !cs.equals(oldcs))
           TWSession.getCurrentSession().getHelper().updateStatus();
    }
    
    public synchronized void setCS(int n) 
    {
        Sector s = getSector(n);
        if (s != null)
            setCS(s);
        else
        {
            s = new Sector(n);
            addSector(s);
            setCS(s);
        }    
    }
    public synchronized Planet getCP() {return cp;}
    public synchronized void setCP(Planet p) {cp = p;}
    
    public synchronized Vector getAllShips() {return ships;}
    public synchronized void clearShips() {ships.removeAllElements();}
    public synchronized void addShip(Ship s) {ships.addElement(s);}
	
	public synchronized Vector getPlayersPresent() { return playersPresent;}
	public synchronized void clearPlayersPresent() { playersPresent.clear();}
	public synchronized void addPlayerPresent(Vector v) { playersPresent.add(v);}
	
	public synchronized Vector getShipsPresent() { return shipsPresent;}
	public synchronized void clearShipsPresent() { shipsPresent.clear();}
	public synchronized void addShipPresent(Vector v) { shipsPresent.add(v);}
	
	public synchronized Vector getAliensPresent() { return aliensPresent;}
	public synchronized void clearAliensPresent() { aliensPresent.clear();}
	public synchronized void addAlienPresent(Vector v) { aliensPresent.add(v);}
	
	public synchronized Vector getFedsPresent() { return fedsPresent;}
	public synchronized void clearFedsPresent() { fedsPresent.clear();}
	public synchronized void addFedPresent(Vector v) { fedsPresent.add(v);}
	
	
    public synchronized void setTime(Date d) 
    {
            timeDiff = d.getTime() - (new Date()).getTime();
    }
    
    public synchronized Date getTime() 
    {
        return new Date((new Date()).getTime() + timeDiff);
    }

    public synchronized void setSD(int s) {stardock = s;}
    public synchronized int getSD() {return stardock;}
	
	 public synchronized void setUniSize(int s) {uniSize = s;}
    public synchronized int getUniSize() {return uniSize;}
	
    public synchronized void setTurnLimit(int t) {turnlimit = t;}
    public synchronized int getTurnLimit() {return turnlimit;}
    
	public void addAlien(String s)
	{
		aliens.add(s);
	}
	public void resetAliens() { aliens.clear();}
	public Object getAliens() 
	{ 
		if(aliens != null)
			return aliens.clone();	
		else
			return null;
	}

	public boolean isAlien(String s)
	{
		boolean found = false;
		for (int i = 0; i < aliens.size(); i++)
		{
			String a = (String) aliens.elementAt(i);
			if(s.indexOf(a) != -1)
				found = true;
		}
		return found;
	}
	private boolean multiShipPages = false;
	public void setMultiShipPages(boolean b)
	{
		multiShipPages = b;
	}
	
	public boolean getMultiShipPages()
	{
		return multiShipPages;
	}
	
	private Vector shipTypes;
	
	public Object getAllShipTypes()
	{
		if (shipTypes == null)
		{
			shipTypes = new Vector();
		}
		return shipTypes.clone();
	}
	
	public void addShip(ShipType sh)
	{
		System.out.println("ship added");
		System.out.println(sh.toString());	
		if (shipTypes == null)
		{
			shipTypes = new Vector();
			shipTypes.add(sh);
		}
		else
		{
			boolean found = false;
			for (int i = 0; i < shipTypes.size(); i++)
			{
				ShipType s = (ShipType) shipTypes.elementAt(i);
				if(s.number == sh.number)
					found = true;
			}
			if(!found)
				shipTypes.add(sh);
		}
	}
	
	public void upDateShip(ShipType sh)
	{
		if (shipTypes == null)
		{
			shipTypes = new Vector();
			shipTypes.add(sh);
		}
		else
		{
			boolean found = false;
			for (int i = 0; i < shipTypes.size(); i++)
			{
				ShipType s = (ShipType) shipTypes.elementAt(i);
				if(s.number == sh.number)
				{
					found = true;
					shipTypes.remove(i);
					shipTypes.add(sh);
				}	
			}
			if(!found)
				shipTypes.add(sh);
		}
	}
	
	public void clearShipTypes()
	{
		shipTypes = new Vector();
	}
	
	//getshiptype name/number
	public ShipType getShipType(int st)
	{
		if (shipTypes != null)
		{
			for (int i = 0; i < shipTypes.size(); i++)
			{
				ShipType stype = (ShipType) shipTypes.elementAt(i);
				if(stype.number == st)
					return stype;
			}
		}
		
		return null;
	}
	
	public int getShipTypeNumber(String st)
	{
		System.out.println(st);
		if (shipTypes != null)
		{
			System.out.println("ere");
			for (int i = 0; i < shipTypes.size(); i++)
			{
				ShipType stype = (ShipType) shipTypes.elementAt(i);
				System.out.println(stype.className);
				if(stype.className != null && st.indexOf(stype.className) != -1)
					return stype.number;
			}
		}
		
		return -1;
	}
	
	public int getShipTypesSize()
	{
		if(shipTypes != null)
			return shipTypes.size();
		else
			return 0;
	}
	
    public void addSector(Sector s)
    {
        sectors.put(new Integer(s.number), s);        
    }

    public void addPort(Port p)
    {
        ports.put(new Integer(p.sector.number), p);                     
    }

    public void removePort(int i)
    {
        ports.remove(new Integer(i));                     
    }


    public void addPlanet(Planet p)
    {
        planets.put(new Integer(p.number), p);
    }

    public Sector getSector(int s)
    {
        return (Sector) sectors.get(new Integer(s));
    }

    public int getRecordedSectorSize() {
        return sectors.size();
    }

    public Enumeration getAllSectors()
    {
        return sectors.elements();
    }

    public Enumeration getAllPorts()
    {
        return ports.elements();
        
    }

    public Enumeration getAllPlanets()
    {
        return planets.elements();
    }

    public Port getPort(int p)
    {
        return (Port) ports.get(new Integer(p));
    }
    
    public Planet getPlanet(int p)
    {
        return (Planet) planets.get(new Integer(p));
    }

    public Vector getNearestPorts(Sector s, int hops)
    {
        int t[] = new int[3];
        t[0] = t[1] = t[2] = 2;
        return getNearestPorts(s, hops, t);
    }

    public Vector getNearestPorts(Sector s, int hops, int f, int o, int e)
    {
        int t[] = new int[3];
        t[0] = f; t[1] = o; t[2] = e;
        return getNearestPorts(s, hops, t);               
    }   
    
    public Vector getNearestPorts(Sector s, int hops, int type[])
    {
        Vector q[] = new Vector[hops + 1]; //clever, aren't I? //probably not :)
        Vector done = new Vector();
        Vector result = new Vector();

        int counter;        
        done.addElement(s);
        Vector t = s.getWarps(this);
        //we can't use addAll...doh!!!
        q[0] = new Vector();
        for (counter = 0; counter < t.size(); counter++)
            q[0].addElement(t.elementAt(counter));



        int hop = 0;
        if (hop <= hops - 1)
            q[hop + 1] = new Vector();
        while (hop <= hops - 1)
        {

            if (q[hop].size() > 0)
            {
                Sector m = (Sector) q[hop].elementAt(0);
                q[hop].removeElementAt(0);
                done.addElement(m);

                if (m.port != null && !ti.isBusted(m) &&
                    (type[0] == 2 || type[0] == m.port.getTransactionType(0)) &&
                    (type[1] == 2 || type[1] == m.port.getTransactionType(1)) &&
                    (type[2] == 2 || type[2] == m.port.getTransactionType(2)))
                {
                    Object o[] = new Object[2];
                    o[0] = new Integer(hop);
                    o[1] = m;
                    result.addElement(o);    
                }     

                if (hop < hops - 1)
                {
                    Vector n = m.getWarps(this);
                    for (counter = 0; counter < n.size(); counter++)
                    {
                        if (!done.contains(n.elementAt(counter)))
                            q[hop + 1].addElement(n.elementAt(counter));
                    }
                }          


            }
            else
            {
                hop++;
                if (hop <= hops - 1)
                    q[hop + 1] = new Vector();
            }
        }

        return result;
    }

    //0 = buy, 1 = sell, 2 = trade, 3 = don't care
    public Vector calculatePortPairs(int hops, int minamount, boolean fuel, boolean organics, boolean equipment, boolean twoway)
    {
        Enumeration e;
        Sector s, pair[];
        String key;
        Port p, p2;
        Vector v;
        Object o;
        int counter, vsize, minprod, type[];
        Hashtable portlists = new Hashtable();

        Hashtable almostResult = new Hashtable();
        Vector result = new Vector();


        e = ports.elements();        

        //put it all in a list
        while (e.hasMoreElements())
        {
            p = (Port) e.nextElement();

            if ((!twoway || p.type < 7) && 
                ((fuel && organics && p.getTransactionType(0) != p.getTransactionType(1)) ||
                (fuel && equipment && p.getTransactionType(0) != p.getTransactionType(2)) ||
                (organics && equipment && p.getTransactionType(1) != p.getTransactionType(2))))
            {                            
                type = new int[3];            
                type[0] = type[1] = type[2] = 2;
                if (fuel) type[0] = 1 - p.getTransactionType(0);
                if (organics) type[1] = 1 - p.getTransactionType(1);
                if (equipment) type[2] = 1 - p.getTransactionType(2);

                v = getNearestPorts(p.sector, hops, type);
                vsize = v.size();
                for (counter = 0; counter < vsize; counter++)
                {
                    p2 = ((Sector)((Object[]) v.elementAt(counter))[1]).port;

                    //make sure it meets minimum required values
                    if ((!fuel || (p.getProductAmount(0) >= minamount && p2.getProductAmount(0) >= minamount)) &&                            
                        (!organics || (p.getProductAmount(1) >= minamount && p2.getProductAmount(1) >= minamount)) &&
                        (!equipment || (p.getProductAmount(2) >= minamount && p2.getProductAmount(2) >= minamount)))
                    {

                        if (p.sector.number < p2.sector.number)
                        {
                            key = Integer.toString(p.sector.number) + "-" + Integer.toString(p2.sector.number);
                        }
                        else
                        {
                            key = Integer.toString(p2.sector.number) + "-" + Integer.toString(p.sector.number);
                        }

                        if ((pair = (Sector[]) almostResult.get(key)) == null)
                        {
                            pair = new Sector[2];
                            pair[0] = p.sector;
                            pair[1] = p2.sector;
                            almostResult.put(key, pair);
                        }
                        else
                        {
                            System.out.println(key);
                            result.addElement(pair);
                        }
                    }

                }
            }
        }

        System.out.println("FINISHED");
        return result;
    }         

    public Vector calculateEvilPortPairs(int hops, int minamount)
    {
        Enumeration e;
        Sector s, pair[];
        String key;
        Port p, p2;
        Vector v;
        Object o;
        int counter, vsize, minprod, type[];
        Hashtable portlists = new Hashtable();

        Hashtable almostResult = new Hashtable();
        Vector result = new Vector();


        e = ports.elements();        

        //put it all in a list
        while (e.hasMoreElements())
        {
            p = (Port) e.nextElement();

            if (p.getTransactionType(2) == 0 && p.getProductAmount(2) > minamount)
            {                            
                type = new int[3];            
                type[0] = type[1] = 2;
                type[2] = 0;

                v = getNearestPorts(p.sector, hops, type);
                vsize = v.size();
                for (counter = 0; counter < vsize; counter++)
                {
                    p2 = ((Sector)((Object[]) v.elementAt(counter))[1]).port;

                    //make sure it meets minimum required values
                    if (p.getProductAmount(2) > minamount)
                    {
                        if (p.sector.number < p2.sector.number)
                        {
                            key = Integer.toString(p.sector.number) + "-" + Integer.toString(p2.sector.number);
                        }
                        else
                        {
                            key = Integer.toString(p2.sector.number) + "-" + Integer.toString(p.sector.number);
                        }

                        if ((pair = (Sector[]) almostResult.get(key)) == null)
                        {
                            pair = new Sector[2];
                            pair[0] = p.sector;
                            pair[1] = p2.sector;
                            almostResult.put(key, pair);
                        }
                        else
                        {
                            result.addElement(pair);
                        }
                    }

                }
            }
        }
        
        return result;
    }         

	public void addBubble(Bubble bub)
	{
		bubbles.put(new Integer(bub.getDoor().number),bub);
	}
	
	public Bubble getBubble(int k)
	{
		return (Bubble)bubbles.get(new Integer(k));
	}
	
	public void deleteBubble(int k)
	{
		bubbles.remove(new Integer(k));
	}
	
	public Enumeration getBubbles()
	{
		return bubbles.elements();
	}
	
    public void clearBubbles()
    {
        bubbles.clear();
    }
    
    
	public String nearestFighter(int secChk)
	{
		Sector sec = (Sector) getSector(secChk);
		String results = "";
		
		
		int distance = 0;
		if (sec == null)
		{
			results = "Sector not explored.\nPlot a dummy course out of this sector and try again";
			return results;
		}
		
		if(ti.isDeployedFtr(sec.number))
		{
			results = "Fighter in search sector " + sec.number;
			return results;
		}	
		int count = 0;
		boolean doit = true;
		boolean result = false;
		
		Vector toPlot = new Vector();
		Vector toPlot2 = new Vector();
		Hashtable plotted = new Hashtable();
		
		Vector warps = sec.getWarps(this);
		if (warps != null)
		{
			count = 1;
			Enumeration eW = warps.elements();
			while (eW.hasMoreElements())
			{	
				Sector wsec = (Sector) eW.nextElement();
				if (!ti.isDeployedFtr(wsec.number))
				{
					toPlot.addElement(new Integer(wsec.number));
				}
				else
				{
					distance = 1;
					
					results = "Friendly figher found in sector " + wsec.number;
					results += "\nDistance of " + distance;
					return results;
				}
			}
		}
		if (toPlot.size() == 0)
		{
			results = "No route out of sector.\nPlot a dummy course out of this sector and try again";
			return results;
		}
		else
		{
			while (doit)
			{
				for (int i = 0;i< toPlot.size();i++)
				{
					Integer tint = (Integer)toPlot.elementAt(i);
					Sector mSec = getSector(tint.intValue());
					plotted.put(tint,tint);
					if (mSec != null)
					{
						Vector mwarps = mSec.getWarps(this);
						if (mwarps != null)
						{
							Enumeration me = mwarps.elements();
							while (me.hasMoreElements())
							{	
								Sector wsec = (Sector) me.nextElement();
								if (!ti.isDeployedFtr(wsec.number))
								{
									toPlot2.addElement(new Integer(wsec.number));
								}
								else
								{	
									count++;
									results = "Friendly figher found in sector " + wsec.number;
									results += "\nDistance of " + count;
									return results;
								}
							}
						}
						
					}
				}
				count++;
				if (toPlot2.size()== 0)
				{
					results = "No route found";
					return results;
				}
				else if (count > 100)
				{
					results = "No route found";
					return results;
				}
				else
				{
					boolean found = false;
					toPlot.clear();
					for (int y =0; y < toPlot2.size(); y++)
					{
						Integer tint = (Integer) toPlot2.elementAt(y);
						found = false;
						Integer plotInt = (Integer) plotted.get(tint);
						if(plotInt == null)
							found = false;
						else
							found = true;
					
						if (!found)
						{
							toPlot.addElement(tint);
						}
					}
					toPlot2.clear();
				}
			}
		}
		return results;
	}
	
	Vector toCheck = new Vector();
	Hashtable checked = new Hashtable();	
	
	public int plotPath(int from, int to, int voidSec)
	{
		Vector copy = new Vector();
		toCheck = new Vector();
		checked = new Hashtable(1000);
		boolean found = false;
		int loopCount = 0;
		
		if (from == to)
		{	//found 0
			return 0;
		}
		Integer iFrom = new Integer(from);
		checked.put(iFrom, iFrom);
		toCheckAdd(from);
		loopCount = 1;
		while (!found)
		{
			
			copy = (Vector)toCheck.clone();
			toCheck.clear();
			if (copy.size() == 0)
			{
				return -1;
			}
			if (loopCount > 50)
			{	//not found in 50 warps!
				return -1;
			}
			for (int i = 0; i < copy.size(); i++)
			{
				Integer tInt = (Integer) copy.elementAt(i);
				checked.put(tInt, tInt);
				if (tInt.intValue() == to)
				{
					found = true;
				}
				else
				{
					if(tInt.intValue() != voidSec)
						toCheckAdd(tInt.intValue());
				}
			}
			loopCount++;
		}
		return loopCount;
	}
	
	public void toCheckAdd(int secNum)
	{
		Sector tempSec = getSector(secNum);
		if (tempSec != null)
		{
			Vector v = tempSec.getWarps(this);
			if (v != null)
			{
				for (int i = 0; i < v.size(); i++)
				{
					Sector sec = (Sector) v.elementAt(i);
					Integer tint = new Integer(sec.number);
					if(inChecked(tint) == false)
						toCheck.add(tint);
				}
			}
		}
	}
	
	
	public boolean inChecked(Integer tin)
	{
		Integer temp = (Integer) checked.get(tin);
		if (temp == null)
			return false;
		else 
			return true;	
	}
	

}
        
    
    
