
package TWHelp;

import java.awt.*;


public class DatabaseUpdateScript extends TWScript
{       
    public static String getName() {return "Update Database";}	
	public String getHelpString()
    {
        return "Many of the functions of J-twat require important database information from the game. It is essential you download the ship data at least once into your save file and other CIM data as needed.";
    }
   
   	boolean p, se, sh;
	
    public DatabaseUpdateScript()
    {
		p = se = sh = false;
    }

    

	
    public void executeScript(Yytoken initialToken)
    {
		TWScript cim = generateCIMScript(p,se);
		TWScript shipScript = generateShipExamineScript();
		callScript(cim);          
      	getNextToken();
		if (sh)
		{
			callScript(shipScript);
		}	
		writeResponse("g");
		getNextToken();
		writeResponse("i");
		getNextToken();
		writeResponse("x");
		helper.handlePauses(true);
		if (getNextToken().id != Yytoken.MAIN_PROMPT)
		{	
			writeResponse("\n");	
			getNextToken();
		}
	}
	
	
	Checkbox ports, sector;
	Checkbox ships;
    Panel mainp;
	
    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
        
        mainp = new Panel(new GridLayout(3,1));
        
		ports = new Checkbox("Download port data",true);
		sector = new Checkbox("Download sector data", true);
		ships = new Checkbox("Once only initial game setup information",false);
	   	mainp.add(ports);
		mainp.add(sector);
		mainp.add(ships);
		
		mainp.setSize(300,250);
        
		
        return mainp;
    }    
    
    public boolean evaluateDialog()
    {  
     
		p = ports.getState();
		se = sector.getState();
		sh = ships.getState();
		
		return true;   
    }
	
	
    
}