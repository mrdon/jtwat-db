package TWHelp;

import java.awt.*;
import java.util.Hashtable;

public class SimpleMoveScript extends TWScript
{       
    public static String getName() {return "Move";}     
    public static String getCategory() {return "Exploration";} 
	
    int sector1;



    TextField sector1tf;

    public SimpleMoveScript()
    {
    }
    
    public String getHelpString() 
    {
             return "Safety moves to specified sector.";
    }
    

    public void executeScript(Yytoken initialToken)
    {
        callScript(generateMoveScript(sector1, MoveScript.HOLO));
    }


    public Component getDialog()
    {
        Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(1,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector:"));
        
        
        sector1tf = new TextField(Integer.toString(info.getCS().number), 10);
        p.add(sector1tf);
        mainp.add(p);


        return mainp;
    }

    public boolean evaluateDialog()
    {    
    
        if ((sector1 = processInteger(sector1tf.getText(),"sector 1")) == -1)
        	return false;
		            
                
        return true;
    }


}    
    

     
  