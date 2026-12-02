package de.mud.jta.plugin;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.*;

class SubmitBugDialog extends Dialog implements ActionListener
{
    String email;
    String summary;
    String description;  
    TextField emailtf;
    TextField summarytf;
    TextArea descriptionta;
    Button ok, cancel;

    public SubmitBugDialog(Frame f)
    {
        super(f, "Submit a Bug", true);

            Panel p = new Panel(new BorderLayout());
        Panel p1 = new Panel(new FlowLayout());
        p1.add(new Label("E-mail Address: "));
        p1.add((emailtf = new TextField("", 30)));
        p.add(p1, BorderLayout.NORTH);
        p1 = new Panel(new FlowLayout());
        p1.add(new Label("Summary: "));
        p1.add((summarytf = new TextField("", 30)));
        p.add(p1, BorderLayout.SOUTH);        
        add(p, BorderLayout.NORTH);

            p = new Panel(new BorderLayout());
        p.add(new Label("Bug Description:"), BorderLayout.NORTH);
        p.add((descriptionta = new TextArea("", 10, 30)), BorderLayout.CENTER);
        p.add(new Label("Note: Your error log will automatically be submitted for you."), BorderLayout.SOUTH);
        add(p, BorderLayout.CENTER);

            p = new Panel(new FlowLayout(FlowLayout.CENTER));
        p.add((ok = new Button("Ok")));
        ok.addActionListener(this);
        p.add((cancel = new Button("Cancel")));
        cancel.addActionListener(this);
        add(p, BorderLayout.SOUTH);

        pack();    
    }


    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            try
            {
                description = "From " + emailtf.getText() + ":\n\n" +  descriptionta.getText();
                description += "\n\n\n-------------------------------------------------\n";
                description += "-----------------BEGIN ERROR LOG---------------\n";
                description += "-------------------------------------------------\n";
                description += ViewLogDialog.getLog();
                
                //THIS IS A TERRIBLE WAY TO DO THIS.  I DON"T KNOW WHY THE REGULAR POST WAY ISN'T WORKING
                //HOWEVER, IT SEEMS THAT IT ALL WORKS, SO SCREW IT FOR NOW
                //ALSO, NEED TO FIGURE OUT HOW TO ATTACH FILES

                System.out.println("Sending Bug report");
                String urlstring = "http://www.sourceforge.net/tracker/index.php?";
                urlstring += "group_id=20229&atid=120229&func=postadd";
                urlstring += "&summary=" + URLEncoder.encode(summarytf.getText()) + "&details=" + URLEncoder.encode(description);            
                //urlstring += "&user_email=" + URLEncoder.encode(emailtf.getText());            THIS DOESN"T SEEM TO WORK EITHER
                //            urlstring += "&add_file=1";
                //            urlstring += "&input_file=" + URLEncoder.encode("HELLO WORLD!!!! YOU ARE MY FRIEND AND I LOVE YOU A LOT AND I LIKE EGGS AND IS THIS LONG ENOUGH???????");
                URL url =new URL(urlstring);

                    HttpURLConnection urlconn = (HttpURLConnection) url.openConnection();
                urlconn.setRequestMethod("POST");
                //urlconn.setRequestProperty("ENCTYPE","multipart/form-data");
                urlconn.setDoOutput(true);
                OutputStream os = urlconn.getOutputStream();
                PrintStream ps = new PrintStream(os);
                //            ps.print("category_id=100");
                //            ps.print("&artifact_group_id=100");
                //            ps.print("group_id=20229&atid=120229&func=postadd");
                //            ps.print("&summary=" + URLEncoder.encode(summarytf.getText()));
                //            ps.print("&details=" + URLEncoder.encode(descriptionta.getText()));

                //            ps.print("");
                //name="add_file" VALUE="1" 
                //<input type="file" name="input_file" size="30">
                //name="file_description"

                ps.close();

                    BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                    urlconn.getInputStream()));
                String inputLine;

                while ((inputLine = in.readLine()) != null)
                    System.out.println(inputLine);

            } catch (Exception ex)
            {System.out.println(ex);
            }
        }

        dispose();
    }




}
