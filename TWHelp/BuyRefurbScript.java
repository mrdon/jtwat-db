package TWHelp;

import java.util.Vector;
import java.util.Hashtable;
import java.awt.*;
import java.awt.event.*;

public class BuyRefurbScript extends TWScript implements ActionListener
{       
    public static String getName() {return "Buy Refurbs";}
    static public String getCategory() {return "Evil";}    
	public String getHelpString()
    {
        return "You'll want lots of these suckers for busting, so you hop in your twarp-type 2-ship and hit go. Type in how many ships you want and the name. Also, specify a sector to warp to if you're an evil guy. (If you leave it at 0, the script will choose a sector for you and put a fig there). The script will take you to SD, port, buy ships, xport to the ships, buy full holds, and twarp tow them home. ";
    }
    int numShips;
    String refurbName;
    int towShip;
    int warpTo = 0;
	int buyHolds;
    Vector sectors;

    public void setDefaultArguments()
    {
        setArgument("numShips", "1");
        setArgument("refurbName", "MY SHIP");
        setArgument("warpTo", "0");
		setArgument("buyHolds", "33");
    }

    public BuyRefurbScript()
    {
        numShips = -1;
        refurbName = null;
        sectors = new Vector();
		buyHolds = 35;
    }

    public BuyRefurbScript(int t, int n, String r)
    {
        warpTo = t;
        numShips = n;
        refurbName = r;
		buyHolds = 35;
        sectors = new Vector();
        sectors.addElement(new Integer(info.getCS().number));
    }

    public void executeScript(Yytoken initialToken)
    {
        boolean refuelFirst = false;

	helper.doUpdate(true);
        getNextToken();
	getNextToken();   

        towShip = info.ti.getCurrentShip();


        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {            
            client.showMessageBox("Start at the main prompt.", TWClient.OK);
            System.out.println("Start at the main prompt.");
            setExitStatus(FAILURE);
            return;
        }

		boolean good = false;
		
		if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
		
        Sector sd = info.getSector(info.getSD());   
		TWScript testWarp = generateMoveScript(sd.number, MoveScript.TWARP_SAFE);
		if (callScript(testWarp).id != Yytoken.MAIN_PROMPT)
		{
			setExitStatus(FAILURE);
			return;
		}
		Sector sdWarp = new Sector();
		
		if (testWarp.getExitStatus() == FAILURE)
		{    
			good = false;
	        sdWarp = (Sector) sd.getWarps(info).elementAt(0);
			
	        if (warpTo > 0)
	        {
	            sdWarp = info.getSector(warpTo);
	        }

	        if (sdWarp.port != null && sdWarp.port.getTransactionType(0) == Port.SELL)
	        {
	            refuelFirst = true;
	        }
		
		}
		else
			good = true;
		
			
        if (numShips > 1 || warpTo > 0)
        {        
            if (callScript(generateRefuelScript(0,false)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            //try twarping to the sector if the fig is already in place
			if (!good)
			{
	            TWScript ms2 = generateMoveScript(sdWarp.number, MoveScript.TWARP);
	            if (callScript(ms2).id != Yytoken.MAIN_PROMPT)
	            {
	                System.out.println("NO MAIN PROMPT");
	                setExitStatus(FAILURE);
	                return;
	            }

	            if (ms2.getExitStatus() == FAILURE)
	            {
	                //we couldn't twarp there, no beacon, so move there and laydown a beacon
	                ms2 = generateMoveScript(sdWarp.number);
	                if (callScript(ms2).id != Yytoken.MAIN_PROMPT || ms2.getExitStatus() == FAILURE)
	                {
	                    setExitStatus(FAILURE);
	                    return;             
	                }

	                if (callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.TOLL)).id != Yytoken.MAIN_PROMPT)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                }                
	            }    
			}
		}

        if (refuelFirst && !good)
        {//We would be at "warp to" here (evil sector).. buy fuel.
            if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }
        }

        for (int sectorcounter = 0; sectorcounter < sectors.size(); sectorcounter++)
        {
            int startSector = ((Integer)sectors.elementAt(sectorcounter)).intValue();

            //now go to stardock
			TWScript ms;
			if(!good)
            	ms = generateMoveScript(info.getSD());
            else
				ms = generateMoveScript(info.getSD(), MoveScript.TWARP_CONTINUE);
			if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }

	    	TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
    		String shipType= (String) opmanager.getOptionValue("REFURB");

			
            TWScript bs = generateBuyShipScript(shipType, true, true, refurbName, "");
            for (int counter = 0; counter < numShips; counter++)
            {
                callScript(bs);
            }


                Vector done = new Vector();
            for (int counter2 = 0; counter2 < numShips; counter2++)
            {
                writeResponse("X");
                getNextToken(); //now the prompt

                int shipnumber = -1;
                Vector ships = info.getAllShips();
                for (int counter = 0; counter < ships.size() && shipnumber == -1; counter++)
                {
                    Ship s = (Ship) ships.elementAt(counter);
                    Integer i = new Integer(s.number);
                    if (s.name.indexOf(refurbName) == 0 && s.sector.equals(info.getCS()) && !done.contains(i)) //and we havn't beemed there yet
                    {
                        shipnumber = s.number;
                        done.addElement(i);
                    }
                }

                writeResponse("Q");
                if (shipnumber == -1)
                {
                    setExitStatus(FAILURE);
                    return;
                }
                getNextToken(); //command prompt

                if (callScript(generateTransportScript(shipnumber)).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }


                callScript(generatePClassPortScript(buyHolds,0,0,true));//should be picked!

                if (callScript(generateTransportScript(towShip)).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }
                
				//check distance. see if we can make it.
				testWarp = generateMoveScript(startSector, MoveScript.TWARP_TEST);
				if (callScript(testWarp).id != Yytoken.MAIN_PROMPT)
				{
					setExitStatus(FAILURE);
					return;
				}
				int oreNeed = (((MoveScript) testWarp).hopsAway() * 6);
				System.out.println(oreNeed);
				System.out.println(info.ti.getHoldContents(0));
				if (oreNeed > info.ti.getHoldContents(0))
				{
	                if (!refuelFirst)
	                {
	                    if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
	                    {
	                        setExitStatus(FAILURE);
	                        return;
	                    }
	                }
				}
				
                if (callScript(generateTowScript(shipnumber, "")).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }

                ms = generateMoveScript(startSector, MoveScript.TWARP_CONTINUE);
                if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
                {
                    setExitStatus(FAILURE);
                    return;
                }

                if (callScript(generateStopTowScript()).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;        
                }     

                //now go back if needed     
                if (counter2 < numShips - 1)
                {                
                    if (callScript(generateRefuelScript(0,false)).id != Yytoken.MAIN_PROMPT)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
					
					if(!good)
	                {
					    ms = generateMoveScript(sdWarp.number, MoveScript.TWARP_CONTINUE);
	                    if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
	                    {
	                        setExitStatus(FAILURE);
	                        return;
	                    }

	                    if (refuelFirst)
	                    {
	                        if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
	                        {
	                            setExitStatus(FAILURE);
	                            return;
	                        }
	                    }
						//end evil
                	}
					if(!good)
						ms = generateMoveScript(info.getSD());
                    else
						ms = generateMoveScript(info.getSD(),MoveScript.TWARP_CONTINUE);
					if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }

                    //get rid of limpets
                }
            }      


            //now go back if needed     
            if (sectorcounter < sectors.size() - 1)
            {                
                if (callScript(generateRefuelScript(0,false)).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }
				if (!good)
				{
	                ms = generateMoveScript(sdWarp.number, MoveScript.TWARP_CONTINUE);
	                if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                }
	                
	                if (refuelFirst)
	                {
	                    if (callScript(generateRefuelScript(0)).id != Yytoken.MAIN_PROMPT)
	                    {
	                        setExitStatus(FAILURE);
	                        return;
	                    }
	                }//end evil                
				}
			}
        }
    }   

    Panel mainp = null;
    TextField rfntf, ntf, estf;
    List sectorList;
    TextField addSector, textBuyHolds;
    Button add, remove;

    public Component getDialog()
    {
        if (mainp != null)
            return mainp;

        mainp = new Panel(new BorderLayout());

        sectorList = new List();
        sectorList.add(Integer.toString(info.getCS().number));
        sectors.addElement(new Integer(info.getCS().number));
        mainp.add(sectorList, BorderLayout.CENTER);

        Panel bp = new Panel(new GridLayout(5,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector:"));
        addSector = new TextField("",5);
        p.add(addSector);
        add = new Button("Add");
        add.addActionListener(this);
        p.add(add);
        remove = new Button("Remove");
        remove.addActionListener(this);
        p.add(remove);
        bp.add(p);



            p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector to warp to next to stardock for evils (0 to auto choose): "));//for evils!
        estf = new TextField((String) getArgument("warpTo"),5);
        p.add(estf);
        bp.add(p);

            p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Number of Refurbs: "));
        ntf = new TextField((String) getArgument("numShips"),4);
        p.add(ntf);
        bp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Name of Refurbs: "));
        rfntf = new TextField((String) getArgument("refurbName"),15);
        p.add(rfntf);
        bp.add(p);

		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Number of holds to put on furb: "));
		textBuyHolds = new TextField((String) getArgument("buyHolds"),4);
		p.add(textBuyHolds);
		bp.add(p);
		
        mainp.add(bp, BorderLayout.SOUTH);

        mainp.setSize(350, 250);

        return mainp;
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == add)
        {
            if (!addSector.getText().equals(""))
            {
                sectors.addElement(new Integer(addSector.getText()));
                sectorList.add(addSector.getText());
            }                    
            System.out.println(sectors);
        }
        else if (e.getSource() == remove)
        {
            int c;
            if ((c = sectorList.getSelectedIndex()) > -1)
            {
                sectors.removeElementAt(c);
                sectorList.remove(c);
            }
            System.out.println(sectors);            
        }
    }


    public boolean evaluateDialog()
    {
        if ((warpTo = processInteger(estf.getText(),"Sector to warp to",0)) == -1)
        	return false;
        if ((numShips = processInteger(ntf.getText(),"number of ships")) == -1)
        	return false;
		
        if (rfntf.getText() != "")
        {
            refurbName = rfntf.getText();
        }
        else
        {
            refurbName = "MY SHIP";
        }    
		
		if ((buyHolds = processInteger(textBuyHolds.getText(),"number of holds to buy",0)) == -1)
        	return false;
       	
        setArgument("warpTo",new Integer(warpTo).toString());
        setArgument("numShips", new Integer(numShips).toString());
        setArgument("refurbName",rfntf.getText());
		setArgument("buyHolds", textBuyHolds.getText());

        return true;
    }
}


