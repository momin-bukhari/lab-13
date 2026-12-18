package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.Test;

/** Runs the graph contract against the vertex list and tests vertex-list specifics. */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

	/* Vertex partitions: new target, existing target, removed target, missing
	 * target, null label/target, invalid weight, and independent target maps. */

	@Override
	public Graph<String> emptyInstance() {
		return new ConcreteVerticesGraph();
	}

	@Test
	public void testVertexTargetLifecycle() {
		Vertex vertex = new Vertex("A");
		assertEquals("A", vertex.getLabel());
		assertEquals(Map.of(), vertex.targets());
		assertEquals(0, vertex.weightTo("B"));
		assertEquals(0, vertex.setTarget("B", 3));
		assertEquals(3, vertex.setTarget("B", 5));
		assertEquals(5, vertex.weightTo("B"));
		assertEquals("A -> {B=5}", vertex.toString());
		assertEquals(5, vertex.setTarget("B", 0));
		assertEquals(0, vertex.setTarget("B", 0));
		assertEquals(Map.of(), vertex.targets());
	}

	@Test
	public void testVertexInvalidArgumentsAndTargetCopy() {
		assertThrows(NullPointerException.class, () -> new Vertex(null));
		Vertex vertex = new Vertex("A");
		assertThrows(NullPointerException.class, () -> vertex.setTarget(null, 1));
		assertThrows(IllegalArgumentException.class, () -> vertex.setTarget("B", -1));
		vertex.setTarget("B", 3);
		vertex.targets().clear();
		assertEquals(Map.of("B", 3), vertex.targets());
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
