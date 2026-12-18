package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.Test;

/** Contract tests reused for each implementation of Graph<String>. */
public abstract class GraphInstanceTest {

	/*
	 * Testing strategy (input partitions and state transitions):
	 * vertices: empty, singleton, and multiple labels including an isolated label
	 * add: absent label, equal label from a different String object
	 * set: new, replaced, deleted, and missing edge; zero and positive weight;
	 *      both endpoints new, one new, both present; self-loop and reversed edge
	 * remove: missing, isolated, and connected vertex (incoming and outgoing edges)
	 * sources/targets: missing, isolated, one neighbor, multiple neighbors, self-loop
	 */

	/** Returns a fresh empty instance of the implementation under test. */
	public abstract Graph<String> emptyInstance();

	@Test
	public void testInitialVerticesEmpty() {
		Graph<String> graph = emptyInstance();
		assertEquals(Set.of(), graph.vertices());
		assertEquals(Map.of(), graph.sources("A"));
		assertEquals(Map.of(), graph.targets("A"));
	}

	@Test
	public void testAddAndDuplicate() {
		Graph<String> graph = emptyInstance();
		assertTrue(graph.add("A"));
		assertEquals(Set.of("A"), graph.vertices());
		assertFalse(graph.add(new String(new char[] { 'A' })));
		assertTrue(graph.add("a"));
		assertEquals(Set.of("A", "a"), graph.vertices());
		assertEquals(Map.of(), graph.sources("a"));
		assertEquals(Map.of(), graph.targets("a"));
	}

	@Test
	public void testSetAddsMissingEndpoints() {
		Graph<String> graph = emptyInstance();
		assertEquals(0, graph.set("A", "B", 4));
		assertEquals(0, graph.set("A", "C", 9));
		assertEquals(0, graph.set("D", "B", 3));
		assertEquals(Set.of("A", "B", "C", "D"), graph.vertices());
		assertEquals(Map.of("B", 4, "C", 9), graph.targets("A"));
		assertEquals(Map.of("A", 4, "D", 3), graph.sources("B"));
		assertEquals(Map.of(), graph.targets("B"));
		assertEquals(Map.of(), graph.sources("A"));
	}

	@Test
	public void testSetUpdatesAndDeletesOneDirection() {
		Graph<String> graph = emptyInstance();
		graph.add("A");
		graph.add("B");
		assertEquals(0, graph.set("A", "B", 2));
		assertEquals(0, graph.set("B", "A", 5));
		assertEquals(2, graph.set("A", "B", 7));
		assertEquals(Map.of("B", 7), graph.targets("A"));
		assertEquals(Map.of("A", 7), graph.sources("B"));
		assertEquals(7, graph.set("A", "B", 0));
		assertEquals(Map.of(), graph.targets("A"));
		assertEquals(Map.of(), graph.sources("B"));
		assertEquals(Map.of("A", 5), graph.targets("B"));
		assertEquals(Set.of("A", "B"), graph.vertices());
	}

	@Test
	public void testSetZeroWithMissingEdge() {
		Graph<String> graph = emptyInstance();
		assertEquals(0, graph.set("A", "B", 0));
		assertEquals(Set.of(), graph.vertices());
		graph.set("A", "C", 4);
		assertEquals(0, graph.set("A", "B", 0));
		assertEquals(0, graph.set("C", "A", 0));
		assertEquals(Set.of("A", "C"), graph.vertices());
		assertEquals(Map.of("C", 4), graph.targets("A"));
	}

	@Test
	public void testSelfLoop() {
		Graph<String> graph = emptyInstance();
		assertEquals(0, graph.set("A", "A", 6));
		assertEquals(Set.of("A"), graph.vertices());
		assertEquals(Map.of("A", 6), graph.sources("A"));
		assertEquals(Map.of("A", 6), graph.targets("A"));
		assertEquals(6, graph.set("A", "A", 0));
		assertEquals(Set.of("A"), graph.vertices());
		assertEquals(Map.of(), graph.targets("A"));
	}

	@Test
	public void testRemoveMissingAndIsolatedVertex() {
		Graph<String> graph = emptyInstance();
		graph.add("A");
		graph.set("B", "C", 1);
		assertFalse(graph.remove("missing"));
		assertTrue(graph.remove(new String(new char[] { 'A' })));
		assertFalse(graph.remove("A"));
		assertEquals(Set.of("B", "C"), graph.vertices());
		assertEquals(Map.of("C", 1), graph.targets("B"));
	}

	@Test
	public void testRemoveConnectedVertex() {
		Graph<String> graph = emptyInstance();
		graph.set("A", "B", 4);
		graph.set("B", "C", 6);
		graph.set("B", "B", 8);
		graph.set("A", "C", 2);
		assertTrue(graph.remove("B"));
		assertEquals(Set.of("A", "C"), graph.vertices());
		assertEquals(Map.of("C", 2), graph.targets("A"));
		assertEquals(Map.of("A", 2), graph.sources("C"));
		assertEquals(Map.of(), graph.sources("B"));
		assertEquals(Map.of(), graph.targets("B"));
		assertTrue(graph.add("B"));
		assertEquals(Map.of(), graph.sources("B"));
		assertEquals(Map.of(), graph.targets("B"));
	}
}
