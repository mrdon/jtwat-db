   
package TWHelp;
import java.io.PipedInputStream;
import java.util.Vector;
import java.util.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.SimpleTimeZone;
import java.util.StringTokenizer;

class Yytoken
{
    static int DEADTOKEN = -1;
   static int PORTDEF = 0;
   static int MAIN_PROMPT = 1;
   static int ENGAGE_AUTOPILOT_PROMPT = 2;
    static int ENGAGE_TRANSWARP = 4;
    static int BLIND_TRANSWARP = 5;    
    static int SECTOR_HOPS = 6;
    static int ENGAGE_TRANSWARP_CONFIRM = 7;

    
    static int AUTOPILOT_CONTINUE_PROMPT = 8;
    static int PAUSE = 9;
    static int CLEAR_AVOIDS = 10;
    static int REALLY_WANT_TO_WARP = 11;
    static int BLIND_TRANSWARP_CIT = 12;
	static int LOW_ORE = 13;
    static int FIG_ENCOUNTER = 14;
    static int MINE_ENCOUNTER = 15;    
    static int SHUTDOWN_AUTOPILOT_PROMPT = 16;

    static int LONG_RANGE_SCAN_SELECT_PROMPT = 100;
    static int JETTISON_PROMPT = 101;
    static int LAND_PROMPT = 102;
    static int TOW_MANNED = 103;
    static int WHICH_TRADER = 104;
    static int TOW_WHICH_SHIP = 105;
    static int TOW_SUCCESS = 106;
    static int TRANSPORT_WHICH_SHIP = 107;
    static int TRANSPORT_PASSWORD = 108;
    static int TRANSPORT_SUCCESS = 109;
    static int DROP_FIGS = 110;
    static int DROP_FIGS_OWN = 111;
    static int DROP_FIGS_TYPE = 112;
    static int ATTACK_WHO = 113;
    static int ATTACK_AMOUNT = 114;
    static int REPORT_SECTOR = 115;
    static int MINE_ATTACK = 116;
    static int LIMPET_ATTACH = 117;
    static int PHOTON_SHOT = 118;
	static int PHOTON_PROMPT = 119;

	static int SHIP_CAPTURED = 120;
	static int SAFETY_OVERRIDE = 121;
	static int FAILED_RETREAT = 122;
	static int FTRS_YOU_LOST = 123;
	static int ENEMY_FTR_DESTROYED = 124;
	static int COMBAT_WON = 125;
	static int SHIP_DESTROYED = 126;

	
	
    static int PLANET_PROMPT = 400;
    static int DISPLAY_PLANET = 401;
    static int FIGHTERS_LT = 402;
    static int FIGHTERS_LT_AMOUNT = 403;
    static int GROUP_SELECT = 404;
    static int POPULATION_REORG_AMOUNT = 405;
    static int COLONISTS_LT = 406;
    static int COLONISTS_LT_AMOUNT = 407;
    static int PRODUCT_LT = 408;
    static int PRODUCT_LT_AMOUNT = 409;
    static int TERRA_COLONISTS_LT = 410;
    static int TERRA_COLONISTS_LEFT = 411;
    static int CITADEL_PROMPT = 412;
    static int GENERATOR_PROMPT = 413;
    static int SHIELD_TOFROM = 414;
    static int SHIELD_AMOUNT = 415;
	
	static int PORT_PROMPT = 500;
	static int TRANSACTION_AMOUNT = 501;
	static int OFFER_AMOUNT = 502;
	static int NOT_INTERESTED = 503;
    static int STEAL_TYPE = 504;
	static int STEAL_PRODUCT = 505;
	static int STEAL_AMOUNT = 506;
	static int STEAL_SUCCESS = 507;
	static int STEAL_FAILURE = 508;
	static int ROB_AMOUNT = 509;
	static int NEG_PLANET = 510;
	static int UPGRADE_AMOUNT = 511;
	
	
	static int PROBE_CBYS = 600;
	static int PROBE_DESTROYED = 601;
	static int LAUNCH_ABORT = 602;
	static int NO_PROBES = 603; //this could be more clever!
	static int PROBE_PROMPT = 604;
	
	static int STARDOCK = 610;
	static int HARDWARE = 611;
	static int ATOMIC = 612;
	static int GENESIS = 613;
	static int SHIPYARD = 614;
	static int SDHOLDS = 615;
	static int SDFIGHTERS = 616;
	static int SDSHIELDS = 617;
	static int PCLASS = 618;
	static int HOLDS_CONFIRM = 619;
	static int EPROBE_BUY = 620;
	

	static int SET_PASSWORD = 621;
	static int SHIP_NAME = 622;
	
	static int OLD_SHIP = 627;
	static int STILL_INTERESTED = 628;
	static int PTORP_BUY = 629;
	static int SHIP_EXAMINE = 640;
	
	
    static int RADIO_COMMAND = 9996;
	static int CIM_HACK = 9997;
    static int STATUS = 9998;
    static int CIM_PROMPT = 9999;

	public int id;
	public Vector args;
    public String text; 
    public boolean event;

	public Yytoken(int i, Vector a, String s, boolean e)
	{
		id = i;
		args = a;
        text = s;
        event = e;
	}
    
    public boolean equals(Yytoken y)
    {
        boolean result = false;
        if (id == y.id)
        {
            if (args == null)
            {
                if (y.args == null)
                {
                    result = true;
                }
            }
            else if (args.size() == y.args.size())
            {
                boolean tr = true;
                for (int x = 0; x < args.size(); x++)
                {
                    if (!args.elementAt(x).equals(y.args.elementAt(x)))
                    {
                        tr = false;
                    }
                }
                
                result = tr;
            }
        }
        
        return result;
    }


	public String toString()
	{
        String argString = "";
		if (args != null)
            argString = "[" + args.toString() + "]";
            
        if (event)        
			return ("EVENT: " + Integer.toString(id) + " " + argString + " [" + text + "]");
		else
			return (Integer.toString(id) + " " + argString + " [" + text + "]");			
	}
}

interface LineCompletionHandler 
{
    public Yytoken onComplete(String text);
}

%%

%{
   private int comprod, comval, prprod, prval;
   private int comops[] = new int[3];
   private boolean newdef = false;
   public boolean nonWhiteSpace = false, junkChars = false, deleteLine = false, printLine = false, endStatus = false;
   private boolean playingLine;
   private boolean firstCommand = false; //set true when we hit the first command prompt
   private StringBuffer theLine, statusString = null, playingString;
   private Vector players;
   private boolean throw_status = false;
   private int shipscanlinecount;
   private boolean enableMailCommands = false;
   private  boolean figDefined = false;
   private boolean inSector = false;
   private Vector shipChars = new Vector();
   private ShipType tempShip = new ShipType();
   private String tempChar;
    private int enterCount;
   private boolean transmissionCaptureMessages;
   private String transmissionMessageType, transmissionName;
   private boolean sectorPathDefInWarps;
   private int sectorPathDefEnterCount;
   
   private Sector tempSector;


   private LineCompletionHandler completionHandler, defaultCompletion;
   private void setCompletionHandler (LineCompletionHandler c) {completionHandler = c;}

   
   private String whiteSpaceMask = new String("");
   public void setWhiteSpaceMask(String m) {whiteSpaceMask = m.toUpperCase();}
   
   public synchronized void setStatusToken(boolean s) {throw_status = s;}
   public synchronized boolean getStatusToken() { return throw_status;}
   
   public synchronized void setMailCommands(boolean s) {enableMailCommands = s;}
   public synchronized boolean getMailCommands() {return enableMailCommands;}
   
   private TWInfo info;
          
   public void init()
   {
       YylexHelper.setYylex(this);
       setCompletionHandler(defaultCompletion = new LineCompletionHandler() {
           public Yytoken onComplete(String text)
           {
                return null;
           }           
       });       
       yybegin(DUMMYSTATE);
   }   
   
   public void setInfo(TWInfo i) {info = i;}
   
   public static Vector ranks = new Vector();

   static 
   { 
        ranks.addElement("Annoyance");ranks.addElement("Nuisance 3rd Class");ranks.addElement("Nuisance 2nd Class");ranks.addElement("Nuisance 1st Class");ranks.addElement("Menace 3rd Class");ranks.addElement("Menace 2nd Class");ranks.addElement("Menace 1st Class");ranks.addElement("Smuggler 3rd Class");ranks.addElement("Smuggler 2nd Class");ranks.addElement("Smuggler 1st Class");ranks.addElement("Smuggler Savant");ranks.addElement("Robber");ranks.addElement("Terrorist");ranks.addElement("Pirate");ranks.addElement("Infamous Pirate");ranks.addElement("Notorious Pirate");ranks.addElement("Dread Pirate");ranks.addElement("Galactic Scourge");ranks.addElement("Enemy of the State");ranks.addElement("Enemy of the People");ranks.addElement("Enemy of Humankind");ranks.addElement("Heinous Overlord");ranks.addElement("Prime Evil");
        ranks.addElement("Civilian");ranks.addElement("Private");ranks.addElement("Private 1st Class");ranks.addElement("Lance Corporal");ranks.addElement("Corporal");ranks.addElement("Sergeant");ranks.addElement("Staff Sergeant");ranks.addElement("Gunnery Sergeant");ranks.addElement("1st Sergeant");ranks.addElement("Sergeant Major");ranks.addElement("Warrant Officer");ranks.addElement("Chief Warrant Officer");ranks.addElement("Ensign");ranks.addElement("Lieutenant J.G.");ranks.addElement("Lieutenant");ranks.addElement("Lieutenant Commander");ranks.addElement("Commander");ranks.addElement("Captain");ranks.addElement("Commodore");ranks.addElement("Rear Admiral");ranks.addElement("Vice Admiral");ranks.addElement("Admiral");ranks.addElement("Fleet Admiral");
   }
     
	public void setShipExamine(int mode)
	{
		switch (mode)
		{
			case 0:
				yybegin(SHIPSTATS);
				break;
			case 1:
				yybegin(YYINITIAL);
				break;
		}
	}
     
   public void setCIMMode(int mode)
   {
        switch (mode)
        {
            case 0:
                yybegin(CIM);
                break;
            case 1:
                yybegin(CIMSECTORDEF);
                break;
            case 2:
                yybegin(CIMPORTDEF);
                break;
            case 5:
                yybegin(YYINITIAL);
                break;
        }
    }

   
   private Yytoken lastToken = null;
   
   private Yytoken newYytoken(int i, Vector a, String s)
   {
      return newYytoken(i, a, s, false);
   }
   
   private Yytoken newYytoken(int i, Vector a, String s, boolean event)
   {
      Yytoken result = new Yytoken(i, a, s, event);
   
      if (!result.event)
      {        		
          if (lastToken != null)
          {
              if (lastToken.equals(result) && !nonWhiteSpace)
              {
              
                 result = null;
              } 
              else
              {
                 lastToken = result;
              }
          } 
          else
          {
            lastToken = result;
          }
      
          nonWhiteSpace = false;
      }
      
      return result;
   }
 
    int readNumber()
    {
        return readNumber(yytext(), 0)[1];
    }  
   
    public static int[] readNumber(String target, int offset)
    {
        int result[] = new int[2];
        StringBuffer newNumber = new StringBuffer();

        int c1;
        for (c1 = offset; c1 < target.length(); c1++)
        {
            if (Character.isDigit(target.charAt(c1)))
            {
                break;
            }
            else if (target.charAt(c1) == '-' && Character.isDigit(target.charAt(c1 + 1)))
            {
                newNumber.append('-');
                c1++;            
                break;
            }
        }
        
        if (c1 == target.length())
        {
            result[0] = result[1] = -1;
        }
        else
        {                      
            
            for (; c1 < target.length(); c1++)
            {
                if (Character.isDigit(target.charAt(c1)))
                {
                    newNumber.append(target.charAt(c1));
           
                }
                else if (c1 + 1 < target.length() && target.charAt(c1) == ',' && Character.isDigit(target.charAt(c1 + 1)))
                {
                    //keep going
                }
                else
                {
                    break;
                }
            }
            
            String resultString = new String(newNumber);
            result[0] = c1;
            result[1] = Integer.parseInt(resultString);
        }           
        
        return result;
    }
    
    void handleWhosOnline()
    {
    if (playingLine)
    {
        String t = new String(playingString);
        players.addElement(t.substring(0,t.length() - 1));
        playingString = new StringBuffer();
        playingLine = false;
    }
    else
    {
        Vector result = new Vector();
        String addto[] = null;
        String current_rank;
        
        for (int counter = 0; counter < players.size(); counter++)
        {
            String n = (String) players.elementAt(counter);
            int i = -1;
            current_rank = new String("");
            for (int counter2 = 0; counter2 < ranks.size(); counter2++)
            {
                String r = (String) ranks.elementAt(counter2);
                if ((i = n.indexOf(r)) > -1 && r.length() > current_rank.length())
                {
                    int endS = n.length();
                    if ((i = n.indexOf("[")) > -1)
                    {
                        endS = i - 1;
                    }
                    
                    addto = new String[2];
                    addto[0] = n;
                    addto[1] = n.substring(r.length() + 1, endS);
                    current_rank = r;
                }
            }           
            
            if (addto != null) result.addElement(addto);
        }
        
        TWSession.getCurrentSession().getHelper().updatePlayerList(result);        
        yybegin(WHOSONLINE3);
    }       
    }
/*
<DUMMYSTATE> .*\n {
System.out.println("DUMMY " + yytext());
    if (yytext().indexOf("Command [TL=") > -1)
    {
        yybegin(YYINITIAL);
        firstCommand = true;
        info.setCS((readNumber(yytext(), yytext().indexOf("]:[")))[1]);
        TWSession.getCurrentSession().getMap().update();    
	    return newYytoken(Yytoken.MAIN_PROMPT, null, yytext());
    }
    
}*/
   
%}
   
%notunix
%unicode

%state WARPLISTDEF
%state SECTORPATHDEF
%state COMMERCEREPORT
%state COMMERCEREPORT2
%state STEALING
%state STEALING_REPORT
%state PLANETREPORT
%state PLANETREPORT2
%state TOTALHOLDS
%state STATUS

%state SELFCHAT
%state CIM
%state CIMSECTORDEF
%state CIMSECTORDEF2
%state CIMPORTDEF
%state CIMPORTDEF2
%state WHOSONLINE
%state WHOSONLINE2
%state WHOSONLINE3
%state TRADERNAME
%state SHIPSCAN
%state SHIPSCAN2
//%state SHIPSCAN3 
%state TRANSMISSION

//hammers code
%state LANDSCAN
%state EPROBEENTER
%state DENSITYSCAN
%state DENSITYSCANB
%state DENSITYSCANC
%state DENSITYSCAND
%state DEPLOYEDFTRS
%state DEPLOYEDFTRSII

%state PLAYERSHIP
%state SHIPNAMESTATE
%state ATTACKPROMPT
%state SHIPCLASSSTATE
%state SHIPSTATS
%state TRADERSHIPTYPE
%state TRADERDISPLAY

%state DUMMYSTATE

CHAR=[A-Za-z]
WORD=[0-9A-Za-z']+
LINE=(.*)\n
DIGIT=[0-9]
NUMBER=[0-9]+(","[0-9]+)*
FLOAT={NUMBER}"."{NUMBER}
PORT_TYPE=(((S|B)(S|B)(S|B))|"Special")
TIME=({DIGIT}{DIGIT})":"({DIGIT}{DIGIT})":"({DIGIT}{DIGIT}) 
CLOCK={TIME}" "{CHAR}{2}
DATE={CHAR}{3}" "{CHAR}{3}" "{DIGIT}{2}", "{DIGIT}{4}
TIMESTAMP={CLOCK}" "{DATE}
FUEL="Fuel Ore"
ORG="Organics"
EQU="Equipment"
COL="Colonists"
EMP="Empty"
ANYPRODUCT=({FUEL}|{ORG}|{EQU}|{COL}|{EMP})
RANK={BAD_RANK}|{GOOD_RANK}
NAME=([A-Za-z0-9"!""-"".""'"" ""*"])+

%%


<DUMMYSTATE> "==-- Trade Wars 2002 --=="  {
    yybegin(YYINITIAL);
}


<YYINITIAL> ^"Sector  : " {NUMBER} {

	YylexHelper.resetPlayersPresent();

    int s = readNumber();
    newdef = false;
    Sector c;
    if ((c = info.getSector(s)) == null)
    {
        c = new Sector(s);
        info.addSector(c);
        newdef = true;        
    }

    c.visited = true;
    theLine = new StringBuffer();
	info.setCS(c);

    nonWhiteSpace = true;
	figDefined = false;
    TWSession.getCurrentSession().getMap().update();

/*<SECTORDEF>"." {
		info.getCS().area = theLine.toString();
		yybegin(YYINITIAL);

}*/

}




<YYINITIAL> "Beacon  :" {

    nonWhiteSpace = true;
    setCompletionHandler(new LineCompletionHandler(){
            public Yytoken onComplete(String text)
            {               
                info.getCS().beacon = text;
                return null;
            }
    });
}


<YYINITIAL> "Ports   : " {
    nonWhiteSpace = true;
    Sector c = info.getCS();
    if (c.port == null)
    {
        c.port = new Port(c);
        info.addPort(c.port);
        newdef = true;
    }

    setCompletionHandler(new LineCompletionHandler(){
            public Yytoken onComplete(String text)
            {               
                YylexHelper.portdef(text);
                return null;
            }
    });
}



<YYINITIAL>"NavHaz  : "{NUMBER} {
    nonWhiteSpace = true;
	info.getCS().navhaz = readNumber();
}

<YYINITIAL> "Max F" {
	deleteLine = true;
}

<YYINITIAL> "Fighters: "{NUMBER}" / "{NUMBER} {
}


<YYINITIAL> "Fighters: "{NUMBER} {
	figDefined = true;
	nonWhiteSpace = true;
	info.getCS().setNumFighters(readNumber());

	setCompletionHandler(new LineCompletionHandler(){
	        public Yytoken onComplete(String text)
	        {               
    	        String figString = text;
	            
	            String owner = figString.substring(figString.indexOf('(') + 1, figString.lastIndexOf(')'));	
    	        info.getCS().setFighterOwner(owner);	    
	    
	            if (figString.indexOf("[Toll]") > -1)
    	        {
    	        	info.getCS().setFighterType(Sector.FIG_TYPE_TOLL);		
	            }
	            else if (figString.indexOf("[Defensive]") > -1)
    	        {	
        	       	info.getCS().setFighterType(Sector.FIG_TYPE_DEFENSE);		
	            }
	            else 
	            {
    	        	info.getCS().setFighterType(Sector.FIG_TYPE_OFFENSE);		
	            }
	
                System.out.println(info.getCS().getFighterType());            
               return null;
	        }
	});
}



<YYINITIAL>"Warps to Sector(s) :" {
    if (!figDefined)
    {
	info.getCS().setNumFighters(0);
	info.getCS().setFighterType(Sector.FIG_TYPE_NONE);
    }
	inSector = false;
    nonWhiteSpace = true;
	yybegin(WARPLISTDEF);

}

<YYINITIAL>^"Sector "{NUMBER}" has warps to sector(s) :" {
   nonWhiteSpace = true;
       //PICKOUT CORRECT SECTOR AND GET IT
    yybegin(WARPLISTDEF);
}


<WARPLISTDEF>{NUMBER} {
    Sector s;
    int w = readNumber();
    if ((s = info.getSector(w)) == null)
    {
        s = new Sector(w);
        info.addSector(s);
    }

	info.getCS().addWarp(s);
}

<WARPLISTDEF> [\n] {
	yybegin(YYINITIAL);
}

<YYINITIAL> "oyed  Fighter  Sc" {
	info.ti.deleteDeployedFtrs();
	yybegin(DEPLOYEDFTRS);
}

<DEPLOYEDFTRS> {NUMBER} {
	int tempSeci = readNumber();
	info.ti.addDeployedFtr(tempSeci);
	yybegin(DEPLOYEDFTRSII);
}

<DEPLOYEDFTRS> ({NUMBER}|{NUMBER}"T")" Total" {
	yybegin(YYINITIAL);
}

<DEPLOYEDFTRSII> " "*{NUMBER}(" "*|"T"" "*)("Corp"|"Personal")" "*("Toll"|"Defensive"|"Offensice")" "*({NUMBER}|"N/A") {
	yybegin(DEPLOYEDFTRS);
}


"The shortest path ("{NUMBER}" hops, "{NUMBER}" turns) from sector "{NUMBER}" to sector "{NUMBER}" is:" {
    nonWhiteSpace = true;
    sectorPathDefEnterCount = 0;
    sectorPathDefInWarps = false;
    info.currentPath = new Vector();
	yybegin(SECTORPATHDEF);

}

"FM > "{NUMBER} {
	info.ti.setTempSectorValue(readNumber());
}

"TO > "{NUMBER} {
	nonWhiteSpace = true;
	yybegin(SECTORPATHDEF);
      sectorPathDefEnterCount = 0;
      sectorPathDefInWarps = false;
    info.currentPath = new Vector();      
}

<SECTORPATHDEF>{NUMBER} {
	int s = readNumber();
    Sector c;
    if ((c = info.getSector(s)) == null)
    {
        c = new Sector(s);
        info.addSector(c);
    }


    if (sectorPathDefInWarps)
    { 
     	//System.out.println("adding warp " + c.number + " to " + info.getCS().number);
	    tempSector.addWarp(c);
    }
    else
    {
    	sectorPathDefInWarps = true;
    }

    tempSector = c;  
    info.currentPath.addElement(c);
}

<SECTORPATHDEF> [\n] {
	sectorPathDefEnterCount++;
	if (theLine.charAt(0) == '\r' && sectorPathDefEnterCount > 1)
    {
		yybegin(YYINITIAL);   
    }
    theLine = new StringBuffer();
}


<YYINITIAL> "ngage the Autopilot?" {
    deleteLine = true;
//	yybegin(YYINITIAL);
	return (newYytoken(Yytoken.ENGAGE_AUTOPILOT_PROMPT, null, yytext()));
}


<YYINITIAL>"Planet #"{NUMBER}" in sector "{NUMBER}": ".*[\r\n] {
    int result[] = readNumber(yytext(), 0);
    int pn = result[1];

    Planet p;
    if ((p = info.getPlanet(pn)) == null)
    {
        p = new Planet(pn);
        info.addPlanet(p);
        
        int startss = yytext().indexOf(": ") + 2;
        int finishss = yytext().indexOf("\n");
        if (finishss == -1)
            finishss = yytext().indexOf("\r");
        p.name = yytext().substring(startss, finishss);                
    }
    info.setCP(p);    
    
    p.sector = (readNumber(yytext(), result[0]))[1];
    
    yybegin(PLANETREPORT);
}

<PLANETREPORT>"Class "[A-Z]. {
    nonWhiteSpace = true;
    info.getCP().type = yytext().substring(6,7);
}

<PLANETREPORT>{FUEL} {
    prprod = prval = 0;
    yybegin(PLANETREPORT2);
}

<PLANETREPORT2>{NUMBER}|"N/A" {
    Planet p = info.getCP();

    if (yytext().equals("N/A"))
    {
        p.state[prprod][prval] = -1;
    }
    else
    {
        p.state[prprod][prval] = readNumber();
    }
    
    if (prval == 4)
    {
        if (prprod < 3)
        {
            info.ti.setHoldContents(prprod, p.state[prprod][prval]);
        }
        else
        {
            info.ti.setFighters(p.state[prprod][prval]);
        }
    }
    
    prval++;
    if (prval > 5)
    {
        prval = 0;
        prprod++;
    }
    if (prprod > 3)
    {
        yybegin(YYINITIAL);
    }
}

<YYINITIAL> "merce report for " {
	//match names for warp report.  For now, we have to set it manually
    nonWhiteSpace = true;
	comprod = 0;
	comval = 0;
	yybegin(COMMERCEREPORT);

}

<COMMERCEREPORT> {FUEL} {

    yybegin(COMMERCEREPORT2);
}

<COMMERCEREPORT2>{NUMBER} {
	//FIX FOR REPORT FROM COMPUTER
    YylexHelper.handleCommerceReport();
}
                                                                                                                                                                                                                                                                                      

<STEALING>{FUEL} {
    comprod = comval = 0;
    yybegin(STEALING_REPORT);
}
    
<STEALING_REPORT> {NUMBER}
{
    //Stealing report
    YylexHelper.handleStealingReport();
}

<STEALING> "has in excess of "{NUMBER}" creds onhand." {
    info.getCS().port.setCredits(readNumber());
    yybegin(YYINITIAL);
}

<YYINITIAL> "r alignment went down by "{NUMBER}" point(s)." {
    nonWhiteSpace = false;
    deleteLine = true;    
    info.ti.setAlignment(info.ti.getAlignment() - readNumber());
}
           
<YYINITIAL> "and you receive "{NUMBER}" experience point(s)." {   
    nonWhiteSpace = false;
    deleteLine = true;    
    info.ti.setExperience(info.ti.getExperience() + readNumber());
}

<YYINITIAL> "and you LOSE "{NUMBER}" experience point(s)." {            
    nonWhiteSpace = false;
    deleteLine = true;
    info.ti.setExperience(info.ti.getExperience() - readNumber());
}

<YYINITIAL> "He arrives shortly and fines you "{NUMBER}" Cargo Holds" {
    nonWhiteSpace = false;
    deleteLine = true;    
    info.ti.setHolds(info.ti.getHolds() - readNumber());
    info.ti.clearHolds();
}
                                                                               

<YYINITIAL> ^" Sect "{NUMBER} {
    info.setCS(readNumber());
    statusString = new StringBuffer();
    endStatus = false;
    yybegin(STATUS);
}

<STATUS> "Ship" {
    endStatus = true;
    statusString.append(theLine);
    statusString.append(yytext());
    theLine = new StringBuffer();
}    


<STATUS> \n {
    deleteLine = true;
    statusString.append(theLine);
    theLine = new StringBuffer();

    if (endStatus)
    {
        info.ti.processStatus(new String(statusString));
        statusString = null;
        yybegin(YYINITIAL);
        if (getStatusToken())
        {
            setStatusToken(false);
        	return (newYytoken(Yytoken.STATUS, null, "THROWN BY STATUS"));
        }           
    }
}

<YYINITIAL> "The "{NAME}" are on the move" {
	
	deleteLine = true;
	String s = yytext();
	int a = s.indexOf(" are on the");
	String alien = s.substring(4,a);
	info.addAlien(alien);
}
 
<YYINITIAL> "  Who's Playing" {
    info.resetAliens();
	if (firstCommand)
    {
		playingString = new StringBuffer();
        players = new Vector();
        playingLine = false;
        yybegin(WHOSONLINE2);    
        enterCount = 0;
    }
}

<WHOSONLINE2> [\n] {
    deleteLine = true;
    if (enterCount > 1)
    {
        playingString = theLine;
        if (Character.isLetterOrDigit(theLine.toString().charAt(0))) playingLine = true;
        handleWhosOnline();
    }
    else
    {
        enterCount++;
    }
    theLine = new StringBuffer();
}

<WHOSONLINE3> [\n] {    
    deleteLine = true;
    if (!Character.isLetterOrDigit(theLine.toString().charAt(0))) 
        yybegin(YYINITIAL);
    theLine = new StringBuffer();    
}

<YYINITIAL>"<Examine Ship " {
	shipChars = new Vector();
	info.setMultiShipPages(false);
	//yybegin(SHIPSTATS);
}

<SHIPSTATS>"interested in (?=List)" {
        Vector v = (Vector) shipChars.clone();
	shipChars.clear();
	return (newYytoken(Yytoken.SHIP_EXAMINE,(Vector) v.clone(), yytext()));
}

<SHIPSTATS>"<"{CHAR}"> " {
	deleteLine = true;
	String s = yytext();
	String l = s.substring(1,2);
	//had to do this for next state. needs this char. And wanted to remove a {NAME}
	tempChar = l;
	
	if (l.equals("Q"))
	{
		
	}
	else
	{
		shipChars.add(new String(l));
	}
	theLine = new StringBuffer();
	yybegin(SHIPNAMESTATE);
}

<SHIPNAMESTATE>"\n" {
	String s = theLine.toString();
	theLine = new StringBuffer();
	YylexHelper.shipNameState(s,tempChar);
	yybegin(SHIPSTATS);
}

<SHIPSTATS> "<+> " {

	info.setMultiShipPages(true);
	
}

<SHIPSTATS> "          Ship Category #"{NUMBER} {
	shipChars.clear();
	tempShip = new ShipType();
	int t = readNumber();
	tempShip.number = t;
	deleteLine = true;
}

<SHIPSTATS> "Ship Class :" {
	deleteLine = true;
	theLine = new StringBuffer();
	yybegin(SHIPCLASSSTATE);
}

<SHIPCLASSSTATE>"\n" {
	String s = theLine.toString();
	theLine = new StringBuffer();
	deleteLine = true;
	int l = s.length();
	String name = s.substring(1,(s.length() -1));
	tempShip.className = name;	yybegin(SHIPSTATS);
}
          
<SHIPSTATS> "mum Shields:"" "*{NUMBER} {
	int t = readNumber();
	System.out.println(t);
	tempShip.shields = t;
	deleteLine = true;
	
}

<SHIPSTATS> "Max Fighters:"" "*{NUMBER} {
	int t = readNumber();
	tempShip.fighters = t;
	deleteLine = true;
	
}

<SHIPSTATS> "Per Warp:"" "*{NUMBER} {
	int t = readNumber();
	tempShip.turnsPerWarp = t;
	deleteLine = true;
	
}

<SHIPSTATS> "Per Attack:"" "*{NUMBER} {
	int t = readNumber();
	tempShip.fightersPerAttack = t;
	deleteLine = true;
	
}

<SHIPSTATS> "m Holds:"" "*{NUMBER} {
	int t = readNumber();
	tempShip.maxHolds = t;
	deleteLine = true;
}

<SHIPSTATS> "l Holds:"" "*{NUMBER} {
	int t = readNumber();
	tempShip.startHolds = t;
	deleteLine = true;
}

<SHIPSTATS> "Warp Drive:"" "*("No"|"Yes") {
	String s = yytext();
	if (s.indexOf("Yes") != -1)
		tempShip.transwarp = true;
	else
		tempShip.transwarp = false;
	deleteLine = true;
}

<SHIPSTATS>"nge Scan:"" "*("No"|"Yes") {
	String s = yytext();
	if (s.indexOf("Yes") != -1)
		tempShip.longRangeScanners = true;
	else
		tempShip.longRangeScanners = false;
	deleteLine = true;
}

<SHIPSTATS> "nsport Range:"" "*{NUMBER} {
	int t = readNumber();
	tempShip.transportRange = t;
	deleteLine = true;
}

<SHIPSTATS> "Offensive Odds:"" "*{NUMBER}"."{NUMBER} {
	deleteLine = true;
	
	String s = yytext();
	int i[] = readNumber(s, 0);
    int f = i[1];
	i = readNumber(s, i[0]);
    int b = i[1];
	String conv = f + "." + b;
	
	tempShip.offense = Float.parseFloat(conv);
}

<SHIPSTATS> "Defensive Odds:"" "*{NUMBER}"."{NUMBER} {
	deleteLine = true;
	
	String s = yytext();
	int i[] = readNumber(s, 0);
    int f = i[1];
    i = readNumber(s, i[0]);
    int b = i[1];
	String conv = f + "." + b;
	tempShip.defense = Float.parseFloat(conv);	
}

<SHIPSTATS> "n Missiles:"" "*("No"|"Yes") {
	String s = yytext();
	if (s.indexOf("Yes") != -1)
		tempShip.photonMissles = true;
	else
		tempShip.photonMissles = false;
	deleteLine = true;
	info.addShip(tempShip);
}

<SHIPSTATS>"shut off the Vid Term." {
	deleteLine = true;
	yybegin(YYINITIAL);
}

<YYINITIAL>"Trader Name    :" { 
  yybegin(TRADERNAME);
}

<TRADERNAME> \n {
    
    String n = theLine.toString();
    String tempString = null;
    int i = -1;
    String current_rank = new String("");
    for (int counter2 = 0; counter2 < ranks.size(); counter2++)
    {
     String r = (String) ranks.elementAt(counter2);
     if ((i = n.indexOf(r)) > -1 && r.length() > current_rank.length())
     {
       tempString = n.substring(i + r.length() + 1, n.length() - 1);
       current_rank = r;
      }
    }
    
    info.ti.name = tempString;
    yybegin(YYINITIAL);
}



<CIM> ":" {
    nonWhiteSpace = true;
	return (newYytoken(Yytoken.CIM_PROMPT, null, yytext()));
}


<CIMSECTORDEF> {NUMBER} {
  	int s = readNumber();
    Sector c = info.getCS();
    if ((c = info.getSector(s)) == null)
    {
        c = new Sector(s);
        info.addSector(c);
    }    
    
    info.setCS(c);
    c.visited = true;
    
    yybegin(CIMSECTORDEF2);
}

<CIMSECTORDEF> ":" {
    nonWhiteSpace = true;
    yybegin(CIM);
	return (newYytoken(Yytoken.CIM_PROMPT, null, yytext()));
}

<CIMSECTORDEF2> {NUMBER} {
	int s = readNumber();
    Sector c;

    if ((c = info.getSector(s)) == null)
    {
        c = new Sector(s);
        info.addSector(c);
    }      
  	info.getCS().addWarp(c);
}

<CIMSECTORDEF2> [\r\n] {
    yybegin(CIMSECTORDEF);
}

<CIMPORTDEF>{NUMBER} {
	int s = readNumber();
    Sector c = info.getCS();

	if ((c = info.getSector(s)) == null)
	{
	    c = new Sector(s);
	    info.addSector(c);
	}    
    
    if (c.port == null)
    {
        c.port = new Port(c);
        info.addPort(c.port);
    }   
    
    c.port.setVisited(true);
    
    info.setCS(c);
     
    comprod = 0;
    comval = 0;
    
    comops[0] = comops[1] = comops[2] = 1;

	yybegin(CIMPORTDEF2);
}   

<CIMPORTDEF> ":" {
    yybegin(CIM);
	return (newYytoken(Yytoken.CIM_PROMPT, null, yytext()));
}

<CIMPORTDEF2> "-" {
    comops[comprod] = 0;
}

<CIMPORTDEF2> {NUMBER} {

    Sector c = info.getCS();

	if (comval == 0)
    {
		c.port.state[comprod][comval] = readNumber();
    }
	else if (comval == 1)
    {
        c.port.state[comprod][comval] = readNumber();
        c.port.state[comprod][2] = (int) (((double) c.port.state[comprod][0]) / ((double) c.port.state[comprod][1] / 100.0));    
    }
	comval++; 
    
	if (comval > 1)
	{
		comval = 0;
		comprod++;
	}
	if (comprod > 2)
	{
        c.port.setType(comops);     
		yybegin(CIMPORTDEF);
	}	
}


<YYINITIAL> ^{TIMESTAMP}
{    
    SimpleDateFormat f = new SimpleDateFormat("hh:mm:ss a EEE MMM dd, yyyy zzz");
    SimpleTimeZone t = new SimpleTimeZone(0,"GMT");

    Date d = f.parse(yytext() + " GMT", new ParsePosition(0));
    info.setTime(d);
}

<YYINITIAL> "The StarDock is located in sector "{NUMBER}"."
{
	int s = readNumber();
    Sector c;
    if ((c = info.getSector(s)) == null)
    {
        c = new Sector(s);
        info.addSector(c);
    }
    info.setSD(s);
}


<YYINITIAL>", sectors "{NUMBER}", ports" {
	info.setUniSize(readNumber());
}
//Your Imperial StarShip has a transport ran
<YYINITIAL> "Your "{NAME}" has a transport" {
	String s = yytext();
	int l = s.indexOf(" has");
	String n = s.substring(5,(l));
	info.ti.setShipType(info.getShipTypeNumber(n));
    System.out.println(n);
}

<YYINITIAL> "Available Ship Scan"|"Available Ships in Sector" {
    shipscanlinecount = 0;
    info.clearShips();
    yybegin(SHIPSCAN);
}

<SHIPSCAN> \n
{
    shipscanlinecount++;
    if (shipscanlinecount > 1)
        yybegin(SHIPSCAN2);
}

<SHIPSCAN2> \n
{   //** Determine shiptypes and add that!
    String linestring = new String(theLine);
    
    int a[] = readNumber(linestring, 0);   
    if (a[0] > -1 && a[0] < 6)
    {
        shipscanlinecount = 0;
        nonWhiteSpace = true;
        YylexHelper.ShipScan(a,linestring);
    }
    else
    {
        shipscanlinecount++;
        if (shipscanlinecount > 1)
            nonWhiteSpace = false;
    }


    theLine = new StringBuffer();

}

<SHIPSCAN2>"other ships!" {
	yybegin(YYINITIAL);
}

<SHIPSCAN2>"ship to tow (Q=Quit)" {
    yybegin(YYINITIAL);
	return (newYytoken(Yytoken.TOW_WHICH_SHIP, null, yytext()));    
}


/*
<SHIPSCAN3> \n//is this ever used?
{    //Determine shiptypes!!
    String linestring = new String(theLine);
    
    int a[] = readNumber(linestring, 0);   
    if (a[0] > -1)
    {
		YylexHelper.ShipScan(a, linestring);
		yybegin(SHIPSCAN3);
    }
    else
    {
        yybegin(YYINITIAL);
    }  
    theLine = new StringBuffer();
}
*/
<SHIPSCAN2>"<I> Ship details" {
    yybegin(YYINITIAL);
}

	
//hammer code
<YYINITIAL> "<Atmospheric maneuve" {
	Sector c = info.getCS();
	c.setFirstPlanetNum(0);
	yybegin(LANDSCAN);
}

<LANDSCAN>  \n {
	String landString = new String(theLine);
	Sector c = info.getCS();
	if (landString.length() < 3)
	{
		yybegin(YYINITIAL);//Return end of planet list
	}
	else if(landString.indexOf("<") != -1 && landString.indexOf("Owned by:") == -1)
	{
		String x = "";
		int beg = landString.indexOf("<") + 1;
		x = landString.substring(beg,(landString.indexOf(">")));
		x.trim();
		int test[] = readNumber(x,0);
        if (c.getPlanetNum(1) == 0)
    		c.setFirstPlanetNum(test[1]);
        else		
    		c.addPlanetNum(test[1]);        
	}
    
	theLine = new StringBuffer();
}


<YYINITIAL>"Relative Density Scan" {
	yybegin(DENSITYSCAN);
}



<DENSITYSCAN>"Sector"" "*{NUMBER}"  ==>" {
	info.ti.setTempSectorValue(readNumber());//Its a way to store it!
	yybegin(DENSITYSCANB);
}
<DENSITYSCAN>"-"*\n {
	//we have to read this so we can ignore it!
}
<DENSITYSCAN>\n {
	yybegin(YYINITIAL);
}
// this has got to go in the future
<DENSITYSCAN> "Stop in this sector" {
    deleteLine = true;
    yybegin(YYINITIAL);
	return (newYytoken(Yytoken.AUTOPILOT_CONTINUE_PROMPT, null, yytext()));
}

<DENSITYSCANB>" "*{NUMBER} {
	int tempInt = readNumber();
	YylexHelper.densityScanB(tempInt);
	
	yybegin(DENSITYSCANC);
}

<DENSITYSCANC>"NavHaz :"" "*{NUMBER}"%" {
	int tInt = readNumber();
	Sector tSec = info.getSector(info.ti.getTempSectorValue());
	tSec.setNavHaz(tInt);
	Sector verSec = info.getSector(info.ti.getTempSectorValue());

	yybegin(DENSITYSCAND);
}

<DENSITYSCAND>"Anom : "("Yes"|"No") {
	Sector tSec = info.getSector(info.ti.getTempSectorValue());
	if (yytext().indexOf("Yes") != -1)
	{
		tSec.setHasAnom(true);
	}
	else
	{
		tSec.setHasAnom(false);
	}
	Sector verSec = info.getSector(info.ti.getTempSectorValue());
	
}

<DENSITYSCAND>\n {
	yybegin(DENSITYSCAN);
}

"<I> Warp Display" {
	return newYytoken(Yytoken.CIM_HACK, null, yytext());
}

<YYINITIAL>"INACTIVITY WARNING:" {
	TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
	Boolean b = (Boolean) opmanager.getOptionValue("KEEPALIVE");
	if (b == null)
		b = new Boolean(true);
	if(b.booleanValue())
		TWSession.getCurrentSession().getHelper().writeResponse("#");
}

<YYINITIAL>"<StarDock>" {
    deleteLine = true;
	return newYytoken(Yytoken.STARDOCK, null, yytext());
}

<YYINITIAL>"<Hardware Emporium>" {
    deleteLine = true;
	return newYytoken(Yytoken.HARDWARE, null, yytext());
}

<YYINITIAL>"<Shipyards>" {
    deleteLine = true;
	return newYytoken(Yytoken.SHIPYARD, null, yytext());
}

<YYINITIAL>"wish to buy? (A,B,C,Q,?" {
    deleteLine = true;
	return newYytoken(Yytoken.PCLASS, null, yytext());
}

<YYINITIAL>"do you want installed?" {
    deleteLine = true;
	return newYytoken(Yytoken.SDHOLDS, null, yytext());
}

<YYINITIAL>"ested in buying them?" {
    deleteLine = true;
	return newYytoken(Yytoken.HOLDS_CONFIRM, null, yytext());
}
<YYINITIAL>" credits / next hold"" "*{NUMBER} {
	deleteLine = true;
	info.ti.setTempSectorValue(readNumber());
}


<YYINITIAL>"You have "{NUMBER}" credits" {
	deleteLine = true;
	info.ti.setCredits(readNumber());
}



<YYINITIAL>"armor points do you want to buy (Max "{NUMBER}")" {
    deleteLine = true;
	Vector v = new Vector();
	v.addElement(new Integer(readNumber()));
	return newYytoken(Yytoken.SDSHIELDS, v, yytext());
}


<YYINITIAL>"fighters do you want to buy (Max "{NUMBER}")" {
    deleteLine = true;
	int ftrA = readNumber();
	Vector v = new Vector();
	v.addElement(new Integer(ftrA));
	return newYytoken(Yytoken.SDFIGHTERS, v, yytext());
}

<YYINITIAL>" old ship?" {
    deleteLine = true;
	return newYytoken(Yytoken.OLD_SHIP, null, yytext());
}

<YYINITIAL>"Still interested ?" {
    deleteLine = true;
	return newYytoken(Yytoken.STILL_INTERESTED, null, yytext());
}

<YYINITIAL>"to name this ship" {
    deleteLine = true;
	return newYytoken(Yytoken.SHIP_NAME, null, yytext());
}

<YYINITIAL>"set a password" {
    deleteLine = true;
	return newYytoken(Yytoken.SET_PASSWORD, null, yytext());
}

<YYINITIAL>"Detonators do you want (Max "{NUMBER}") [" {
    deleteLine = true;
    Vector v = new Vector();
    v.addElement(new Integer(readNumber()));
	return newYytoken(Yytoken.ATOMIC, v, yytext());
}

<YYINITIAL>"Torpedoes do you want (Max "{NUMBER}") [" {
    deleteLine = true;
    Vector v = new Vector();
    v.addElement(new Integer(readNumber()));
	return newYytoken(Yytoken.GENESIS, v, yytext());
}

<YYINITIAL>"Probes do you want (Max "{NUMBER}") [" {
    deleteLine = true;
    Vector v = new Vector();
    v.addElement(new Integer(readNumber()));
	return newYytoken(Yytoken.EPROBE_BUY, v, yytext());
}

<YYINITIAL>"How many Photon Missiles do you want (Max "{NUMBER}")" {
	deleteLine = true;
	Vector v = new Vector();
	v.addElement(new Integer(readNumber()));
	return newYytoken(Yytoken.PTORP_BUY, v, yytext());
}

<YYINITIAL>"Probe entering sector : " {
    deleteLine = true;
	yybegin(EPROBEENTER);
}

<EPROBEENTER> {NUMBER} {
	info.ti.setTempSectorValue(readNumber());
}

<EPROBEENTER> \n {
	yybegin(YYINITIAL);
}

<YYINITIAL>"You do not have any Ether Probes." {
	return (newYytoken(Yytoken.NO_PROBES, null, yytext()));
	
}

<YYINITIAL>"SubSpace Ether Probe loaded in launch tube, "{NUMBER}" remaining." {
	info.ti.setTempSectorValue(0);
	return (newYytoken(Yytoken.PROBE_PROMPT, null, yytext()));
}

"Probe Self Destructs" {
	return (newYytoken(Yytoken.PROBE_CBYS, null, yytext()));
	
}

"Launch aborted." {
	return (newYytoken(Yytoken.LAUNCH_ABORT, null, yytext()));
	
}

"Probe Destroyed!" {
	return (newYytoken(Yytoken.PROBE_DESTROYED, null, yytext()));
}


<YYINITIAL> "Planets :" {
	Sector c = info.getCS();
	c.setPlanetCount(1);
	c.setHasPlanet(true);
	inSector = true;
}
"          (" {
	if (inSector)
	{
		Sector c = info.getCS();
		c.setPlanetCount(c.getPlanetCount() + 1);
	}
}

"          <<<< (" {
	if (inSector)
	{
		Sector c = info.getCS();
		c.setPlanetCount(c.getPlanetCount() + 1);
	}
}
"[Pause]" {
    return newYytoken(Yytoken.PAUSE, null, yytext());
}

"Command [TL="{TIME}"]:["{NUMBER}"] (?=Help)? :"  {    
    yybegin(YYINITIAL);
    firstCommand = true;
    info.setCS((readNumber(yytext(), yytext().indexOf("]:[")))[1]);
    TWSession.getCurrentSession().getMap().update();    
	return newYytoken(Yytoken.MAIN_PROMPT, null, yytext());
}


<YYINITIAL> "Do you want to engage the TransWarp drive?" {
    return (newYytoken(Yytoken.ENGAGE_TRANSWARP, null, yytext()));
}
                                                             

<YYINITIAL> ^"Sector "{NUMBER}" is "{NUMBER}" hops away from here." {
    int t[] = readNumber(yytext(), 0);
    Vector v = new Vector();
    v.addElement(new Integer(readNumber(yytext(), t[0])[1]));
    return (newYytoken(Yytoken.SECTOR_HOPS, v, yytext()));
}

<YYINITIAL> "All Systems Ready, shall we engage?" {
    return (newYytoken(Yytoken.ENGAGE_TRANSWARP_CONFIRM, null, yytext()));
}

<YYINITIAL> "want to make this jump blind" {
    return (newYytoken(Yytoken.BLIND_TRANSWARP, null, yytext()));
}

<YYINITIAL> "want to make this transport blind" {
    return (newYytoken(Yytoken.BLIND_TRANSWARP_CIT, null, yytext()));
}

<YYINITIAL> "does not have enough Fuel Ore to transport you." {
	return (newYytoken(Yytoken.LOW_ORE, null, yytext()));
}

<YYINITIAL>"Stop in this sector" {
    deleteLine = true;
	return (newYytoken(Yytoken.AUTOPILOT_CONTINUE_PROMPT, null, yytext()));
}

<YYINITIAL>"Shutdown Autopilot" {
    deleteLine = true;
	return (newYytoken(Yytoken.SHUTDOWN_AUTOPILOT_PROMPT, null, yytext()));
}


<YYINITIAL>"Option? (A,D,I,R" {
	deleteLine = true;
	return (newYytoken(Yytoken.FIG_ENCOUNTER, null, yytext()));
}

<YYINITIAL> "Mined Sector: Do you wish to Avoid" {
    deleteLine = true;
    return (newYytoken(Yytoken.MINE_ENCOUNTER, null, yytext()));
}

<YYINITIAL>"Clear Avoids?" {
	return (newYytoken(Yytoken.CLEAR_AVOIDS, null, yytext()));
}

<YYINITIAL> "really want to warp there? (Y/N)" {
	return (newYytoken(Yytoken.REALLY_WANT_TO_WARP, null, yytext()));
}

<YYINITIAL>"Select (H)olo Scan" {
    deleteLine = true;
	return (newYytoken(Yytoken.LONG_RANGE_SCAN_SELECT_PROMPT, null, yytext()));
}

<YYINITIAL>"to jettison all cargo? (Y/N)" {
	return (newYytoken(Yytoken.JETTISON_PROMPT, null, yytext()));
}

<YYINITIAL>"Land on which planet" {
    deleteLine = true;
	return (newYytoken(Yytoken.LAND_PROMPT, null, yytext()));
}

<YYINITIAL>"wish to tow" {
    deleteLine = true;
	return (newYytoken(Yytoken.TOW_MANNED, null, yytext()));
}

<YYINITIAL>"Which Trader ? (Full or Partial Name) -" {
	return (newYytoken(Yytoken.WHICH_TRADER, null, yytext()));
}


<YYINITIAL>"It will now cost you "{NUMBER}" turns" {
    deleteLine = true;
    int t = readNumber();
    Vector v = new Vector();
    v.addElement(new Integer(t));
    return (newYytoken(Yytoken.TOW_SUCCESS, v, yytext()));
}

<YYINITIAL>"which ship to beam to (Q=Quit)" {
    deleteLine = true;
	return (newYytoken(Yytoken.TRANSPORT_WHICH_SHIP, null, yytext()));
    
}

<YYINITIAL>"Enter the password for" {
    deleteLine = true;
    return (newYytoken(Yytoken.TRANSPORT_PASSWORD, null, yytext()));
}

<YYINITIAL>"Security code accepted" {
    deleteLine = true;
    return (newYytoken(Yytoken.TRANSPORT_SUCCESS, null, yytext()));
}

<YYINITIAL>"ters do you want defending" {
    deleteLine = true;
    return (newYytoken(Yytoken.DROP_FIGS, null, yytext()));
}

<YYINITIAL>" be (C)orporate fighters" {
    deleteLine = true;
    return (newYytoken(Yytoken.DROP_FIGS_OWN, null, yytext()));
}

<YYINITIAL>" they be (D)efensive" {
    deleteLine = true;
    return (newYytoken(Yytoken.DROP_FIGS_TYPE, null, yytext()));
}

<YYINITIAL>"Citadel command (?=help)" {
    deleteLine = true;
	return (newYytoken(Yytoken.CITADEL_PROMPT, null, yytext()));
}

<YYINITIAL>"Planetary Shield System (T/F)" {
    deleteLine = true;
	return (newYytoken(Yytoken.GENERATOR_PROMPT, null, yytext()));	
}

<YYINITIAL>"the Planetary Shielding System has" {
    deleteLine = true;
	return (newYytoken(Yytoken.SHIELD_TOFROM, null, yytext()));	
}
<YYINITIAL> "How many shields (tens of shields) to transfer?" {
    deleteLine = true;
	return (newYytoken(Yytoken.SHIELD_AMOUNT, null, yytext()));
}

<YYINITIAL>"Planet command (?=help) [D]" {
    deleteLine = true;
	return (newYytoken(Yytoken.PLANET_PROMPT, null, yytext()));
}

<YYINITIAL>"Display planet?"|"Display Planet?" {
    deleteLine = true;
	return (newYytoken(Yytoken.DISPLAY_PLANET, null, yytext()));	
}

<YYINITIAL>"wish to (L)eave or (T)ake Fighters" {
    deleteLine = true;
	return (newYytoken(Yytoken.FIGHTERS_LT, null, yytext()));
}

<YYINITIAL>"How many Fighters do you want to "("leave"|"take")" ("{NUMBER}(" on board)"|" Max)")" ["{NUMBER}"] ?" {
	deleteLine = true;
	return (newYytoken(Yytoken.FIGHTERS_LT_AMOUNT, null, yytext()));
}

<YYINITIAL>"(1)Ore, (2)Org or (3)Equipment" {
    deleteLine = true;
	return (newYytoken(Yytoken.GROUP_SELECT, null, yytext()));
}

<YYINITIAL>"How many groups of Colonists do you want to move?" {
	return (newYytoken(Yytoken.POPULATION_REORG_AMOUNT, null, yytext()));
}

<YYINITIAL>"(L)eave or (T)ake Colonists?" {
    deleteLine = true;
	return (newYytoken(Yytoken.COLONISTS_LT, null, yytext()));
}

<YYINITIAL>"There are currently "{NUMBER}" colonists" {
    deleteLine = true;
    Vector v = new Vector();
    v.addElement(new Integer(readNumber()));
    return (newYytoken(Yytoken.TERRA_COLONISTS_LEFT, v, yytext()));
}


<YYINITIAL>"How many groups of Colonists do you want to "("leave"|"take")" (["{NUMBER}"] "("on board"|"empty holds")") ?" {
//    if (yytext().indexOf("empty") > -1)
//    {
//        info.ti.setHoldContents(TraderInfo.EMPTY,readNumber());
//    }
//    else
//    {
//        info.ti.setHoldContents(TraderInfo.COLONISTS, readNumber());
//    }
        
	return (newYytoken(Yytoken.COLONISTS_LT_AMOUNT, null, yytext()));
}

<YYINITIAL>"(L)eave or (T)ake Product? [T]" {
	return (newYytoken(Yytoken.PRODUCT_LT, null, yytext()));
}

<YYINITIAL>"How many holds of "{ANYPRODUCT}" do you want to "("leave"|"take")" (["{NUMBER}"] "("on board"|"empty holds")") ?" {
//    if (yytext().indexOf("empty") > -1)
//    {
//        info.ti.setHoldContents(TraderInfo.EMPTY, readNumber());
//    }
    

	return (newYytoken(Yytoken.PRODUCT_LT_AMOUNT, null, yytext()));
}

<YYINITIAL>"Enter your choice [T] ?" {
	return (newYytoken(Yytoken.PORT_PROMPT, null, yytext()));
}

<YYINITIAL>"How many "("holds"|"units")" of "{ANYPRODUCT}" do you want to "("buy"|"sell")" ["{NUMBER}"]?" {
	Integer prodtype, amount;
    Boolean transtype;
	Vector v = new Vector();

	if (yytext().indexOf("Fuel") > -1)
	{
		prodtype = new Integer(0);
	}
	else if (yytext().indexOf("Organics") > -1)
	{
		prodtype = new Integer(1);
	}
	else
	{
		prodtype = new Integer(2);
	}
	v.addElement(prodtype);

	if (yytext().indexOf("buy") > -1)
	{
		transtype = new Boolean(true);
	}
	else
	{
		transtype = new Boolean(false);
	}
	v.addElement(transtype);		

	v.addElement(new Integer(readNumber()));

	return (newYytoken(Yytoken.TRANSACTION_AMOUNT, v, yytext()));
}

<YYINITIAL>"Your offer ["{NUMBER}"] ?" {   

    Vector v = new Vector();
    v.addElement(new Integer(readNumber()));
    return (newYytoken(Yytoken.OFFER_AMOUNT, v, yytext()));
}

<YYINITIAL>"Your offer ["{NUMBER}"]?" {   

    Vector v = new Vector();
    v.addElement(new Integer(readNumber()));
    return (newYytoken(Yytoken.OFFER_AMOUNT, v, yytext()));
}

<YYINITIAL> "agreement with which planet <Q to abort> ?" {
	return (newYytoken(Yytoken.NEG_PLANET, null, yytext()));
}

<YYINITIAL>"We're not interested." {
	return (newYytoken(Yytoken.NOT_INTERESTED, null, yytext()));
}

<YYINITIAL>"(R)ob this port, (S)teal" {
    deleteLine = true;
    yybegin(STEALING);
    int s = info.getCS().number;
    Vector v = new Vector();
    Boolean b = new Boolean(false);
    if (s == info.ti.getLastSteal() || info.ti.isBusted(s))
    {
        b = new Boolean(true);
    }   
    v.addElement(b);

   	return (newYytoken(Yytoken.STEAL_TYPE, v, yytext()));
}

<YYINITIAL> "Which product? (1)Fuel Ore" {
    deleteLine = true;
   	return (newYytoken(Yytoken.STEAL_PRODUCT, null, yytext()));
}

<YYINITIAL> "How many holds of "{ANYPRODUCT}" to swipe? ["{NUMBER}"]" {
    info.ti.setHoldContents(TraderInfo.EMPTY,readNumber());

    Vector v = new Vector();
    v.addElement(new Integer(info.ti.getHoldContents(TraderInfo.EMPTY)));
   	return (newYytoken(Yytoken.STEAL_AMOUNT, v, yytext()));
}

<YYINITIAL>"Success!" {
    info.ti.setLastSteal(info.getCS().number);
    return (newYytoken(Yytoken.STEAL_SUCCESS, null, yytext()));
}

<YYINITIAL>"Suddenly you're Busted!" {
    info.ti.setLastSteal(info.getCS().number);
    info.ti.addBust(info.getCS().number);

    info.ti.shareBust(info.getCS().number, info.getTime().getTime());           
            
    return (newYytoken(Yytoken.STEAL_FAILURE, null, yytext()));
}

<YYINITIAL>"credits do you want to try to embezzle" {
    deleteLine = true;
    return (newYytoken(Yytoken.ROB_AMOUNT, null, yytext()));
}

<YYINITIAL>"you want to invest? ("{NUMBER}" max" {
	int i = readNumber();
	Vector v = new Vector();
	v.addElement(new Integer(i));
	return (newYytoken(Yytoken.UPGRADE_AMOUNT, v, yytext()));
	
}	


<YYINITIAL> ", w/ "{NUMBER}" ftrs," {
	String s = theLine.toString();
	s = s + yytext();
	YylexHelper.handleDisplayTraders(s);
	theLine = new StringBuffer();
	deleteLine = true;
	yybegin(TRADERDISPLAY);
}

<TRADERDISPLAY>\n {
	yybegin(TRADERSHIPTYPE);
}

<TRADERSHIPTYPE>\n {

	YylexHelper.handleTraderShipType(theLine.toString());
	theLine = new StringBuffer();
	yybegin(YYINITIAL);
}
/*
<YYINITIAL> "[Owned by] " {
	deleteLine = true;
	YylexHelper.shipsPresent++;
}*/

<YYINITIAL>"Combat scanners show enemy shields at "{NUMBER} {
	deleteLine = true;
	info.ti.setShieldsScan(readNumber());
}

<YYINITIAL>"You lost "{NUMBER}" fighter(s)," {
	deleteLine = true;
	info.ti.setFighters(info.ti.getFighters() - readNumber());
	return (newYytoken(Yytoken.FTRS_YOU_LOST, null, yytext()));
}

<YYINITIAL>"You destroyed "{NUMBER}" enemy fig" {
	deleteLine = true;
	return (newYytoken(Yytoken.ENEMY_FTR_DESTROYED, null, yytext()));
}

<YYINITIAL>" warps out of the sector." {
    deleteLine = true;
}

<YYINITIAL>" in combat!" {
	deleteLine = true;
}

/*<YYINITIAL>"For defeating "("this villain"|"this nice person"|"your enemy") {
	deleteLine = true;
	return (newYytoken(Yytoken.COMBAT_WON, null, yytext()));
}*/

<YYINITIAL>"The ship is abandoned! Its all yours!" {
	deleteLine = true;
	return (newYytoken(Yytoken.SHIP_CAPTURED, null, yytext()));
}

<YYINITIAL>"You destroyed the ship"|"you have obliterated the target" {
	deleteLine = true;
	return (newYytoken(Yytoken.SHIP_DESTROYED, null, yytext()));
}

<YYINITIAL>"SAFETY OVERRIDE ENGAGED!" {
	deleteLine = true;
	return (newYytoken(Yytoken.SAFETY_OVERRIDE, null, yytext()));
}

<YYINITIAL>"tried to warp out of the sector but failed!" {
	deleteLine = true;
}

<YYINITIAL>"launches a wave of fighters" {
	deleteLine = true;
}

<YYINITIAL>"powering up weapons systems!" {                               
	deleteLine = true;
}

<YYINITIAL>"destroyed "{NUMBER}" fighters." {
	deleteLine = true;
}

<YYINITIAL>"<Attack>" {
	theLine = new StringBuffer();
}

<YYINITIAL>^"Attack" {
    theLine.append(yytext());
    yybegin(ATTACKPROMPT);
}

<ATTACKPROMPT> "[N]?" {
    int nameend;
    String name;
    String shipname;
    int f1, f2;
    info.ti.setShieldsScan(-1);
    String theLineString = new String(theLine);
    deleteLine = true;
    if ((nameend = theLineString.indexOf("'s")) > -1)
    {
        int t;
        while ((t = theLineString.indexOf("'s", nameend + 2)) > -1) nameend = t;
        
        name = theLineString.substring(7, nameend);
        shipname = theLineString.substring(nameend + 3, theLineString.indexOf("(") - 1);
        
        int a[] = readNumber(theLineString, nameend);
        f1 = a[1];
        a = readNumber(theLineString, a[0]);
        f2 = -a[1]; //that dash screws us up

        Vector v = new Vector();
        v.addElement(name);
        v.addElement(shipname);
        v.addElement(new Integer(f1));
        v.addElement(new Integer(f2));
    	theLine = new StringBuffer();
        yybegin(YYINITIAL);
        return (newYytoken(Yytoken.ATTACK_WHO, v, theLineString));                       
    }//Attack Captain Zyrain (32,678-75,000) (Y/N) [N]? No 
    else if (theLineString.indexOf("(Y/N)") != -1)
	{
		nameend = theLineString.indexOf("(") -1;
		name = theLineString.substring(7,nameend);
		shipname = name; //This will be Zyrian or another fed without a shipname
		
        int a[] = readNumber(theLineString, nameend);
        f1 = a[1];
        a = readNumber(theLineString, a[0]);
        f2 = -a[1]; //that dash screws us up

        Vector v = new Vector();
        v.addElement(name);
        v.addElement(shipname);
        v.addElement(new Integer(f1));
        v.addElement(new Integer(f2));
    	theLine = new StringBuffer();
        yybegin(YYINITIAL);
        return (newYytoken(Yytoken.ATTACK_WHO, v, theLineString));   
	}
   	else
    {	
		theLine = new StringBuffer();
        yybegin(YYINITIAL);
        junkChars = true;
    }
}

<YYINITIAL>"fighters do you wish to use (0 to "{NUMBER} {   
    Vector v = new Vector();
    int f = readNumber(yytext(), yytext().indexOf("0") + 1)[1];
    v.addElement(new Integer(f));
    return (newYytoken(Yytoken.ATTACK_AMOUNT, v, yytext()));
}



^[FRP]" "[^" "]*" ".*[\r\n] {
    deleteLine = true;
    if (TWSession.getCurrentSession().getHelper() != null)
    {
        int commandStart = -1;
        if ((commandStart = yytext().indexOf(TWSession.getCurrentSession().getHelper().JTWAT_COMMAND)) > -1)
        {
            commandStart += TWSession.getCurrentSession().getHelper().JTWAT_COMMAND.length();
            String fullcommand = yytext().substring(commandStart, yytext().length() - 2);
            String command = fullcommand.substring(0, fullcommand.indexOf(" :: "));
            String data = fullcommand.substring(command.length() + 4);
            
            Vector v = new Vector();
            v.addElement(command);
            v.addElement(data);
            
            return(newYytoken(Yytoken.RADIO_COMMAND, v, yytext(), true));            
        }
        else
        {
            TWSession.getCurrentSession().getHelper().writeChat(yytext().substring(0, yytext().length() - 1));
        }
    }
}

<YYINITIAL>^"> J-TWAT COMMAND :: ".*
{
     if (enableMailCommands)
     {
         int commandStart = yytext().indexOf(TWSession.getCurrentSession().getHelper().JTWAT_COMMAND);
         commandStart += TWSession.getCurrentSession().getHelper().JTWAT_COMMAND.length();
         String fullcommand = yytext().substring(commandStart, yytext().length() - 2);
         String command = fullcommand.substring(0, fullcommand.indexOf(" :: "));
         String data = fullcommand.substring(command.length() + 4);
            
         Vector v = new Vector();
         v.addElement(command);
         v.addElement(data);
            
         return(newYytoken(Yytoken.RADIO_COMMAND, v, yytext(), true));                       
     }
}

"You recover "{NUMBER}" of your turns." {
    deleteLine = true;
   info.ti.setTurns(info.ti.getTurns() + readNumber());
}  

"One turn deducted, "{NUMBER}" turns left."
{
    info.ti.setTurns(readNumber());
}                                                                      

" is hailing you!" {
    deleteLine = true;
}

" terminated the" {
    deleteLine = true;
}

"Two way comm-link" {
    deleteLine = true;
}

" warps into the sector."  {
    deleteLine = true;
}

"Photon Missile launched into sector "{NUMBER} {
	return (newYytoken(Yytoken.PHOTON_SHOT, null, yytext()));
}

"Launch a Photon Missile into which sector? (Q to quit)" {
	return (newYytoken(Yytoken.PHOTON_PROMPT, null, yytext()));
}

"Photon Wave Duration " {
	deleteLine = true;
}

" lands on " {
    deleteLine = true;
}

" lifts off from " {
    deleteLine = true;
}

" blasts off from " {
    deleteLine = true;
}

" docks at " {
    deleteLine = true;
}

" enters the game." {
    deleteLine = true;
}

" exits the game." {
    deleteLine = true;
}

"destroyed a Sub Space Ether Probe." {
	deleteLine = true;
}

"They traced it's" {
	deleteLine = true;
}

" destroyed "{NUMBER}" of your fighters on planet "
{
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());
}

" invaded and captured "
{
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());
}

"The Interdictor Generator on "
{
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());
}

"Your mines in "{NUMBER}" did "{NUMBER}" damage to"
{
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());
   
    setCompletionHandler(new LineCompletionHandler(){
            public Yytoken onComplete(String text)
            {               
                int startss = text.indexOf("to ") + 3;
                String target = text.substring(startss);
                Vector v = new Vector();
                v.addElement(new Integer(readNumber(text, 0)[1]));
                v.addElement(target);
                return (newYytoken(Yytoken.MINE_ATTACK, v, text, true));
            }
    });
}

"Limpet mine in "{NUMBER}" activated"
{
    deleteLine = true;
    printLine = true;
	Vector v = new Vector();
	v.addElement(new Integer(readNumber()));
    return (newYytoken(Yytoken.LIMPET_ATTACH, v, yytext(), true));
}


" disrupted "({NUMBER}|all)" of your mines in "{NUMBER}                                     
{
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());
}

"Quasar Cannon on "
{
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());    
}

"a wormhole opening in this sector!" {
    deleteLine = true;
}

"of warp energies!" {
    deleteLine = true;
}

" claims " {
	deleteLine = true;
}

"scanners with a brilliant flash!"  {
    deleteLine = true;
}

"deploys some fighters" {
    deleteLine = true;
}

<YYINITIAL> "Report Sector "{NUMBER}": "{NAME}"'s "{NAME}" entered s" {
	deleteLine = true;
	int sec = readNumber();
	int startss = yytext().indexOf(": ") + 2;
    int finishss = yytext().indexOf("'s");
    String target = yytext().substring(startss, finishss);
	
	Vector v = new Vector();
	v.addElement(target);
	v.addElement(new Integer(sec));
	
	
    printLine = true;
	
    return (newYytoken(Yytoken.REPORT_SECTOR, v, yytext(), true));

}

"Deployed Fighters" {
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());        
}

"destroyed "{NUMBER}" of your fighters in s" {
    deleteLine = true;
    printLine = true;
    theLine.append(yytext());        
}

"You have new mail" {
	deleteLine = true;
}

"You have a corporate memo" {
	deleteLine = true;
}

"(ship in tow) ""enters"|"leaves"" the sector with " {
	deleteLine = true;
}

"paid the toll of" {
    deleteLine = true;
}


^("Incoming"|"Continuing")" transmission from " {
	deleteLine = true;
	theLine = new StringBuffer();
	transmissionCaptureMessages = false;
	yybegin(TRANSMISSION);
}

<TRANSMISSION> \n
{
	String theString = theLine.toString();
	theLine = new StringBuffer();
	deleteLine = true;
	if (!transmissionCaptureMessages)
	{
		transmissionCaptureMessages = true;
		int stopIndex;
		if ((stopIndex = theString.indexOf("on Federation")) > -1)
		{
			transmissionMessageType = "F";
		}
		else if ((stopIndex = theString.indexOf("on channel")) > -1)
		{
			transmissionMessageType = "S";
		}
		else
		{
			transmissionMessageType = "P";
			stopIndex = theString.lastIndexOf(":");			
		}
			transmissionName = theString.substring(0, stopIndex);
		}
	else
	{
		if (theString.length() > 0 && theString.charAt(0) != '\r')
		{ 
		  int commandStart = -1;
      	  if ((commandStart = theString.indexOf(TWSession.getCurrentSession().getHelper().JTWAT_COMMAND)) > -1)
	        {
      	      commandStart += TWSession.getCurrentSession().getHelper().JTWAT_COMMAND.length();
     	      	String fullcommand = yytext().substring(commandStart, yytext().length() - 2);
     		      String command = fullcommand.substring(0, fullcommand.indexOf(" :: "));
            	String data = fullcommand.substring(command.length() + 4);
           	
            	Vector v = new Vector();
    		      v.addElement(command);
      	      v.addElement(data);
           
            	return(newYytoken(Yytoken.RADIO_COMMAND, v, yytext(), true));            
      	  }	
     		  else
      	  {
     	      	TWSession.getCurrentSession().getHelper().writeChat(transmissionMessageType + " " + transmissionName + " " + theString.substring(0, theString.length() - 1));
	        }
			
		}
		else
		{
			yybegin(YYINITIAL);
		}
	}
}

^("'"|"`").* {
    deleteLine = true;
    
    String msg;
    if (yytext().charAt(0) == '`')
    {
        msg = new String("F YOU ");
    }
    else 
    {
        msg = new String("R YOU ");
    }
    
    StringBuffer buf = new StringBuffer(yytext().substring(1, yytext().length() - 1));
    StringBuffer buf2 = new StringBuffer();
    for (int counter = 0; counter < buf.length(); counter++)
    {
        if (buf.charAt(counter) != 'ÿ')
            buf2.append(buf.charAt(counter));
    }    
					   
    
    if (TWSession.getCurrentSession().getHelper() != null)
    {
        if (yytext().indexOf(TWSession.getCurrentSession().getHelper().JTWAT_COMMAND) == -1)
        {
            TWSession.getCurrentSession().getHelper().writeChat(msg + new String(buf2));        
        }
    }
}

("Federation comm-link: [<ENTER>"|"Sub-space radio ("{NUMBER}"): [<ENTER>") {
    deleteLine = true;
}

^"Message sent on" {
    deleteLine = true;
}

"Hailing frequencies" {
    deleteLine = true;
}

^"=" {
    deleteLine = true;
}

"Requesting comm-link" {
    deleteLine = true;
}

"Secure comm-link" {
    deleteLine = true;
}

"Type private message" {
    deleteLine = true;
}

^"P: ".* {
    deleteLine = true;
    if (yytext().length() > 4)
    {
        if (TWSession.getCurrentSession().getHelper() != null)
            TWSession.getCurrentSession().getHelper().writeChat("P YOU " + yytext().substring(3));                
    }
}

[\n] {
    if (junkChars && !deleteLine) nonWhiteSpace = true;
    if (printLine) TWSession.getCurrentSession().getHelper().writeChat(new String(theLine));
    
    Yytoken t = completionHandler.onComplete(theLine.toString());
    setCompletionHandler(defaultCompletion);
    
    theLine = new StringBuffer();
    junkChars = deleteLine = printLine = false;
    if (t != null)
        return t;
}            


[" "E\t\r"`""'"ÿ\000\007] {
    if (theLine == null) theLine = new StringBuffer();
    theLine.append(yytext());
}
    
[^" "E\t\r\n"`""'"ÿ\000\007] {

    if (theLine == null) theLine = new StringBuffer();
    theLine.append(yytext());
    if (whiteSpaceMask.indexOf(yytext().toUpperCase()) == -1) 
    {
        junkChars = true;

    }
}




