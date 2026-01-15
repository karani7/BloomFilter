import java.util.BitSet;
import java.util.function.Function;

public class BloomFilter<T> {
    private final BitSet bits;
    private final int size;
    private final int numHashes;

    public BloomFilter(int size, int numHashes) {
        this.bits = new BitSet(size);
        this.size = size;
        this.numHashes = numHashes;
    }

    // Generate multiple hash values for an item
    private int[] getHashes(T item) {
        int[] hashes = new int[numHashes];
        int h1 = item.hashCode();
        int h2 = h1 >>> 16;

        for (int i = 0; i < numHashes; i++) {
            hashes[i] = Math.abs((h1 + i * h2) % size);
        }
        return hashes;
    }

    // Add item to filter
    public void add(T item) {
        for (int hash : getHashes(item)) {
            bits.set(hash);
        }
    }

    // Check if item might be in set (can have false positives)
    public boolean mightContain(T item) {
        for (int hash : getHashes(item)) {
            if (!bits.get(hash)) {
                return false; // Definitely not in set
            }
        }
        return true; // Might be in set
    }

    // Demo usage
    public static void main(String[] args) {
        BloomFilter<String> filter = new BloomFilter<>(1000, 3);

        // Add some emails to check for spam
        filter.add("spam@example.com");
        filter.add("scam@fake.net");
        filter.add("phishing@bad.org");

        // Test membership
        System.out.println("Checking spam@example.com: " +
                filter.mightContain("spam@example.com")); // true
        System.out.println("Checking legit@real.com: " +
                filter.mightContain("legit@real.com")); // false (probably)
        System.out.println("Checking hello@world.com: " +
                filter.mightContain("hello@world.com")); // false (probably)

        // Show false positive possibility
        int falsePositives = 0;
        for (int i = 0; i < 1000; i++) {
            if (filter.mightContain("test" + i)) {
                falsePositives++;
            }
        }
        System.out.println("\nFalse positive rate: " +
                (falsePositives / 10.0) + "%");
    }
}