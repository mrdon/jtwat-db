package TWHelp;

import java.awt.*;
import javax.swing.*;


public class TWStorageModule extends TWObject
{ 

    public TWStorageModule()
    {
    }

    public boolean write()
    {
        return write(false);
    }
     
    //override this one      
    public boolean write(boolean useOldParams)
    {
        return false;
    }
    
    public boolean read()
    {
        return false;
    }
    
    FileMessageBox msgBox;
    protected void showMessage(String msg)
    {
        msgBox = new FileMessageBox(TWSession.getCurrentSession().getHelper().getFrame(), msg);
        msgBox.show();
    }
    
    protected void hideMessage()
    {
        msgBox.dispose();
    }
}

class FileMessageBox extends Window
{
    public FileMessageBox (Frame f, String msg)
    {
        super (f);
        
       setLayout(new FlowLayout(FlowLayout.CENTER));
        add(new Label(msg));             
        setBackground(Color.lightGray);
        
       
        pack();      
        centerDlg();
    }
           
    public void centerDlg()
    {
        Rectangle rect = getParent().getBounds();
        setLocation(getParent().getLocation().x + (int) (rect.getWidth() - getBounds().getWidth()) / 2, getParent().getLocation().y + (int) (rect.getHeight() - getBounds().getHeight()) / 2);    
    }                      
}
