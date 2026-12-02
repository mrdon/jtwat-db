package TWHelp;

import java.lang.reflect.Method;
import java.awt.*;
import java.io.*;
import java.util.*;

//Vector of analysis and scripts...x = classname, x+1 = persistant object
//TraderInfo's persistant object 
//TWInfo's persistant object


public class JTWATFileStorageModule extends TWStorageModule
{
    public static String getName() {return "Pre 1.5 J-TWAT Files (Game & Sector)";}
    String thefile = "";

    public void setFileName(String s) {thefile = s;}
    public String getFileName() {return thefile;}

    public JTWATFileStorageModule()
    {
    }
    
    public boolean write(boolean useOldParams)
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();
        if (!useOldParams || thefile.equals(""))
        {
            FileDialog f = new FileDialog(TWSession.getCurrentSession().getHelper().getFrame(), "Save a Database", FileDialog.SAVE);
            f.setDirectory(TWHelp.AppPaths.dataDir().getPath());
            f.show();

            if (f.getDirectory() == null || f.getFile() == null)
                return false;
        
            thefile = f.getDirectory() + f.getFile();
        }

        try {
            ObjectOutputStream oout = new ObjectOutputStream(new FileOutputStream(thefile));
            oout.writeObject(TWSession.getCurrentSession().getPersistantInfo());
            oout.flush();
            oout.close();
        }
        catch (Exception e)
        {   
            e.printStackTrace();
            return false;
        }        
        
        return true;
    }
    
    public boolean read()
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();    
        FileDialog f = new FileDialog(TWSession.getCurrentSession().getHelper().getFrame(), "Open a Database", FileDialog.LOAD);
        f.setDirectory(TWHelp.AppPaths.dataDir().getPath());
        f.show();

        if (f.getDirectory() == null || f.getFile() == null)
            return false;

        thefile = f.getDirectory() + f.getFile();

        try {
            ObjectInputStream oin = new ObjectInputStream(new FileInputStream(thefile));
            
            Object obj = oin.readObject();
            TWSession.getCurrentSession().setPersistantInfo(obj);
            oin.close();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}