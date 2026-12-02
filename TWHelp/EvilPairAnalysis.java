package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;

public class EvilPairAnalysis extends TWAnalysis implements ActionListener
{
    public static String getName() {return "Evil Pairs";}
    
    int hops, minamount;
    Vector analysisResult;
    
    Button autoTradeButton;


    public EvilPairAnalysis()
    {
    }

    public EvilPairAnalysis(int a, int h)
    {
        hops = h;
        minamount = a;
    }

    public Vector calculateEvilPairs()
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();
        Enumeration e;
        Sector s, pair[], pair2[];
        String key;
        Port p, p2;
        Vector v;
        Object o;
        int counter, vsize, minprod, type[];
        Hashtable portlists = new Hashtable();

        Hashtable almostResult = new Hashtable();
        Hashtable finalResult = new Hashtable();
        Vector result = new Vector();


        e = info.getAllPorts();  

        //put it all in a list
        while (e.hasMoreElements())
        {
            p = (Port) e.nextElement();
            
            if (info.ti.isBusted(p.sector)) continue;

            if (p.getTransactionType(2) == 0 && p.getProductAmount(2) > minamount)
            {                            
                type = new int[3];            
                type[0] = type[1] = 2;
                type[2] = 0;

                v = info.getNearestPorts(p.sector, hops, type);
                vsize = v.size();
                for (counter = 0; counter < vsize; counter++)
                {
                    p2 = ((Sector)((Object[]) v.elementAt(counter))[1]).port;

                    //make sure it meets minimum required values
                    if (!info.ti.isBusted(p2.sector) && p.getProductAmount(2) > minamount)
                    {
                        if (p.sector.number < p2.sector.number)
                        {
                            key = Integer.toString(p.sector.number) + "-" + Integer.toString(p2.sector.number);
                        }
                        else
                        {
                            key = Integer.toString(p2.sector.number) + "-" + Integer.toString(p.sector.number);
                        }
                        
                        if ((pair = (Sector[]) almostResult.get(key)) == null)
                        {
                            pair = new Sector[2];
                            pair[0] = p.sector;
                            pair[1] = p2.sector;
                            almostResult.put(key, pair);
                        }
                        else if ((pair2 = (Sector[]) finalResult.get(key)) == null)
                        {
                            finalResult.put(key, pair);
                            result.addElement(pair);
                        }
                    }

                }
            }
        }
        
        return result;
    }         



    TextField minamounttf, hopstf;

    public void executeAnalysis()
    {
        if (evaluateDialog())
            analysisResult = calculateEvilPairs();
    }

    public Component getDialog()
    {
        Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(2,1));
    
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Minimum amount of equipment:"));
        minamounttf = new TextField("1000", 10);
        p.add(minamounttf);
        mainp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Hops between ports:"));
        hopstf = new TextField("1", 10);
        p.add(hopstf);
        mainp.add(p);
    
   
        mainp.setSize(350, 150);
        return mainp;
    }



    public boolean evaluateDialog()
    {
        if (!minamounttf.getText().equals(""))
            minamount = Integer.parseInt(minamounttf.getText());
        else 
            minamount = 1000;

        if (!hopstf.getText().equals(""))
            hops = Integer.parseInt(hopstf.getText());
        else 
            hops = 1;         

       
        return true;       
    }

    Button autoSSTButton,autoSSMButton;
    
    public Component getResultDisplay()
    {
         Panel resultPanel = new Panel(new BorderLayout());
         List resultList = new List();

         for (int counter = 0; counter < analysisResult.size(); counter++)
         {
             Sector[] pair = (Sector[]) analysisResult.elementAt(counter);
             resultList.add(Integer.toString(pair[0].number) + " - " + Integer.toString(pair[1].number));
         } 
        
        resultPanel.add(resultList, BorderLayout.CENTER);
        Panel buttonP = new Panel(new FlowLayout(FlowLayout.LEFT));
        autoSSTButton = new Button("Begin AutoSST");
        autoSSTButton.addActionListener(this);
        buttonP.add(autoSSTButton);
        autoSSMButton = new Button("Begin AutoSSM");
        autoSSMButton.addActionListener(this);
        buttonP.add(autoSSMButton);

        resultPanel.add(buttonP, BorderLayout.SOUTH);
        
        
        return resultPanel;
    }
    
    public void actionPerformed(ActionEvent e)   
    {
        if (e.getSource() == autoSSTButton)
        {
	        AutoSSTScript s = new AutoSSTScript(getResult());
    	    s.setDefaultArguments();
            TWSession.getCurrentSession().getHelper().prepareScript(s);
        }
        else if (e.getSource() == autoSSMButton)
        {
	        AutoSSMScript s = new AutoSSMScript(getResult());
	        s.setDefaultArguments();	    
            TWSession.getCurrentSession().getHelper().prepareScript(s);
        }

    }
    
    public Vector getResult()
    {
        return analysisResult;
    }
}


