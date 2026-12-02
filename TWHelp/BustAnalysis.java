package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Date;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;

public class BustAnalysis extends TWAnalysis implements ActionListener
{

    public static boolean isSingular() {return true;}
    
    public static String getName() {return "Bust Analysis";}
    
    Vector busts;
    Vector dates;
    
    BustAnalysis()
    {
    }

    public void executeAnalysis()
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();
        busts = new Vector();
        dates = new Vector();
        Enumeration keys = info.ti.busts.keys();
        while (keys.hasMoreElements())
        {
            Object o = keys.nextElement();
            busts.addElement(o);
            dates.addElement(info.ti.busts.get(o));
        }
        
    }

    TextField bustdata;
    Button addb, removeb,removeallb,sendb,memob, requestb;
    List resultList;

    public Component getResultDisplay()
    {
         Panel resultPanel = new Panel(new BorderLayout());
         resultList = new List();
            
         for (int counter = 0; counter < busts.size(); counter++)
         {
             resultList.add(((Integer) busts.elementAt(counter)).toString() + 
                            " " + (Date) dates.elementAt(counter));
         }
        
        resultPanel.add(resultList, BorderLayout.CENTER);       
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        addb = new Button("Add..");
        addb.addActionListener(this);
        p.add(addb);
        removeb = new Button("Remove");
        removeb.addActionListener(this);
        p.add(removeb);
        p.add(removeallb = new Button("Remove All"));
        removeallb.addActionListener(this);
//        bustdata = new TextField(info.ti.exportBusts(), 20);
//        p.add(bustdata);
//        bdb = new Button("Update Busts");        
//        bdb.addActionListener(this);
//        p.add(bdb);
        
        sendb = new Button("Share (Radio)");
        sendb.addActionListener(this);
        p.add(sendb);

        memob = new Button("Share (Corp)");
        memob.addActionListener(this);
        p.add(memob);

        requestb = new Button("Request Busts");
        requestb.addActionListener(this);
        p.add(requestb);       

        resultPanel.add(p, BorderLayout.SOUTH);
        
        
        return resultPanel;
    }

    public void actionPerformed(ActionEvent e)   
    {
        if (e.getSource() == addb)
        {
            AddBustDialog dlg = new AddBustDialog();
            dlg.show();
            if (dlg.getResult() != -1)
            {
                TWSession.getCurrentSession().getInfo().ti.addBust(dlg.getResult());
                Integer i = new Integer(dlg.getResult());
                busts.addElement(i);
                dates.addElement(TWSession.getCurrentSession().getInfo().ti.busts.get(i));
                resultList.add(((Integer) busts.elementAt(busts.size() - 1)).toString() + 
                               " " + (Date) dates.elementAt(dates.size() - 1));                
            }
        }
        else if (e.getSource() == removeb)
        {
            int i = resultList.getSelectedIndex();
            resultList.remove(i);
            TWSession.getCurrentSession().getInfo().ti.clearBust(((Integer) busts.elementAt(i)).intValue());
            busts.removeElementAt(i);
            dates.removeElementAt(i);
        }
        else if (e.getSource() == removeallb)
        {
            if (TWSession.getCurrentSession().getClient().showMessageBox("Delete all busts?", TWClient.YES + TWClient.NO) == TWClient.YES)
            {
                resultList.removeAll();
                busts.clear();
                dates.clear();
                TWSession.getCurrentSession().getInfo().ti.clearAllBusts();
            }
        }
        else if (e.getSource() == sendb)
        {
           TWSession.getCurrentSession().getInfo().ti.shareBusts();
        }
        else if (e.getSource() == memob)
        {
           TWSession.getCurrentSession().getInfo().ti.shareBustsMemo();         
        }
        else if (e.getSource() == requestb)
        {
           TWSession.getCurrentSession().getInfo().ti.requestBusts();
        }
    }
}

class AddBustDialog extends Dialog implements ActionListener
{
    int resultVal = -1;
    TextField stf;
    Button ok, cancel;
    
    AddBustDialog()
    {
        super(TWSession.getCurrentSession().getHelper().getFrame(), "Add Bust", true);
        
        setLayout(new GridLayout(2,1));
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector: "));
        stf = new TextField("", 5);
        p.add(stf);
        add(p);
        
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        ok = new Button("Add");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        add(p);
        
        pack();
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            resultVal = Integer.parseInt(stf.getText());
        }
        
        dispose();
     }
     
     public int getResult() { return resultVal; }


}
