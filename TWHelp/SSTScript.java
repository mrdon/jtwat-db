package TWHelp;

import java.util.Vector;
import java.awt.*;

public class SSTScript extends TWScript 
{
    public static String getName() {return "SST";}    
    static public String getCategory() {return "Evil";}    
	public String getHelpString()
    {
    	return "Sell Steal Transport. Sells the product in the holds of yours ship, steals it back then moves onto the next ship." +
		"\nEnter the numbers and passwords of the ships you wish to use.  Make sure you start in the first ship before pressing execute.";  
    }
    Vector ships;
    Vector passwords;

    public SSTScript(Vector s, Vector p)
    {
        ships = s;
        passwords = p;
    }
    
    public SSTScript()
    {
        ships = new Vector();
        passwords = new Vector();
    }

    public void setDefaultArguments()
    {
	setArgument("ship1", "");
	setArgument("password1", "");
	setArgument("ship2", "");
	setArgument("password2", "");
    }
	  
    public void executeScript(Yytoken initialToken)
    {
        if (ships.size() < 2 || initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

	int steal_div = getIntOption("STEAL_FACTOR");                
        int a[] = {0, 0, -1};
        TWScript tradeScript = generateTradeScript(a);
        TWScript stealScript = generateStealScript(2, info.ti.getExperience() / steal_div + 1);
        TWScript transportScript;


        
        while (!checkStopped() && ships.size() > 1)
        {
            for (int counter = 0; counter < ships.size() && !checkStopped(); counter++)
            {
                boolean success = false;
                
                if (info.getCS().port != null)
                {
                    if (callScript(tradeScript).id != Yytoken.MAIN_PROMPT)                  
                    {
                        setExitStatus(FAILURE);
                        return;
                    }
                    
                    if (checkStopped()) return;
                    
                    if (tradeScript.getExitStatus() == SUCCESS)            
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
                }

                if (!success && ships.size() == 2)
                    return;

                stealScript = generateStealScript(2, info.ti.getExperience() / steal_div + 1);
                
                
                if (counter >= ships.size() - 1)
                {
                    transportScript = generateTransportScript(((Integer) ships.elementAt(0)).intValue(), (String) passwords.elementAt(0));                    
                }
                else
                {
                    transportScript = generateTransportScript(((Integer) ships.elementAt(counter + 1)).intValue(), (String) passwords.elementAt(counter + 1));                    
                }
                
                if (checkStopped()) return;                        
                
                if (callScript(transportScript).id != Yytoken.MAIN_PROMPT || transportScript.getExitStatus() != SUCCESS)                  
                {
                    setExitStatus(FAILURE);
                    return;
                }
                
                if (!success)
                {
                    ships.removeElementAt(counter);
                    passwords.removeElementAt(counter);
                }                            
            }
        }
    }

    TextField s1, p1, s2, p2, sttf;    

    public Component getDialog()
    {
        Panel mainp = new Panel(new GridLayout(2,1));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Ship #1: "));
        s1 = new TextField((String) getArgument("ship1"), 4);
        p.add(s1);
        p.add(new Label("Password: "));
        p1 = new TextField((String) getArgument("password1"), 12);
        p.add(p1);
        mainp.add(p);    
        
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Ship #2: "));
        s2 = new TextField((String) getArgument("ship2"), 4);
        p.add(s2);
        p.add(new Label("Password: "));
        p2 = new TextField((String) getArgument("password2"), 12);
        p.add(p2);
        mainp.add(p);    

        return mainp;
    }
    
    public boolean evaluateDialog()
    {
		int tempint;
		
        if (( tempint = processInteger(s1.getText(),"ship 1")) == -1)
        	return false;
		ships.addElement(new Integer(tempint));
		
        if (p1.getText() != null && !p1.getText().equals(""))
        {
            passwords.addElement(p1.getText());
        }
        else
        {
            passwords.addElement(new String(""));
        }
		
        
        if (( tempint = processInteger(s2.getText(),"ship 2")) == -1)
        	return false;
		ships.addElement(new Integer(tempint));	
		
        if (p2.getText() != null && !p2.getText().equals(""))
        {
            passwords.addElement(p2.getText());
        }
        else
        {
            passwords.addElement(new String(""));
        }
       
	setArgument("ship1", s1.getText());
	setArgument("password1", p1.getText());
	setArgument("ship2", s2.getText());
	setArgument("password2", p2.getText());

        return true;                  
    }
    
}
    