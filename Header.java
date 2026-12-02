import java.io.RandomAccessFile;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Header {

    public long rootBlockId;
    public long nextBlockId;

    private static final String MAGIC = "4348PRJ3";
    private static final int BLOCK_SIZE = 512;

    public Header() {
        rootBlockId = 0;
        nextBlockId = 1;
    }

    public void write(RandomAccessFile file) throws IOException {

        file.seek(0);

        // Write the magic number
        file.write(MAGIC.getBytes(StandardCharsets.US_ASCII));

        // Write root block ID
        file.writeLong(rootBlockId);

        // Write next block ID
        file.writeLong(nextBlockId);

        // Fill the rest of the 512-byte header block
        byte[] remaining = new byte[BLOCK_SIZE - 24];
        file.write(remaining);
    }

    public void read(RandomAccessFile file) throws IOException {

        file.seek(0);

        // Read the magic number
        byte[] magic = new byte[8];
        file.readFully(magic);

        String storedMagic =
            new String(magic, StandardCharsets.US_ASCII);

        // Verify the magic number
        if (!MAGIC.equals(storedMagic)) {
            throw new IOException("Invalid index file.");
        }

        // Read root block ID
        rootBlockId = file.readLong();

        // Read next block ID
        nextBlockId = file.readLong();
    }
    public static void createIndexFile(String filename)
            throws IOException {

        File indexFile = new File(filename);

        // Checks if file exists
        if (indexFile.exists()) {
            throw new IOException("Index file already exists.");
        }

        try (RandomAccessFile file =
                new RandomAccessFile(indexFile, "rw")) {

            Header header = new Header();
            header.write(file);
        }
    }
}