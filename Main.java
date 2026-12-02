
import java.io.RandomAccessFile;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        Header header = new Header();
        BTree tree = new BTree(10, header);
        Scanner input = new Scanner(System.in);
        boolean stop = false;
        while(!stop) {
            
            System.out.println("Command formats:");
            System.out.println("create test.idx\ninsert test.idx 123 456\nsearch test.idx 123\nload test.idx\nprint test.idx\nextract test.idx");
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
            switch (command) {
                case "create":
                    Header.createIndexFile(fileName);
                    System.out.println("Index file created: " + fileName);
                    break;
                case "insert":
                    if (parts.length != 4) {
                        System.out.println("Usage: insert filename key value");
                        break;
                    }

                    long insertKey = Long.parseLong(parts[2]);
                    long value = Long.parseLong(parts[3]);

                    File indexFile = new File(fileName);

                    if (!indexFile.exists()) {
                        System.out.println("Index file does not exist. Create it first.");
                        break;
                    }

                    try (RandomAccessFile file = new RandomAccessFile(fileName, "rw")) {
                        header.read(file);
                        
                        if(tree.search(file, insertKey) != null) {
                            tree.insert(file, insertKey, value);
                            System.out.println("Key already exists. Value updated.");
                            
                        } else {
                            tree.insert(file, insertKey, value);
                            System.out.println("Inserted key: " + insertKey + ", value: " + value);
                        }
                        
                    }
                    break;
                case "search":
                    if (parts.length != 3) {
                        System.out.println("Usage: search filename key");
                        break;
                    }

                    long key = Long.parseLong(parts[2]);

                    try (RandomAccessFile file = new RandomAccessFile(fileName, "r")) {

                        header.read(file);

                        BTreeNode result = tree.search(file, key);

                        if (result == null) {
                            System.out.println("Key not found: " + key);
                        } else {
                            boolean found = false;

                            for (int i = 0; i < result.n; i++) {
                                if (result.keys[i] == key) {
                                    System.out.println(
                                        "Key found: " + key +
                                        ", value: " + result.values[i]
                                    );

                                    found = true;
                                    break;
                                }
                            }

                            if (!found) {
                                System.out.println("Key not found: " + key);
                            }
                        }
                    }

                    break;
                //load csv file to idx
                case "load":
                case "print":
                    if (parts.length != 2) {
                        System.out.println("Usage: print filename");
                        break;
                    }

                    try (RandomAccessFile file = new RandomAccessFile(fileName, "r")) {
                        header.read(file);
                        tree.printBTree(file);
                        
                    }


                    break;
                //extract csv file to idx
                case "extract":
                case "stop":
                    stop = true;
                    break;

                default:
                    System.out.println("Unknown command: " + command);
            }

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());

        } catch (NumberFormatException e) {
            System.out.println("Key and value must be integers.");

        } 
    }input.close();
        
    }
}
