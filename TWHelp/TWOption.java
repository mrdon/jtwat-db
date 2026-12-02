package TWHelp;

import java.lang.reflect.Field;

public class TWOption
{
    public static int SINGLE = 0;
    public static int BOOLEAN = 1;
    public static int CHOICE = 2;
    public static int LIST = 3;
    
    public static int INTVAL = 0;

    String key;
    String name;
    String description;
    int type;
    String[] choices;
    Object value;
    Object defaultValue;
    Object owner;
    Field field;   
    int valType;
    
    
    
    public TWOption (String k, String n, String d, int t, String c[], Object dv)    
    {
        this(k, n, d, t, c, dv,null, null, -1);
    }
    
    public TWOption (String k, String n, String d, int t, String c[], Object dv, Object own, Field f, int t2)
    {
        key = k;
        name = n;
        description = d;
        type = t;
        choices = c;
        defaultValue = dv;
        
        if (type == BOOLEAN && (choices == null || choices.length < 2))
        {
            choices = new String[2];
            choices[0] = "True";
            choices[1] = "False";
        }
        else if (type == CHOICE && (choices == null || choices.length < 1))
        {
            choices = new String[1];
            choices[0] = "Choice 1";
        }
        

        owner = own;
        field = f;
        valType = t2;
    }
    
    public TWOption(TWOption o)
    {
        this(o.getKey(), o.getName(), o.getDescription(), o.getType(), o.getChoices(), o.getDefaultValue(), o.owner, o.field, o.valType);
        if (o.value instanceof java.util.Vector)
        {
            value = ((java.util.Vector) o.value).clone();
        }
        else if (o.value instanceof String)
        {
            value = new String(((String) o.value));
        }
	else if (o.value instanceof Boolean)
	{	
	   value = new Boolean(((Boolean) o.value).booleanValue());
	}
    }
    
    public String getKey() {return key;}
    public String getName() {return name;}
    public String getDescription() {return description;}
    public int getType() {return type;}
    public String[] getChoices() {return choices;}
    public Object getDefaultValue() {return defaultValue;}
    public Object getValue() 
    {   
        if (field != null && owner != null)
        {
            try 
            {                          
                if (valType == INTVAL)
                {    

                   value = Integer.toString(field.getInt(owner));
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
         }    
    
        return value;
    }
    
    
    public void setValue(Object v) 
    {
        value = v;
        //expand this as needed
        if (field != null && owner != null)
        {
            try 
            {          
                if (valType == INTVAL && ((String) v).length() > 0)
                {    
                    field.setInt(owner, Integer.parseInt((String) v));
                }
            }
            catch (Exception e)
            {
                    e.printStackTrace();
            }
        }    
    }
    
}
