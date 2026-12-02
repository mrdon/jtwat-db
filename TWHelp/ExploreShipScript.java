package TWHelp;

import java.util.Vector;
import java.awt.*;

public class ExploreShipScript extends TWScript
{       
    boolean doPort = false;
    boolean doHaggle = false;

    public static String getName() {return "Ship Explore";}
    static public String getCategory() {return "Exploration";}    
 	public String getHelpString()
    {
        return "Cruises around the universe checking out sectors you have not visited. This is useful to gain more data for autotrading and to find enemy bases. A very very quick way to die in a game that's more than a couple days old. Use at your own risk.";
    }   

    public ExploreShipScript()
    {
	    doPort = false;
        doHaggle = false;
    }
    
    public ExploreShipScript(boolean p)
    {
	    doPort = p;
        doHaggle = true;
    }


    public void executeScript(Yytoken initialToken)
    {
        int sectorcounter = 1;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("main");
            setExitStatus(FAILURE);
            return;
        }
        
	  
	  Vector avoided = new Vector();
        while (!checkStopped())
        {
            int gotoNext = -1;
            Sector s = info.getCS();
            Vector v = s.getWarps();
            for (int counter = 0; counter < v.size() && gotoNext == -1; counter++)
            {
                Sector t = (Sector) v.elementAt(counter);
                if (!avoided.contains(t) && s.getWarps().size() == 0)
                {
                    gotoNext = t.number;
                }
            }

            if (gotoNext == -1)
            {

                while (gotoNext == -1)
                {
                    if (info.getSector(sectorcounter) == null)
                    {
                        gotoNext = sectorcounter;
                    }
                    sectorcounter++;
                }
            }

	    if (doPort && info.getCS().port != null && !info.ti.isBusted(info.getCS()))
	    {
		    callScript(generateTradeScript(doHaggle));            
	    }
            
		TWScript ms;
	    if (doPort) 
		ms = generateMoveScript(gotoNext, MoveScript.HOLO_PORT, doHaggle);
	    else
		ms = generateMoveScript(gotoNext, MoveScript.HOLO);

            if (callScript(ms).id != Yytoken.MAIN_PROMPT || ms.getExitStatus() == FAILURE)          
            {
                System.out.println("move failed");
                setExitStatus(FAILURE);
                return;
            }
            else if (ms.getExitStatus() == MoveScript.AVOIDED)
            {
                avoided.addElement(info.getSector(gotoNext));
            }
            
        }
    }

    Checkbox portCB;
    Checkbox haggleCB;
    public Component getDialog()
    {
	    Panel mainP = new Panel(new GridLayout(2,1));
	    mainP.add(portCB = new Checkbox("Trade while exploring.", true));
        
        Panel p = new Panel( new FlowLayout(FlowLayout.RIGHT));
        p.add(new Label("    "));
        p.add(haggleCB = new Checkbox("Haggle for experience.", true));
        mainP.add(p);
	
	    return mainP;
    }
	 
    public boolean evaluateDialog()
    {
    	doPort = portCB.getState();
        doHaggle = haggleCB.getState();
        
    	return true;
    }

}
