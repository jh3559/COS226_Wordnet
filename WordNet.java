import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.ST;
import edu.princeton.cs.algs4.StdOut;

public class WordNet {

    // reference table: give index, return the entire synset
    private ST<Integer, String> ref1 = new ST<>();
    // reference table: give noun, return a list of possible indices
    private ST<String, Queue<Integer>> ref2 = new ST<>();
    // SCA object to calculate shortest distance and ancestor
    private final ShortestCommonAncestor comp;

    // constructor takes the name of the two input files
    public WordNet(String synsets, String hypernyms) {
        argumentCheck(synsets);
        argumentCheck(hypernyms);
        In syn = new In(synsets);
        In hyper = new In(hypernyms);

        while (!syn.isEmpty()) {
            // split every line into index, words, and gloss (unused)
            String[] elements = syn.readLine().split(",");
            int index = Integer.parseInt(elements[0]);
            String synset = elements[1];
            String[] words = synset.split(" ");  // list of separate words in the set

            // every index in ref1 corresponds to the entire set
            ref1.put(index, synset);

            // for every word, add this index to the string-to-index ST
            for (int i = 0; i < words.length; i++) {
                String word = words[i];
                Queue<Integer> addition;

                if (ref2.contains(word)) {
                    addition = ref2.get(word); // modify queue to add the index
                    addition.enqueue(index);
                }
                else {  // if new, create queue to insert
                    addition = new Queue<>();
                    addition.enqueue(index);
                }
                ref2.put(word, addition);
            }
        }

        // initialize graph using the number of indices
        Digraph graph = new Digraph(ref1.size());

        while (!hyper.isEmpty()) {
            // split into indices, first index is the vertex, the rest are adjacent
            String[] elements = hyper.readLine().split(",");
            int current = Integer.parseInt(elements[0]);    // current vertex

            // add all adjacent edges (starting from the second index in the array)
            for (int i = 1; i < elements.length; i++) {
                int edge = Integer.parseInt(elements[i]);
                graph.addEdge(current, edge);
            }
        }

        // no need to store the graph, just create an SCA using the graph
        comp = new ShortestCommonAncestor(graph);
    }

    // the set of all WordNet nouns
    public Iterable<String> nouns() {
        return ref2.keys();
    }

    // is the word a WordNet noun?
    public boolean isNoun(String word) {
        argumentCheck(word);
        return ref2.contains(word);
    }

    // a synset (second field of synsets.txt) that is a shortest common ancestor
    // of noun1 and noun2 (defined below)
    public String sca(String noun1, String noun2) {
        nounCheck(noun1, noun2);
        int index = comp.ancestorSubset(ref2.get(noun1), ref2.get(noun2));
        return ref1.get(index);
    }

    // distance between noun1 and noun2 (defined below)
    public int distance(String noun1, String noun2) {
        nounCheck(noun1, noun2);
        return comp.lengthSubset(ref2.get(noun1), ref2.get(noun2));
    }

    // helper method that detects null arguments
    private static void argumentCheck(Object input) {
        if (input == null) throw new IllegalArgumentException("Argument is null");
    }

    // helper method that detects strings not in the wordnet
    private void nounCheck(String input1, String input2) {
        if (!(isNoun(input1) && isNoun(input2)))
            throw new IllegalArgumentException("Argument not in wordnet");
    }

    // unit testing (required)
    public static void main(String[] args) {
        WordNet test1 = new WordNet("synsets.txt", "hypernyms.txt");
        StdOut.println("Test 1: sca()---should print physical_entity");
        StdOut.println("Test 1: sca()---      prints " +
                               test1.sca("individual", "edible_fruit"));
        StdOut.println("Test 2: distance()---should print 23");
        StdOut.println("Test 2: distance()---      prints " +
                               test1.distance("white_marlin", "mileage"));
        StdOut.println("Test 3: isNoun()---should print true");
        StdOut.println("Test 3: isNoun()---      prints " + test1.isNoun("region"));
        WordNet test2 = new WordNet("synsets6.txt", "hypernyms6TwoAncestors.txt");
        StdOut.println("Test 4: nouns()---should print a b c d e f");
        StdOut.println("Test 4: nouns()---prints");
        for (String word : test2.nouns()) {
            StdOut.println(word);
        }
    }
}
