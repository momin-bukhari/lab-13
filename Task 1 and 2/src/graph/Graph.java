package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable directed graph with distinct vertex labels compared by equality.
 * Each ordered pair of vertices can have one edge with a positive int weight.
 *
 * @param <L> immutable, non-null vertex label type
 */
public interface Graph<L> {

	/**
	 * Creates a new empty graph.
	 *
	 * @param <L> immutable vertex label type
	 * @return an independent empty graph
	 */
	static <L> Graph<L> empty() {
		return new ConcreteEdgesGraph<>();
	}

	/**
	 * Adds the given vertex label.
	 *
	 * @param vertex the label to add
	 * @return whether a new vertex was added
	 */
	boolean add(L vertex);

	/**
	 * Sets the directed edge from source to target. A positive weight creates
	 * either missing endpoint. Zero deletes the edge without creating endpoints.
	 *
	 * @param source the source label
	 * @param target the target label
	 * @param weight the new weight, which must be nonnegative
	 * @return the previous weight, or zero if the edge was absent
	 */
	int set(L source, L target, int weight);

	/**
	 * Removes the given vertex and all of its incoming and outgoing edges.
	 *
	 * @param vertex the label to remove
	 * @return whether the vertex existed
	 */
	boolean remove(L vertex);

	/**
	 * Returns an unmodifiable snapshot of the vertex labels.
	 *
	 * @return all labels currently in the graph
	 */
	Set<L> vertices();

	/**
	 * Gets the incoming edges for a label.
	 *
	 * @param target the target label
	 * @return a map from source labels to weights, empty if there are no matches
	 */
	Map<L, Integer> sources(L target);

	/**
	 * Gets the outgoing edges for a label.
	 *
	 * @param source the source label
	 * @return a map from target labels to weights, empty if there are no matches
	 */
	Map<L, Integer> targets(L source);
}
