import algs4.FlowEdge;
import algs4.FlowNetwork;
import algs4.FordFulkerson;
import algs4.StdIn;
import algs4.StdOut;


public class BaileEscolar {
    public static void main(String[] args) {
        int n = StdIn.readInt();
        int m = StdIn.readInt();
        int k = StdIn.readInt();

        int s = 0;
        int t = n + m + 1;
        FlowNetwork G = new FlowNetwork(n + m + 2);

        // s -> cada menino
        for (int a = 1; a <= n; a++)
            G.addEdge(new FlowEdge(s, a, 1));

        // menino -> menina, na ordem da entrada
        for (int i = 0; i < k; i++) {
            int a = StdIn.readInt();
            int b = StdIn.readInt();
            G.addEdge(new FlowEdge(a, n + b, 1));
        }

        // cada menina -> t
        for (int b = 1; b <= m; b++)
            G.addEdge(new FlowEdge(n + b, t, 1));

        FordFulkerson maxflow = new FordFulkerson(G, s, t);

        // r = valor do fluxo maximo
        StdOut.println((int) Math.round(maxflow.value()));

        // duplas = arestas menino -> menina com fluxo 1
        for (int a = 1; a <= n; a++)
            for (FlowEdge e : G.adj(a))
                if (e.from() == a && e.flow() > 0)
                    StdOut.println(a + " " + (e.to() - n));
    }
}
