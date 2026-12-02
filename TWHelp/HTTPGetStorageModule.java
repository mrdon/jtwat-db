package TWHelp;

import java.lang.reflect.Method;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.*;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;


public class HTTPGetStorageModule extends TWStorageModule
{
    public static String getName()
    {return "Remote Web Server Storage (Game Only)";
    }

    static String lastString;
    String addressString = "";
    String nameString = "";
    String gameString = "";

    public HTTPGetStorageModule()
    {
    }

    public boolean write(boolean useOldParams)
    {    
        boolean dlgresult = useOldParams;
        if (!useOldParams || addressString.equals(""))
        {
            HTTPStorageDialog dlg = new HTTPStorageDialog(TWSession.getCurrentSession().getClient().getFrame(), "Save to Web Address");
            dlg.show();
    
            addressString = dlg.getAddress();
            nameString = dlg.getUsername();
            gameString = dlg.getGame();
            dlgresult = dlg.getResult();
        }
    
        if (dlgresult)
        {
            try
            {
                URL url =new URL(addressString + "write.cgi");
    
                ByteArrayOutputStream bos= new ByteArrayOutputStream();
                ObjectOutputStream oout = new ObjectOutputStream(bos);
                oout.writeObject(TWSession.getCurrentSession().getPersistantInfo());
                oout.flush();
                oout.close();

                URLConnection urlconn =url.openConnection();
                urlconn.setRequestProperty("METHOD ","POST ");
                // urlconn.setContentType("application/x-www-form-urlencoded ");
                urlconn.setDoOutput(true);

                OutputStream os = urlconn.getOutputStream();
                PrintStream ps = new PrintStream(os);
                ps.print("name=" + nameString + gameString);
                ps.print("&data=");


                byte[] b = bos.toByteArray();
                ps.print(encode(preEncode(b)));
                ps.close();
    
                InputStream response =urlconn.getInputStream();
                response.close();

            }
            catch (Exception e)
            {   
                e.printStackTrace();
                return false;
            }        
            
            return true;
        }
        return false;
    }

    public boolean read()
    {
        HTTPStorageDialog dlg = new HTTPStorageDialog(TWSession.getCurrentSession().getClient().getFrame(), "Load from Web Address");
        dlg.show();

        if (dlg.getResult())
        {

        try
        {
            String result = "";
            URL u = new URL(dlg.getAddress() + "read.cgi?name=" + dlg.getUsername() + dlg.getGame());
            System.out.println(u.toString());         

			//TO DO--What if its bigger than 500K???
			int count = 0;
			InputStream in = u.openStream();
			byte tempbuf[] = new byte[500000];
			byte realbuf[];
			byte buf[] = new byte[1];
			try 
			{
				while (in.read(buf) > 0)
				{
					tempbuf[count] = buf[0];
					count++;
				}
			}
			catch (EOFException e) 
			{

			}
			finally
			{
				System.out.println(count);			
				realbuf = new byte[count];
				System.arraycopy(tempbuf, 0, realbuf, 0, count);
				realbuf = preDecode(realbuf);
			}
		
		

						
           ObjectInputStream oin = new ObjectInputStream(new ByteArrayInputStream(realbuf));           
           Object obj = oin.readObject();
           TWSession.getCurrentSession().setPersistantInfo(obj);
           oin.close(); 
           return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return false;
        }

        }
        return false;
    }


    static BitSet dontNeedEncoding;
    static final int caseDiff = ('a' - 'A');

    /* The list of characters that are not encoded have been determined by
    referencing O'Reilly's "HTML: The Definitive Guide" (page 164). */

    static
    {
        dontNeedEncoding = new BitSet(256);
        int i;
        for (i = 'a'; i <= 'z'; i++)
        {
            dontNeedEncoding.set(i);
        }
        for (i = 'A'; i <= 'Z'; i++)
        {
            dontNeedEncoding.set(i);
        }
        for (i = '0'; i <= '9'; i++)
        {
            dontNeedEncoding.set(i);
        }
        dontNeedEncoding.set(' '); /* encoding a space to a + is done in the encode() method */
        dontNeedEncoding.set('-');
        dontNeedEncoding.set('_');
        dontNeedEncoding.set('.');
        dontNeedEncoding.set('*');
    }

    /**
    * Translates a string into <code>x-www-form-urlencoded</code> format.
    *
    * @param   s   <code>String</code> to be translated.
    * @return  the translated <code>String</code>.
    */
    public static String encode(byte[] s)
    {
        int maxBytesPerChar = 10;
        StringBuffer out = new StringBuffer(s.length);
        ByteArrayOutputStream buf = new ByteArrayOutputStream(maxBytesPerChar);
        OutputStreamWriter writer = new OutputStreamWriter(buf);

        for (int i = 0; i < s.length; i++)
        {
            int c = (int)s[i];		
            if (c < 0) c = 256 - c;
            if (dontNeedEncoding.get(c))
            {
                if (c == ' ')
                {
                    c = '+';
                }
                out.append((char)c);
            }
            else
            {
                // convert to external encoding before hex conversion
                out.append('%');
                char ch = Character.forDigit((s[i] >> 4) & 0xF, 16);

                if (Character.isLetter(ch))
                {
                    ch -= caseDiff;
                }
                out.append(ch);
                ch = Character.forDigit(s[i] & 0xF, 16);
                if (Character.isLetter(ch))
                {
                    ch -= caseDiff;
                }
                out.append(ch);
            }

        }

        return out.toString();
    }
	
	
	//believe it or not, but we need the following functions to take care of the case
	//that NT does not like the byte 26...if anyone can tell me how to get around this
	//in a more elegent manner, I'd be delighted.  This works, and it isnt' that much more overhead
	//so I'm going with it. 
	private byte[] preEncode(byte[] in) 
	{
		byte result[] = new byte[in.length * 2]; // worst case n*2
		int lcounter = 0;
		
		for (int counter = 0; counter < in.length; counter++)
		{
			if (in[counter] == 25)
			{
				result[lcounter] = 25;
				lcounter++;
				result[lcounter] = 0;
				lcounter++;
			}
			else if (in[counter] == 26)
			{
				result[lcounter] = 25;
				lcounter++;
				result[lcounter] = 1;
				lcounter++;			
			}
			else
			{
				result[lcounter] = in[counter];
				lcounter++;
			}
		}
		
		byte realresult[] = new byte[lcounter];
		System.arraycopy(result, 0, realresult,0, lcounter);
		
		return realresult;
	
	}
	
	private byte[] preDecode(byte in[])
	{
		byte result[] = new byte[in.length];
		
		int lcounter = 0;
		for (int counter =  0; counter < in.length; counter++)
		{
			if (in[counter] == 25)
			{
				counter++;
				if (in[counter] == 0)
				{
					result[lcounter] = 25;
					lcounter++;
				}
				else if (in[counter] == 1)
				{
					result[lcounter] = 26;
					lcounter++;
				}
			}
			else
			{
				result[lcounter] = in[counter];
				lcounter++;
			}
		}

		byte realresult[] = new byte[lcounter];
		System.arraycopy(result, 0, realresult,0, lcounter);
		
		return realresult;	
	}
	
}


class HTTPStorageDialog extends Dialog implements ActionListener
{
    TextField address, game, username;
    Button ok, cancel;
    
    boolean result;
    public HTTPStorageDialog (Frame f, String t)
    {
        super (f,t,true);
        
        setLayout(new GridLayout(3,1));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Address"));
        address = new TextField("http://j-twat.sourceforge.net/cgi-bin/", 40);
        p.add(address);
        add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Username"));
        username = new TextField(TWSession.getCurrentSession().getInfo().ti.name, 12);
        //username.setEnabled(false);
        p.add(username);
        p.add(new Label("Game"));
        game = new TextField("", 6);
        p.add(game);
        add(p);
        
        p = new Panel(new FlowLayout(FlowLayout.CENTER));        
        ok = new Button("Ok");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        add(p);
        
        setSize(350, 200);
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            result = true;
        }
        else 
        {
            result = false;
        }
        dispose();
    }
    
    public boolean getResult() { return result; }
    public String getAddress() { return address.getText(); }
    public String getUsername() { return username.getText(); }
    public String getGame() { return game.getText(); }

}

