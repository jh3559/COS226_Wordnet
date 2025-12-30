import edu.princeton.cs.algs4.BreadthFirstDirectedPaths;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.StdIn;
import edu.princeton.cs.algs4.StdOut;

import java.util.ArrayList;

public class ShortestCommonAncestor {
    // graf
    private Digraph graf;

    // constructor takes a rooted DAG as argument
    public ShortestCommonAncestor(Digraph G) {
        nullcheck(G);
        rootedcheck(G);
        cyclecheck(G);
        graf = new Digraph(G); // defensive copy
    }

    // helper method that checks if the argument is null
    private static void nullcheck(Object input) {
        if (input == null) throw new IllegalArgumentException("argument is null");
    }

    // helper method that checks if the graf contains a cycle
    private static void cyclecheck(Digraph G) {
        DirectedCycle check = new DirectedCycle(G);
        if (check.hasCycle()) throw new IllegalArgumentException("G is cyclic");
    }

    // helper method that checks whether the graf is rooted
    private static void rootedcheck(Digraph G) {
        int count = 0;
        for (int i = 0; i < G.V(); i++) {
            if (G.outdegree(i) == 0) count++;
            // if more than 1 point has an outdegree of 0, not rooted
            if (count > 1) throw new IllegalArgumentException("Graph not rooted");
        }
        // if all points have an adjacent point, there is no root
        if (count != 1) throw new IllegalArgumentException("Graph not rooted");
    }

    // helper method that makes sure argument vertices are within the range
    private void vertexcheck(int v) {
        if (v < 0 || v > graf.V())
            throw new IllegalArgumentException("vertex out of range");
    }

    // length of shortest ancestral path between v and w
    public int length(int v, int w) {
        vertexcheck(v);
        vertexcheck(w);
        BreadthFirstDirectedPaths pathv = new BreadthFirstDirectedPaths(graf, v);
        BreadthFirstDirectedPaths pathw = new BreadthFirstDirectedPaths(graf, w);
        int mindist = Integer.MAX_VALUE;
        for (int i = 0; i < graf.V(); i++) {    // standard min-finding algorithm
            if (!(pathv.hasPathTo(i) && pathw.hasPathTo(i))) continue;
            int current = pathv.distTo(i) + pathw.distTo(i);
            if (current < mindist) {
                mindist = current;
            }
        }
        return mindist;
    }

    // a shortest common ancestor of vertices v and w
    public int ancestor(int v, int w) {
        vertexcheck(v);
        vertexcheck(w);
        BreadthFirstDirectedPaths pathv = new BreadthFirstDirectedPaths(graf, v);
        BreadthFirstDirectedPaths pathw = new BreadthFirstDirectedPaths(graf, w);
        int min = Integer.MAX_VALUE;
        int result = -1;
        for (int i = 0; i < graf.V(); i++) {    // standard min-finding algorithm
            if (!(pathv.hasPathTo(i) && pathw.hasPathTo(i))) continue;
            int current = pathv.distTo(i) + pathw.distTo(i);
            if (current < min) {
                min = current;
                result = i;
            }
        }
        return result;
    }

    // length of shortest ancestral path of vertex subsets A and B
    public int lengthSubset(Iterable<Integer> subsetA, Iterable<Integer> subsetB) {
        BreadthFirstDirectedPaths pathv = new BreadthFirstDirectedPaths(graf, subsetA);
        BreadthFirstDirectedPaths pathw = new BreadthFirstDirectedPaths(graf, subsetB);
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < graf.V(); i++) {    // standard min-finding algorithm
            if (!(pathv.hasPathTo(i) && pathw.hasPathTo(i))) continue;
            int current = pathv.distTo(i) + pathw.distTo(i);
            if (current < min) {
                min = current;
            }
        }
        return min;
    }

    // a shortest common ancestor of vertex subsets A and B
    public int ancestorSubset(Iterable<Integer> subsetA, Iterable<Integer> subsetB) {
        BreadthFirstDirectedPaths pathv = new BreadthFirstDirectedPaths(graf, subsetA);
        BreadthFirstDirectedPaths pathw = new BreadthFirstDirectedPaths(graf, subsetB);
        int min = Integer.MAX_VALUE;
        int result = -1;
        for (int i = 0; i < graf.V(); i++) {    // standard min-finding algorithm
            if (!(pathv.hasPathTo(i) && pathw.hasPathTo(i))) continue;
            int current = pathv.distTo(i) + pathw.distTo(i);
            if (current < min) {
                min = current;
                result = i;
            }
        }
        return result;
    }

    // unit testing (required)
    public static void main(String[] args) {
        In in1 = new In(args[1]);
        Digraph gIterable = new Digraph(in1);
        ShortestCommonAncestor scaIterable = new ShortestCommonAncestor(gIterable);
        ArrayList<Integer> a = new ArrayList<Integer>();
        ArrayList<Integer> b = new ArrayList<Integer>();
        StdOut.println("Please input 6 numbers, 3 for each iterable."
                               + " Only type -1 to escape.");
        while (!StdIn.isEmpty()) {
            int next = StdIn.readInt();
            if (next == -1) {
                break;
            }
            a.add(next);
            a.add(StdIn.readInt());
            a.add(StdIn.readInt());
            b.add(StdIn.readInt());
            b.add(StdIn.readInt());
            b.add(StdIn.readInt());
            System.out.println("Ancestor: " + scaIterable.ancestorSubset(a, b) +
                                       " Length: " + scaIterable.lengthSubset(a, b));
        }

        StdOut.println("Please input 2 numbers, 1 for each point.");
        In in = new In(args[0]);
        Digraph G = new Digraph(in);
        ShortestCommonAncestor sca = new ShortestCommonAncestor(G);
        while (!StdIn.isEmpty()) {
            int v = StdIn.readInt();
            int w = StdIn.readInt();
            int length = sca.length(v, w);
            int ancestor = sca.ancestor(v, w);
            StdOut.printf("length = %d, ancestor = %d\n", length, ancestor);
        }
    }
}
