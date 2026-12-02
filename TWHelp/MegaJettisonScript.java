package TWHelp;

import java.util.Vector;
import java.awt.*;

public class MegaJettisonScript extends TWScript
{       
    public static String getName() {return "Mega-Jettision";}
    static public String getCategory() {return "Experience";}    
    public String getHelpString()
    {
        return "This script will run mega-jettison at the port you are currently stationed at. The options it gives are for you to fine tune how much of each product you want to buy per loop, but I suggest leaving it at the default. ";
    }

    int tradeamount[];

    public MegaJettisonScript()
    {
        tradeamount = new int[3];
    }
    
    public MegaJettisonScript(int t[])
    {
        tradeamount = t;
    }    
        
    public void executeScript(Yytoken initialToken)
    {
		
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("Start at the main prompt.");
            setExitStatus(FAILURE);
            return;
        }
        
        TWScript ps = generateTradeScript(tradeamount, true, false);
        
        Port p = info.getCS().port;
        System.out.println("here?");
        if (p == null)
        {
            System.out.println("There is no port in this sector!");
            setExitStatus(FAILURE);
            return;
        }


        do
        {
           callScript(ps);
           if (!checkStopped()) callScript(generateJettisonScript());
        } while (checkAmounts(p) && !checkStopped());
    }
    
    private boolean checkAmounts(Port p)
    {
        return !p.getVisited() || (p.getProductAmount(0) > tradeamount[0] && p.getProductAmount(1) > tradeamount[1] && p.getProductAmount(2) > tradeamount[2]);
    }
    
    TextField ftf, otf, etf;
    Panel mainp;
    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
        
        mainp = new Panel(new GridLayout(4,1));
        mainp.add(new Label("Amount to buy:"));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Fuel: "));
        ftf = new TextField("10", 3);
        p.add(ftf);    
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Organics: "));
        otf = new TextField("7", 3);
        p.add(otf);    
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Equipment: "));
        etf = new TextField("4", 3);
        p.add(etf);    
        mainp.add(p);    
        
        mainp.setSize(300,250);
        
        return mainp;
    }    
    
    public boolean evaluateDialog()
    {
	    if ((tradeamount[0] = processInteger(ftf.getText(),"fuel amount")) == -1)
			return false;
		if ((tradeamount[1] = processInteger(otf.getText(),"organic amount")) == -1)
			return false;
		if ((tradeamount[2] = processInteger(etf.getText(),"equipment amount")) == -1)
			return false;
		System.out.println("?");
			
       return true;   
    }          
}
