package de.mud.jta;

import java.io.OutputStream;

public interface StreamListener
{
	public OutputStream getOutputStream();
	public void closeOutputStream();
}