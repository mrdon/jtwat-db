package TWHelp;

import java.awt.*;
import java.util.Hashtable;

public class PortPairTradeScript extends TWScript
{       
    public static String getName() {return "Port Pair Trade";}      
    static public String getCategory() {return "Trade";}      
	
    int sector1, sector2, amount[], percentages[];
    boolean haggle;


    TextField sector1tf, sector2tf;
    Checkbox fuel, org, equip, percent, hagglecb;
    TextField afuel, aorg, aequip;
    TextField pfuel, porg, pequip;

    public PortPairTradeScript(int s1, int s2, int a[], int p[])
    {
        this(s1, s2, a, p, true);
    }

    public PortPairTradeScript(int s1, int s2, int a[], int p[], boolean h)
    {
        sector1 = s1;
        sector2 = s2;
        amount = a;
        percentages = p;
        haggle = h;
    }

    public PortPairTradeScript()
    {
        sector1 = sector2 = -1;
        amount = percentages = null;
        
    }

    
    public String getHelpString() 
    {
             return "This script trades between two ports.  Enter the first port number, then the second.  Check the products you wish to trade," +
                    " and the amount you wish to trade for each. (Leave the amount blank if you want to trade as much as possible.)  If you wish" +
                    " to stop trading after a certain amount of product has been reach, type that in the box marked \"% Min\".  (Make sure the \"Use Percentages\"" +
                    " box is checked.  If you wish to gain experience while using this script, check \"Haggle For Best Price\".";
    }
    

    public void executeScript(Yytoken initialToken)
    {
        Sector s1, s2;

        if (amount == null || percentages == null)
            return;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("BAD PROMPT");
            setExitStatus(FAILURE);
            return;
        }
        

        //callScript(generateMoveScript(sector1));
        //callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.TOLL));
        s1 = info.getSector(sector1);

        //callScript(generateMoveScript(sector2));
        //callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.TOLL));
        s2 = info.getSector(sector2);


        //make sure we both have ports
        if (s1.port == null || s2.port == null)
        {
            System.out.println("NULL PORTS");
            setExitStatus(FAILURE);
            return;
        }


        //decide which one to trade from first
        //check that we can trade it all
        Sector firstSector = null;
        Sector secondSector = null;
        for (int x = 0; x < 3; x++)
        {             
            if (amount[x] != 0)
            {
                if (s1.port.validOperation(0, x) == s2.port.validOperation(0, x))
                {
                    System.out.println("SAME OPERATION -- " + Integer.toString(x));
                    setExitStatus(FAILURE);
                    return;
                }

                if (info.ti.getHoldContents(x) > 0)
                {
                    if (s1.port.validOperation(0,x))
                    {
                        firstSector = s1;
                        secondSector = s2;
                    }
                    else
                    {
                        firstSector = s2;
                        secondSector = s1;
                    }
                }
            }
        }

        if (firstSector == null)
        {
            for (int x = 0; x < 3; x++)
            {             
                if (amount[x] != 0)
                {
                    if (s1.port.validOperation(1,x))
                    {
                        firstSector = s1;
                        secondSector = s2;
                    }
                    else
                    {
                        firstSector = s2;
                        secondSector = s1;
                    }
                }
            }
        }

        //go to the first sector if we aren't already there
        TWScript ms;
        if (info.getCS() != firstSector)
        {
            callScript(ms = generateMoveScript(firstSector.number, MoveScript.HOLO));
            if (ms.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }
        }

        int tstat = SUCCESS; 
        TWScript tws;
        System.out.println(haggle);
		boolean first = true;
        do
        {	
			if (first)
			{
				Hashtable ftrs = (Hashtable) info.ti.getAllDeployedFtrs();
				Integer hasFtrs = (Integer) ftrs.get(new Integer(sector1));
				if (hasFtrs == null)
				{	
					callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.TOLL));
				}
			}
            callScript(tws = generateTradeScript((int[]) amount.clone(), haggle));
            if ((tstat = tws.getExitStatus()) == SUCCESS && checkPercentage(secondSector) && !checkStopped())
            {
                
                if (first)
				{
					first = false;
                    
                    callScript(ms = generateMoveScript(secondSector.number, MoveScript.HOLO));
                    if (ms.getExitStatus() != SUCCESS)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                    
					Hashtable ftrs = (Hashtable) info.ti.getAllDeployedFtrs();
					Integer hasFtrs = (Integer) ftrs.get(new Integer(sector2));
					if (hasFtrs == null)
					{	
						callScript(generateLeaveFightersScript(1, true, LeaveFightersScript.TOLL));
					}
				}
                else
                {
                    callScript(generateMoveScript(secondSector.number));                
                }

				callScript(tws = generateTradeScript((int[]) amount.clone(), haggle));
                if ((tstat = tws.getExitStatus()) == SUCCESS && !checkStopped())
                {
                    callScript(generateMoveScript(firstSector.number));                    
                }
            }
        } while (tstat == SUCCESS && checkPercentage(firstSector) && checkPercentage(secondSector) && !checkStopped());
   
    }

    private boolean checkPercentage(Sector s)
    {

        if (!s.port.getVisited())
        {
            return true;
        }
        else if ((percentages[0] < 0 || s.port.getProductPercentage(0) >= percentages[0]) &&
            (percentages[1] < 0 || s.port.getProductPercentage(1) >= percentages[1]) &&
            (percentages[2] < 0 || s.port.getProductPercentage(2) >= percentages[2]))
        {
            return true;
        }

        return false;
    }


    public Component getDialog()
    {
        Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(9,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector 1:"));
        
        
        sector1tf = new TextField(Integer.toString(info.getCS().number), 10);
        p.add(sector1tf);
        mainp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector 2:"));
        sector2tf = new TextField("", 10);
        p.add(sector2tf);
        mainp.add(p);

        mainp.add(new Label("Items to trade."));
        mainp.add(new Label("(Blank amount trades all available)"));

            p = new Panel(new FlowLayout(FlowLayout.LEFT));
        fuel = new Checkbox("Fuel: ");
        p.add(fuel);
        p.add(new Label("Amount: "));
        afuel = new TextField("", 4);
        p.add(afuel);
        p.add(new Label("Min %: "));
        pfuel = new TextField("0", 4);        
        p.add(pfuel);
        mainp.add(p);        

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        org = new Checkbox("Organics: ");
        p.add(org);
        p.add(new Label("Amount: "));
        aorg = new TextField("", 4);
        p.add(aorg);
        p.add(new Label("Min %: "));
        porg = new TextField("0", 4);        
        p.add(porg);
        mainp.add(p);        

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        equip = new Checkbox("Equipment: ");
        p.add(equip);
        p.add(new Label("Amount: "));
        aequip = new TextField("", 4);
        p.add(aequip);
        p.add(new Label("Min %: "));
        pequip = new TextField("0", 4);        
        p.add(pequip);
        mainp.add(p);        

        percent = new Checkbox("Use percentages");
        percent.setState(true);
        mainp.add(percent);              
        mainp.setSize(350,250);

        hagglecb = new Checkbox("Haggle for best price and exp");
        hagglecb.setState(true);
        mainp.add(hagglecb);              
        mainp.setSize(350,250);


        return mainp;
    }

    public boolean evaluateDialog()
    {    
        amount = new int[3];
        percentages = new int[3];
    
        if ((sector1 = processInteger(sector1tf.getText(),"sector 1")) == -1)
        	return false;
		            
        if ((sector2 = processInteger(sector2tf.getText(),"sector 2")) == -1)
        	return false;

        if (fuel.getState())
        {                                
            amount[0] = processInteger(afuel.getText());
            if ((percentages[0] = processInteger(pfuel.getText(),"percentage ore",0)) == -1)
            	return false;                                               
        }
        else
        {
            amount[0] = 0;
            percentages[0] = -1;
        }

        if (org.getState())
        {
          
            amount[1] = processInteger(aorg.getText());                                
            if ((percentages[1] = processInteger(porg.getText(),"percentage organics",0)) == -1)
            	return false;
			
        }
        else
        {
            amount[1] = 0;
            percentages[1] = -1;
        }

        if (equip.getState())
        {
           
            amount[2] = processInteger(aequip.getText());                                
            if ((percentages[2] = processInteger(pequip.getText(),"percentage Equipment",0)) == -1)
            	return false;
			
        }
        else
        {
            amount[2] = 0;
            percentages[2] = -1;
        }

        if (!percent.getState())
        {
            percentages[0] = percentages[1] = percentages[2] = 0;
        }
        
        haggle = hagglecb.getState();
                
        return true;
    }


}    
    

     
  