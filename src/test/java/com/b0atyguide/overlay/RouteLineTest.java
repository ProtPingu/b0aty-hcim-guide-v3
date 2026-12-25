package com.b0atyguide.overlay;

import static org.junit.Assert.*;
import java.awt.Point;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** The one line drawn on the ground and on the minimap. */
public class RouteLineTest
{
	private static final List<Point> PATH = Arrays.asList(
		new Point(0, 0), new Point(1, 0), new Point(-1, -1), new Point(3, 0), new Point(4, 0));

	private static List<String> parts(Path2D line)
	{
		final List<String> parts = new ArrayList<>();
		final double[] at = new double[6];
		for (PathIterator i = line.getPathIterator(null); !i.isDone(); i.next())
		{
			parts.add((i.currentSegment(at) == PathIterator.SEG_MOVETO ? "move " : "line ") + (int) at[0]);
		}
		return parts;
	}

	private static net.runelite.api.Point place(Point tile)
	{
		return tile.x < 0 ? null : new net.runelite.api.Point(tile.x * 10, 0);
	}

	@Test
	public void aTileThatCannotBePlacedBreaksTheLineAndDoesNotEndIt()
	{
		assertEquals(Arrays.asList("move 0", "line 10", "move 30", "line 40"),
			parts(PathOverlay.line(PATH, PATH.size(), RouteLineTest::place)));
	}

	@Test
	public void onlyAsManyTilesAsAskedFor()
	{
		assertEquals(Arrays.asList("move 0", "line 10"), parts(PathOverlay.line(PATH, 2, RouteLineTest::place)));
		assertTrue(parts(PathOverlay.line(PATH, 1, RouteLineTest::place)).isEmpty());
	}
}
