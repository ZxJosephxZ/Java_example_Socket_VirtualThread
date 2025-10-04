import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        final int PORT_NUMBER = 12345;
        try (var scanner = new Scanner(System.in))
        {
            System.out.println("Is this a server (y/n)");
            if (scanner.nextLine().equalsIgnoreCase("y"))
            {
                new MyServer().start(PORT_NUMBER);
            }
            else
            {
                new Myclient().start(PORT_NUMBER, scanner);
            }
        }
    }
}