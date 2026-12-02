package TWHelp;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;

public class SSSAnalysis extends SectorAnalysis
{
    public static String getName() {return "SSS Analysis";}    
    public static boolean isSingular() {return true;}
	    
    protected SSSAnalysis()
    {
        addFilter(new PortFilter(Port.SELL, Port.SELL, Port.SELL));
	}
}


//public class SSSAnalysis extends SectorAnalysis implements ActionListener
//{    
//    public static String getName() {return "SSS Ports";}    
//
//    Vector analysisResult;      
//    int minamount[];
//
//    public SSSAnalysis()
//    {
//        minamount = new int[3];
//    }
//
//    public SSSAnalysis(int m[])
//    {
//        minamount = m;
//    }
//
//    
//    public Vector calculateSSS()
//    {
//        int counter;
//        Sector s;
//        Port p;
//   
//        Vector v = new Vector();
//        
//        Enumeration e = info.getAllPorts();
//                      
//        while (e.hasMoreElements())
//        {
//            p = (Port) e.nextElement();
//            if (p.type == 7)
//            {
//               if (p.getProductAmount(0) > minamount[0] && p.getProductAmount(1) > minamount[1] && p.getProductAmount(2) > minamount[2])
//               {
//                    v.addElement(p.sector);
//               }                    
//            }
//        }    
//        
//        return v;    
//    }
//
//    public void executeAnalysis()
//    {
//        if (evaluateDialog())
//            analysisResult = calculateSSS();
//    }
//
//    Button autoMJButton;
//    
//    public Component getResultDisplay()
//    {
//         Panel resultPanel = new Panel(new BorderLayout());
//         List resultList = new List();
//
//         for (int counter = 0; counter < analysisResult.size(); counter++)
//         {
//             Sector s = (Sector) analysisResult.elementAt(counter);
//             resultList.add(Integer.toString(s.number));
//         } 
//        
//        resultPanel.add(resultList, BorderLayout.CENTER);
//        Panel buttonP = new Panel(new FlowLayout(FlowLayout.LEFT));
//        autoMJButton = new Button("Begin AutoMegaJettison");
//        autoMJButton.addActionListener(this);
//        buttonP.add(autoMJButton);
//        resultPanel.add(buttonP, BorderLayout.SOUTH);        
//        
//        return resultPanel;
//    }
//    
//    public void actionPerformed(ActionEvent e)   
//    {
//        helper.prepareScript(new AutoMegaJettisonScript(getResult()));
//    }
//    
//    public Vector getResult()
//    {
//        return analysisResult;
//    }
//
//    TextField ftf, otf, etf;
//    Panel mainp;
//    public Component getDialog()
//    {
//        if (mainp != null)
//            return mainp;
//        
//        mainp = new Panel(new GridLayout(4,1));
//        mainp.add(new Label("Minimum amount of product at port:"));
//        
//        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
//        p.add(new Label("Fuel: "));
//        ftf = new TextField("500", 3);
//        p.add(ftf);    
//        mainp.add(p);    
//
//        p = new Panel(new FlowLayout(FlowLayout.LEFT));
//        p.add(new Label("Organics: "));
//        otf = new TextField("350", 3);
//        p.add(otf);    
//        mainp.add(p);    
//
//        p = new Panel(new FlowLayout(FlowLayout.LEFT));
//        p.add(new Label("Equipment: "));
//        etf = new TextField("200", 3);
//        p.add(etf);    
//        mainp.add(p);    
//        
//        mainp.setSize(300,225);
//        
//        return mainp;
//    }    
//    
//    public boolean evaluateDialog()
//    {
//        if (ftf.getText().equals(""))
//            minamount[0] = 500;
//        else
//            minamount[0] = Integer.parseInt(ftf.getText());         
//        
//        if (otf.getText().equals(""))
//            minamount[1] = 350;
//        else
//            minamount[1] = Integer.parseInt(otf.getText());         
//
//       if (etf.getText().equals(""))
//           minamount[2] = 200;
//       else
//           minamount[2] = Integer.parseInt(etf.getText());         
//        
//       return true;   
//    }  
//
//
//}
//
