import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.StdOut;

public class Outcast {
    private final WordNet words;

    // constructor takes a WordNet object
    public Outcast(WordNet wordnet) {
        words = wordnet;
    }

    // given an array of WordNet nouns, return an outcast
    public String outcast(String[] nouns) {
        int max = -1;
        String result = null;
        for (String word : nouns) { // iterate through all points to find the max dist
            int current = distsum(word, nouns);
            if (current > max) {
                max = current;  // update
                result = word;
            }
        }
        return result;
    }

    // helper method that handles the calculation of the sum of distances
    private int distsum(String noun, String[] nouns) {
        int result = 0;
        for (String current : nouns) {  // add distances from every other pt in array
            result += words.distance(noun, current);
        }
        return result;
    }

    // unit testing
    public static void main(String[] args) {
        WordNet wordnet = new WordNet(args[0], args[1]);
        Outcast outcast = new Outcast(wordnet);
        for (int t = 2; t < args.length; t++) {
            In in = new In(args[t]);
            String[] nouns = in.readAllStrings();
            StdOut.println(args[t] + ": " + outcast.outcast(nouns));
        }
    }
}
