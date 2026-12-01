
import java.io.RandomAccessFile;
import java.util.Scanner;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("Enter command, file name, and key/value:");

        String line = input.nextLine();
        String[] parts = line.trim().split("\\s+");

        if (parts.length < 2) {
            System.out.println("Invalid command");
            input.close();
            return;
        }

        String command = parts[0];
        String fileName = parts[1];

        try {

            if (command.equals("search")) {

                if (parts.length != 3) {
                    System.out.println("Usage: search filename key");
                    return;
                }

                long key = Long.parseLong(parts[2]);

                try (RandomAccessFile file =
                         new RandomAccessFile(fileName, "r")) {
                    System.out.println("Searching for key: " + key);
                }

            } else if (command.equals("insert")) {

                if (parts.length != 4) {
                    System.out.println(
                        "Usage: insert filename key value"
                    );
                    return;
                }

                long key = Long.parseLong(parts[2]);
                long value = Long.parseLong(parts[3]);

                try (RandomAccessFile file =
                         new RandomAccessFile(fileName, "rw")) {
                    System.out.println("Inserting key: " + key + ", value: " + value);
                }

            } else {
                System.out.println("Unknown command: " + command);
            }

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());

        } catch (NumberFormatException e) {
            System.out.println("Key and value must be integers.");

        } finally {
            input.close();
        }
    }
}
