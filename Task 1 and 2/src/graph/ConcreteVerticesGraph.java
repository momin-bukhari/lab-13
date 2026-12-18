package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

/** A directed graph stored as a list of vertices with outgoing adjacency maps. */
public final class ConcreteVerticesGraph implements Graph<String> {

	private final List<Vertex> vertices = new ArrayList<>();

	// Abstraction function: each Vertex contributes its label to the graph.
	// An entry in its outgoing map gives the weight to the vertex with that target label.
	// Representation invariant: the list contains non-null vertices with unique
	// labels, and every outgoing target label belongs to a vertex in the list.
	// Each Vertex also satisfies its own representation invariant.
	// Safety from rep exposure: all Vertex objects stay private to this graph.
	// The observers return fresh collections containing only immutable values.

	/** Creates a graph with no vertices or edges. */
	public ConcreteVerticesGraph() {
		checkRep();
	}

	/** Checks the representation invariant when assertions are enabled. */
	private void checkRep() {
		assert vertices != null;
		assert validVertices();
	}

	/** Returns whether all vertex labels are unique and every edge refers to an existing vertex. */
	private boolean validVertices() {
		Set<String> labels = new HashSet<>();
		for (Vertex vertex : vertices) {
			if (vertex == null || !labels.add(vertex.getLabel())) {
				return false;
			}
		}
		for (Vertex vertex : vertices) {
			if (!labels.containsAll(vertex.targets().keySet())) {
				return false;
			}
		}
		return true;
	}

	/** Returns the stored vertex with the given label, or null if it is absent. */
	private Vertex find(String label) {
		for (Vertex vertex : vertices) {
			if (vertex.getLabel().equals(label)) {
				return vertex;
			}
		}
		return null;
	}

	@Override
	public boolean add(String vertex) {
		Objects.requireNonNull(vertex);
		if (find(vertex) != null) {
			return false;
		}
		vertices.add(new Vertex(vertex));
		checkRep();
		return true;
	}

	@Override
	public int set(String source, String target, int weight) {
		Objects.requireNonNull(source);
		Objects.requireNonNull(target);
		if (weight < 0) {
			throw new IllegalArgumentException("Weight must be nonnegative");
		}

		Vertex start = find(source);
		if (weight > 0) {
			if (start == null) {
				start = new Vertex(source);
				vertices.add(start);
			}
			add(target);
		}
		int previous = start == null ? 0 : start.setTarget(target, weight);
		checkRep();
		return previous;
	}

	@Override
	public boolean remove(String vertex) {
		Vertex removed = find(Objects.requireNonNull(vertex));
		if (removed == null) {
			return false;
		}
		vertices.remove(removed);
		for (Vertex remaining : vertices) {
			remaining.setTarget(vertex, 0);
		}
		checkRep();
		return true;
	}

	@Override
	public Set<String> vertices() {
		Set<String> labels = new HashSet<>();
		for (Vertex vertex : vertices) {
			labels.add(vertex.getLabel());
		}
		return Set.copyOf(labels);
	}

	@Override
	public Map<String, Integer> sources(String target) {
		Objects.requireNonNull(target);
		Map<String, Integer> sources = new HashMap<>();
		for (Vertex vertex : vertices) {
			int weight = vertex.weightTo(target);
			if (weight > 0) {
				sources.put(vertex.getLabel(), weight);
			}
		}
		return sources;
	}

	@Override
	public Map<String, Integer> targets(String source) {
		Vertex start = find(Objects.requireNonNull(source));
		return start == null ? new HashMap<>() : start.targets();
	}

	/** Returns "Vertices: [...]" and "Edges: [...]" on separate lines, in unspecified order. */
	@Override
	public String toString() {
		StringJoiner labels = new StringJoiner(", ", "[", "]");
		StringJoiner edges = new StringJoiner(", ", "[", "]");
		for (Vertex vertex : vertices) {
			String source = vertex.getLabel();
			labels.add(source);
			vertex.targets().forEach((target, weight) ->
					edges.add(source + " -> " + target + " (" + weight + ")"));
		}
		return "Vertices: " + labels + "\nEdges: " + edges;
	}
}

/** A labeled vertex with mutable outgoing edge weights. */
final class Vertex {

	private final String label;
	private final Map<String, Integer> outgoing = new HashMap<>();

	// Abstraction function: label is this vertex's name; outgoing maps each
	// destination to the weight of the edge from this vertex.
	// Representation invariant: label and map keys are non-null, and weights
	// are positive and non-null. The enclosing graph checks endpoint membership.
	// Safety from rep exposure: the map is private, and targets returns a copy
	// whose keys and values (strings and boxed weights) are immutable.

	/**
	 * Creates a labeled vertex with no outgoing edges.
	 *
	 * @throws NullPointerException if the label is null
	 */
	Vertex(String label) {
		this.label = Objects.requireNonNull(label);
		checkRep();
	}

	/** Checks the representation invariant when assertions are enabled. */
	private void checkRep() {
		assert label != null && outgoing != null;
		assert !outgoing.containsKey(null);
		assert outgoing.values().stream().allMatch(weight -> weight != null && weight > 0);
	}

	/** Returns the label of this vertex. */
	String getLabel() {
		return label;
	}

	/**
	 * Sets the weight to a non-null target, or removes the edge if weight is zero.
	 *
	 * @return the previous weight, or zero if no edge existed
	 * @throws IllegalArgumentException if the weight is negative
	 * @throws NullPointerException if the target is null
	 */
	int setTarget(String target, int weight) {
		Objects.requireNonNull(target);
		if (weight < 0) {
			throw new IllegalArgumentException("Weight must be nonnegative");
		}

		Integer previous = weight == 0 ? outgoing.remove(target) : outgoing.put(target, weight);
		checkRep();
		return previous == null ? 0 : previous;
	}

	/** Returns the weight to the given non-null target, or zero if the edge is absent. */
	int weightTo(String target) {
		return outgoing.getOrDefault(Objects.requireNonNull(target), 0);
	}

	/** Returns an independent map of outgoing destinations and weights. */
	Map<String, Integer> targets() {
		return new HashMap<>(outgoing);
	}

	/** Returns the label followed by its outgoing destinations and weights. */
	@Override
	public String toString() {
		return label + " -> " + outgoing;
	}
}
