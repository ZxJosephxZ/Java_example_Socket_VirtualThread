package SocketWithNIO;

import java.io.IOException;
import java.net.InetSocketAddress;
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
