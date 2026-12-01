import java.io.RandomAccessFile;
import java.io.IOException;


class BTreeNode {
    
    final static int minDegree = 10; //min keys can hold
    final static int maxKey = 2 *minDegree -1; //19
    final static int maxChildren = 2 *minDegree;
    long key;
    long blockId;
    long parentId;
    long[] keys = new long[maxKey];
    long[] values = new long[maxKey];
    long[] childId = new long[maxChildren];
    
   
    BTreeNode[] children = new BTreeNode[maxChildren]; // Array to store child pointers
    int n; // Current number of keys
    boolean leaf; // True when node is leaf, else False

    public BTreeNode(long blockId, long parentId, boolean leaf) {
        this.blockId = blockId;
        this.parentId = parentId;
        this.leaf = leaf;
        n = 0;
    }

    // Function to search given key in subtree
    // rooted with this node
    public BTreeNode search(RandomAccessFile file, long key) throws IOException {
        int i = 0;

        while (i < n && key > keys[i])
            i++;

        if (i < n && keys[i] == key)
            return this;

        if (leaf)
            return null;

        BTreeNode child = readNode(file, childId[i]);
        return child.search(file, key);
    }

    // Function to insert a new key
    // in subtree rooted with this node
    public void insertNonFull(RandomAccessFile file, long key, long value)throws IOException {
        int i = n - 1;

        if (leaf) {
            while (i >= 0 && key < keys[i]) {
                keys[i + 1] = keys[i];
                values[i + 1] = values[i];
                i--;
            }
            keys[i + 1] = key;
            values[i + 1] = values[i];
            n++;
            writeNode(file);
        } else {
            while (i >= 0 && key < keys[i])
                i--;
            i++;
            BTreeNode child = readNode(file,childId[i]);
            if (child.n == maxKey) {
                splitChild(file, i, child);
                if (key > keys[i])
                    i++;
                else if (key == keys[i]) {
                values[i] = value;
                writeNode(file);
                return;
            }
            }
            child = readNode(file, childId[i]);
            child.insertNonFull(file, key, value);
        }
    }

    // Function to split the child node
    public void splitChild(RandomAccessFile file, int i, BTreeNode y) {
        long newBlockId = header.nextBlockId++;

        BTreeNode z = new BTreeNode(newBlockId, this.blockId, y.leaf);
        z.n = minDegree - 1;

        for (int j = 0; j < minDegree - 1; j++){
            z.keys[j] = y.keys[j + minDegree];
            z.values[j] = y.values[j + minDegree];
        }
        if (!y.leaf) {
            for (int j = 0; j < minDegree; j++)
                z.childId[j] = y.childId[j + minDegree];
        }

        y.n = minDegree - 1;

        for (int j = n; j >= i + 1; j--)
            children[j + 1] = children[j];

        children[i + 1] = z;

        for (int j = n - 1; j >= i; j--)
            keys[j + 1] = keys[j];

        keys[i] = y.keys[minDegree - 1];
        n++;
    }

    // Function to print all keys in the
      // subtree rooted with this node
    public void printInOrder() {
        int i;

        for (i = 0; i < n; i++) {
            if (!leaf)
                children[i].printInOrder();
            System.out.print(keys[i] + " ");
        }

        if (!leaf)
            children[i].printInOrder();
    }
}
