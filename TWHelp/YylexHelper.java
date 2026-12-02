package TWHelp;

import java.util.Vector;
import java.util.StringTokenizer ;

public class YylexHelper
{
    static Yylex yylex;
	static public int traderMode = 0; 
	static Vector tempTrader;
	static boolean emptyShip;
	
	static public void setYylex(Yylex y)
    {
        yylex = y;
    }


    static int comval = 0;
    static int comprod = 0;
    static public void handleCommerceReport()
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();    
        Sector c = info.getCS();
        
        if (c.port == null)
        {
            c.port = new Port(c);
            info.addPort(c.port);
        }
        c.port.setVisited(true);

        if (comval == 0)
        {						  
            c.port.state[comprod][comval] = yylex.readNumber();
        }
        else if (comval == 1)
        {
            c.port.state[comprod][comval] = yylex.readNumber();
            c.port.state[comprod][2] = (int) (((double) c.port.state[comprod][0]) / ((double) c.port.state[comprod][1] / 100.0));    
        }
        else
        {
            info.ti.setHoldContents(comprod, yylex.readNumber());
        }
        comval++; 

        if (comval > 2)
        {
            comval = 0;
            comprod++;
        }
        if (comprod > 2)
        {
            comprod = 0;
            comval = 0;
            yylex.yybegin(yylex.YYINITIAL);
        }	        
    }

    static public void handleStealingReport()
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();        
        int amount = yylex.readNumber();
        Port p = info.getCS().port;

        if (comval == 0)
        {
            p.state[comprod][0] = amount;
        }
        else if (comval == 1)
        {
            p.state[comprod][3] = amount;
        }
        else
        {
            info.ti.setHoldContents(comprod, amount);
        }
        comval++;

        if (comval > 2)
        {
            comval = 0;
            comprod++;
        }

        if (comprod > 2)
        {
            comprod = 0;
            comval = 0;
            yylex.yybegin(yylex.YYINITIAL);
        }    
    }
	
	static public void resetPlayersPresent()
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		info.clearPlayersPresent();
		info.clearShipsPresent();
		info.clearFedsPresent();
		info.clearAliensPresent();
	}

	static void setMode(String s)
	{	
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		if (s.substring(8,9).indexOf(":") == -1)
		{
			return;
		}
		String t = s.substring(0,8);
		t.trim();
		Vector v = (Vector) info.getAliens();
		
		if (t.indexOf("Traders") != -1)
		{
			traderMode = 0;
			return;	
		}

		if (t.indexOf("Federals") != -1)
		{
			traderMode = 2;
			return;
		}
		
		if (t.indexOf("Ferrengi") != -1) //for non gold ferrengi
		{
			traderMode = 1;
			return;
		}
		
		if (t.indexOf("Aliens") != -1)//for non gold aliens
		{
			traderMode = 1;
			return;
		}
		
		for (int i = 0; i < v.size(); i++)
		{
			String a = (String) v.elementAt(i);
			if (a.indexOf(t) != -1)
			{
				traderMode = 1;
				return;
			}
		}
	}
	
	static void addTraderPresent(Vector v)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		switch (traderMode)
		{
			case 0://person
				info.addPlayerPresent(v);
				break;
			case 1://alien
				info.addAlienPresent(v);
				break;
			case 2://fed
				info.addFedPresent(v);
				break;
			default:
				info.addAlienPresent(v);
				break;
		}
	}
	static public void handleDisplayTraders(String s)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();    		
		setMode(s);
		boolean found = false;
		int locA = 0;
	
		for (int i = 0; i < yylex.ranks.size(); i++)
		{
			if (s.indexOf((String)yylex.ranks.elementAt(i)) != -1)
			{
				found = true;
				locA = s.indexOf((String)yylex.ranks.elementAt(i));
				locA = locA + ((String)yylex.ranks.elementAt(i)).length();
			}
		}
		//Private 1st Class --==[ Freejack ]==-- [11], w/ 98 ftrs,  
		if (found)
		{
			emptyShip = false;
			int locB = s.indexOf(", w/");
			String name = s.substring(locA + 1,locB);
			boolean corp = false;
			int corpNum = 0;
			String bracket = name.substring(name.length()-1);
			if (bracket.equals("]"))
			{
				int a = 0;
				int begin = 0;
				while (name.indexOf("[",begin) != -1)
				{
					a = name.indexOf("[", begin);
					begin = name.indexOf("[", begin) + 1;
				}
				
				int b = name.length()-1;
				String c = name.substring(a+1,b);
				corpNum = Integer.parseInt(c);
				String front = name.substring(0,a-1);
				String back = name.substring(b+1);
				name = front + back;
				corp = true;
			}
			int result[] = new int[2];
			int ftrs = s.indexOf(" ftrs");
			String fight = s.substring(locB + 5, ftrs);
			result = yylex.readNumber(fight, 0);
			ftrs = result[1];
			
			tempTrader = new Vector();
			
			tempTrader.add(name);
			tempTrader.add(new Integer(ftrs));
			tempTrader.add("dummy spot");
			if(corp)
				tempTrader.add(new Integer(corpNum));
			//addTraderPresent(v);
		}
		else if(s.indexOf("[Owned by]") != -1)
		{
			emptyShip = true;
			int a = s.indexOf("[Owned by]");
			String shipName = s.substring(10,a-1);
		
			String own = s.substring(a+11);
			
			locA = own.indexOf(", w/");
			String name = own.substring(0,locA);
			int corpNum = 0;
			boolean corp = false;
			String bracket = name.substring(name.length()-1);
			if (bracket.equals("]"))
			{
				int na = 0;
				int begin = 0;
				while (name.indexOf("[",begin) != -1)
				{
					na = name.indexOf("[", begin);
					begin = name.indexOf("[", begin) + 1;
				}
				
				int nb = name.length()-1;
				String c = name.substring(na+1,nb);
				corpNum = Integer.parseInt(c);
				String front = name.substring(0,na-1);
				String back = name.substring(nb+1);
				name = front + back;
				corp = true;
			}
			
			int result[] = new int[2];
			int ftrs = own.indexOf(" ftrs");
			
			String fight = own.substring(locA + 5, ftrs);
			result = yylex.readNumber(fight, 0);
			ftrs = result[1];
			tempTrader = new Vector();
			tempTrader.add(name);
			tempTrader.add(new Integer(ftrs));
			tempTrader.add("dummy spot");
			tempTrader.add(shipName);
			if(corp)
				tempTrader.add(new Integer(corpNum));	
		
		}
	}
	
	static public void handleTraderShipType(String s)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		Vector st = (Vector) info.getAllShipTypes();
		for (int i = 0; i < st.size(); i++)
		{
			ShipType ship = (ShipType) st.elementAt(i);
		
			if (s.indexOf(ship.className) != -1)
			{
				tempTrader.remove(2);
				tempTrader.add(2,ship);
				if(!emptyShip)
					addTraderPresent(tempTrader);
				else
					info.addShipPresent(tempTrader);
			}
		}
		
	}
	
	static public void densityScanB(int tempInt)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		if (info.getSector(info.ti.getTempSectorValue()) != null)
		{
			Sector tSec = info.getSector(info.ti.getTempSectorValue());
			tSec.setDensityScan(tempInt);
		}
		else
		{
			Sector tSec = new Sector(info.ti.getTempSectorValue());
			info.addSector(tSec);
		}
	}
    
	static public void portdef(String lineString)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		Sector c = info.getCS();    
	    if (lineString.indexOf("<=-DANGER-=>") > -1)
	    {       
	        if (c.port != null)
	        {
	            info.removePort(c.number);
	            c.port = null;
	        }
	    }   
	    else
	    {
	        int comma = lineString.lastIndexOf(',');
	        c.port.name = lineString.substring(0, comma);
	        String theRest = lineString.substring(comma + 1);
	        int type[] = yylex.readNumber(theRest, 0);
	        info.getCS().port.setType(type[1]);        
	    } 
    }
	
	static public void shipNameState(String s, String tempChar)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();    		
		String sub = s;// quick edit
		StringTokenizer st = new StringTokenizer(sub);
		
		String n = st.nextToken();
		while (st.hasMoreTokens())
		{
			n = n + " " + st.nextToken();
		}	
		int num;
		if ((num = info.getShipTypeNumber(n)) != -1)
		{
			ShipType ship = info.getShipType(num);
			if (ship != null)
			{
				ship.catalog =  tempChar;
				info.upDateShip(ship);
			}
		}
		
	}
	
	static public void ShipScan(int[] a, String linestring)
	{
        TWInfo info = TWSession.getCurrentSession().getInfo();        
		Ship s = new Ship();
		s.number = a[1];
		a = yylex.readNumber(linestring, a[0]);
		s.sector = info.getSector(a[1]);                         
		if (s.sector == null)
		{
		s.sector = new Sector(a[1]);
		info.addSector(s.sector);
		}

		int startname = a[0] + 1;
		int endname = startname + 15;
		s.name = linestring.substring(startname, endname);
		if (linestring.indexOf("Corp", endname) > -1)
		{
		s.corporate = true;
		}
		else
		{
		s.corporate = false;
		}

		a = yylex.readNumber(linestring, endname);
		s.fighters = a[1];
		if (linestring.charAt(a[0]) == 'T')
		s.fighters *= 1000;

		a = yylex.readNumber(linestring, a[0]);
		s.shields = a[1];
		if (linestring.charAt(a[0]) == 'T')
		s.shields *= 1000;

		a = yylex.readNumber(linestring, a[0]);
		s.hops = a[1];    

		String shipclass = linestring.substring(55);
		StringTokenizer st = new StringTokenizer(shipclass);
		String sc = "";
		if(st.hasMoreTokens())
		sc = st.nextToken();
		while (st.hasMoreTokens()) 
		{
		sc = sc + " " + st.nextToken();
		}
		s.shiptype = info.getShipTypeNumber(sc);


		info.addShip(s);
	}
}
