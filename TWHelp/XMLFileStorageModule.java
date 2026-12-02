package TWHelp;

import java.lang.reflect.Method;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import JSX.*;

//Vector of analysis and scripts...x = classname, x+1 = persistant object
//TraderInfo's persistant object 
//TWInfo's persistant object


public class XMLFileStorageModule extends TWStorageModule
{
    public static String getName() {return "Local File (Game & Sector)";}
    String thefile = "";

    public void setFileName(String s) {thefile = s;}
    public String getFileName() {return thefile;}

    public XMLFileStorageModule()
    {
    }
    
    public boolean write(boolean useOldParams)
    {
        if (!useOldParams || thefile.equals(""))
        {
            FileDialog f = new FileDialog(TWSession.getCurrentSession().getHelper().getFrame(), "Save a Database", FileDialog.SAVE);
            f.setDirectory(TWHelp.AppPaths.dataDir().getPath());
            f.show();

            if (f.getDirectory() == null || f.getFile() == null)
                return false;
        
            thefile = f.getDirectory() + f.getFile();
        }

        showMessage("Saving...");
        try {
            ObjOut oout = new ObjOut(new DeflaterOutputStream(new FileOutputStream(thefile)));
            oout.writeObject(TWSession.getCurrentSession().getInfo());
            oout.writeObject(TWSession.getCurrentSession().getPersistantInfo());
            oout.flush();
            oout.close();            
        }
        catch (Exception e)
        {   
            e.printStackTrace();
            return false;
        }        
        hideMessage();
        
        return true;
    }
    
    public boolean read()
    {
        FileDialog f = new FileDialog(TWSession.getCurrentSession().getHelper().getFrame(), "Open a Database", FileDialog.LOAD);
        f.setDirectory(TWHelp.AppPaths.dataDir().getPath());
        f.show();

        if (f.getDirectory() == null || f.getFile() == null)
            return false;

        thefile = f.getDirectory() + f.getFile();

        showMessage("Loading...");
        try {
            ObjIn oin = new ObjIn(new InflaterInputStream(new FileInputStream(thefile)));
            TWSession.getCurrentSession().setInfo((TWInfo) oin.readObject());
            TWSession.getCurrentSession().setPersistantInfo(oin.readObject());
            oin.close();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }
        hideMessage();
        
        return true;
    }
}