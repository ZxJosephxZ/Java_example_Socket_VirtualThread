import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.util.concurrent.Executors;


public class MyServer {
    public void start(final int portNumber)
    {
        try(var serverSocket = new ServerSocket(portNumber))
        {
            try(var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                while (true) {
                    var client = serverSocket.accept();
                    executor.submit(() -> {
                        System.out.println("waiting clients");
                        var clientIp = client.getInetAddress().getHostAddress();
                        var clientPort = client.getPort();
                        try (var clientInput = new BufferedReader(new InputStreamReader(client.getInputStream()));
                             var outPut = new PrintWriter(client.getOutputStream(), true)) {
                            for (String inputLine; (inputLine = clientInput.readLine()) != null; ) {
                                System.out.println("http://" + clientIp + ":" + clientPort + "/" + inputLine);
                                System.out.println(String.format("http://%s:%d/%s", clientIp, clientPort, inputLine));
                                outPut.println(new StringBuilder(inputLine).reverse());
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException("Error de IO:", e);
        }
    }
}
