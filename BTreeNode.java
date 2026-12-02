
import java.io.RandomAccessFile;
import java.io.IOException;

class BTreeNode {

    final static int minDegree = 10;
    final static int maxKey = 2 * minDegree - 1;       // 19
    final static int maxChildren = 2 * minDegree;      // 20
    final static int BLOCK_SIZE = 512;

    long blockId;
    long parentId;

    long[] keys = new long[maxKey];
    long[] values = new long[maxKey];
    long[] childId = new long[maxChildren];

    int n;
    boolean leaf;

    public BTreeNode(long blockId, long parentId, boolean leaf) {
        this.blockId = blockId;
        this.parentId = parentId;
        this.leaf = leaf;
        this.n = 0;
    }

    // Read a node from its block in the index file
    public static BTreeNode readNode(
            RandomAccessFile file, long blockId)
            throws IOException {

        if (blockId <= 0) {
            throw new IOException("Invalid block ID.");
        }

        file.seek(blockId * BLOCK_SIZE);

        long storedBlockId = file.readLong();
        long parentId = file.readLong();
        int n = (int) file.readLong();

        if (storedBlockId != blockId || n < 0 || n > maxKey) {
            throw new IOException("Invalid B-Tree node.");
        }

        BTreeNode node =
            new BTreeNode(storedBlockId, parentId, true);

        node.n = n;

        // Read keys
        for (int i = 0; i < maxKey; i++) {
            node.keys[i] = file.readLong();
        }

        // Read values
        for (int i = 0; i < maxKey; i++) {
            node.values[i] = file.readLong();
        }

        // Read child block IDs
        for (int i = 0; i < maxChildren; i++) {
            node.childId[i] = file.readLong();

            if (node.childId[i] != 0) {
                node.leaf = false;
            }
        }

        return node;
    }

    // Write node to its block 
    public void writeNode(RandomAccessFile file) throws IOException {

        file.seek(blockId * BLOCK_SIZE);

        file.writeLong(blockId);
        file.writeLong(parentId);
        file.writeLong(n);

        // Write keys
        for (int i = 0; i < maxKey; i++) {
            file.writeLong(keys[i]);
        }

        // Write values
        for (int i = 0; i < maxKey; i++) {
            file.writeLong(values[i]);
        }

        // Write child block IDs
        for (int i = 0; i < maxChildren; i++) {
            file.writeLong(childId[i]);
        }

        // Remaining bytes
        byte[] remaining = new byte[24];
        file.write(remaining);
    }

    // Search for a key in this subtree
    public BTreeNode search(RandomAccessFile file, long key) throws IOException {

        int i = 0;

        while (i < n && key > keys[i]) {
            i++;
        }

        if (i < n && keys[i] == key) {
            return this;
        }

        if (leaf) {
            return null;
        }

        if (childId[i] == 0) {
            return null;
        }

        BTreeNode child = readNode(file, childId[i]);

        return child.search(file, key);
    }

    // Insert a key/value pair into a node that is not full
    public void insertNonFull(
            RandomAccessFile file,
            Header header,
            long key,
            long value) throws IOException {

        int i = n - 1;

        // Check for an existing key
        for (int j = 0; j < n; j++) {
            if (keys[j] == key) {
                values[j] = value;
                writeNode(file);
                return;
            }
        }

        // If this is a leaf node
        if (leaf) {

            while (i >= 0 && key < keys[i]) {
                keys[i + 1] = keys[i];
                values[i + 1] = values[i];
                i--;
            }

            keys[i + 1] = key;
            values[i + 1] = value;

            n++;

            writeNode(file);
        }

        else {

            // Find the correct child
            while (i >= 0 && key < keys[i]) {
                i--;
            }

            i++;

            BTreeNode child = readNode(file, childId[i]);

            // Split child if full
            if (child.n == maxKey) {

                splitChild(file, header, i, child);

                // Check which side should receive the key
                if (key > keys[i]) {
                    i++;
                }

                else if (key == keys[i]) {
                    values[i] = value;
                    writeNode(file);
                    return;
                }
            }

            // Read the correct child again
            child = readNode(file, childId[i]);

            child.insertNonFull(file, header, key, value);
        }
    }

    // Split a full child node
    public void splitChild(
        RandomAccessFile file,
        Header header,
        int i,
        BTreeNode y) throws IOException {

        // Allocate a new block
        long newBlockId = header.nextBlockId++;

        BTreeNode z =
            new BTreeNode(newBlockId, this.blockId, y.leaf);

        z.n = minDegree - 1;

        // Save the middle key and value
        long middleKey = y.keys[minDegree - 1];
        long middleValue = y.values[minDegree - 1];

        // Copy the upper half of keys and values into z
        for (int j = 0; j < minDegree - 1; j++) {

            z.keys[j] = y.keys[j + minDegree];
            z.values[j] = y.values[j + minDegree];

            y.keys[j + minDegree] = 0;
            y.values[j + minDegree] = 0;
        }

        // Move child pointers if y is not a leaf
        if (!y.leaf) {

            for (int j = 0; j < minDegree; j++) {

                z.childId[j] = y.childId[j + minDegree];

                // Update the moved child's parent ID
                if (z.childId[j] != 0) {

                    BTreeNode movedChild =
                        readNode(file, z.childId[j]);

                    movedChild.parentId = z.blockId;
                    movedChild.writeNode(file);
                }

                y.childId[j + minDegree] = 0;
            }
        }

        // Reduce the number of keys in y
        y.n = minDegree - 1;

        // Shift parent child pointers to make room for z
        for (int j = n; j >= i + 1; j--) {
            childId[j + 1] = childId[j];
        }

        childId[i + 1] = z.blockId;

        // Shift parent keys and values
        for (int j = n - 1; j >= i; j--) {

            keys[j + 1] = keys[j];
            values[j + 1] = values[j];
        }

        // Promote the middle key and value into the parent
        keys[i] = middleKey;
        values[i] = middleValue;

        n++;

        // Save all modified nodes
        y.writeNode(file);
        z.writeNode(file);
        this.writeNode(file);

        // Update the header with the next available block ID
        header.write(file);
    }

    // Print the entire B-Tree in sorted order
    public void printInOrder(RandomAccessFile file)
            throws IOException {

        for (int i = 0; i < n; i++) {

            if (!leaf) {

                BTreeNode child =
                    readNode(file, childId[i]);

                child.printInOrder(file);
            }

            System.out.println(keys[i] + "," + values[i]);
        }

        if (!leaf) {

            BTreeNode child =
                readNode(file, childId[n]);

            child.printInOrder(file);
        }
    }
}
