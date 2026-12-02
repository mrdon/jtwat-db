package TWHelp;

import java.util.Vector;
import java.awt.*;

public class AutoMegaJettisonScript extends TWScript
{    
    Vector sectors;      
    int tradeamount[];

    public static String getName() {return "Auto Mega-Jettison";}
    static public String getCategory() {return "Evil";}
    
	public String getHelpString()
    {
        return "This script will move to SSS ports sequentially from your analysis and run mega-jettison at the port you are currently stationed at. The options it gives are for you to fine tune how much of each product you want to buy per loop, but I suggest leaving it at the default. ";
    }

    public AutoMegaJettisonScript(Vector v, int t[])
    {
        sectors = v;
        tradeamount = t;
    }

    public AutoMegaJettisonScript(Vector v)
    {
        sectors = v;
        tradeamount = new int[3];
    }
    
    public void executeScript(Yytoken initialToken)
    {
           
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("BAD PROMPT");
            setExitStatus(FAILURE);
            return;
        }
        
        for (int counter = 0; counter < sectors.size() && !checkStopped(); counter++)
        {
            Sector s = (Sector) sectors.elementAt(counter);                    
            
            TWScript ms = generateMoveScript(s.number, MoveScript.HOLO);
            callScript(ms);
            if (ms.getExitStatus() != SUCCESS)
            {
                //try to recover
                continue;
            }
            
            if (checkStopped()) return;            
            callScript(new MegaJettisonScript(tradeamount));                        
        }            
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
       /* if (ftf.getText().equals(""))
            tradeamount[0] = 10;
        else
            tradeamount[0] = Integer.parseInt(ftf.getText());         
        
        if (otf.getText().equals(""))
            tradeamount[1] = 7;
        else
            tradeamount[1] = Integer.parseInt(otf.getText());         

       if (etf.getText().equals(""))
           tradeamount[2] = 4;
       else
           tradeamount[2] = Integer.parseInt(etf.getText());         
		*/
		if ((tradeamount[0] = processInteger(ftf.getText(),"fuel amount")) == -1)
			return false;
		if ((tradeamount[1] = processInteger(otf.getText(),"organic amount")) == -1)
			return false;
		if ((tradeamount[2] = processInteger(etf.getText(),"equipment amount")) == -1)
			return false;

	    
       return true;   
    }  
}
