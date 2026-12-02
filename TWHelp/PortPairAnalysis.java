package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;

public class PortPairAnalysis extends TWAnalysis implements ActionListener
{
    public static String getName() {return "Port Pairs";}    
    static public String getCategory() {return "Trade";}
    
    int hops, minamount;
     boolean fuel, organics,  equipment, twoway = true;
    Vector analysisResult;
    
    Button autoTradeButton;

    public Vector calculatePortPairs()
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();
        Enumeration e;
        Sector s, pair[];
        String key;
        Port p, p2;
        Vector v;
        Object o;
        int counter, vsize, minprod, type[];
        Hashtable portlists = new Hashtable();

        Hashtable almostResult = new Hashtable();
        Vector result = new Vector();


        e = info.getAllPorts();        

        System.out.println(fuel);
        System.out.println(organics);
        System.out.println(equipment);
        
        //put it all in a list
        while (e.hasMoreElements())
        {
            p = (Port) e.nextElement();

            if ((!twoway || p.type < 7) && 
                ((fuel && organics && p.getTransactionType(0) != p.getTransactionType(1)) ||
                (fuel && equipment && p.getTransactionType(0) != p.getTransactionType(2)) ||
                (organics && equipment && p.getTransactionType(1) != p.getTransactionType(2))))
            {                            
                type = new int[3];            
                type[0] = type[1] = type[2] = 2;
                if (fuel) type[0] = 1 - p.getTransactionType(0);
                if (organics) type[1] = 1 - p.getTransactionType(1);
                if (equipment) type[2] = 1 - p.getTransactionType(2);

                v = info.getNearestPorts(p.sector, hops, type);
                vsize = v.size();
                for (counter = 0; counter < vsize; counter++)
                {
                    p2 = ((Sector)((Object[]) v.elementAt(counter))[1]).port;

                    //make sure it meets minimum required values
                    if ((!fuel || (p.getProductAmount(0) >= minamount && p2.getProductAmount(0) >= minamount)) &&                            
                        (!organics || (p.getProductAmount(1) >= minamount && p2.getProductAmount(1) >= minamount)) &&
                        (!equipment || (p.getProductAmount(2) >= minamount && p2.getProductAmount(2) >= minamount)))
                    {

                        if (p.sector.number < p2.sector.number)
                        {
                            key = Integer.toString(p.sector.number) + "-" + Integer.toString(p2.sector.number);
                        	System.out.println("1:"+key);
						}
                        else
                        {
                            key = Integer.toString(p2.sector.number) + "-" + Integer.toString(p.sector.number);
                        	System.out.println("2:"+key);
						}

                        if ((pair = (Sector[]) almostResult.get(key)) == null)
                        {
							System.out.println("adding..." + key);
                            pair = new Sector[2];
                            pair[0] = p.sector;
                            pair[1] = p2.sector;
                            almostResult.put(key, pair);
                        }
                        else
                        {
                            System.out.println(key);
                            result.addElement(pair);
                        }
                    }

                }
            }
        }

        System.out.println("FINISHED");
        return result;
    }         

    public PortPairAnalysis()
    {
    }

    public PortPairAnalysis(int a, int h, boolean f, boolean o, boolean e)
    {
        hops = h;
        minamount = a;
        fuel = f;
        organics = o;
        equipment = e;        
    }

    TextField minamounttf, hopstf;
    Checkbox fuelcb, orgcb, equipcb;
    Panel mainp;

    public void executeAnalysis()
    {
        if (evaluateDialog())
            analysisResult = calculatePortPairs();
    }

    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
    
        mainp = new Panel();
        mainp.setLayout(new GridLayout(7,1));
    
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Amount to trade:"));
        minamounttf = new TextField("1000", 10);
        p.add(minamounttf);
        mainp.add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Hops between ports:"));
        hopstf = new TextField("1", 10);
        p.add(hopstf);
        mainp.add(p);
        
        mainp.add(new Label("Items to trade."));
        mainp.add(new Label("(Blank amount trades all available)"));
    
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        fuelcb = new Checkbox("Fuel: ");
        p.add(fuelcb);
        mainp.add(p);        

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        orgcb = new Checkbox("Organics: ");
        p.add(orgcb);
        mainp.add(p);        

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        equipcb = new Checkbox("Equipment: ");
        p.add(equipcb);
        mainp.add(p);          
   
        
        return mainp;
    }



    public boolean evaluateDialog()
    {
        System.out.println("IM EVALUATING!!!");
        if (!minamounttf.getText().equals(""))
            minamount = Integer.parseInt(minamounttf.getText());
        else 
            minamount = 1000;

        System.out.println(minamount);

        if (!hopstf.getText().equals(""))
            hops = Integer.parseInt(hopstf.getText());
        else 
            hops = 1;         

        System.out.println(equipcb.getState());
        fuel = fuelcb.getState();
        organics = orgcb.getState();
        equipment = equipcb.getState();
        
        return true;
        
    }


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
        autoTradeButton = new Button("Begin AutoTrade");
        autoTradeButton.addActionListener(this);
        buttonP.add(autoTradeButton);
        resultPanel.add(buttonP, BorderLayout.SOUTH);
        
        
        return resultPanel;
    }

    public void actionPerformed(ActionEvent e)   
    {
        TWSession.getCurrentSession().getHelper().prepareScript(new AutoTradeScript(getResult()));
    }
    
    public Vector getResult()
    {
        return analysisResult;
    }

}


