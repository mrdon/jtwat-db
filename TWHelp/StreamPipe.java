package TWHelp;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;

/**
 * An in-memory pipe: bytes written to {@link #out} are read from {@link #in}.
 *
 * Replaces java.io.PipedInputStream/PipedOutputStream, which tie the pipe to
 * the threads using it: once the thread that last wrote dies (as the socket
 * reader does on every reconnect), the reader gets "Write end dead" and the
 * helper stops working. Any thread may write to this pipe, and the reader
 * blocks without polling.
 */
public final class StreamPipe
{
    private static final int CAPACITY = 1 << 20;

    private final byte[] buf = new byte[CAPACITY];
    private int head, count;
    private boolean writerClosed, readerClosed;

    public final InputStream in = new InputStream()
    {
        @Override
        public int read() throws IOException
        {
            byte[] one = new byte[1];
            return read(one, 0, 1) == -1 ? -1 : one[0] & 0xff;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException
        {
            if (len == 0)
                return 0;
            synchronized (StreamPipe.this)
            {
                while (count == 0)
                {
                    if (writerClosed || readerClosed)
                        return -1;
                    waitForChange();
                }
                int n = Math.min(len, count);
                for (int i = 0; i < n; i++)
                    b[off + i] = buf[(head + i) % CAPACITY];
                head = (head + n) % CAPACITY;
                count -= n;
                StreamPipe.this.notifyAll();
                return n;
            }
        }

        @Override
        public int available()
        {
            synchronized (StreamPipe.this)
            {
                return count;
            }
        }

        @Override
        public void close()
        {
            synchronized (StreamPipe.this)
            {
                readerClosed = true;
                StreamPipe.this.notifyAll();
            }
        }
    };

    public final OutputStream out = new OutputStream()
    {
        @Override
        public void write(int b) throws IOException
        {
            write(new byte[] {(byte) b}, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException
        {
            synchronized (StreamPipe.this)
            {
                while (len > 0)
                {
                    if (readerClosed || writerClosed)
                        throw new IOException("Pipe closed");
                    if (count == CAPACITY)
                    {
                        waitForChange();
                        continue;
                    }
                    int n = Math.min(len, CAPACITY - count);
                    for (int i = 0; i < n; i++)
                        buf[(head + count + i) % CAPACITY] = b[off + i];
                    count += n;
                    off += n;
                    len -= n;
                    StreamPipe.this.notifyAll();
                }
            }
        }

        @Override
        public void close()
        {
            synchronized (StreamPipe.this)
            {
                writerClosed = true;
                StreamPipe.this.notifyAll();
            }
        }
    };

    private void waitForChange() throws InterruptedIOException
    {
        try
        {
            wait();
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while waiting on pipe");
        }
    }
}
