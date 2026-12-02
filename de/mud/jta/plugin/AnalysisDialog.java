package de.mud.jta.plugin;


import java.awt.*;
import java.awt.event.*;
import TWHelp.*;
import java.util.Enumeration;
import java.util.Hashtable;
import java.lang.reflect.Method;

class AnalysisDialog extends Dialog implements ActionListener, ItemListener
{
    Component result;
    Panel analysisButtons;
    Button newAnalysis, refresh;
    Frame parent;
    Choice aList;
    List dummyList;
    Hashtable analysisClasses;
    
    public AnalysisDialog(Frame f)
    {
        super(f, "Analysis");
        parent = f;
        analysisClasses = new Hashtable();

        setLayout(new BorderLayout());
        analysisButtons = new Panel(new FlowLayout(FlowLayout.LEFT));

        aList  = new Choice();       

        aList.addItemListener(this);
        analysisButtons.add(aList);
        
        newAnalysis = new Button("New Analysis...");        
        newAnalysis.addActionListener(this);
        analysisButtons.add(newAnalysis);
        
        refresh = new Button("Refresh");
        refresh.addActionListener(this);
        analysisButtons.add(refresh);
        
        add(analysisButtons, BorderLayout.NORTH);

        result = dummyList = new List();
        dummyList.addItem("No results yet.  Run new analysis");        
        add(result, BorderLayout.CENTER);      

        setSize(500,200);
        
        addWindowListener(new WindowAdapter() {
              public void windowClosing(WindowEvent evt) {
                hide();
              }

        });       
    }
     
    public void actionPerformed(ActionEvent evt)
    {
        if (evt.getSource() == newAnalysis)
        {    
                String className = (String) analysisClasses.get(aList.getSelectedItem());
                TWAnalysis a = TWSession.getCurrentSession().getNewAnalysis(className);

                Component c = a.getDialog();
                ScriptDialog d = null;
                if (c != null)
                    d = new ScriptDialog(parent, c, a.getHelpString());
                if (c == null || d.doDialog())  
                {
                    a.executeAnalysis();
                    hide(); show();                      
                }
        }
        else if (evt.getSource() == refresh)
        {
            String className = (String) analysisClasses.get(aList.getSelectedItem());
            TWAnalysis a = TWSession.getCurrentSession().getCurrentAnalysis(className);
            if (a != null)
            {
                a.executeAnalysis();
            }
            
            hide(); show();                        
        }
    }
    
    public void itemStateChanged(ItemEvent e)
    {
        hide(); show();                
    }    

    boolean firstTime = true;
    public void show()
    {
        if (firstTime)
        {
            firstTime = false;
            TW.centerDlg(this);
        }   
    
        String className = (String) analysisClasses.get(aList.getSelectedItem());
        TWAnalysis a = TWSession.getCurrentSession().getCurrentAnalysis(className);


        if (a == null && TWSession.getCurrentSession().isSingular(className))
        {
            a = TWSession.getCurrentSession().getNewAnalysis(className);        
            a.executeAnalysis();            
        }

        remove(result);

        if (a != null)
        {
            result = a.getResultDisplay();
        }
        else
        {
            result = dummyList;
        }

        newAnalysis.setEnabled(!TWSession.getCurrentSession().isSingular(className));      
        add(result, BorderLayout.CENTER); 
        pack();           
                         
        super.show();
    }    

    public void addAnalysis(String className)
    {
        String name = TWSession.getCurrentSession().addAnalysis(className);
        if (name != null)
        {
            aList.add(name);
            analysisClasses.put(name, className);
        }
    }
	 
    public void reset()
    {
       remove(result);    
       result = dummyList = new List();       
       add(result, BorderLayout.CENTER);              
       hide();
    } 
     
}    
