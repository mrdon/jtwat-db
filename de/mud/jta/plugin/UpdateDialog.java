package de.mud.jta.plugin;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.zip.*;
import java.util.jar.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UpdateDialog extends JDialog implements ActionListener
{

    static final String MANIFEST = JarFile.MANIFEST_NAME;
    static final String MANIFEST_DIR = "META-INF/";
    static final String REMOTE_URL = "jar:http://j-twat.sourceforge.net/jtwat2.jar!/";
    static final String LOCAL_FILE = "jtwat2.jar";
    static final String TEMP_FILE = "jtwat3.jar";
    static final String REMOTE_NONJAR_URL = "jar:http://j-twat.sourceforge.net/nonjar.jar!/";
    static final String VERSION_URL = "http://j-twat.sourceforge.net/version";
    static final String LOCAL_VERSION = "version";
    static final String CHANGES_URL = "http://j-twat.sourceforge.net/changes";    

    
    JTextArea changes;
    JButton yes, no;
    boolean result = false;
    float version;
    float currentVersion;

    public static void main (String args[])
    {
        
	Frame f = new Frame();
	f.show();

	UpdateDialog d = new UpdateDialog(f);
	d.show();
	
 
        System.exit(0);
    }

             
    public UpdateDialog(Frame f)
    {
        super(f);
        setTitle("Update Available");

	result = checkVersion();

        getContentPane().setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        getContentPane().add(new JLabel("Changes since version " + version + ":"));
        getContentPane().add(new JScrollPane((changes = new JTextArea(10,30))));
        getContentPane().add(new JLabel("Do you wish to upgrade to version " + currentVersion + "?"));

        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.add((yes = new JButton("Yes")));
        yes.addActionListener(this);
        p.add((no = new JButton("No")));
        no.addActionListener(this);
        getContentPane().add(p);
        setModal(true);
        
        getChanges();
        pack();

    }

    public boolean getResult() {return result;}
	
    public void show()
    {
       if (result)
       {
          super.show();
       }

    } 


    void getChanges() 
    {
        try
        {
            StringBuffer changeBuffer = new StringBuffer();
                    
            URL changeURL = new URL(CHANGES_URL);
            BufferedInputStream in = new BufferedInputStream(changeURL.openConnection().getInputStream());
            
            byte[] b = new byte[512];
            int len;
            while ((len = in.read(b, 0, b.length)) != -1)
            {               
                changeBuffer.append(new String(b, 0, len));
            }        
            
            StringTokenizer tokenizer = new StringTokenizer(changeBuffer.toString(), "~", false);
            StringBuffer result = new StringBuffer();
            
            while (tokenizer.hasMoreTokens())
            {
                float v = Float.parseFloat(tokenizer.nextToken());
                String change = tokenizer.nextToken();
                if (v > version)
                {
                    result.append(v);
                    result.append(":\n");
                    result.append(change);
                    result.append("\n------------------------------------------------------------------\n");
                }

            }

            
            changes.setText(result.toString());
            
        } catch (Exception e)
        {
            System.out.println("ERROR ACCESSING CHANGE LOG");
        }
                
        
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == yes)
        {
		getFiles();
        }
        
        dispose();
    }
    
    boolean checkVersion()
    {
        version = (float) 0.0;
        currentVersion = (float) 0.0;
        
        DataInputStream din;
        try 
        {
            din = new DataInputStream(new FileInputStream(LOCAL_VERSION));
            version = Float.parseFloat(din.readLine());
            din.close();
        }
        catch (Exception e)
        {
            System.out.println("Error opening version file!!!");
            e.printStackTrace();
        }   

        try
        {                    
            URL versionCheck = new URL(VERSION_URL);
            din = new DataInputStream(versionCheck.openStream());
            currentVersion = Float.parseFloat(din.readLine());
            din.close();
        }
        catch (Exception e)
        {
            System.out.println("Error Connecting to Version Control!!!");
            e.printStackTrace();
        }   
        
        return (version < currentVersion);
    }
    
    void getFiles() 
    {
        StatusDialog dlg = new StatusDialog(this);
        dlg.setText("Connecting...");
        dlg.show();
	
	URL url, nonJarUrl;
       	JarURLConnection jarConnection, jarNonJarConnection;
	JarFile remoteFile, remoteNonJarFile, localFile;

        //open the jar file that mirrors our program jar file
	try
	{
	        url = new URL(REMOTE_URL);
        	jarConnection = (JarURLConnection)url.openConnection();
	        remoteFile = jarConnection.getJarFile();       
        	
	        //this jar file contains all the files that aren't in the jar we can update
        	nonJarUrl = new URL(REMOTE_NONJAR_URL);
	        jarNonJarConnection = (JarURLConnection) nonJarUrl.openConnection();
        	remoteNonJarFile = jarNonJarConnection.getJarFile();

	        localFile = new JarFile(LOCAL_FILE);        
	}
	catch (IOException e)
	{
		System.out.println("Error connecting!");
		System.out.println(e);
		e.printStackTrace();
		return;
	}
	

        dlg.setText("Connecting...connected.");

        /*************FIRST DO THE JAR FILE*****************/

	try
	{		
	        JarOutputStream out = new JarOutputStream(new FileOutputStream(TEMP_FILE));		
        	Enumeration enumer = remoteFile.entries();
	        ZipEntry e;
        	while (enumer.hasMoreElements())
	        {
        	    e = (ZipEntry) enumer.nextElement();
	
	            if (e.getSize() == -1)
        	        continue;
	
	            ZipEntry localEntry = localFile.getEntry(e.getName());
        	    BufferedInputStream in;
	
	            if (localEntry == null || localEntry.getTime() < e.getTime())
        	    {
                	URL url2 = new URL(REMOTE_URL + e.getName());
	                JarURLConnection jarConnection2 = (JarURLConnection)url2.openConnection();                        
        	        in = new BufferedInputStream(jarConnection2.getInputStream());    
                	dlg.setText("Downloading " + e.getName());
	            }
        	    else
	            {	
        	        in = new BufferedInputStream(localFile.getInputStream(localEntry));
	            }    

	            ZipEntry temp = new ZipEntry(e.getName());
	            temp.setTime(e.getTime());
        	    temp.setSize(e.getSize());
        	    out.putNextEntry(temp);

	            readAndWrite(in, out, dlg, e.getSize());
                        
        	    in.close();
	        }
	       	out.close();    
	        localFile.close();
	
        	//now move temp to local
	        File oldf = new File(LOCAL_FILE);
        	File newf = new File(TEMP_FILE);      
	        oldf.delete();
        	newf.renameTo(oldf);     
	
        	/***************************NOW DO ALL THE REST OF THE FILES**************/
	        enumer = remoteNonJarFile.entries();
        	while (enumer.hasMoreElements())
	        {	
        	    e = (ZipEntry) enumer.nextElement();

	            if (e.getSize() == -1)
        	        continue;

	            File localF = new File(e.getName());
        	    if (!localF.exists() || localF.lastModified() < e.getTime())
	            {
        	        //see if the directory we want to write to exists and if not make it
                	if (localF.getParent() != null) 
	                {
        	    		File d = new File(localF.getParent());
            			if (!d.exists() && !d.mkdirs() || !d.isDirectory()) 
	                        System.out.println("COULD NOT MAKE DIRECTORY");
   	                }

	                FileOutputStream outf = new FileOutputStream(localF);
        	        URL url2 = new URL(REMOTE_NONJAR_URL + e.getName());
                	JarURLConnection jarConnection2 = (JarURLConnection) url2.openConnection();                        
	                BufferedInputStream in = new BufferedInputStream(jarConnection2.getInputStream());    
        	        dlg.setText("Downloading " + e.getName());
                	ZipEntry temp = new ZipEntry(e.getName());
	                temp.setTime(e.getTime());
        	        temp.setSize(e.getSize());
    
    	        	readAndWrite(in, outf, dlg, e.getSize());
        	                    
	                in.close();
                
        	    }
	        }

System.out.println("writing version");
		PrintStream versionOut = new PrintStream(new FileOutputStream(LOCAL_VERSION));
		versionOut.println(Float.toString(currentVersion));
		versionOut.close();
	} catch (IOException e)
	{
		System.out.println("Error downloading files!!!");
		System.out.println(e);
	}
		
	        dlg.dispose();  
    }
    
    static void readAndWrite(InputStream in, OutputStream out, StatusDialog dlg, long size) throws IOException 
    {
            byte[] b = new byte[512];
            int len;
            long bytesRead = 0;
            long total = size;
            dlg.setProgress(0);            
            while ((len = in.read(b, 0, b.length)) != -1)
            {               
                bytesRead += len;
                dlg.setProgress((int) (bytesRead / total));
                out.write(b, 0, len);                
            }        
    }

}

class StatusDialog extends JDialog
{
    JLabel statusText;
    JProgressBar progressBar;
    public StatusDialog (Dialog d)
    {
        super(d);

        setTitle("Update Status");
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add((statusText = new JLabel("")), BorderLayout.NORTH);
        getContentPane().add((progressBar = new JProgressBar()), BorderLayout.CENTER);

        progressBar.setMinimum(0);
        progressBar.setMaximum(100);
        progressBar.setValue(0);

        setModal(false);

        setSize(250, 75);
    }

    public void setText(String text)
    {
        statusText.setText(text);
    }

    public void setProgress(int p)
    {
        progressBar.setValue(p);
    }
}




