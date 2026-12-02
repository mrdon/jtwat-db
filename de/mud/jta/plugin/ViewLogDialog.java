package de.mud.jta.plugin;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.*;

public class ViewLogDialog extends Dialog implements ActionListener
{

    TextArea log;
    Button close, refresh;
    
    public ViewLogDialog(Frame f)
    {
        super (f, "Debug Log", false);
        
        setLayout(new BorderLayout());
        
        log = new TextArea("", 25,80);
        add(log, BorderLayout.CENTER);
        
        Panel p = new Panel(new FlowLayout(FlowLayout.CENTER));
        p.add((close = new Button("Close")));
        close.addActionListener(this);
        p.add((refresh = new Button("Refresh")));
        refresh.addActionListener(this);        
        add(p, BorderLayout.SOUTH);
        
        pack();
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == close)
        {
            dispose();
        }
        else if (e.getSource() == refresh)
        {
            log.setText(getLog());
        }        
    }
        
    public void show()
    {
        log.setText(getLog());
        super.show();
    }


    static public String getLog()
    {
        String result = null;
        StringBuffer resultBuffer = new StringBuffer();
        
        try
        {
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(TWHelp.AppPaths.file("jtwat.log"))));
        
            String line;
            while ((line = reader.readLine()) != null)
            {
                resultBuffer.append(line);
                resultBuffer.append("\n");
            }
            reader.close();                        
            
            result = resultBuffer.toString();               

        } catch (Exception e)
        {
            System.out.println(e);
        }
        
        return result;
    }

}


