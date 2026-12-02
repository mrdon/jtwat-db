

package TWHelp;

import java.awt.*;
import java.awt.event.*;



public class NearestFighterAnalysis extends TWAnalysis implements ActionListener
{
    public static String getName() {return "Nearest Fighter Analysis";}    

    public static boolean isSingular() {return true;}
	
    public static TWAnalysis getInstance() 
    {
        if (theInstance == null)
        {
            theInstance = new NearestFighterAnalysis();
        }
        
        return theInstance;
    }

    protected static TWAnalysis theInstance = null;    

    int chkSec;
	String allResults = "";
    protected NearestFighterAnalysis()
    {
    	chkSec = 0;
	}



    public void executeAnalysis()
    {
		
    }

	TextArea results;
	Button sector;
	TextField sectortf;
	
    public Component getResultDisplay()
    {
        Panel resultPanel = new Panel(new BorderLayout());
       
       
		
		Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Nearest fighter to which sector?: "));
        sectortf = new TextField("", 3);
        p.add(sectortf);  
		sector = new Button("Ok");
		sector.addActionListener(this);
		p.add(sector);  
        resultPanel.add(p,BorderLayout.NORTH);    
	   	results = new TextArea();
		results.appendText(allResults);
		resultPanel.add(results,BorderLayout.WEST);
        return resultPanel;
    }

    public void actionPerformed(ActionEvent e)   
    {						
			
		if (e.getSource() == sector)
		{
			if (sectortf.getText().equals(""))
	            return;
	        else
			{
				chkSec = Integer.parseInt(sectortf.getText());
				String res = TWSession.getCurrentSession().getInfo().nearestFighter(chkSec);
				allResults += res + "\n"; 
				results.appendText(res + "\n");
			}
		}
    }
	
    
}




