
import java.io.RandomAccessFile;
import java.io.IOException;
import java.io.BufferedWriter;

public class BTree {

    // Pointer to root node
    private BTreeNode root;

    // Minimum degree
    private int t;

    // Header information
    private Header header;

    public BTree(int t, Header header) {
        this.t = t;
        this.header = header;
        root = null;
    }

    // Search for a key in the B-tree
    public BTreeNode search(RandomAccessFile file, long key)
            throws IOException {

        if (header.rootBlockId == 0) {
            return null;
        }

        root = BTreeNode.readNode(file, header.rootBlockId);

        return root.search(file, key);
    }

    // Insert a key/value pair into the B-tree
    public void insert(
            RandomAccessFile file,
            long key,
            long value) throws IOException {

        // Check whether the tree is empty
        if (header.rootBlockId == 0) {

            // Create the first root node
            root = new BTreeNode(
                header.nextBlockId++, 0, true
            );

            root.keys[0] = key;
            root.values[0] = value;
            root.n = 1;

            // Save root node
            root.writeNode(file);

            // Update header
            header.rootBlockId = root.blockId;
            header.write(file);

            return;
        }

        // Read the current root from the index file
        root = BTreeNode.readNode(file, header.rootBlockId);

        // Check whether the root is full
        if (root.n == 2 * t - 1) {

            // Save the old root
            BTreeNode oldRoot = root;

            // Create a new root
            BTreeNode newRoot = new BTreeNode(
                header.nextBlockId++, 0, false
            );

            // Make the old root the first child
            newRoot.childId[0] = oldRoot.blockId;

            oldRoot.parentId = newRoot.blockId;
            oldRoot.writeNode(file);

            // Split the old root
            newRoot.splitChild(file, header, 0, oldRoot);

            // Update the root block ID
            root = newRoot;
            header.rootBlockId = newRoot.blockId;
            header.write(file);

            // Find the correct child for insertion
            int i = 0;

            if (key > newRoot.keys[0]) {
                i++;
            }

            else if (key == newRoot.keys[0]) {
                newRoot.values[0] = value;
                newRoot.writeNode(file);
                return;
            }

            // Read the correct child
            BTreeNode child = BTreeNode.readNode(
                file, newRoot.childId[i]
            );

            child.insertNonFull(file, header, key, value);

        } else {

            // Root is not full
            root.insertNonFull(file, header, key, value);
        }
    }

    // Print the entire B-tree in sorted order
    public void printBTree(RandomAccessFile file)
            throws IOException {

        if (header.rootBlockId == 0) {
            System.out.println("B-Tree is empty.");
            return;
        }

        root = BTreeNode.readNode(file, header.rootBlockId);
        root.printInOrder(file);
        System.out.println();
    }
    // Extract all key/value pairs in sorted order
    public void extractBTree(
            RandomAccessFile file,
            BufferedWriter writer) throws IOException {

        if (header.rootBlockId == 0) {
            return;
        }

        BTreeNode rootNode =
            BTreeNode.readNode(file, header.rootBlockId);

        extractInOrder(file, writer, rootNode);
    }


    // Recursively traverse the B-tree in sorted order
    private void extractInOrder(
            RandomAccessFile file,
            BufferedWriter writer,
            BTreeNode node) throws IOException {

        for (int i = 0; i < node.n; i++) {

            // Visit the previous child
            if (node.childId[i] != 0) {
                BTreeNode child =
                    BTreeNode.readNode(file, node.childId[i]);

                extractInOrder(file, writer, child);
            }

            // Write the current key and value
            writer.write(
                node.keys[i] + "," + node.values[i]
            );

            writer.newLine();
        }

        // Visit the final child 
        if (node.childId[node.n] != 0) {
            BTreeNode child =
                BTreeNode.readNode(file, node.childId[node.n]);

            extractInOrder(file, writer, child);
        }
    }
}
