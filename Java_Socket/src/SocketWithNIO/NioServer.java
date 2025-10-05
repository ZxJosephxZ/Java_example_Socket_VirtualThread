package SocketWithNIO;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.HashMap;
import java.util.HashSet;

public class NioServer {
    public void start(int portNumber)
    {
        var clients = new HashSet<SocketChannel>();
        try(var serverSocketChannel = ServerSocketChannel.open();
            var selector = Selector.open())
        {
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.bind(new InetSocketAddress(portNumber));
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
            var buffer = ByteBuffer.allocate(1024);
            while(true)
            {
                if(selector.select() == 0)
                {
                    continue;
                }
                for (var key : selector.selectedKeys())
                {
                    if (key.isAcceptable())
                    {
                        if (key.channel() instanceof ServerSocketChannel channel)
                        {
                            var client = channel.accept();
                            var socket = client.socket();
                            var clientInfo = socket.getInetAddress().getHostAddress() + ":/" + socket.getPort();
                            System.out.println("Connected:" + clientInfo);
                            client.configureBlocking(false);
                            client.register(selector, SelectionKey.OP_READ);
                            clients.add(client);
                        }
                    }
                    else if (key.isReadable())
                    {
                        if (key.channel() instanceof SocketChannel client)
                        {
                            var bytesReader = client.read(buffer);
                            if (bytesReader == -1)
                            {
                                var socket = client.socket();
                                var clientInfo = socket.getInetAddress().getHostAddress() + ":/" + socket.getPort();
                                System.out.println("Disconnected: " +clientInfo);
                                client.close();
                                clients.remove(client);
                            }
                            buffer.flip();
                            var data = new String(buffer.array(), buffer.position(), bytesReader);
                            System.out.print(data);
                            while (buffer.hasRemaining())
                            {
                                client.write(buffer);
                            }
                            buffer.clear();
                        }
                        else
                        {
                            throw new RuntimeException("Unknow channel");
                        }
                    }
                }
                selector.selectedKeys().clear();
            }
        }
        catch (IOException e)
        {
            new RuntimeException(e);
        }
        finally {
            try{
                for (var client : clients) {
                    client.close();
                }
            }catch (IOException e)
            {
                new RuntimeException(e);
            }
        }
    }
}
