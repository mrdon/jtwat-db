package TWHelp;

import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;
import java.lang.reflect.Method;

public class TWSession  
{
    public static TWSession getCurrentSession() {
        if (currentSession == null)
        {
            currentSession = new TWSession();
        }        
        
        return currentSession;                      
    }
    
    private static TWSession currentSession;
    
    
    //our main objects
    TWClient client;
    TWHelper helper;
    static TWInfo info;
    TWOptionManager options;
    TWMap map;
 
    Hashtable scripts;
    Hashtable scriptArguments;
    Hashtable analysis;
    Hashtable modules;
    Hashtable allObjects;
    Hashtable currentObjects;
    Hashtable persistantObjects;

    public Object getPersistantInfo()
    {
		Hashtable tempPersistantObjects = new Hashtable();
        Vector result = new Vector();
        
        Enumeration e = allObjects.keys();
        
        while (e.hasMoreElements())
        {
            String className = (String) e.nextElement();
            if (isSingular(className) && getCurrentObject(className) != null)
            {
                Object obj = ((TWObject) getCurrentObject(className)).getPersistantInfo();
                if (obj != null)
                    tempPersistantObjects.put(className, obj);            
            }
        }
        
        result.addElement(tempPersistantObjects);
        result.addElement(scriptArguments);
    
        return result;
    }

    
    public void setPersistantInfo(Object info)
    {
        Vector v = (Vector) info;
    
        Hashtable tempPersistantObjects = (Hashtable) v.elementAt(0);
        scriptArguments = (Hashtable) v.elementAt(1);
        
        Enumeration e = tempPersistantObjects.keys();
        
        while (e.hasMoreElements())
        {
            String className = (String) e.nextElement();
            if (className.equals("TWHelp.TraderInfo"))
            {
                getInfo().ti.setPersistantInfo(tempPersistantObjects.get(className));
            }
            else if (isSingular(className) && getCurrentObject(className) != null)
            {
				persistantObjects.put(className, tempPersistantObjects.get(className));
                ((TWObject) getCurrentObject(className)).setPersistantInfo(persistantObjects.get(className));            
            }           
        }
        
    }
    
    protected TWSession ()
    {                
        allObjects = new Hashtable();             

        //load up our core classes
        try
        {
            allObjects.put("TWHelp.TWHelper", Class.forName("TWHelp.TWHelper"));
            allObjects.put("TWHelp.TWInfo", Class.forName("TWHelp.TWInfo"));
            allObjects.put("TWHelp.TWOptionManager", Class.forName("TWHelp.TWOptionManager"));
            allObjects.put("TWHelp.TWMap", Class.forName("TWHelp.TWMap"));            
         }
         catch (Exception e)
         {
            e.printStackTrace();
            System.out.println("Core classes not found.  We're done...");
            System.exit(1);
         }
                 
        //lets get started!
        resetSession();
    }
    
    public void init ()
    {
        //get everyone set up
        helper.init();
        info.init();

        //lets go
        Thread helperThread = new Thread(helper);        
        helperThread.start();
    }
    
    public void resetSession() 
    {     
        if (helper != null)
            helper.shutdown();
           
        scriptArguments = new Hashtable();
        currentObjects = new Hashtable();
        persistantObjects = new Hashtable();        

        helper = (TWHelper) getNewObject("TWHelp.TWHelper");
        info = (TWInfo) getNewObject("TWHelp.TWInfo");
        options = (TWOptionManager) getNewObject("TWHelp.TWOptionManager");
        map = (TWMap) getNewObject("TWHelp.TWMap");
    }


    public void setClient(TWClient c) {client = c;}
    public TWClient getClient() {return client;}
    public TWHelper getHelper() {return helper;}
    static public TWInfo getInfo() {return info;}
    public void setInfo (TWInfo i) {info = i;}
    public TWOptionManager getOptionManager() { return options; }
    public TWMap getMap() { return map; }    
    
    public String addObject(String className)
    {
        String result = null;

        try
        {
            Class objClass = Class.forName(className);
            allObjects.put(className, objClass);           
            Method ma = objClass.getMethod("getName", null);
            result = (String) ma.invoke(null,null);            
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        
        return result;
    }    
    
    public String addScript(String className) { 
        String name = addObject(className);             
        if (name != null) ((TWScript) getNewScript(className)).setDefaultArguments();
        return name;
    }
    
    public String addAnalysis (String className) { return addObject(className); }
    public String addModule(String className) { return addObject(className); }

    public boolean isSingular(String className)
    {
        boolean result = false;

        try 
        {        
            Class ca = (Class) allObjects.get(className);                
            Method ma = ca.getMethod("isSingular", null);
            result = ((Boolean) ma.invoke(null,null)).booleanValue(); 
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        
        return result;
    }
    
    public TWObject getNewObject(String className)
    {
        TWObject result = null;
        boolean singular;
        try {
           Class ca = (Class) allObjects.get(className);                
           Method ma = ca.getMethod("isSingular", null);
           singular = ((Boolean) ma.invoke(null,null)).booleanValue(); 
           if (!singular || (result = getCurrentObject(className)) == null)
           {
                result = (TWObject) ca.newInstance();
                if (result != null)              
                {
                    currentObjects.put(className, result);                
               
                    if (singular)
                    {
                        Object persistant = persistantObjects.get(className);
                        if (persistant != null)
                        {
                            result.setPersistantInfo(persistant);
                        }                
                    }
                }
           }

        } catch (Exception e)
        {
           result = null;
           e.printStackTrace();
        }    
        
        return result;
    }

    public TWObject getCurrentObject (String className)
    {
        return (TWObject) currentObjects.get(className);
    }
     
        
    public TWScript getNewScript(String className)
    {
        TWScript result = null;
        result = (TWScript) getNewObject(className);
        if (result != null)              
        {
            Hashtable arg = (Hashtable) scriptArguments.get(className);
            if (arg == null)
            {
                arg = new Hashtable();
                scriptArguments.put(className, arg);
            }
            result.setAllArguments(arg);                    
        }
                
        return result;
    }
 
    public TWAnalysis getNewAnalysis (String className) { return (TWAnalysis) getNewObject(className); }
    public TWStorageModule getNewStorageModule (String className) { return (TWStorageModule) getNewObject(className); }    
    
    public TWScript getCurrentScript(String className) { return (TWScript) getCurrentObject(className); }
    public TWAnalysis getCurrentAnalysis(String className) { return (TWAnalysis) getCurrentObject(className); }
    public TWStorageModule getCurrentStorageModule(String className) { return (TWStorageModule) getCurrentObject(className); }    

    public String getScriptCategory(String className)
    {   
        String result = null;
        Class ca = (Class) allObjects.get(className);                
        if (ca != null)
        {
           try 
           {                   
               Method ma = ca.getMethod("getCategory", null);
               result = (String) ma.invoke(null,null);
           }
           catch (Exception e) {
                System.out.println("Error getting script category.");
                System.out.println(e);
            }
        }
           
        return result;
    }

}
