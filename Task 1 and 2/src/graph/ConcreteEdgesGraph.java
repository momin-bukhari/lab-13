package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * A directed graph stored as a vertex set and a list of weighted edges.
 *
 * @param <L> immutable vertex label type
 */
public final class ConcreteEdgesGraph<L> implements Graph<L> {

	private final Set<L> vertices = new HashSet<>();
	private final List<Edge<L>> edges = new ArrayList<>();

	// Abstraction function: vertices are the graph's labels. Each Edge in edges
	// represents one directed edge with the recorded source, target, and weight.
	// Representation invariant: labels and edges are non-null, edge endpoints
	// belong to vertices, weights are positive, and ordered pairs are unique.
	// Safety from rep exposure: collections are private. Observers return
	// snapshots or fresh maps, sharing only immutable labels and weights.

	/** Creates a graph with no vertices or edges. */
	public ConcreteEdgesGraph() {
		checkRep();
	}

	/** Checks the representation invariant when assertions are enabled. */
	private void checkRep() {
		assert vertices != null && edges != null;
		assert !vertices.contains(null);
		assert validEdges();
	}

	/** Returns whether every stored edge satisfies the graph invariant. */
	private boolean validEdges() {
		Map<L, Set<L>> seenTargets = new HashMap<>();
		for (Edge<L> edge : edges) {
			if (edge == null || edge.getWeight() <= 0
					|| !vertices.contains(edge.getSource()) || !vertices.contains(edge.getTarget())
					|| !seenTargets.computeIfAbsent(edge.getSource(), label -> new HashSet<>())
							.add(edge.getTarget())) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean add(L vertex) {
		boolean added = vertices.add(Objects.requireNonNull(vertex));
		checkRep();
		return added;
	}

	@Override
	public int set(L source, L target, int weight) {
		Objects.requireNonNull(source);
		Objects.requireNonNull(target);
		if (weight < 0) {
			throw new IllegalArgumentException("Weight must be nonnegative");
		}

		int previous = 0;
		for (int i = 0; i < edges.size(); i++) {
			Edge<L> edge = edges.get(i);
			if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
				previous = edge.getWeight();
				edges.remove(i);
				break;
			}
		}

		if (weight > 0) {
			vertices.add(source);
			vertices.add(target);
			edges.add(new Edge<>(source, target, weight));
		}
		checkRep();
		return previous;
	}

	@Override
	public boolean remove(L vertex) {
		boolean removed = vertices.remove(Objects.requireNonNull(vertex));
		if (removed) {
			edges.removeIf(edge -> edge.getSource().equals(vertex) || edge.getTarget().equals(vertex));
		}
		checkRep();
		return removed;
	}

	@Override
	public Set<L> vertices() {
		return Set.copyOf(vertices);
	}

	@Override
	public Map<L, Integer> sources(L target) {
		Objects.requireNonNull(target);
		Map<L, Integer> sources = new HashMap<>();
		for (Edge<L> edge : edges) {
			if (edge.getTarget().equals(target)) {
				sources.put(edge.getSource(), edge.getWeight());
			}
		}
		return sources;
	}

	@Override
	public Map<L, Integer> targets(L source) {
		Objects.requireNonNull(source);
		Map<L, Integer> targets = new HashMap<>();
		for (Edge<L> edge : edges) {
			if (edge.getSource().equals(source)) {
				targets.put(edge.getTarget(), edge.getWeight());
			}
		}
		return targets;
	}

	/** Returns "Vertices: [...]" and "Edges: [...]" on separate lines, in unspecified order. */
	@Override
	public String toString() {
		return "Vertices: " + vertices + "\nEdges: " + edges;
	}
}

/**
 * An immutable directed edge descriptor with a nonnegative weight.
 * A graph stores descriptors only for positive weights.
 *
 * @param <L> immutable vertex label type
 */
final class Edge<L> {

	private final L source;
	private final L target;
	private final int weight;

	// Abstraction function: the triple is a directed weighted edge descriptor.
	// Representation invariant: both labels are non-null and weight >= 0.
	// Safety from rep exposure: all fields are private and final, and the
	// returned labels and int weight are immutable values.

	/**
	 * Creates a descriptor for the given source, target, and weight.
	 *
	 * @throws IllegalArgumentException if either label is null or the weight is negative
	 */
	Edge(L source, L target, int weight) {
		if (source == null || target == null || weight < 0) {
			throw new IllegalArgumentException("An edge requires two labels and a nonnegative weight");
		}
		this.source = source;
		this.target = target;
		this.weight = weight;
		checkRep();
	}

	/** Checks the representation invariant when assertions are enabled. */
	private void checkRep() {
		assert source != null && target != null && weight >= 0;
	}

	/** Returns the source label. */
	L getSource() {
		return source;
	}

	/** Returns the target label. */
	L getTarget() {
		return target;
	}

	/** Returns the weight. */
	int getWeight() {
		return weight;
	}

	/** Returns the descriptor in the format "source -> target (weight)". */
	@Override
	public String toString() {
		return source + " -> " + target + " (" + weight + ")";
	}
}
