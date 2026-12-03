
import java.io.RandomAccessFile;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class Main {

    public static void main(String[] args) {
        Header header = new Header();
        BTree tree = new BTree(10, header);
        Scanner input = new Scanner(System.in);
        boolean stop = false;
        while(!stop) {
        System.out.println();
        System.out.println("Command formats:");
        System.out.println("create test.idx\ninsert test.idx 123 456\nsearch test.idx 123\nload test.idx input.csv\nprint test.idx\nextract test.idx output.csv\nstop");
        String line = input.nextLine();
        String[] parts = line.trim().split("\\s+");
    
        if (line.equals("stop")) {
        stop = true;
        continue;
        }
        if (parts.length < 2) {
            System.out.println("Invalid command");
            continue;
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
                                    System.out.print(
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
                        if (parts.length != 3) {
                        System.out.println("Usage: load indexFile csvFile");
                        break;
                    }

                    String csvFileName = parts[2];

                    File loadIndexFile  = new File(fileName);
                    File csvFile = new File(csvFileName);

                    if (!loadIndexFile .exists()) {
                        System.out.println("Index file does not exist.");
                        break;
                    }

                    if (!csvFile.exists()) {
                        System.out.println("CSV file does not exist.");
                        break;
                    }

                    try (
                        RandomAccessFile file =
                            new RandomAccessFile(fileName, "rw");

                        Scanner csvInput = new Scanner(csvFile)
                    ) {
                        header.read(file);

                        int count = 0;
                        while (csvInput.hasNextLine()) {
                            String csvLine = csvInput.nextLine().trim();

                            // Skip blank lines
                            if (csvLine.isEmpty()) {
                                continue;
                            }

                            // Each line must contain a key and value
                            String[] pair = csvLine.split(",", -1);

                            if (pair.length != 2) {
                                System.out.println(
                                    "Invalid CSV format at line " + (count + 1)
                                );
                                break;
                            }

                            try {
                                long csvKey = Long.parseLong(pair[0].trim());
                                long csvValue = Long.parseLong(pair[1].trim());

                                // Insert into the existing B-tree
                                tree.insert(file, csvKey, csvValue);

                                count++;

                            } catch (NumberFormatException e) {
                                System.out.println(
                                    "Invalid key/value at line " + (count + 1)
                                );
                                break;
                            }
                        }
                        if(count == 0 && !csvInput.hasNextLine()) {
                            System.out.println("CSV file is empty.");
                        } 
                        else if (count > 0) {
                            System.out.println("Loaded " + count + " key/value pairs.");
                        }
                    }

                    break;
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
                    if (parts.length != 3) {
                    System.out.println("Usage: extract indexFile csvFile");
                    break;
                }

                String outputFileName = parts[2];

                File extractIndexFile = new File(fileName);
                File outputFile = new File(outputFileName);

                if (!extractIndexFile.exists()) {
                    System.out.println("Index file does not exist.");
                    break;
                }

                if (outputFile.exists()) {
                    System.out.println("Output file already exists.");
                    break;
                }

                try (
                    RandomAccessFile file = new RandomAccessFile(fileName, "r");
                    BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))
                ) {
                    header.read(file);

                    // Write all key/value pairs in sorted order
                    tree.extractBTree(file, writer);

                    System.out.println(
                        "Extracted key/value pairs to " + outputFileName
                    );
                }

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
