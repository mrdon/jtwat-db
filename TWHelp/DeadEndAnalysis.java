package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Vector;
import java.util.Enumeration;

public class DeadEndAnalysis extends SectorAnalysis
{
    public static String getName() {return "Deadend Analysis";}    
    public static boolean isSingular() {return true;}
	    
    protected DeadEndAnalysis()
    {
        addFilter(new DeadEndFilter());
	}



} 

