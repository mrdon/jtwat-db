


package TWHelp;

import java.util.Vector;
import java.awt.*;

public class BustPlanets extends TWScript
{       
    public static String getName() {return "Bust Planets";}
    static public String getCategory() {return "Experience";}    
    
    int howMany;
    int howManyCycle;
	String planetName = "";
	boolean pause;
	
    public BustPlanets()
    {
        howMany = 2;
		howManyCycle = 1;
		planetName = "Hammer was here";
    }

   

    public void executeScript(Yytoken initialToken)
    {


        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            client.showMessageBox("Start at the command prompt.", TWClient.OK);

            setExitStatus(FAILURE);
            return;
        }


        Sector startSector = info.getCS();
		if (!(startSector.equals(info.getSector(info.getSD()))))
		{								 
			client.showMessageBox("Start at stardock.", TWClient.OK);

            setExitStatus(FAILURE);
            return;
		}
		
		Yytoken t;
		helper.handlePauses(true);
        int act[] = {2,3};
		int amt[] = {howManyCycle,howManyCycle};
		for (int i = 0; i< howMany; i++)// Landing on SD loops
		{
		
			TWScript ms = generateHardwareBuyScript(act, amt);
	        if (callScript(ms).id != Yytoken.MAIN_PROMPT )
	        {
	            setExitStatus(FAILURE);
	            return;
	        }
         
			if (checkStopped()) return;
			helper.handlePauses(false);
			for (int y = 0; y < howManyCycle; y++)// bust planet loop
			{
				
		        writeResponse("uy" + planetName + "\n");
				if (info.ti.getOnCorp())
				{
					writeResponse("c");
				}

				
				getNextToken();
				if (checkStopped()) return;
				writeResponse("L");
				t = getNextToken();
			        if (t.id == Yytoken.LAND_PROMPT)
			        {
					System.out.println(startSector.getPlanetNum(1));
					Integer tint = new Integer(startSector.getPlanetNum(1));
					writeResponse(tint.toString() + "\n");
					getNextToken();
				}

				writeResponse("zdy");
				if(pause)
					writeResponse("\n");
			
				getNextToken();
				if (checkStopped()) return;
				
			}
			helper.handlePauses(true);
			if (checkStopped()) return;
		}
        helper.handlePauses(true);
             
    }   

	TextField num, comment, numCyc;
	Checkbox pauseChk;
    Panel mainp;
    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
        
        mainp = new Panel(new GridLayout(8,1));
        mainp.add(new Label("Planet busting script"));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Amount of Cycles?: "));
        num = new TextField("10", 3);
        p.add(num);    
        mainp.add(p);    

		p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Amount to bust/Cycle? [Total = cycles * bust/Cycle]: "));
        numCyc = new TextField("1", 3);
        p.add(numCyc);    
        mainp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Planet name? "));
        comment = new TextField("Don't be a TWAT, Get J-TWAT!", 20);
        p.add(comment);    
        mainp.add(p);    
    	
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Is there a [PAUSE] after a planet is destroyed?"));
		mainp.add(p);
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		
		p.add(new Label("New versions of TWGS do not have the [PAUSE]"));
		mainp.add(p);
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		
		pauseChk = new Checkbox("Leave unchecked if unsure",false);
		p.add(pauseChk);
		mainp.add(p);
        
        mainp.setSize(300,250);
        
        return mainp;
    }    
    
    public boolean evaluateDialog()
    {
            
        if ((howMany = processInteger(num.getText(),"how many planets")) == -1)
        	return false;
    
        if (comment.getText().equals(""))
            planetName = "Don't be a TWAT. Get J-TWAT!";
        else
            planetName = comment.getText();         
	pause = pauseChk.getState();

       if ((howManyCycle = processInteger(numCyc.getText(),"cycles",1)) == -1)
       		return false;
       return true;   
    }
    
}