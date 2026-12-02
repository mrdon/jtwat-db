package TWHelp;

import java.util.Vector;
import java.awt.*;

public class AutoTradeScript extends TWScript
{       

    public static String getName() {return "Auto PPT";}
    static public String getCategory() {return "Trade";}    
	public String getHelpString()
    {
        return "This script will PPT all pairs in the analysis list. Port-Pair Trading: Trades between two ports what ever product and however much you tell it to. Make sure that the ports you pick match each other, such as BSB and BBS. Specifying a percentage will stop the trading when either port gets below that percentage in that product. You can select whether or not to haggle for the best price (more money!) and experience points. ";
    }
    int minamount, hops, amount[], percentages[];
    boolean haggle = true;
    Vector pairs;

    public AutoTradeScript(Vector pr, int a[], int p[], boolean hg)
    {
        pairs = pr;
        amount = a;
        percentages = p;
        haggle = hg;

    }


    public AutoTradeScript(Vector p)
    {
        pairs = p;
        amount = percentages = null;
    }
    
    public void executeScript(Yytoken initialToken)
    {
        Sector pair[];
        int s1, s2;
    
        if (pairs == null || amount == null || percentages == null)
            return;
        
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("BAD PROMPT");
            setExitStatus(FAILURE);
            return;
        }
              
      
        //pairs = info.calculatePortPairs(hops, minamount, (amount[0] != 0), (amount[1] != 0), (amount[2] != 0), true);
        
        for (int counter = 0; counter < pairs.size() && !checkStopped(); counter++)
        {
            pair = (Sector[]) pairs.elementAt(counter);
            callScript(new PortPairTradeScript(pair[0].number, pair[1].number, amount, percentages, haggle));
        }
    }


    TextField minamounttf, hopstf;
    Checkbox fuel, org, equip, percent, hagglecb;
    TextField afuel, aorg, aequip;
    TextField pfuel, porg, pequip;
    
    public Component getDialog()
    {       
        Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(8,1));
        
        mainp.add(new Label("Items to trade."));
        mainp.add(new Label("(Blank amount trades all available)"));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        fuel = new Checkbox("Fuel: ");
        p.add(fuel);
        p.add(new Label("Amount: "));
        afuel = new TextField("", 4);
        p.add(afuel);
        p.add(new Label("Min %: "));
        pfuel = new TextField("10", 4);        
        p.add(pfuel);
        mainp.add(p);        

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        org = new Checkbox("Organics: ");
        p.add(org);
        p.add(new Label("Amount: "));
        aorg = new TextField("", 4);
        p.add(aorg);
        p.add(new Label("Min %: "));
        porg = new TextField("10", 4);        
        p.add(porg);
        mainp.add(p);        

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        equip = new Checkbox("Equipment: ");
        p.add(equip);
        p.add(new Label("Amount: "));
        aequip = new TextField("", 4);
        p.add(aequip);
        p.add(new Label("Min %: "));
        pequip = new TextField("10", 4);        
        p.add(pequip);
        mainp.add(p);        

        percent = new Checkbox("Use percentages.");
        percent.setState(true);
        mainp.add(percent);

        hagglecb = new Checkbox("Haggle for best price and exp.");
        hagglecb.setState(true);
        mainp.add(hagglecb);
       

       
        mainp.setSize(350, 200);
        return mainp;
    }
    
               
    public boolean evaluateDialog()
    {
        amount = new int[3];
        percentages = new int[3];
                     
        if (fuel.getState())
        {
            if (afuel.getText().equals(""))
                amount[0] = -1;
            else
                amount[0] = processInteger(afuel.getText());                                
           /* if (pfuel.getText().equals(""))
                percentages[0] = 0;
            else
                percentages[0] = Integer.parseInt(pfuel.getText());                                                
	        */
			if ((percentages[0] = processInteger(pfuel.getText(),"percentage fuel",0)) == -1)
	    		return false;
		}
        else
        {
            amount[0] = 0;
            percentages[0] = -1;
        }

        if (org.getState())
        {
            if (aorg.getText().equals(""))
                amount[1] = -1;
            else
                amount[1] = processInteger(aorg.getText());                                
           /* if (porg.getText().equals(""))
                percentages[1] = 0;
            else
                percentages[1] = Integer.parseInt(porg.getText());                                
            */
			if ((percentages[1] = processInteger(porg.getText(),"percentage org",0)) == -1)
            	return false;
                
        }
        else
        {
            amount[1] = 0;
            percentages[1] = -1;
        }

        if (equip.getState())
        {
           if (aequip.getText().equals(""))
              amount[2] = -1;
           else
              amount[2] = processInteger(aequip.getText());                                
           /*if (pequip.getText().equals(""))
                 percentages[2] = 0;
           else
                 percentages[2] = Integer.parseInt(pequip.getText());                                
           */
           if ((percentages[2] = processInteger(pequip.getText(),"percentage equipment")) == -1)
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