// Java Program for Implementaion B-Tree

import java.io.RandomAccessFile;
import java.io.IOException;
class BTreeNode {
    
    final static int minDegree = 10;
    final static int maxKey = 2 *minDegree -1;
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

    public BTreeNode(long blockId,long parentId, boolean leaf) {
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

        if (keys[i] == key)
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
            if (child[i].n == maxKey) {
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
        BTreeNode z = new BTreeNode(y.t, y.leaf);
        z.n = t - 1;

        for (int j = 0; j < t - 1; j++)
            z.keys[j] = y.keys[j + t];

        if (!y.leaf) {
            for (int j = 0; j < t; j++)
                z.children[j] = y.children[j + t];
        }

        y.n = t - 1;

        for (int j = n; j >= i + 1; j--)
            children[j + 1] = children[j];

        children[i + 1] = z;

        for (int j = n - 1; j >= i; j--)
            keys[j + 1] = keys[j];

        keys[i] = y.keys[t - 1];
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
    public BTreeNode search(int key) {
        return (root == null) ? null : root.search(key);
    }

    // Function to insert a key into the B-tree
    public void insert(int key) {
        if (root == null) {
            root = new BTreeNode(blockId, parentId, leaf);
            root.keys[0] = key;
            root.n = 1;
        } else {
            if (root.n == 2 * t - 1) {
                BTreeNode newRoot = new BTreeNode(t, false);
                newRoot.children[0] = root;
                newRoot.splitChild(0, root);

                int i = 0;

                if (newRoot.keys[0] < key)
                    i++;

                newRoot.children[i].insertNonFull(key);
                root = newRoot;
            } else {
                root.insertNonFull(key);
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