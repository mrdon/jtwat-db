package java.io;

public class SplitOutputStream extends OutputStream
{
	public OutputStream out1;
	public OutputStream out2;

	public SplitOutputStream (OutputStream o1, OutputStream o2)
	{
		out1 = o1;
		out2 = o2;
	}	

	public void close() throws IOException
	{
		out1.close();
		out2.close();
	}
	
	public void flush()  throws IOException
	{
		out1.flush();
		out2.flush();
	}
         

	public void write(byte[] b)  throws IOException
	{
		out1.write(b);
		out2.write(b);
	}

	public void write(byte[] b, int off, int len)  throws IOException
	{
		out1.write(b, off, len);
		out2.write(b, off, len);
        }

	public void write(int b)  throws IOException
	{
		out1.write(b);
	}
}