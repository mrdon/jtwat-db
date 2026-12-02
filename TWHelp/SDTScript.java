package TWHelp;

import java.util.Vector;
import java.awt.*;
import java.awt.event.*;
//upgrading to much product

public class SDTScript extends TWScript implements ActionListener, ItemListener
{
    public static String getName() {return "SDT";}    
    static public String getCategory() {return "Evil";}    
	public String getHelpString()
    {
        return "SELL DUMP STEAL: This is the most efficent stock cash maker for evils"
		 + "Set up 2 or more ships above planets in XXB sectors"
		 + "The script will manage all port upgrades to maintain efficent steal/sell cycles as specified"
		 + "The script will STeal the equipment ,drop it on the planet and when the port is drained sell the equipment back to the port"
		 + "It will do this in a cycle to each of the ports you wish to use"
		 + "You can also auto refurb in much the same fashion as the SST script";
    }
    Vector ships;
    Vector passwords;
    Vector planets;
    int steal_div;
    boolean refurb;
    boolean useRefurbSector;
    int refurbSector;
    boolean useWaitShip;
    int waitShip;
    int waitShipHops;
	int stealAmount;
	int numberOfRobs;
	
    public SDTScript(Vector s, Vector p, Vector pl, int st)
    {
        ships = s;
        passwords = p;
        planets = pl;
        steal_div = st;
    }

    public SDTScript()
    {
        ships = new Vector();
        passwords = new Vector();
        planets = new Vector();
		numberOfRobs = 4;
    }
	
	public void setDefaultArguments()
    {
        setArgument("ships", new Vector());
        setArgument("passwords", new Vector());
        setArgument("planets", new Vector());
		
		setArgument("numberOfRobs", new Integer(6));
       	setArgument("steal_div", new Integer(30));
		
		setArgument("refurb", new Boolean(true));
		setArgument("useRefurbSector", new Boolean(false));
		setArgument("refurbSector", new Integer(1));

		setArgument("useWaitShip", new Boolean(false));
		setArgument("waitShip", new Integer(1));
		setArgument("waitShipHops", new Integer(7));
    }


    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;
		boolean skipTransport = false;
		boolean port = true;
		
        if (ships.size() < 2 || initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("Must specify at least two ships");
            setExitStatus(FAILURE);
            return;
        }

        int a[] = {0, 0, -1};
		stealAmount = info.ti.getExperience() / steal_div + 1;
        TWScript tradeScript = generateTradeScript(a);
        TWScript stealScript = generateStealScript(2, stealAmount);
        TWScript transportScript;


        boolean success = false;

        if (useWaitShip && waitShip == info.ti.getCurrentShip())
        {
            transportOrWait();
        }

		Sector thisSector = info.getCS();
		if( thisSector.number == info.ti.getLastSteal())
			transportOrWait();
        while (!checkStopped())
        {            
            success = false;
			if (info.getCS().port == null)
            {
				writeResponse("\n");
				getNextToken();
            }
            if (info.getCS().port != null)
            {
                helper.doUpdate(true);
                getNextToken(); //wait for the status
                getNextToken();
                
                if (checkStopped()) return;
                if (info.ti.getHoldContents(TraderInfo.EQUIPMENT) < info.ti.getHolds() - 1)
                {                   	
                    if (callScript(stealScript).id != Yytoken.MAIN_PROMPT)
                    {
                      setExitStatus(FAILURE);
                      return;
                    }

                    if (stealScript.getExitStatus() == SUCCESS)
                    { 				 
                      success = true;
                    } 
				}
                else
                {	
					//holds aren't empty. we'll empty them
					
						
					int planet;
					Integer testInt = new Integer(info.ti.getCurrentShip());
					Integer testIntTwo = (Integer) planets.elementAt(ships.indexOf(testInt));
					planet = testIntTwo.intValue();
					TWScript pa = TWScript.generatePlanetActionScript(planet);
					((PlanetActionScript)pa).dropMaxProduct(0);
					((PlanetActionScript)pa).dropMaxProduct(1);
					((PlanetActionScript)pa).dropMaxProduct(2);
					
					if (callScript(pa).id != Yytoken.MAIN_PROMPT )
			        {
			             setExitStatus(FAILURE);
			             return;
			        }   
					
					if (callScript(stealScript).id != Yytoken.MAIN_PROMPT)
                    {
                      setExitStatus(FAILURE);
                      return;
                    }

                    if (stealScript.getExitStatus() == SUCCESS)
                    { 
                      success = true;
                    } 
                }
            }
			else
			{
				removeShip();
				//no port here
				success = true;
				port = false;
			}
            if (!success)
            {
				if (!info.ti.isBusted(info.getCS().number))
				{// not busted just nuthing at port to rob
				
					skipTransport = true;
					int planet;
					Integer testInt = new Integer(info.ti.getCurrentShip());
					Integer testIntTwo = (Integer) planets.elementAt(ships.indexOf(testInt));
					planet = testIntTwo.intValue();
					
					writeResponse("L");
					t = getNextToken();
			        if (t.id == Yytoken.LAND_PROMPT)
			        {
						writeResponse(planet + "\n");
						writeResponse("q");
						t = getNextToken();
					}
			        else if (t.id == Yytoken.PLANET_PROMPT)
					{
						writeResponse("q");
					}
					getNextToken();
					Planet sdtPlanet = info.getPlanet(planet);
					if (sdtPlanet != null)
					{
						stealAmount = info.ti.getExperience() / steal_div + 1;
						if(stealAmount > info.ti.getHolds())
							stealAmount = info.ti.getHolds();
													
						int planetAmount = sdtPlanet.getProductAmount(2);
						
						if (planetAmount >= stealAmount)
						{
							int ats[] = {0, 0, -1};
							TWScript ts = generatePlanetTradeScript(ats, true,true,planet);
						    if (callScript(ts).id != Yytoken.MAIN_PROMPT )
						    {
						        setExitStatus(FAILURE);
						        return;
						    }
							stealScript = generateStealScript(2, stealAmount); //Update exp effect
						
							if (planetAmount < (stealAmount * numberOfRobs))
							{
								if(stealAmount > info.ti.getHolds())
									stealAmount = info.ti.getHolds();
								int upgradeAmount = (((stealAmount * numberOfRobs) - planetAmount)/10) + 2;
								if (callScript(generateUpgradePortScript(2,upgradeAmount)).id != Yytoken.MAIN_PROMPT )
						        {
						             setExitStatus(FAILURE);
						             return;
						        }   
							}
						
						}	
						else//Just upgrade port
						{
							
							stealAmount = info.ti.getExperience() / steal_div + 1;
							if(stealAmount > info.ti.getHolds())
								stealAmount = info.ti.getHolds();
							int upgradeAmount = ((stealAmount * numberOfRobs) / 10) + 1 ;
							if (callScript(generateUpgradePortScript(2,upgradeAmount)).id != Yytoken.MAIN_PROMPT )
					        {
					             setExitStatus(FAILURE);
					             return;
					        }
						}	
					
					}	
						
				}//we busted
                else if (refurb)
                {   
					removeShip();
                    Sector cs = info.getCS();
                    if (useRefurbSector)
                    {
                        callScript(generateMoveScript(refurbSector));
                    }

                    callScript(generateRefurbScript());

                    if (useRefurbSector)
                    {
                        callScript(generateMoveScript(cs.number));
                    }
                }
				else
				{//busted and not furbing
					removeShip();
				}
			}
            else
            {
                if (port)
				{
					int planet = ((Integer) planets.elementAt(ships.indexOf(new Integer(info.ti.getCurrentShip())))).intValue();
	                TWScript pa = generatePlanetActionScript(planet);
	                ((PlanetActionScript)pa).dropMaxProduct(2);
					
					System.out.println("did we drop it here?");
	                if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                  setExitStatus(FAILURE);
	                  return;
	                }
					int onDock = info.getCS().port.getProductOnDock(2);
					stealAmount = info.ti.getExperience() / steal_div + 1;
					stealScript = generateStealScript(2, stealAmount); //Update exp effect
					if(stealAmount > info.ti.getHolds())
						stealAmount = info.ti.getHolds();
					if (onDock < stealAmount)
					{ 	//now we might be short 1-2 equipment by next loop
						// but we won't be short by much!
						int ats[] = {0, 0, -1};
						Planet sdtPlanet = info.getPlanet(planet);
					    if (sdtPlanet == null)
						{
							
						}
						int planetAmount = sdtPlanet.getProductAmount(2);
						
						TWScript ts = generatePlanetTradeScript(ats, true,true,planet);
					    if (callScript(ts).id != Yytoken.MAIN_PROMPT )
					    {
					        setExitStatus(FAILURE);
					        return;
					    }
					    
						if (planetAmount < (stealAmount * numberOfRobs))
						{//this should be a subscript
							if(stealAmount > info.ti.getHolds())
								stealAmount = info.ti.getHolds();
							int upgradeAmount = (((stealAmount * numberOfRobs) - planetAmount)/10) + 2;
							if (callScript(generateUpgradePortScript(2,upgradeAmount)).id != Yytoken.MAIN_PROMPT )
					        {
					             setExitStatus(FAILURE);
					             return;
					        }
						}	
					}
				}
				else
					port = true;
			}

            stealScript = generateStealScript(2, info.ti.getExperience() / steal_div + 1);           
			if(!skipTransport)
            	transportOrWait();
        	else
				skipTransport = false;
		}
    }

    //our custom transport script
    int lastShip = 0;    
    private void transportOrWait()
    {
        Yytoken t;
        int nextShip = -1;
        String nextPassword = "";
        int shops;
        boolean inWait = false;
        int waitCount = 0;
        int cWSHops = 0;
        Ship goodShip = null;
        

        
        if (useWaitShip && info.ti.getCurrentShip() == waitShip)
        {
            inWait = true;
            shops = waitShipHops;
        }
        else
        {
            shops = 7; //THIS SHOULD BE USER DEFINED
            lastShip = info.ti.getCurrentShip();            
        }

        while (nextShip == -1 && !checkStopped())
        {
            writeResponse("X");
            if (getNextToken().id != Yytoken.TRANSPORT_WHICH_SHIP)
            {
                setExitStatus(FAILURE);
                return;
            }

            //find a good ship
            Vector v = info.getAllShips();
            for (int tcounter = 0; tcounter < v.size() && nextShip == -1; tcounter++)
            {
                Ship ns = (Ship) v.elementAt(tcounter);
                Integer i = new Integer(ns.number);
            	if (ships.contains(i) && !info.ti.isBusted(ns.sector) && !info.ti.isLastSteal(ns.sector) && ns.hops <= shops)
                {
                    if (ns.number > lastShip)
                    {
                        nextShip = ns.number;
                        nextPassword = (String) passwords.elementAt(ships.indexOf(i));
                    }
                    else
                    {
                        if (goodShip == null) goodShip = ns;
                    }
                }
                
                if (useWaitShip)
                {
                    if (ns.number == waitShip)
                    {
                        cWSHops = ns.hops;
                    }
                }

            }
            
            if (nextShip == -1 && goodShip != null)
            {
                nextShip = goodShip.number;
//                nextPassword = (String) passwords.elementAt(ships.indexOf(i));
                nextPassword = "";
            }

            if (nextShip > -1)
            {
                writeResponse(Integer.toString(nextShip) + "\n");
                if ((t = getNextToken()).id == Yytoken.TRANSPORT_PASSWORD)
                {
                    writeResponse(nextPassword + "\n");
                    t = getNextToken();
                }

                if (t.id != Yytoken.TRANSPORT_SUCCESS)
                {
                    //if this is a failure we're screwed...lets just hope someone else got in that ship
                    nextShip = -1;
                    writeResponse("Q");
                    getNextToken();
                    try
                    {
                        Thread.currentThread().sleep(5000); //wait for ship to become available
                    }
                    catch (InterruptedException e)
                    {
                        e.printStackTrace();
                    }
                }
                else
                {                
                    getNextToken();     
                    writeResponse("Q");
                    getNextToken();
                    if (info.getCS().port == null)
                    {
                        writeResponse("\n"); //make sure we get a look at the sector
                        getNextToken();
                    }
                }   
            }
            else
            {
                writeResponse("Q");
                getNextToken();

                waitCount++;
                if (useWaitShip && !inWait && waitCount > 3 && cWSHops <= shops)
                {
                    //after several waits, we go back to a waitship if there is one
                    if (callScript(generateTransportScript(waitShip,"")).id != Yytoken.MAIN_PROMPT) //wait ship needs a pw
                    {
                        System.out.println("Error transporting to wait ship");
                        setExitStatus(FAILURE);
                        return;
                    }

                    helper.doUpdate(true);
                    getNextToken(); //wait for the status
                    getNextToken();

                    shops = waitShipHops;
                    inWait = true;
                }
                
                try 
                {
                    Thread.currentThread().sleep(5000); //wait for ship to become available
                }
                catch (InterruptedException e)
                {
                    e.printStackTrace();
                }
            }
        }

    }



    TextField stf, ptf, pltf, sttf, rstf, sptf,wstf, wshtf,textNumberOfRobs;
    List shipList;
    Button add, remove;
    Panel mainp;
    Checkbox refurbcb, nrscb, rscb, nspcb, spcb, wscb;

    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
		if (ships == null)
		{
			ships = new Vector();
	        passwords = new Vector();
	        planets = new Vector();
			numberOfRobs = 4;
			setDefaultArguments();
		}
        mainp = new Panel(new BorderLayout());       

        shipList = new List();
		updateShipList();
        mainp.add(shipList, BorderLayout.CENTER);

        Panel infop = new Panel(new GridLayout(9,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Ship : "));
        stf = new TextField("", 4);
        p.add(stf);
        p.add(new Label("Password: "));
        ptf = new TextField("", 12);
        p.add(ptf);
        p.add(new Label("Planet: "));
        pltf = new TextField("0", 4);
        p.add(pltf);       
        infop.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        add = new Button("Add Ship");
        add.addActionListener(this);
        p.add(add);        
        remove = new Button("Remove Selected Item");
        remove.addActionListener(this);
        p.add(remove);
        infop.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Steal Divide"));
		Integer Test = (Integer)getArgument("steal_div");
		if (Test == null)
		{
			setDefaultArguments();
		}
        sttf = new TextField(((Integer)getArgument("steal_div")).toString(), 4);
        p.add(sttf);
        infop.add(p);            
	
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Enter number off steals before selloff to port"));
		textNumberOfRobs = new TextField(((Integer)getArgument("numberOfRobs")).toString(),4);
		p.add(textNumberOfRobs);
		infop.add(p);
		
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        refurbcb = new Checkbox("Auto-Refurb on a Bust", ((Boolean)getArgument("refurb")).booleanValue());
        refurbcb.addItemListener(this);
        p.add(refurbcb);
        infop.add(p);

        infop.add(new Label("     Refub Sector:"));
		boolean b = ((Boolean)getArgument("useRefurbSector")).booleanValue();
        CheckboxGroup cbg1 = new CheckboxGroup(); 
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("     "));
        nrscb = new Checkbox("Refurb in the current sector.", !b, cbg1);
        p.add(nrscb);
        infop.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("     "));
        rscb = new Checkbox("Refurb in sector ", b, cbg1);
        p.add(rscb);
        rstf = new TextField(((Integer)getArgument("refurbSector")).toString(), 5);
        p.add(rstf);
        infop.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        wscb = new Checkbox("Use wait ship #", ((Boolean)getArgument("useWaitShip")).booleanValue());
        p.add(wscb);
        wstf = new TextField(((Integer)getArgument("waitShip")).toString(), 4);
        p.add(wstf);
        p.add(new Label(", xport hops "));
        wshtf = new TextField(((Integer)getArgument("waitShipHops")).toString(), 2);
        p.add(wshtf);
        infop.add(p);
	
    
	    mainp.add(infop, BorderLayout.SOUTH);

        mainp.setSize(375, 375);

        return mainp;
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == add)
        {
			if (ships == null)
			{
				ships = new Vector();
		        passwords = new Vector();
		        planets = new Vector();
			}
            if (!stf.getText().equals(""))
            {
                ships.addElement(new Integer(stf.getText()));
                passwords.addElement(ptf.getText());
                planets.addElement(new Integer(pltf.getText()));

                shipList.add(stf.getText() + " " + ptf.getText() + " " + pltf.getText());                
            }                    
            System.out.println(ships);
            System.out.println(passwords);
			setArgument("ships", ships);
        	setArgument("passwords", passwords);
  	      	setArgument("planets", planets);
		
        }
        else if (e.getSource() == remove)
        {
            int c;
            if ((c = shipList.getSelectedIndex()) > -1)
            {
                shipList.remove(c);
                ships.removeElementAt(c);
                passwords.removeElementAt(c); 
				planets.removeElementAt(c);//not sure               
            }
            System.out.println(ships);
            System.out.println(passwords);
			setArgument("ships", ships);
        	setArgument("passwords", passwords);
  	      	setArgument("planets", planets);
        }
    }

    public void itemStateChanged(ItemEvent e)
    {    
        refurb = refurbcb.getState();
        nrscb.setEnabled(refurb);        
        rscb.setEnabled(refurb);
        rstf.setEnabled(refurb);
    }    

	public void updateShipList()
	{
		planets = (Vector) getArgument("planets");
		ships = (Vector) getArgument("ships");
		passwords = (Vector) getArgument("passwords");
		
		if (planets != null)
		{
			for (int i = 0; i < planets.size(); i++)
			{
				shipList.add(((Integer)ships.elementAt(i)).toString() + " " + (String)passwords.elementAt(i) + " " + ((Integer)planets.elementAt(i)).toString());                
			}
		}
	}
	
	public void removeShip()
	{
		int shipNum = info.ti.getCurrentShip();
		for (int i = 0; i < ships.size(); i++)
		{
			Integer tInt = (Integer) ships.elementAt(i);
			if (tInt.intValue() == shipNum)
			{
				//shipList.remove(i);
                ships.removeElementAt(i);
                passwords.removeElementAt(i);
				planets.removeElementAt(i);
				updateShipList();
				return;
			}
		}
	}
	
    public boolean evaluateDialog()
    {       
	
        if ((steal_div = processInteger(sttf.getText(),"steal divider")) == -1)
        	return false;
		if (steal_div <= 0)
                steal_div = 1;
		if((numberOfRobs = processInteger(textNumberOfRobs.getText(),"Number of steals")) == -1)
			return false;
		
		
	    refurb = refurbcb.getState();
        if (refurb)
        {
			useRefurbSector = rscb.getState();           
            if (useRefurbSector)
			{   
                if ((refurbSector = processInteger(rstf.getText(),"refurb sector")) == -1)
                	return false;	 
            }
        }

        useWaitShip = wscb.getState();
        if (useWaitShip)
        {     
            if ((waitShip = processInteger(wstf.getText(),"waitShip")) == -1)
            	return false;
            if ((waitShipHops = processInteger(wshtf.getText(),"wait ship hops")) == -1)
            	return false;
        }        
		setArgument("numberOfRobs", new Integer(numberOfRobs));
       	setArgument("steal_div", new Integer(steal_div));
		
		setArgument("refurb", new Boolean(refurb));
		setArgument("useRefurbSector", new Boolean(useRefurbSector));
		setArgument("refurbSector", new Integer(refurbSector));

		setArgument("useWaitShip", new Boolean(useWaitShip));
		setArgument("waitShip", new Integer(waitShip));
		setArgument("waitShipHops", new Integer(waitShipHops));


		
        return true;                  
    }

}
    

