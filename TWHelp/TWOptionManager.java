package TWHelp;

import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;

public class TWOptionManager extends TWObject
{
    public static boolean isSingular() {return true;}
    public static String getName() {return "TWOptionManager";}
    
    public Object getPersistantInfo() 
    {
        Hashtable result = new Hashtable();
        Enumeration e = getAllOptions();
        while (e.hasMoreElements())
        {
            String k = (String) e.nextElement();
            result.put(k, getOptionValue(k));
        }
        
        return result;
    }
    
    public void setPersistantInfo(Object info)
    {
        Hashtable h = (Hashtable) info;
        Enumeration e = h.keys();
        
        while (e.hasMoreElements())
        {
            String k = (String) e.nextElement();
            setOptionValue(k, h.get(k));
        }

    }
    
    
    Hashtable options;
    public TWOptionManager()
    {
        options = new Hashtable();

        TWInfo info = TWSession.getInfo();
        
        //here's where we load in all the options
        //eventually go from a file???
        try {addOption(new TWOption("STARDOCK", "Stardock Location", "The sector number where stardock is located", TWOption.SINGLE, null, "", info, info.getClass().getField("stardock"), TWOption.INTVAL));} catch (NoSuchFieldException e) {e.printStackTrace();}
        addOption(new TWOption("STEAL_FACTOR", "Stealing Factor", "Exp. divided by this = # of holds to steal", TWOption.SINGLE, null, "30"));
        addOption(new TWOption("ROB_FACTOR", "Robbing Factor", "Exp. multiplied by this = # of credits to steal", TWOption.SINGLE, null, "7"));
        String optionList[] = {"Pay/Attack", "Always Attack"};
        addOption(new TWOption("FIGHTER_HANDLING", "Fighter Handling", "How to behave when fighters are encountered during a script.", TWOption.CHOICE, optionList, "Pay/Attack"));
        addOption(new TWOption("MAX_FIGHTERS", "Max Fighters To Engage", "The scripts will only engage a set of fighters equal or less than this one.", TWOption.SINGLE, null, "5"));
        addOption(new TWOption("MAX_DENSITY", "Max 'Safe' Density", "The scripts will only approach sectors with densities less than this one.", TWOption.SINGLE, null, "600"));        
        
        addOption(new TWOption("FRIENDLIES", "Friendly List", "The players on this list will not be attacked during offensive scripts", TWOption.LIST, null, new Vector()));

        addOption(new TWOption("REFURB","Refurb Ship Type","Type of ship the auto refurb scripts will search for when attacking",TWOption.SINGLE, null, "Merchant Freighter"));
        addOption(new TWOption("KEEPALIVE","Keep Alive Option","Send a '#' whenever timeout warnings occur",TWOption.BOOLEAN, null, new Boolean(true)));
	    addOption(new TWOption("TRADE_FACTOR", "Trading Percentage", "This percentage is used to calculate the starting haggle price.  Closer to 100% means a safer haggle.", TWOption.SINGLE, null, "0.94"));
	    try {addOption(new TWOption("TURN_MINIMUM", "Turn Checker", "Scripts will not run if turns go below this value. (Set to 0 to turn this feature off)", TWOption.SINGLE, null, "50", info, info.getClass().getField("turnlimit"), TWOption.INTVAL));} catch (NoSuchFieldException e) {e.printStackTrace();}
	setAllDefault();

    }
    
    public void addOption(TWOption o)
    {
        options.put(o.key, o);
    }
    
    public Object getOptionValue(String key)
    {
        Object result = null;
    
        TWOption t = (TWOption) options.get(key);
        if (t != null)
        {
            result =  t.getValue();
        }

        return result;
    }

    public void setOptionValue(String key, Object value)
    {
        TWOption t = (TWOption) options.get(key);
        if (t != null)
        {
            t.setValue(value);
        }        
    }

    public TWOption getOption(String key)
    {
        return (TWOption) options.get(key);
    }
    
    public void setDefaultValue(String key) 
    {
        TWOption t = (TWOption) options.get(key);
        if (t != null)
        {
            t.setValue(t.getDefaultValue());
        }        
    }
    
    public void setAllDefault()
    {
        Enumeration e = options.keys();
        while (e.hasMoreElements())
        {
            setDefaultValue((String) e.nextElement());
        }    
    }
    
    public Enumeration getAllOptions()
    {
        return options.keys();
    }
}