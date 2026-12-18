package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.Test;

/** Runs the graph contract against the edge list and tests edge-list specifics. */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

	/* Edge partitions: positive, zero, and negative weights; null and valid
	 * endpoints. Graph-specific cases cover text and defensive snapshots. */

	@Override
	public Graph<String> emptyInstance() {
		return new ConcreteEdgesGraph<>();
	}

	@Test
	public void testEdgeObserversAndText() {
		Edge<String> edge = new Edge<>("A", "B", 4);
		assertEquals("A", edge.getSource());
		assertEquals("B", edge.getTarget());
		assertEquals(4, edge.getWeight());
		assertEquals("A -> B (4)", edge.toString());
		assertEquals(0, new Edge<>("A", "A", 0).getWeight());
	}

	@Test
	public void testInvalidEdgeArguments() {
		assertThrows(IllegalArgumentException.class, () -> new Edge<>(null, "B", 1));
		assertThrows(IllegalArgumentException.class, () -> new Edge<>("A", null, 1));
		assertThrows(IllegalArgumentException.class, () -> new Edge<>("A", "B", -1));
	}

	@Test
	public void testToStringIncludesVerticesAndEdge() {
		Graph<String> graph = emptyInstance();
		assertEquals("Vertices: []\nEdges: []", graph.toString());
		graph.add("isolated");
		graph.set("A", "B", 4);
		String[] lines = graph.toString().split("\n");
		assertTrue(lines[0].startsWith("Vertices: ["));
		assertTrue(lines[0].contains("isolated"));
		assertEquals("Edges: [A -> B (4)]", lines[1]);
	}

	@Test
	public void testObserverCollectionsProtectRepresentation() {
		Graph<String> graph = emptyInstance();
		graph.set("A", "B", 4);
		Set<String> labels = graph.vertices();
		Map<String, Integer> outgoing = graph.targets("A");
		Map<String, Integer> incoming = graph.sources("B");
		assertThrows(UnsupportedOperationException.class, () -> labels.add("C"));
		outgoing.clear();
		incoming.put("C", 99);
		graph.add("C");
		assertEquals(Set.of("A", "B"), labels);
		assertEquals(Map.of("B", 4), graph.targets("A"));
		assertEquals(Map.of("A", 4), graph.sources("B"));
	}
}
