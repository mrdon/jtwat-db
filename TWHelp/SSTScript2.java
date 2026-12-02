package TWHelp;

import java.util.Vector;
import java.awt.*;
import java.awt.event.*;

public class SSTScript2 extends TWScript implements ActionListener, ItemListener
{
    public static String getName() {return "Multiple Ship SST";}  
    static public String getCategory() {return "Evil";}
    
    public String getHelpString()
    {
        return "For this script you supply a list of ships (and their passwords) using the add and remove button.  When you hit execute, the script will" +
		" transport you to each ship, sell the equipment in that ship, and then steal it back.  If you check \"AutoRefurb\", you will blow up merchant" +
		" frieghter in your sector, thereby regaining the holds you have lost.  If you wish to store all your refurbs in a specific sector, select \"Refurb in sector...\"" +
		" and provide the sector number you wish to refurb at.  Similarly, selecting \"Use specific port\" to buy equipment will cause you to travel to a specific sector to" +
		" purchase equipment, while nearest sector will choose the closest convienient xxB port to go to.  If you select \"Use wait ship\" then when all the ports have been busted" +
		" you will x-port back to the specified ship and wait for a teammate to clear the bust.  This script works with J-TWAT's bust clearing capability, so that when you bust the" +
		" bust is shared on your subspace radio, and anyone recieving it will clear the port from their current bust list.  Therefore, it is possible to set up 3 ports and have two corpmates" +
		" trade all their turns as long as there are plenty of refurbs to blow up.";	
    }

    Vector ships;
    Vector passwords;
    boolean refurb;
    boolean useRefurbSector;
    int refurbSector;
    boolean useSpecificPort;
    int specificPort;
    boolean useWaitShip;
    int waitShip;
    int waitShipHops;

    public SSTScript2(Vector s, Vector p)
    {
        ships = s;
        passwords = p;
    }

    public SSTScript2()
    {
        ships = new Vector();
        passwords = new Vector();
    }

    public void setDefaultArguments()
    {
        System.out.println("SST2.0 DEF ARGS GOT CALLED");
        Vector s = new Vector();
        Vector p = new Vector();
	setArgument("ships", s);
	setArgument("passwords", p);
	setArgument("refurb", new Boolean(true));
	setArgument("useRefurbSector", new Boolean(false));
	setArgument("useSpecificPort", new Boolean(false));
	setArgument("useWaitShip", new Boolean(false));
	setArgument("waitShipHops", "7");
    }		

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (ships.size() < 2 || initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("Must specify at least two ships");
            setExitStatus(FAILURE);
            return;
        }

	
	int steal_div = getIntOption("STEAL_FACTOR");
        int a[] = {0, 0, -1};
        TWScript tradeScript = generateTradeScript(a);
        TWScript stealScript = generateStealScript(2, info.ti.getExperience() / steal_div + 1);
        TWScript transportScript;

        boolean success = false;

        if (useWaitShip && waitShip == info.ti.getCurrentShip())
        {
            transportOrWait();
        }

        while (!checkStopped())
        {            
            success = false;
            if (info.getCS().port != null)
            {
                helper.doUpdate(true);
                getNextToken(); //wait for the status
                getNextToken();
                
                System.out.println(info.ti.getHoldContents(TraderInfo.EQUIPMENT));
                if (info.ti.getHoldContents(TraderInfo.EQUIPMENT) > 0)
                {
                    if (callScript(tradeScript).id != Yytoken.MAIN_PROMPT)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                }
                else
                {
                    //oops, we need to refuel the equipment...lets try stealing it.
                    //see how much is on dock
                    writeResponse("P");
                    getNextToken();
                    writeResponse("R");
                    getNextToken();
                    writeResponse("S");
                    getNextToken();
                    writeResponse("Q");
                    getNextToken();
                    //if there's enough, we'll just steal some
                    if (info.getCS().port.getProductOnDock(2) < info.ti.getHoldContents(TraderInfo.EMPTY) - 5)
                    {
                        System.out.println("NOT ENOUGH");
                        //nope, not enough product on dock...we have to buy some first
                        if (useSpecificPort)
                        {
                            Sector cs = info.getCS();
                            callScript(generateMoveScript(specificPort));                        
                            callScript(tradeScript);
                            callScript(generateMoveScript(cs.number));
                        }
                        else if (!useSpecificPort)
                        {
                            callScript(generateRefuelScript(2));
                        }

                        //sell it back
                        if (callScript(tradeScript).id != Yytoken.MAIN_PROMPT)
                        {
                            setExitStatus(FAILURE);
                            return;
                        }
                    }
                }

                if (checkStopped()) return;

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

            if (!success)
            {
                if (refurb)
                {   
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
            }

            stealScript = generateStealScript(2, info.ti.getExperience() / steal_div + 1);           

            transportOrWait();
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



    TextField stf, ptf, sttf, rstf, sptf,wstf, wshtf;
    List shipList;
    Button add, remove;
    Panel mainp;
    Checkbox refurbcb, nrscb, rscb, nspcb, spcb, wscb;

    public Component getDialog()
    {   

        mainp = new Panel(new BorderLayout());       

        shipList = new List();
	
	ships = (Vector) getArgument("ships");
	passwords = (Vector) getArgument("passwords");
	for (int counter = 0; counter < ships.size(); counter++)
	{	
		shipList.add(((Integer) ships.elementAt(counter)).toString() + " " + ((String) passwords.elementAt(counter)));                
	}

        mainp.add(shipList, BorderLayout.CENTER);

        Panel infop = new Panel(new GridLayout(10,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Ship : "));
        stf = new TextField("", 4);
        p.add(stf);
        p.add(new Label("Password: "));
        ptf = new TextField("", 12);
        p.add(ptf);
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
        refurbcb = new Checkbox("Auto-Refurb on a Bust", ((Boolean) getArgument("refurb")).booleanValue());
        refurbcb.addItemListener(this);
        p.add(refurbcb);
        infop.add(p);

        infop.add(new Label("     Refub Sector:"));
	useRefurbSector = ((Boolean) getArgument("useRefurbSector")).booleanValue();

        CheckboxGroup cbg1 = new CheckboxGroup(); 
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("     "));
        nrscb = new Checkbox("Refurb in the current sector.", !useRefurbSector, cbg1);
        p.add(nrscb);
        infop.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("     "));
        rscb = new Checkbox("Refurb in sector ", useRefurbSector, cbg1);
        p.add(rscb);
        rstf = new TextField(Integer.toString(info.getCS().number), 5);
        p.add(rstf);
        infop.add(p);

        infop.add(new Label("     Equipment Port:"));
        useSpecificPort = ((Boolean) getArgument("useSpecificPort")).booleanValue();   

        CheckboxGroup cbg2 = new CheckboxGroup(); 
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("     "));
        nspcb = new Checkbox("Buy equipment at the nearest port.", !useSpecificPort, cbg2);
        p.add(nspcb);
        infop.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("     "));
        spcb = new Checkbox("Buy equipment in sector ", useSpecificPort, cbg2);
        p.add(spcb);
        sptf = new TextField(Integer.toString(info.getCS().number), 5);
        p.add(sptf);
        infop.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        wscb = new Checkbox("Use wait ship #", ((Boolean) getArgument("useWaitShip")).booleanValue());
        p.add(wscb);
        wstf = new TextField(Integer.toString(info.ti.getCurrentShip()), 4);
        p.add(wstf);
        p.add(new Label(", xport hops "));
        wshtf = new TextField((String) getArgument("waitShipHops"), 2);
        p.add(wshtf);
        infop.add(p);


        mainp.add(infop, BorderLayout.SOUTH);


        return mainp;
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == add)
        {
            if (!stf.getText().equals(""))
            {
                ships.addElement(new Integer(stf.getText()));
                passwords.addElement(ptf.getText());

                shipList.add(stf.getText() + " " + ptf.getText());                
            }                    
        }
        else if (e.getSource() == remove)
        {
            int c;
            if ((c = shipList.getSelectedIndex()) > -1)
            {
                shipList.remove(c);
                ships.removeElementAt(c);
                passwords.removeElementAt(c);                
            }
        }
    }

    public void itemStateChanged(ItemEvent e)
    {    
        refurb = refurbcb.getState();
        rscb.setEnabled(refurb);
        nspcb.setEnabled(refurb);
        spcb.setEnabled(refurb);
        rstf.setEnabled(refurb);
        sptf.setEnabled(refurb);        
        nrscb.setEnabled(refurb);
    }    

    public boolean evaluateDialog()
    {       
    
        refurb = refurbcb.getState();
		
        if (refurb)
        {
            useRefurbSector = rscb.getState();           
            if (useRefurbSector)
            {
			  	if ((refurbSector = processInteger(rstf.getText(),"refurb sector")) == -1)
    				return false;
            }

            useSpecificPort = spcb.getState();
            if (useSpecificPort)
            {
				if (( specificPort = processInteger(sptf.getText(),"specific port")) == -1)
        			return false;
            }
        }

        useWaitShip = wscb.getState();
        if (useWaitShip)
        {
			if ((waitShip = processInteger(wstf.getText(),"wait ship")) == -1)
        		return false;
      
            if ((waitShipHops = processInteger(wshtf.getText(),"wait ship hops")) == -1)
        		return false;
		}        

	setArgument("ships", ships);
	setArgument("passwords", passwords);
	setArgument("refurb", new Boolean(refurb));
	setArgument("useRefurbSector", new Boolean(useRefurbSector));
	setArgument("useSpecificPort", new Boolean(useSpecificPort));
	setArgument("useWaitShip", new Boolean(useWaitShip));
	setArgument("waitShipHops", wshtf.getText());

        return true;                  
    }

}
    

