



package TWHelp;



public class EprobeAnalysis extends SectorAnalysis
{

    public static String getName() {return "E-Probe Analysis";}    
    public static boolean isSingular() {return true;}
	    
    protected EprobeAnalysis()
    {
        addFilter(new JournalFilter("E-PROBE EXPLORE"));
	}



}


