package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Set;

import org.junit.Test;

/** Tests the initial state and independence of graphs from the static factory. */
public class GraphStaticTest {

	@Test
	public void testEmptyCreatesFreshGraphs() {
		Graph<String> first = Graph.empty();
		Graph<String> second = Graph.empty();
		assertEquals(Set.of(), first.vertices());
		assertEquals(Set.of(), second.vertices());
		assertTrue(first.add("A"));
		assertEquals(Set.of("A"), first.vertices());
		assertEquals(Set.of(), second.vertices());
	}
}
