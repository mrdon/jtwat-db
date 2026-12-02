package TWHelp;

import java.util.Vector;
import java.awt.*;

public class AutoSSTScript extends TWScript
{

    public static String getName() {return "Auto SST";}
    static public String getCategory() {return "Evil";}    
	public String getHelpString()
    {
        return "This script uses the list of ports from the Evil Pair analysis and automatically moves around the universe" +
	        " running SST at the ports you've discovered.  This script takes the number and password of two ships, as well" +
		" as thier current location.  You also provide a third ship, which must have a Type-2 transwarp drive (twarp tow)." +
		"  When the script runs, the tow ship will go to the first pair of sectors on the list and drop a fighter.  It then will" +
		" go back and retrieve the ships and twarp tow them into position.  You'll run SST until you bust.  At this point, several things can happen:" +
		" if there is another xxB port within the number of hops you specified in the \"Hops\" box, you will move your busted ship there" +
		" and begin SST again.  (The value put in hops must be equal or less than the x-port power of all three ships, or the script will break.)" +
		"  If there is no port in range, the script will go to the next evil pair in the list and begin again.  If you checked \"Refurb when holds get below...\"" +
		" and the number of holds in the busted ship is less than the value given, then the script will send your tow ship to stardock (it will travel to the sector outside SD specified, " +
		" otherwise the first available) and bring back the number of refurbs necessary to restore your ship.  Then the process continues as stated above.";
    }

    Vector evilPairs;
    int ships[];
    String passwords[];
    Sector shipSectors[];
    int hops;
    int towShip;
    String towPassword;
    boolean refurb;
    int minimumHolds;
    int refurbSector;
        
    public void setDefaultArguments()
    {
        System.out.println("GOT CALLED");
	setArgument("ship1", "");
	setArgument("password1", "");
	setArgument("ship2", "");
	setArgument("password2", "");
	setArgument("towship", "");
	setArgument("towshippassword", "");
	setArgument("hops", "7");
	setArgument("refurb", new Boolean(true));
	setArgument("minimumHolds", "210");
	setArgument("refurbSector", "0");
    }

    public AutoSSTScript(Vector e, int s[], String p[], int h, int t, String tp, boolean rf, int mh, int rs)
    {
        evilPairs = e;
        ships = s;
        passwords = p;
        hops = h;
        towShip = t;
        towPassword = tp;
        refurb = rf;
        minimumHolds = mh;
        refurbSector = rs;
    }

    public AutoSSTScript(Vector e)
    {
        evilPairs = e;    
        ships = new int[2];
        passwords = new String[2];
        shipSectors = new Sector[2];         
    }

    public void executeScript(Yytoken initialToken)
    {
        if (ships.length < 2 || initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        Sector towShipSector;
       
        int firstship = 0;
        int secondship = 1;

        int a[] = {0, 0, -1};
        TWScript tradeScript = generateTradeScript(a);
        TWScript transportScript;

        //set up correct ship sectors
        boolean first = true;

        for (int paircounter = 0; paircounter < evilPairs.size(); paircounter++)
        {
            Sector sector1 = ((Sector[]) evilPairs.elementAt(paircounter))[0];
            Sector sector2 = ((Sector[]) evilPairs.elementAt(paircounter))[1];
            if (info.ti.isBusted(sector1) || info.ti.isBusted(sector2))
                continue;

            //we start out in the towing ship
            Yytoken to;
            TWScript ms = generateMoveScript(sector1.number, MoveScript.HOLO);
            if ((to = callScript(ms)).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.DEFENSIVE));            

            ms = generateMoveScript(sector2.number, MoveScript.HOLO);
            if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.DEFENSIVE));            
            
            if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }
                           
            ms = generateMoveScript(shipSectors[0].number, MoveScript.TWARP);
            if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            if (!first) callScript(generateLeaveFightersScript(0, true, LeaveFightersScript.DEFENSIVE));            
            
            TWScript tows = generateTowScript(ships[0], passwords[0]);
            if (callScript(tows).id != Yytoken.MAIN_PROMPT || tows.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
                        
            ms = generateMoveScript(sector1.number, MoveScript.TWARP_CONTINUE);
            if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            shipSectors[0] = sector1;

            tows = generateStopTowScript();
            if (callScript(tows).id != Yytoken.MAIN_PROMPT || tows.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }

            if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            ms = generateMoveScript(shipSectors[1].number, MoveScript.TWARP);
            if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            if (!first) callScript(generateLeaveFightersScript(0, true, LeaveFightersScript.DEFENSIVE));            
            
            tows = generateTowScript(ships[1], passwords[1]);
            if (callScript(tows).id != Yytoken.MAIN_PROMPT || tows.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
                        
            ms = generateMoveScript(sector2.number, MoveScript.TWARP_CONTINUE);
            if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            shipSectors[1] = sector2;
            towShipSector = sector2;
                      
            tows = generateStopTowScript();
            if (callScript(tows).id != Yytoken.MAIN_PROMPT || tows.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            first = false;            
            
            TWScript transcript = generateTransportScript(ships[1], passwords[1]);
            if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }

                        
            if (callScript(generateRefuelScript(2)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            transcript = generateTransportScript(ships[0], passwords[0]);
            if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }

                        
            if (callScript(generateRefuelScript(2)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            
            boolean outofsectors = false;            
            while (!outofsectors && !checkStopped())
            {
                Vector s = new Vector();
                s.addElement(new Integer(ships[firstship]));
                s.addElement(new Integer(ships[secondship]));
                Vector p = new Vector();
                p.addElement(passwords[firstship]);
                p.addElement(passwords[secondship]);

                SSTScript sst = new SSTScript(s,p);

                if (callScript(sst).id != Yytoken.MAIN_PROMPT || sst.getExitStatus() == FAILURE)
                {
                    setExitStatus(FAILURE);
                    return;
                }               

                if (checkStopped()) return;

                //first ship is the ship that busted
                if (info.getCS().number == shipSectors[1].number) 
                {
                    firstship = 1;
                    secondship = 0;
                }
                else
                {
                    firstship = 0;
                    secondship = 1;
                }


                if (refurb && info.ti.getHolds() <= minimumHolds)
                {
                    int numtobuy = (250 - info.ti.getHolds()) / 22; //this sucks
                    if ((250 - info.ti.getHolds()) % 22 > 0)
                        numtobuy++;
                
                    transcript = generateTransportScript(towShip, towPassword);
                    if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }   
                
                    ms = generateMoveScript(shipSectors[firstship].number);
                    if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                    
                    BuyRefurbScript bs = new BuyRefurbScript(refurbSector, numtobuy, "MY SHIP");
                    if (callScript(bs).id != Yytoken.MAIN_PROMPT || bs.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }

                    ms = generateMoveScript(shipSectors[secondship].number);
                    if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                    
                    transcript = generateTransportScript(ships[firstship], passwords[firstship]);
                    if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }   

                    for (int fcounter = 0; fcounter < numtobuy; fcounter++)
                    {
                        callScript(generateRefurbScript());
                    }
                }
                else if (towShipSector.equals(shipSectors[firstship]) )
                {
                    transcript = generateTransportScript(towShip, towPassword);
                    if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }   
                
                    ms = generateMoveScript(shipSectors[secondship].number);
                    if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                    
                    transcript = generateTransportScript(ships[firstship], passwords[firstship]);
                    if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }   
                }


                                
                if (callScript(generateRefuelScript(2, false)).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }

    
                if (checkStopped()) return;
    
                Vector v = info.getNearestPorts(shipSectors[secondship], hops, 2,2,Port.BUY);
                Sector nextSector = null;
                int max_size = 0;
                for (int scounter = 0; scounter < v.size(); scounter++)
                {
                    Sector tsect = (Sector) ((Object[]) v.elementAt(scounter))[1];                        
                    if (max_size < tsect.port.getProductAmount(2))
                    {
                        Vector v2 = info.getNearestPorts(tsect, hops, 2,2,Port.BUY);
                        //verify its not a oneway port...
                        for (int scounter2 = 0; scounter2 < v2.size(); scounter2++)
                        {                
                            if (((Sector) ((Object[]) v2.elementAt(scounter2))[1]).equals(shipSectors[secondship]))
                            {
                                max_size = tsect.port.getProductAmount(2);
                                nextSector = tsect;                       
                                break; //get out of this loop
                            }
                        }
                    }
                }

                if (nextSector != null)
                {
                    ms = generateMoveScript(nextSector.number);
                    if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                    shipSectors[firstship] = nextSector;                   
                    callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.DEFENSIVE));            
                }
                else
                {
                    outofsectors = true;
                }                                
            }                                                            

            transcript = generateTransportScript(towShip, towPassword);
            if (callScript(transcript).id != Yytoken.MAIN_PROMPT || transcript.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
        }
    }

    TextField s1, p1, s2, p2, ss1, ss2, sttf, hopstf, ts, tp,mhtf,rfsecttf;    
    Checkbox refurbcb;

    public Component getDialog()
    {
        Panel mainp = new Panel(new GridLayout(6,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Ship #1: "));
        s1 = new TextField((String) getArgument("ship1"), 4);
        p.add(s1);
        p.add(new Label("Password: "));
        p1 = new TextField((String) getArgument("password1"), 12);
        p.add(p1);
        p.add(new Label("Sector: "));
        ss1 = new TextField(Integer.toString(info.getCS().number), 5);
        p.add(ss1);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Ship #2: "));
        s2 = new TextField((String) getArgument("ship2"), 4);
        p.add(s2);
        p.add(new Label("Password: "));
        p2 = new TextField((String) getArgument("password2"), 12);
        p.add(p2);
        p.add(new Label("Sector: "));
        ss2 = new TextField(Integer.toString(info.getCS().number), 5);
        p.add(ss2);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Tow Ship: "));
        ts = new TextField((String) getArgument("towship"), 4);
        p.add(ts);
        p.add(new Label("Password: "));
        tp = new TextField((String) getArgument("towshippassword"), 12);
        p.add(tp);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Hops: "));
        hopstf = new TextField((String) getArgument("hops"), 4);
        p.add(hopstf);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        refurbcb = new Checkbox("Refub when holds get below ", ((Boolean) getArgument("refurb")).booleanValue());
        p.add(refurbcb);
        mhtf = new TextField((String) getArgument("minimumHolds"),3);
        p.add(mhtf);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("    Sector to warp to: "));
        rfsecttf = new TextField((String) getArgument("refurbSector"),5);
        p.add(rfsecttf);
        mainp.add(p);    


        return mainp;
    }

    public boolean evaluateDialog()
    {
	int tempint;
        
	if ((ships[0] = processInteger(s1.getText(),"ship #1")) == -1)
	       	return false;

        if ((tempint = processInteger(ss1.getText(),"ship #1 sector")) == -1)
        	return false;
		shipSectors[0] = info.getSector(tempint);

        if (p1.getText() != null && !p1.getText().equals(""))
        {
            passwords[0] = p1.getText();
        }
        else
        {
            passwords[0] = "";
        }

        if ((ships[1] = processInteger(s2.getText(),"ship #2")) == -1)
        	return false;

        if (p2.getText() != null && !p2.getText().equals(""))
        {
            passwords[1] = p2.getText();
        }
        else
        {
            passwords[1] = "";
        }

        if ((tempint = processInteger(ss2.getText(),"ship sector #2")) == -1)
        	return false;
		shipSectors[1] = info.getSector(tempint); 	
		
        if ((towShip = processInteger(ts.getText(),"tow ship")) == -1)
        	return false;
		
        if (tp.getText() != null && !tp.getText().equals(""))
        {
            towPassword = tp.getText();
        }
        else
        {
            towPassword = "";
        }


        if ((hops = processInteger(hopstf.getText(),"hops",7)) == -1)
        	return false;
		
		
        refurb = refurbcb.getState();
        if (refurb)
        {
            if ((minimumHolds = processInteger(mhtf.getText(),"minimum holds", 220)) == -1)
            	return false;
            
            if ((refurbSector = processInteger(rfsecttf.getText(),"refurb sector")) == -1)
            	return false;
			  
        }

	setArgument("ship1", s1.getText());
	setArgument("password1", p1.getText());
	setArgument("ship2", s2.getText());
	setArgument("password2", p2.getText());
	setArgument("towship", ts.getText());
	setArgument("towshippassword", tp.getText());
	setArgument("hops", hopstf.getText());
	setArgument("refurb", new Boolean(refurb));
	setArgument("minimumHolds", mhtf.getText());
	setArgument("refurbSector", rfsecttf.getText());

        return true;                  
    }

}
    

