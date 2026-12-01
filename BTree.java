
import java.io.RandomAccessFile;
import java.util.Scanner;
import java.io.IOException;

public class BTree {
    // Pointer to root node
    private BTreeNode root;

    // Minimum degree
    private int t;

    public BTree(int t) {
        this.t = t;
        root = null;
    }

    // Function to search a key in this tree
    public BTreeNode search(long key) {
        return (root == null) ? null : root.search(file, key);
    }

    // Function to insert a key into the B-tree
    public void insert(RandomAccessFile file, long key, long value)
        throws IOException {

        if (root == null) {
            // Create the first root node
            
            BTreeNode newRoot = new BTreeNode(header.newBlockId++, 0, false);

            root.keys[0] = key;
            root.values[0] = value;
            root.n = 1;

            // Save the root to the file
            root.write(file);

        } else {
            if (root.n == 2 * t - 1) {

                // Create a new root
                BTreeNode newRoot =
                    new BTreeNode(header.newBlockId++, 0, false);

                // Make the old root a child
                root.parentId = newRoot.blockId;
                newRoot.children[0] = root;

                // Split the old root
                newRoot.splitChild(file, 0, root);

                int i = 0;

                if (newRoot.keys[0] < key)
                    i++;

                newRoot.children[i].insertNonFull(file, key, value);

                root = newRoot;

            } else {
                root.insertNonFull(file, key, value);
            }
        }
    }

    // Function to print the entire B-tree
    public void printBTree() {
        if (root != null)
            root.printInOrder();

        System.out.println();
    }

}
