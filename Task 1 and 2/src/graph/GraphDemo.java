package graph;

/** Demonstrates the same weighted graph operations on both implementations. */
public final class GraphDemo {

	private GraphDemo() {
	}

	/** Runs the demonstration on the edge-list and vertex-list graphs. */
	public static void main(String[] args) {
		demonstrate("Edge-list graph", Graph.empty());
		demonstrate("Vertex-list graph", new ConcreteVerticesGraph());
	}

	/** Shows directed insertion, update, removal, and the resulting graph. */
	private static void demonstrate(String name, Graph<String> graph) {
		System.out.println(name);
		graph.add("Isolated");
		graph.set("A", "B", 4);
		graph.set("C", "B", 2);
		graph.set("B", "C", 3);
		System.out.println("Sources of B: " + graph.sources("B"));
		System.out.println("Targets of B: " + graph.targets("B"));
		System.out.println("Previous A -> B weight: " + graph.set("A", "B", 7));
		System.out.println("Deleted B -> C weight: " + graph.set("B", "C", 0));
		System.out.println("Removed C: " + graph.remove("C"));
		System.out.println(graph);
		System.out.println();
	}
}
