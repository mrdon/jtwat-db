package de.mud.jta.plugin;


import java.awt.*;
import java.awt.event.*;
import TWHelp.*;
import java.util.Enumeration;


class ScriptDialog extends Dialog implements ActionListener
{
    Button ok, cancel, help;
    boolean go = false;
    String helpString; 
    HelpDialog helpd;

    ScriptDialog(Frame f, Component c, String h)
    {
        super(f, "Run Script", true);
        helpString = h;
                
        setLayout(new BorderLayout());
        add(c, BorderLayout.CENTER);

        Panel p = new Panel(new FlowLayout());
        ok = new Button("Ok");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        help = new Button("Help");
        help.addActionListener(this);
        p.add(help);
        add(p, BorderLayout.SOUTH);
        pack();     
        TW.centerDlg(this);     
        
//        Dimension d = c.getSize();
//        setSize((int) d.width, (int) d.height + 50);

    }
        
    public void actionPerformed(ActionEvent evt) 
    {
        if (evt.getSource() == ok)
        {
            go = true;
            dispose();                             
        }
        else if (evt.getSource() == cancel)
        {
            dispose();
        }
        else if (evt.getSource() == help)
        {
            if (helpd == null)
                helpd = new HelpDialog(this, helpString);
        
            helpd.show();
        }


    }
        
    public boolean doDialog()
    {
        super.show();

        return go;        
    }        
} 

class HelpDialog extends Dialog implements ActionListener
{
    Button ok;
    public HelpDialog(Dialog d, String h)
    {
        super(d, "Help", false);
        setLayout(new BorderLayout());
        
        add(new TextArea(wrapString(h,40), 10,40), BorderLayout.CENTER);
        Panel p = new Panel(new FlowLayout());
        ok = new Button("Ok");
        ok.addActionListener(this);
        p.add(ok);
        add(p, BorderLayout.SOUTH);        
        pack();
        TW.centerDlg(this);
    }
    
    public void actionPerformed(ActionEvent e)
    {
        dispose();
    }
    
    //how could they NOT put word wrap in???? 
    public String wrapString(String todo, int cutoff)
    {
        StringBuffer s = new StringBuffer(todo);
        int counter = cutoff;
        while (counter < s.length())
        {   
            int tcount = counter;
            while (s.charAt(counter) != ' ' && s.charAt(counter) != '\n')
            {
                counter--;
            }
            
            if (s.charAt(counter) == '\n')
                counter = tcount;

            counter++;          
            s.insert(counter, '\n');

            counter += cutoff + 1;
        }

        return s.toString();
    }
    
}