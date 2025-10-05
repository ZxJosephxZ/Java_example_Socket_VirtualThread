package SocketWithNIO;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.Scanner;

public class NioClient {
    public void start(int portNumber, Scanner scanner)
    {
        try(var serverChannel = SocketChannel.open())
        {
            serverChannel.connect(new InetSocketAddress(portNumber));
            System.out.println("Connecting established");
            var buffer = ByteBuffer.allocate(1024);
            while (true)
            {
                var line = scanner.nextLine();
                if (line.equalsIgnoreCase("quit"))
                {
                    break;
                }
                line += System.lineSeparator();
                buffer.clear().put(line.getBytes()).flip();
                while (buffer.hasRemaining())
                {
                    serverChannel.write(buffer);
                }
                buffer.clear();
                var byteRead = serverChannel.read(buffer);
                if (byteRead > 0)
                {
                    buffer.flip();
                    var data = new String(buffer.array(), buffer.position(), byteRead);
                    System.out.print("From server: "+data);
                }
            }
        }
        catch (IOException e)
        {
            new RuntimeException(e);
        }
    }
}
