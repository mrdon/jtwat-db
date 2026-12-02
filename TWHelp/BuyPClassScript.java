
package TWHelp;

import java.util.Vector;
import java.awt.*;

public class BuyPClassScript extends TWScript
{       
    public static String getName() {return "Buy Fighters/Shields";}
    static public String getCategory() {return "Planet";}    
	public String getHelpString()
    {
        return "This script will purchase shields and fighters for a planet. It can purchase them from either the currect sector or via your ships T-warp. Ensure the planet has ore and the ship has range to travel to and from the port if applicable.";
    }
    int planet, thisSector, fromSector, shieldsAmount, fightersAmount;
	int loops;
    int planetTele;
	boolean useTele;
    public BuyPClassScript()
    {
        planet = -1;
    }        
    
    public void executeScript(Yytoken initialToken)
    {
         
        Yytoken t;
        int fuelAmount;
    
        if (planet == -1)
            return;           
    	boolean atSd = false;
		if (fromSector == info.getSD())
		{
			atSd = true;
		}
		boolean sameSector = false;
        thisSector = info.getCS().number;
		if(thisSector == fromSector)
			sameSector = true;
			
        TWScript pa;
        TWScript m1;
        TWScript m2;
        TWScript pclass;
        pa = TWScript.generatePlanetActionScript(planet);
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
			client.showMessageBox("Start at command prompt.", TWClient.OK);
            setExitStatus(FAILURE);
            return;
        }
        		
		if (!sameSector)
		{
			if (shieldsAmount == 0 || fightersAmount == 0)
			{
				((PlanetActionScript)pa).getMaxProduct(0);
				if (shieldsAmount == 0)
				{
					((PlanetActionScript)pa).setFighters(-fightersAmount);
				}
				else
				{
					((PlanetActionScript)pa).setShields(-shieldsAmount);
				}
			}
			else
			{
				((PlanetActionScript)pa).getMaxProduct(0);
				((PlanetActionScript)pa).setFighters(-fightersAmount);
				((PlanetActionScript)pa).setShields(-shieldsAmount);
			}
        }                    
        else
		{
			if (shieldsAmount == 0 || fightersAmount == 0)
			{
				if (shieldsAmount == 0)
				{
					 ((PlanetActionScript)pa).setFighters(-fightersAmount);
				}
				else
				{
					((PlanetActionScript)pa).setShields(-shieldsAmount);
				}
			}
			else
			{
				((PlanetActionScript)pa).setFighters(-fightersAmount);
				((PlanetActionScript)pa).setShields(-shieldsAmount);
			}
		}
		
        
		if(useTele)
			m1 = TWScript.generatePlanetTeleportScript(planetTele, fromSector);
		else
			m1 = TWScript.generateMoveScript(fromSector, MoveScript.TWARP);
        
		m2 = TWScript.generateMoveScript(info.getCS().number, MoveScript.TWARP); 
    	pclass = TWScript.generatePClassPortScript(0,fightersAmount,shieldsAmount * 10,atSd);
	
		if (!sameSector)
		{
			TWScript pa2 = TWScript.generatePlanetActionScript(planet);
			((PlanetActionScript)pa2).getMaxProduct(0);
			
		    if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa2.getExitStatus() != SUCCESS)
		    {
		        setExitStatus(FAILURE);
		        return;
		    }
			if(checkStopped())
				return;            
		}
		int count = 0;
		
        while (!checkStopped() && count < loops)
        {             
			count++;     
			if (!sameSector)
			{
	            if (callScript(m1).id != Yytoken.MAIN_PROMPT || m1.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
				if(checkStopped())
				return; 
			}
            if (checkStopped() || callScript(pclass).id != Yytoken.MAIN_PROMPT || pclass.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }                                     
   
   			if (!sameSector)
			{
	            if (checkStopped() || callScript(m2).id != Yytoken.MAIN_PROMPT || m2.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
				if(checkStopped())
				return; 
			}
			if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
            {
				System.out.println("fail here?");
                setExitStatus(FAILURE);
                return;
            }  
			
			if(checkStopped())
				return;           
        }
    }

    TextField planettf, shieldtf, fromtf, loopstf, fighterstf;
    TextField teletf;
    Checkbox telech;
    public Component getDialog()
    {
        Panel mainp = new Panel(new GridLayout(7,1));
                
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Planet to Put Fighters/Shields :"));
        planettf = new TextField("", 4);
        p.add(planettf);
        mainp.add(p);
        
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("How many planet shields per loop"));     
        shieldtf = new TextField("",8);
		p.add(shieldtf);
		mainp.add(p);
		
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("How many planet fighters per loop"));     
        fighterstf = new TextField("",8);
		p.add(fighterstf);
		mainp.add(p);
		
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("How many loads should I buy?"));     
        loopstf = new TextField("",4);
		p.add(loopstf);
		mainp.add(p);
		
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Which sector should I buy from?"));
		p.add(new Label("Can be same sector"));
        fromtf = new TextField("",6);
		p.add(fromtf);
        mainp.add(p);
 
 		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		telech = new Checkbox("Should I used planet teleporter?",false);
		p.add(telech);
		mainp.add(p);
	
		p = new Panel(new FlowLayout(FlowLayout.LEFT));	
		p.add(new Label("Enter planet to teleport off if different from above"));
		teletf = new TextField("",6);
		p.add(teletf);
		mainp.add(p);
 		
        mainp.setSize(300, 400);
        
        return mainp;
    }
    
    public boolean evaluateDialog()
    {
  		if ((planet = processInteger(planettf.getText(),"planet")) == -1)
        	return false;
    	if ((shieldsAmount = processInteger(shieldtf.getText(),"shields",0)) == -1)
    		return false;
    	if ((fromSector = processInteger(fromtf.getText(),"from sector")) == -1)
   			return false;
		if ((loops = processInteger(loopstf.getText(),"loops")) == -1)
			return false;
		if ((fightersAmount = processInteger(fighterstf.getText(),"fighters amount",0)) == -1)
			return false;		
		if (telech.getState())
		{
			useTele = true;
			if ((planetTele = processInteger(teletf.getText(),"teleport planet",0)) == -1)
				return false;     
			if(planetTele == 0)
				planetTele = planet;	
		}
		else
		{
			useTele = false;
		}
        return true;
    }


            
}
