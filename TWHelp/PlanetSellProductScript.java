package TWHelp;

import java.awt.TextField;
import java.awt.Checkbox;
import java.awt.Component;
import java.awt.CheckboxGroup;
import java.awt.Panel;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Label;

public class PlanetSellProductScript extends TWScript
{
    public static String getName() {return "Planet-to-Port Sell";}   
    static public String getCategory() {return "Planet";}     
	public String getHelpString()
    {
        return "Takes a product from a planet and sells it at a port. Input planet # & its sector, the sector of the port, what to sell, and how much. ";
    }
    static int ALL = 0;
    static int AMOUNT = 1;
    static int PERCENTAGE = 2;

    int sector1, sector2;    
    int planet;
    int group;
    int action;
    int percentage;
    int amount;
    
    
    public PlanetSellProductScript(int s1, int s2, int p, int g, int act, int per, int amt)
    {
        sector1 = s1;
        sector2 = s2;
        planet = p;
        group = g;
        action = act;
        percentage = per;
        amount = amt;
    }
    
    public PlanetSellProductScript()
    {
        group = 0;
        planet = -1;
    }
    
    public void executeScript(Yytoken initialToken)
    {
        if (planet == -1)
        {
            setExitStatus(FAILURE);
            return;
        }
        
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
            
        if (info.ti.getHoldContents(TraderInfo.EMPTY) + info.ti.getHoldContents(group) < info.ti.getHolds())
        {
            System.out.println("Please empty extra cargo before running this script.");
            setExitStatus(FAILURE);
            return;
        }
        
        /*int a1[] = {PlanetActionScript.TAKE_PRODUCT};
        int a1arg[][] = {{0,0,0}};
        a1arg[0][group] = -1;*/
        int sellamounts[] = {0,0,0};
        sellamounts[group] = -1;
		
        TWScript pas = generatePlanetActionScript(planet);
        ((PlanetActionScript)pas).getMaxProduct(group);
		TWScript ps = generateTradeScript(sellamounts);
        
        boolean needToMove = !(sector1 == sector2);
        TWScript m1 = generateMoveScript(sector1);
        TWScript m2 = generateMoveScript(sector2);
           
        if (info.getCS().number != sector2)
        {
            callScript(m2);
        }

        Port sellPort = info.getCS().port;

        if (sellPort == null || sellPort.getTransactionType(group) != Port.BUY)
        {
            System.out.println("You can't sell there!");
            setExitStatus(FAILURE);
            return;
        }           

        boolean moreToTransfer = true;
        
        Planet p1;

        int total = 0;
        p1 = null;                
        
        while (!checkStopped() &&  moreToTransfer)
        {
            if (callScript(pas).id != Yytoken.MAIN_PROMPT || pas.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }                       
            
            if (needToMove)
            {
                if (checkStopped() || callScript(m1).id != Yytoken.MAIN_PROMPT || m1.getExitStatus() != SUCCESS)
                {
                    setExitStatus(FAILURE);
                    return;
                }
            }

            if (checkStopped() || callScript(ps).id != Yytoken.MAIN_PROMPT || ps.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }
            
            if (needToMove)
            {
                if (checkStopped() || callScript(m2).id != Yytoken.MAIN_PROMPT || m2.getExitStatus() != SUCCESS)
                {
                    setExitStatus(FAILURE);
                    return;
                }
            }

            if (p1 == null)
                p1 = info.getPlanet(planet);               

            total += info.ti.getHolds();   
            
            if (!sellPort.getVisited())
            {
                moreToTransfer = true;
            }                    
            else if (p1.getProductAmount(group) == 0 || sellPort.getProductAmount(group) == 0)
            {
                if (action != ALL)
                    System.out.println("Can't sell any more.");
                moreToTransfer = false;
            }     
            else if (action == AMOUNT && total >= amount) 
            {
                moreToTransfer = false;
            }                 
            else if (action == AMOUNT && amount - total < info.ti.getHolds())
            {
                //a1arg[0][group] = amount - total;
                pas = generatePlanetActionScript(planet);
				((PlanetActionScript)pas).setProduct(group,(amount - total));
            }
            else if (action == PERCENTAGE && sellPort.getProductPercentage(group) < percentage)
            {
                moreToTransfer = false;
            }
        }                               
    }
    
    TextField s1tf, s2tf, ptf;
    Checkbox cb[], actcb[];
    TextField amounttf, percenttf;
    
    public Component getDialog()
    {
        Panel mainp = new Panel(new GridLayout(6, 1));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Port Sector "));
        s1tf = new TextField(Integer.toString(info.getCS().number), 5);
        p.add(s1tf);
        mainp.add(p);       
        
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Planet Sector "));
        s2tf = new TextField(Integer.toString(info.getCS().number), 5);
        p.add(s2tf);
        p.add(new Label("Planet #"));
        ptf = new TextField("", 4);
        p.add(ptf);
        mainp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        CheckboxGroup cbg = new CheckboxGroup();
        cb = new Checkbox[3];
        p.add(new Label("Product To Sell : "));
        cb[0] = new Checkbox("F", true, cbg);
        p.add(cb[0]);
        cb[1] = new Checkbox("O", false, cbg);
        p.add(cb[1]);
        cb[2] = new Checkbox("E", false, cbg);                
        p.add(cb[2]);
        mainp.add(p);    

        CheckboxGroup cbg2 = new CheckboxGroup();
        actcb = new Checkbox[3];

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        actcb[0] = new Checkbox("Sell as much as possible", true, cbg2);
        p.add(actcb[0]);
        mainp.add(p);
        
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        actcb[1] = new Checkbox("Sell an amount", false, cbg2);
        p.add(actcb[1]);
        amounttf = new TextField("0", 7);
        p.add(amounttf);        
        mainp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        actcb[2] = new Checkbox("Sell until this %", false, cbg2);                
        p.add(actcb[2]);
        percenttf = new TextField("0", 2);
        p.add(percenttf);                
        mainp.add(p);    
        
        mainp.setSize(350, 240);
        
        return mainp;              
    }   
    
    public boolean evaluateDialog()
    {
        
        if ((sector1 = processInteger(s1tf.getText(),"sector 1")) == -1)
        	return false;
    	if ((sector2 = processInteger(s2tf.getText(),"sector 2")) == -1)
    		return false;
		if ((planet = processInteger(ptf.getText(),"planet")) == -1)
			return false;
		
       
        if (cb[0].getState())
        {
            group = 0;
        }
        else if (cb[1].getState())
        {
            group = 1;
        }
        else
        {
            group = 2;
        }
        
        if (actcb[0].getState())
        {
            action = ALL;
        }
        else if (actcb[1].getState())
        {
            action = AMOUNT;
            if ((amount = processInteger(amounttf.getText(),"amount")) == -1)
            	return false;	 
        }
        else
        {
            action = PERCENTAGE; 
            if ((percentage = processInteger(percenttf.getText(),"percentage")) == -1)
            	return false;
        }
		 return true;        
    }
    
    
    
}