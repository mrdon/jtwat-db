package TWHelp;

import java.util.Vector;
import java.util.Hashtable;
import java.util.Date;
import java.util.StringTokenizer;
import java.util.Enumeration;

public class TraderInfo implements TWEventListener
{
    public static int FUEL = 0;
    public static int ORGANICS = 1;
    public static int EQUIPMENT = 2;
    public static int COLONISTS = 3;
    public static int EMPTY = 4;

    public static int DENSITY = 1;
    public static int HOLO = 2;
    
    public static final String CLEAR_BUST = "CLEAR_BUST";
    public static final String REQUEST_BUST = "REQUEST_BUST";



    TraderInfo()
    {

    }

    public void init()
    {
        TWSession.getCurrentSession().getHelper().addTWEventListener(this);
    }

       
    public synchronized void setPersistantInfo(Object info) 
    {
        //legacy code only
        Vector v = (Vector) info;
        busts = (Hashtable) v.elementAt(0);
        setLastSteal(((Integer) v.elementAt(1)).intValue());
    }


	public String name = new String();

	private int experience = 0;
    public void setExperience(int e) {experience = e; updateStatus();}
    public int getExperience() {return experience;}

	public int rank = 0;

	private int alignment = 0;
	public void setAlignment(int a) {alignment = a; updateStatus();}
	public int getAlignment() {return alignment;}

	private int credits = 0;
	public void setCredits(int c) {credits = c; updateStatus();}
	public int getCredits() {return credits;}
    
    private int turns = 0;
    public void setTurns(int t) {turns = t; updateStatus();}
    public int getTurns() {return turns;}

	private int holds = 0;
	public void setHolds(int h) {holds = h; updateStatus();}
	public int getHolds() {return holds;}

	private int scanners = 0;
	public void setScanners(int type)
	{ 	//1 = density
		//2 = Holo
		scanners = type;
	}
	public int getScanners() {return scanners;}
	
	private int photons = 0;
	public void setPhotons(int p) { photons = p;}
	public int getPhotons(){return photons;}
	
    private int currentShip = 0;
    public void setCurrentShip(int cs) {currentShip = cs;}
    public int getCurrentShip() { return currentShip;}
	
	private int holdContents[] = new int[5];  //see above for definitions
    public void setHoldContents(int n, int h) 
    {
        holdContents[n] = h; 
        if (n != EMPTY) holdContents[EMPTY] = holds - (holdContents[FUEL] + holdContents[ORGANICS] + holdContents[EQUIPMENT] + holdContents[COLONISTS]);
        updateStatus();
    }
    public int getHoldContents(int n) {return holdContents[n];}

    public void clearHolds()
    {
        holdContents[FUEL] = 0;
        holdContents[ORGANICS] = 0;
        holdContents[EQUIPMENT] = 0;
        holdContents[COLONISTS] = 0;
        holdContents[EMPTY] = holds;
    }

	private int fighters = 0;
	public void setFighters(int f) {fighters = f; updateStatus();}
	public int getFighters() {return fighters;}

	private int shields = 0;
	public void setShields(int s) {shields = s; updateStatus();}
	public int getShields() {return shields;}

// Hammer's Code 
	private boolean onCorp = false;
	public void setOnCorp(boolean o) {onCorp = o; updateStatus();}
	public boolean getOnCorp() {return onCorp;}
	
	private int corpNum = 0;
	public void setCorpNum(int c) { corpNum = c;}
	public int getCorpNum(){return corpNum;}
	
	private int shieldsScan = -1;
	public void setShieldsScan(int s) { shieldsScan = s;}
	public int getShieldsScan() { return shieldsScan;}
	
	private boolean hasPlanetScanners = false;
	public void setHasPlanetScanners(boolean b) { hasPlanetScanners = b;updateStatus();}
	public boolean getHasPlanetScanners(){return hasPlanetScanners;}
	
	Hashtable deployedFtrs = new Hashtable();
	
	
	public void deleteDeployedFtrs()
	{
		deployedFtrs = new Hashtable();
	}
	
	public Object getAllDeployedFtrs()
	{
		return deployedFtrs.clone();
	}
		
	public void addDeployedFtr(int sect)
	{
		deployedFtrs.put(new Integer(sect), new Integer(sect));
	}
	
	public boolean isDeployedFtr(int sect)
	{
		Integer temp = (Integer) deployedFtrs.get(new Integer(sect));
		if(temp != null)
			return true;
		else 
			return false;	
	}

	private int tempSectorValue = 0;
	public void setTempSectorValue (int ep) 
	{
		tempSectorValue = ep;
	}
	public int getTempSectorValue()	
	{
		return tempSectorValue;
	}


	public int shiptype = -1;
	public int getShipType()//add to save details!
	{
		return shiptype;
	}
	
	public void setShipType(int s)
	{
		shiptype = s;
	}

    private int laststeal = -1;
    public Hashtable busts = new Hashtable();

    
    public void updateStatus()
    {
        TWSession.getCurrentSession().getHelper().updateStatus();
    }
    
    public boolean isLastSteal(Sector s)
    {
        if (s == null)
            return false;
        return (laststeal == s.number);
    }
    
    public int getLastSteal()
    {
        return laststeal;
    }
    
    public void setLastSteal(int s)
    {
        laststeal = s;
    }


    public boolean isBusted(Sector s)
    {
        if (s == null)
            return false;
        return isBusted(s.number);
    }
    
    public boolean isBusted(int sector)
    {        
        return busts.containsKey(new Integer(sector));
    }
    
    public void addBust(int sector)
    {
        addBust(sector, true);
    }
    
    public void addBust(int sector, boolean update)
    {
        busts.put(new Integer(sector), TWSession.getCurrentSession().getInfo().getTime());
    }

    public void addBust(int sector, Date d, boolean update)
    {
        busts.put(new Integer(sector), d);
    }

    public void clearBust(int sector)
    {
        Integer i = new Integer(sector);        
        if ( busts.get(i) != null)
        {
            busts.remove(i);
        }        
    }

    public void clearBust(int sector, Date d)
    {
        Integer i = new Integer(sector);
        Date a = (Date) busts.get(i);
        if (a != null && a.before(d))
        {
            busts.remove(i);
        }
    }
    
    public void clearAllBusts()
    {
        busts.clear();
    }
    
    
    public void importBusts(String s)
    {
        busts.clear();
        if (s != null && s.length() > 0)
        {        
            if (s.charAt(0) != 'T')
            { //old school
                StringTokenizer t = new StringTokenizer(s, ",\n\r", false);
                while (t.hasMoreElements())
                {
                    String st = (String) t.nextElement();
                    addBust((new Integer(st)).intValue(), false);
                }

            }
            else
            { // new school
                s = s.substring(1);
                StringTokenizer t = new StringTokenizer(s, "|,\n\r", false);
                while (t.hasMoreElements())
                {
                    String st = (String) t.nextElement();
                    String dt = (String) t.nextElement();
                    addBust((new Integer(st)).intValue(), new Date((new Long(dt)).longValue()),false);
                }            
            }
        }
    }
    
    public String exportBusts()
    { 
        StringBuffer result = new StringBuffer("T");
        
        Enumeration keys = busts.keys();

        while (keys.hasMoreElements())        
        {           
            Integer i = (Integer) keys.nextElement();
            result.append(i.toString() + "|" + (new Long(((Date) busts.get(i)).getTime())).toString());
            if (keys.hasMoreElements())
                result.append(",");
        }
        
        return new String(result);
    }
    
    
    public void processStatus (String s)
    {
		onCorp = false;
		scanners = 0;
		photons = 0;
		hasPlanetScanners = false;
	
        int i[] = Yylex.readNumber(s, 0);
        turns = i[1];
        i = Yylex.readNumber(s, i[0]);
        credits = i[1];
        i = Yylex.readNumber(s, i[0]);
        fighters = i[1];
        i = Yylex.readNumber(s, i[0]);        
        shields = i[1];
        i = Yylex.readNumber(s, i[0]);        
        holds = i[1];
        i = Yylex.readNumber(s, i[0]);                
        holdContents[0] = i[1];        
        i = Yylex.readNumber(s, i[0]);                
        holdContents[1] = i[1];        
        i = Yylex.readNumber(s, i[0]);         
        holdContents[2] = i[1];               
        i = Yylex.readNumber(s, i[0]); 
        holdContents[3] = i[1];                               
        holdContents[EMPTY] = holds - (holdContents[FUEL] + holdContents[ORGANICS] + holdContents[EQUIPMENT] + holdContents[COLONISTS]);
        
		if (s.indexOf("Phot") > -1)
		{
			i = Yylex.readNumber(s, s.indexOf("Phot"));
        	photons = i[1];
		}
		else
			photons = 0;
			
		if(s.indexOf("PlScn Yes") != -1)
			hasPlanetScanners = true;
		if(s.indexOf("LRS Holo") != -1)
			scanners = 2;
		else if(s.indexOf("LRS Dens") != -1)
			scanners = 1;	
		
        i = Yylex.readNumber(s, s.indexOf("Aln"));
        alignment = i[1];
        i = Yylex.readNumber(s, i[0]); 
        experience = i[1];      
	if (s.indexOf("Corp") != -1)
	{
		onCorp = true;
		i = Yylex.readNumber(s, s.indexOf("Corp"));		
	       	corpNum = i[1];
	}

	i = Yylex.readNumber(s, s.indexOf("Ship"));
        currentShip = i[1];          
        TWSession.getCurrentSession().getHelper().updateStatus();
        
        
//        Turns 209³Creds 22,061³Figs 15,166³Shlds 2,000³Hlds 150³Ore 105³Org 0   Equ 0³Col 0³Phot 0³Armd 0³Lmpt 2³GTorp 0³TWarp 2³Clks 0³Beacns 0³AtmDt 0       Crbo 0³EPrb 22³MDis 0³PsPrb No³PlScn Yes³LRS Holo³Aln 1,221³Exp 19,027         Ship 62 ImpSta                                                                
    }
    
    public String toString()
    {
        String result = " Exp: " + Integer.toString(experience) + " Align: " + Integer.toString(alignment);
        result += " Turns: " + Integer.toString(turns) + " Credits: " + Integer.toString(credits) + " Fighters: " + Integer.toString(fighters) + " Shields: " + Integer.toString(shields);
        
        
        
        result += "\nHolds: " + Integer.toString(holds) + " - Fuel: " + holdContents[FUEL] + " 0rganics: " + holdContents[ORGANICS] + " Equipment: " + holdContents[EQUIPMENT] + " Colonists: " + holdContents[COLONISTS] + " Empty: " + holdContents[EMPTY];
				
		if(getLastSteal() != -1)
		{
			result += "\nLast Steal: ";
        
	        if (isLastSteal(TWSession.getCurrentSession().getInfo().getCS()))
	            result += " (LAST STEAL HERE)";
			else
				result += Integer.toString(getLastSteal());
		}	
		if (isBusted(TWSession.getCurrentSession().getInfo().getCS()))
            result += " (BUSTED HERE)";
			
		return result;
    }

    public void handleTWEvent(Yytoken t)
    {
        if (t.id == Yytoken.RADIO_COMMAND)
        {
            String command = (String) t.args.elementAt(0);
            if (command.equals(CLEAR_BUST))
            {
                String data = (String) t.args.elementAt(1);
                int divider = data.indexOf("|");
                String sector = data.substring(0, divider);
                String time = data.substring(divider + 1);
                int sectornum = Integer.parseInt(sector);
                Date busttime = new Date(Long.parseLong(time));
                clearBust(sectornum, busttime);                                    
            }
            else if (command.equals(REQUEST_BUST))
            {
                shareBusts();
            }
        }
    }

    public void shareBusts()
    {
        Enumeration keys = busts.keys();

        while (keys.hasMoreElements())
        {
            Integer s = (Integer) keys.nextElement();
            long t = ((Date) busts.get(s)).getTime();
            String data = s.toString() + "|" + Long.toString(t);
            TWSession.getCurrentSession().getHelper().sendRadioCommand(CLEAR_BUST, data);
        }
    }

    public void shareBust(int i, long t)
    {
        String data = Integer.toString(i) + "|" + Long.toString(t);
        TWSession.getCurrentSession().getHelper().sendRadioCommand(CLEAR_BUST, data);
    }
    
    public void shareBustsMemo()
    {
        Enumeration keys = busts.keys();

        TWSession.getCurrentSession().getHelper().writeResponse("TT");

        while (keys.hasMoreElements())
        {
            Integer s = (Integer) keys.nextElement();
            long t = ((Date) busts.get(s)).getTime();
            String data = s.toString() + "|" + Long.toString(t);
            TWSession.getCurrentSession().getHelper().writeResponse(TWSession.getCurrentSession().getHelper().JTWAT_COMMAND + CLEAR_BUST + " :: " + data + "\n");
        }
        TWSession.getCurrentSession().getHelper().writeResponse("\n");
    }        
    
    public void requestBusts()
   {
        TWSession.getCurrentSession().getHelper().sendRadioCommand(REQUEST_BUST, "");
   }    
}


