// Flipkart Product Catalog - B+ Tree Range Query Analysis
// Based on:
// 10^7 products
// 200 tuples per leaf
// 8KB page size
// Query: electronics, price in [12000, 14800]

import java.util.*;

class BPlusTreeNode {
    boolean isLeaf;
    List<Integer> keys;
    List<BPlusTreeNode> children;
    BPlusTreeNode next;

    BPlusTreeNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
        this.children = new ArrayList<>();
        this.next = null;
    }
}

public class FlipkartBPlusTree {

    static final int TOTAL_PRODUCTS = 10_000_000;
    static final int TUPLES_PER_LEAF = 200;
    static final int FANOUT = 200;

    // ------------------------------------------
    // PART (a)
    // ------------------------------------------
    static void analyzeIOCost(int resultsReturned) {

        // Number of leaf pages required
        double leafPages = Math.ceil((double) TOTAL_PRODUCTS / TUPLES_PER_LEAF);

        // Tree height calculation
        int height = 1;
        double capacity = FANOUT;

        while (capacity < leafPages) {
            capacity *= FANOUT;
            height++;
        }

        // Root -> internal -> leaf
        int descentReads = height;

        // Leaf pages scanned for result set
        int leafReads = (int) Math.ceil((double) resultsReturned / TUPLES_PER_LEAF);

        int totalReads = descentReads + leafReads;

        System.out.println("===================================");
        System.out.println("FLIPKART B+ TREE RANGE QUERY");
        System.out.println("===================================\n");

        System.out.println("Total Products          = " + TOTAL_PRODUCTS);
        System.out.println("Tuples per Leaf         = " + TUPLES_PER_LEAF);
        System.out.println("Internal Node Fanout    = " + FANOUT);

        System.out.println("\nLeaf Pages:");
        System.out.println("ceil(10^7 / 200)");
        System.out.println("= " + (int) leafPages + " leaf pages");

        System.out.println("\nTree Height Calculation:");
        System.out.println("200^1 = 200");
        System.out.println("200^2 = 40,000");
        System.out.println("200^3 = 8,000,000");

        System.out.println("\nTree Height = 3");

        System.out.println("\nTypical Query:");
        System.out.println("electronics, price in [12000, 14800]");
        System.out.println("Average Results Returned = " + resultsReturned);

        System.out.println("\nI/O Cost:");
        System.out.println("Descent Reads = " + descentReads);
        System.out.println("Leaf Chain Reads = ceil(2800 / 200)");
        System.out.println("= " + leafReads);

        System.out.println("\nTotal Page Reads = "
                + descentReads + " + " + leafReads
                + " = " + totalReads);

        System.out.println("\nDominating Cost:");
        System.out.println("Leaf-chain walk dominates because");
        System.out.println("range queries must scan many consecutive");
        System.out.println("leaf pages after reaching the first match.");
    }

    // ------------------------------------------
    // CORRECTED RANGE COUNT
    // PART (b)
    // ------------------------------------------
    static int correctedRangeCount(BPlusTreeNode root, int lo, int hi) {

        // BUG FIX 1:
        // Descend properly using search path
        BPlusTreeNode node = root;

        while (!node.isLeaf) {

            int i = 0;

            while (i < node.keys.size() && lo >= node.keys.get(i)) {
                i++;
            }

            node = node.children.get(i);
        }

        // BUG FIX 2:
        // Stop scanning once keys exceed hi
        int count = 0;

        while (node != null) {

            for (int key : node.keys) {

                if (key > hi) {
                    return count;
                }

                if (key >= lo) {
                    count++;
                }
            }

            node = node.next;
        }

        return count;
    }

    // ------------------------------------------
    // PART (b) EXPLANATION
    // ------------------------------------------
    static void explainBugs() {

        System.out.println("\n===================================");
        System.out.println("PERFORMANCE BUG ANALYSIS");
        System.out.println("===================================\n");

        System.out.println("BUG 1: Always going to leftmost child");
        System.out.println("-------------------------------------");
        System.out.println("Code:");
        System.out.println("leaf = leaf.children[0];");

        System.out.println("\nProblem:");
        System.out.println("Instead of searching for 'lo',");
        System.out.println("it starts from the extreme left leaf.");

        System.out.println("\nImpact:");
        System.out.println("May scan almost entire tree.");
        System.out.println("Worst-case extra reads ≈ 50,000 leaf pages.");

        System.out.println("\nBUG 2: Never stopping leaf scan");
        System.out.println("-------------------------------------");
        System.out.println("Code:");
        System.out.println("leaf = leaf.next; // never break");

        System.out.println("\nProblem:");
        System.out.println("Even after hi is exceeded,");
        System.out.println("it continues until the final leaf.");

        System.out.println("\nImpact:");
        System.out.println("Expected query needs only:");
        System.out.println("2800 / 200 = 14 pages");

        System.out.println("\nBuggy version may scan:");
        System.out.println("≈ 50,000 pages");

        System.out.println("\nHuge p99 latency increase.");
    }

    // ------------------------------------------
    // PART (c)
    // ------------------------------------------
    static void hashVsBTreeAnalysis() {

        System.out.println("\n===================================");
        System.out.println("HASH INDEX vs B+ TREE");
        System.out.println("===================================\n");

        System.out.println("B+ Tree Cost:");
        System.out.println("Descent = 3 reads");

        System.out.println("\nFor short ranges:");
        System.out.println("If results < 50 products");

        int pages = (int) Math.ceil(50.0 / 200);

        System.out.println("Leaf pages needed = ceil(50/200)");
        System.out.println("= " + pages + " page");

        int total = 3 + pages;

        System.out.println("\nTotal B+ tree reads = " + total);

        System.out.println("\nHash Index:");
        System.out.println("Efficient only for exact-match lookups.");
        System.out.println("Range queries require many hash probes.");

        System.out.println("\nGiven workload:");
        System.out.println("87% queries return ~2800 products");

        System.out.println("\nB+ Tree leaf-chain scan:");
        System.out.println("Sequential SSD reads are extremely efficient.");

        System.out.println("\nConclusion:");
        System.out.println("Hash index is mostly a NET LOSS.");
        System.out.println("Only beneficial for ultra-small ranges");
        System.out.println("(< 50 products / ~1 leaf page).");

        System.out.println("\nBreak-even Point:");
        System.out.println("When result set fits in 1 leaf page");
        System.out.println("≈ 200 tuples or fewer.");
    }

    // ------------------------------------------
    // MAIN
    // ------------------------------------------
    public static void main(String[] args) {

        analyzeIOCost(2800);

        explainBugs();

        hashVsBTreeAnalysis();
    }
}
