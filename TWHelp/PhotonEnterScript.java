


package TWHelp;

import java.util.Vector;
import java.awt.*;
import java.util.*;

public class PhotonEnterScript extends TWScript
{       
    public static String getName() {return "Photon and Enter Sector";}	
    static public String getCategory() {return "Offensive";}    
	public String getHelpString()
    {
        return "This script will photon a sector. It will then enter the sector and do as commanded";
    }
   	
    int sector, planetNumber, shipNum;
    boolean land, usePlanetNumber, secondShip;
	
	
    public PhotonEnterScript()
    {
     	land = usePlanetNumber = secondShip = false;
    }

   
    public void executeScript(Yytoken initialToken)
    {
		Yytoken t;
	  	if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
			client.showMessageBox("Start at command prompt.", TWClient.OK);
            setExitStatus(FAILURE);
            return;
        }
		
		Sector currSec = info.getCS();
		Vector iWarps = currSec.getWarps();
		boolean confirm = false;
		if (iWarps != null)
		{
			for (int i = 0; i < iWarps.size(); i++)
			{
				Sector s = (Sector) iWarps.elementAt(i);
				if(s.number == sector)
					confirm = true;	
			}
		}
		if (!confirm)
		{
			client.showMessageBox("Sector to fire photon too is not adjacent to the current sector", TWClient.OK);
			setExitStatus(FAILURE);
			return;
		}
		
		if (info.ti.getPhotons() == 0)
		{
			client.showMessageBox("Need Photons", TWClient.OK);
			setExitStatus(FAILURE);
			return;
		}
		
		if (info.ti.getScanners() != 2)
		{
			client.showMessageBox("Need HoloScanners", TWClient.OK);
			setExitStatus(FAILURE);
			return;
		} 
		if (secondShip)
		{
			Vector ships = info.getAllShips();
			boolean found = false;
			for (int i = 0; i < ships.size(); i++)
			{
				Ship tempShip = (Ship) ships.elementAt(i);
				if (tempShip.number == shipNum)
				{
					Sector ts = tempShip.sector;
					if (ts.number == currSec.number)
						found = true;
				}		
			}
			
			if(!found)
			{
				client.showMessageBox("You don't appear to own ship " + shipNum + " or not in current sector. Please display your ships to confirm(x from command prompt)", TWClient.OK);
				setExitStatus(FAILURE);
				return;
			}
		}
		Sector target = info.getSector(sector);
		writeResponse("sh");//scan
		t = getNextToken();
		
		if (land)//do after holoscan
		{
			int numPlanets = target.getPlanetCount();
			if (numPlanets == 0 || (!usePlanetNumber && (planetNumber > numPlanets)))
			{
				client.showMessageBox("Not enought planets in target sector for desired attack", TWClient.OK);
				setExitStatus(FAILURE);
				return;
			}
		}
		
		
		//holo scan
		//if land check if planets exist (enough for order?)
		//if use fighters. Determine number of volleys etc
		//fire and move
		
		//action stations
		helper.handlePauses(false);
		writeResponse("cpy" + sector + "\nq");//Photon launched
		if (secondShip)
		{
			writeResponse("x");
			if ((currSec.number >= 1 && currSec.number <= 10) || (currSec.number == info.getSD()))
			{
				writeResponse("\n" + shipNum + "\nq"); //transport into other ship
			}
			else
			{
				writeResponse(shipNum + "\nq"); //transport into other ship
			}
		}
		writeResponse(sector + "\n\n");
		if(target.getPlanetCount() > 5)
			writeResponse("\n");//For those over stacked sectors and 
		
		if (land)
		{
			if (usePlanetNumber) // we know planet number we can be supa quick
			{	
				writeResponse("l" + planetNumber + "\n\n\n");//extra returns to get past shielded prompt
				//should be fighters/shields/planet prompt
				//either case our work is done here..
			}	
			else									 
			{
				writeResponse("l");
				if (!getNextToken(Yytoken.LAND_PROMPT, 15))
				{
					writeResponse("\n\n"); // could be 1 planet, no scanners 
					setExitStatus(FAILURE);
					return;
				}
				writeResponse(target.getPlanetNum(planetNumber) + "\n\n\n");
				
				//get right planet and land
			}
		}
		
		helper.handlePauses(true);
		//we return without really knowing success
		//so many things could go wrong..
		//If we put in the tokens or wait for tokens any more
		//than needed it will destroy script speed.
    }   
	

	
	TextField textSector, textPlanetNumber;
	Checkbox chkLand, chkPlanetNumber, chkPlanetOrder;
	Checkbox chkSecondShip;
	TextField textShipNum;
    Panel mainp;
	
    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
        
        mainp = new Panel(new GridLayout(14,1));
        mainp.add(new Label("Photon and Move Script"));
        mainp.add(new Label("Photon Sector:"));
        textSector = new TextField("", 6);
        mainp.add(textSector);  
		
		chkLand = new Checkbox("Should we land on a planet?",true);
		mainp.add(chkLand);
		CheckboxGroup cgb = new CheckboxGroup();
		chkPlanetNumber = new Checkbox("Land on planet by number", cgb, true);
		chkPlanetOrder = new Checkbox("Land on planet by order", cgb , false);
		mainp.add(chkPlanetNumber);
		mainp.add(chkPlanetOrder);
		textPlanetNumber = new TextField("",6);
		mainp.add(new Label("Enter number for above option"));
		mainp.add(textPlanetNumber);
		
		chkSecondShip = new Checkbox("Fire photon from this ship and transport to another?", false);
		mainp.add(chkSecondShip);
		mainp.add(new Label("Enter number of ship to transport too if applicable"));
		textShipNum = new TextField("",7);
		mainp.add(textShipNum);
      
        mainp.setSize(300,250);
        
        return mainp;
    }    
    
    public boolean evaluateDialog()
    {  
    
        if ((sector = processInteger(textSector.getText(),"photon sector")) == -1)
        	return false;
		if (chkLand.getState())
		{
			land = true;
			if (chkPlanetNumber.getState())
			{
				if ((planetNumber = processInteger(textPlanetNumber.getText(),"planet number")) == -1)
					return false;
				usePlanetNumber = true;	
			}
			else 
			{
				if ((planetNumber = processInteger(textPlanetNumber.getText(),"planet order")) == -1)
					return false;
				usePlanetNumber = false;
			}
			
		
		}
		if (chkSecondShip.getState() == true)
		{
			secondShip = true;
			if ((shipNum = processInteger(textShipNum.getText(),"Transport Ship")) == -1)
				return false;
		}
		return true;   
    }
	
	
    
}