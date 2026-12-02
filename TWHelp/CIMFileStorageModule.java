package TWHelp;

import java.lang.reflect.Method;
import java.awt.*;
import java.io.*;
import java.util.*;

//This file reads in dumps of the CIM data to a file, and prints out the contets of the sector
//database in a format just like a screen dump

public class CIMFileStorageModule extends TWStorageModule
{
    public static String getName() {return "CIM Dump File (Sector)";}
    
    String fileName = "";
    
    public CIMFileStorageModule()
    {
    }

    public boolean write(boolean useOldParams)
    {
        TWInfo info = TWSession.getCurrentSession().getInfo();    
        if (!useOldParams || fileName == "")
        {
            FileDialog f = new FileDialog(TWSession.getCurrentSession().getHelper().getFrame(), "Save a Database", FileDialog.SAVE);
            f.setDirectory(TWHelp.AppPaths.dataDir().getPath());
            f.show();

            if (f.getDirectory() == null || f.getFile() == null)
                return false;

            fileName = f.getDirectory() + f.getFile();
        }

        try {        
            PrintStream out = new PrintStream(new FileOutputStream(fileName));
            
            for (int counter = 1; counter <= 20000; counter++)
            {
                Sector s = info.getSector(counter);
                if (s != null)
                {
                    Vector warps = s.getWarps();
                    if (warps.size() > 0)
                    {
                        out.print(counter + " ");
                        for (int counter2 = 0; counter2 < warps.size(); counter2++)
                        {
                            out.print(((Sector) warps.elementAt(counter2)).number + " ");
                        }
                        out.print("\n");
                    }
                }
            }

            out.print("\n");                        
            out.print("\n");

            for (int counter = 1; counter < 20000; counter++)
            {
                Sector s = TWSession.getCurrentSession().getInfo().getSector(counter);
                if (s != null)
                {
                    if (s.port != null)
                    {
                        out.print(counter + " ");
                        for (int counter2 = 0; counter2 < 3; counter2++)
                        {
                            if (s.port.getTransactionType(counter2) == Port.BUY)
                            {
                                out.print(" - ");
                            }
                            else
                            {
                                out.print("   ");
                            }
                            
                            out.print(s.port.getProductAmount(counter2) + " ");
                            out.print(s.port.getProductPercentage(counter2) + "%");
                        }

                        out.print("\n");
                    }
                }
            }


            
            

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
        try
        {
            BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(f.getDirectory() + f.getFile())));
        
            boolean ports = false;
            String line;
            int a[];
            while ((line = in.readLine()) != null)
            {
                a = Yylex.readNumber(line, 0);
                if (line.length() < 3 || a[0] == -1)
                    continue;
                
                if (!ports && line.indexOf("%") == -1)
                {
                    a = Yylex.readNumber(line, 0);
                    
                    if (info.getSector(a[1]) == null)
                    {
                        info.addSector(new Sector(a[1]));
                    }
                    Sector s = info.getSector(a[1]);
                    
                    a = Yylex.readNumber(line, a[0]);
                    while (a[0] > -1)
                    {
                        Sector t;
                        if ((t = info.getSector(a[1])) == null)
                        {
                            t = new Sector(a[1]);
                            info.addSector(t);
                        }
                        s.addWarp(t);
                        a = Yylex.readNumber(line, a[0]);                        
                    }
                    s.setVisited(true);
                }
                else
                {
                    ports = true;
                    
                    a = Yylex.readNumber(line, 0);
                    Sector s;
                    if ((s = info.getSector(a[1])) == null)
                    {
                        s = new Sector(a[1]);
                        info.addSector(s);
                    }
                    
                    Port p;
                    if ((p = s.port) == null)
                    {
                        p = new Port(s);
                        s.port = p;
                        info.addPort(p);
                    }
                    
                    int types[] = new int[3];
                    for (int counter = 0; counter < 3; counter++)
                    {
                        types[counter] = Port.SELL;
                        int counter2 = 0;
                        while (!Character.isDigit(line.charAt(a[0] + counter2)))
                        {
                            if (line.charAt(a[0] + counter2) == '-')
                            {
                                types[counter] = Port.BUY;
                                break;
                            }
                            counter2++;
                        }
            
                        a = Yylex.readNumber(line, a[0]);                        
                        p.setProductAmount(counter, a[1]);
                        a = Yylex.readNumber(line, a[0]);                                              
                        p.setProductPercentage(counter, a[1]);
                    }
                    p.setType(types);
                }
            }

            in.close();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }
        
        return true;
    }
}