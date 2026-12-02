package TWHelp;

public class SectorAnalysisFilter
{
    //default matches nothing
    public boolean doFilter(Sector s) {return false;}
}

class DeadEndFilter extends SectorAnalysisFilter
{
    public boolean doFilter(Sector s)
    {
        return (s.isDeadEnd());
    }
}

class WarpCountFilter extends SectorAnalysisFilter
{
    int count;
    public WarpCountFilter(int c)
    {
        count = c;
    }
    
    public boolean doFilter(Sector s)
    {
        return (s.getWarps(true).size() == count);
    }
    
    public int getCount() {return count;}
}

class AreaFilter extends SectorAnalysisFilter
{
    String area;
    public AreaFilter(String s)
    {
        area = s;
    }
    
    public boolean doFilter(Sector s)
    {
        return area.indexOf(s.getArea()) > -1;
    }
    
    public String getArea() {return area;}
}

class PortFilter extends SectorAnalysisFilter
{
    boolean anytype = false, anyamount = false;
    int fuel, org, equip;
    int percentages[], current[], max[];

    public PortFilter()
    {                
        anytype = true;
        anyamount = true;
        fuel = org = equip = 2;       
    }
    
    public PortFilter(int f, int o, int e)
    {
        anyamount = true;
        fuel = f;
        org = o;
        equip = e;
    }

    public PortFilter(int f, int o, int e, int p[], int c[], int m[])
    {
        fuel = f;
        org = o;
        equip = e;
        percentages = p;
        current = c;
        max = m;
    }

    
    public boolean doFilter(Sector s)
    {
        boolean result = false;
        if (s.port != null)
        {
            if (anytype || ((fuel == 2 || fuel == s.port.getTransactionType(0)) &&
            (org == 2 || org == s.port.getTransactionType(1)) &&
            (equip == 2 || equip == s.port.getTransactionType(2))))
            {
                result = true;
                if (!anyamount)
                {
                    for (int counter = 0; counter < 3 && result; counter++)
                    {
                        result = s.port.getProductPercentage(counter) >= percentages[counter] &&
                                 s.port.getProductAmount(counter) >= current[counter] && 
                                 s.port.getProductMaximum(counter) >= max[counter];
                    }
                }                       
            }                   
        }
        
        return result;
    }
    
    public boolean getAnyType() {return anytype;}
    public boolean getAnyAmount() {return anyamount;}
    
    public int[] getTypes() 
    {
        int result[] = new int[3];
        result[0] = fuel;
        result[1] = org;
        result[2] = equip;
        return result;
    }    
    
    public int[] getPercentage() {return percentages;}
    public int[] getCurrent() {return current;}
    public int[] getMax() {return max;}

    
}

class FighterFilter extends SectorAnalysisFilter
{
    int numFighters;
    public FighterFilter (int f)
    {
        numFighters = f;
    }
    
    public boolean doFilter(Sector s)
    {
        return s.getNumFighters() >= numFighters;
    }
    
    public int getNumFighters() {return numFighters;}
}


class BeaconFilter extends SectorAnalysisFilter
{
    boolean anyBeacon = false;
    String beacon;
    public BeaconFilter()
    {
        anyBeacon = true;
    }
    
    public BeaconFilter(String b) 
    {
        beacon = b;
    }
    
    public boolean doFilter(Sector s)
    {
        boolean result = false;

        if (s.getBeacon() != null && ((anyBeacon &&  s.getBeacon().length() > 0) || s.getBeacon().indexOf(beacon) > -1))        
            result = true;
        
        return result;    
    }
    
    String getBeacon() {return beacon;}
    boolean getAnyBeacon() {return anyBeacon;}
}

class JournalFilter extends SectorAnalysisFilter
{
    boolean anyJournal = false;
    String journal;
    public JournalFilter()
    {
        anyJournal = true;
    }
    
    public JournalFilter(String j) 
    {
        journal = j;
    }
    
    public boolean doFilter(Sector s)
    {
        boolean result = false;
        
        if (s.getNote() != null && s.getNote().length() > 0 && (anyJournal || s.getNote().indexOf(journal) > -1))
            result = true;
        
        return result;    
    }
    
   public  boolean getAnyJournal() {return anyJournal;}
    
    String getJournal() {return journal;}
}

class HasPlanetsFilter extends SectorAnalysisFilter
{
    public boolean doFilter(Sector s)
    {
        return s.getHasPlanet();
    }
}

class InBubbleFilter extends SectorAnalysisFilter
{
    public boolean doFilter(Sector s)
    {
        return s.inBubble;
    }
}
