/*
 * Copyright (c) 2026, Previn <https://github.com/previns>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice,
 *    this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES ARE DISCLAIMED.
 */
package com.b0atyguide.path;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.InflaterInputStream;
import net.runelite.api.coords.WorldPoint;

/**
 * Which ground joins up beyond what the client has loaded.
 *
 * <p>The ground floor of Shortest Path's collision map, with its doors and gates
 * counted as open; see pipeline/walk_map.py for how it is written. It only ever
 * says how far one tile is from another: every line drawn still follows the walls
 * and doors that are really there.
 */
public final class WalkMap
{
	private static final String RESOURCE = "/com/b0atyguide/walk-map.bin";
	private static final int SIDE = 64;
	private static final int TILES = SIDE * SIDE;
	private static final int[] DX = {0, 1, 0, -1, 1, 1, -1, -1};
	private static final int[] DY = {1, 0, -1, 0, 1, -1, -1, 1};

	/** How far from a place that cannot be stood on somebody may still be there. */
	private static final int NEAR = 3;
	/** Ground smaller than this with no way out is a cage, a cell or the inside of a pyramid. */
	private static final int POCKET = 100;
	/** How far round such a place to look for ground that leads there. */
	private static final int AROUND = 15;

	private final Map<Integer, byte[]> squares = new HashMap<>();
	/** By where a crossing ends, since distances are worked out backwards. */
	private final Map<Integer, List<Crossing>> crossings = new HashMap<>();
	/** The same, for a level, a quest or an item. */
	private final Map<Integer, List<Crossing>> needing = new HashMap<>();
	/** Ladders, trapdoors and cave mouths, both kinds: only for a place below ground. */
	private final Map<Integer, List<Crossing>> down = new HashMap<>();
	private final Map<Integer, List<Crossing>> downNeeding = new HashMap<>();

	/** One thing to use, from the tile it is used on to the one that leads to. */
	static final class Crossing
	{
		final int fromX;
		final int fromY;
		final int toX;
		final int toY;
		/** What to use, or less than nothing for a boat. */
		final int object;

		/** How long a walk it is: one, but up the stairs and over the upper floor of a building is more. */
		final int steps;

		Crossing(int fromX, int fromY, int toX, int toY, int object, int steps)
		{
			this.steps = steps;
			this.fromX = fromX;
			this.fromY = fromY;
			this.toX = toX;
			this.toY = toY;
			this.object = object;
		}
	}

	WalkMap()
	{
	}

	/** Reads the file; a few milliseconds, so not on the game's thread. */
	static WalkMap load()
	{
		final InputStream stream = WalkMap.class.getResourceAsStream(RESOURCE);
		if (stream == null) { throw new IllegalStateException("missing " + RESOURCE); }
		final WalkMap map = new WalkMap();
		try (DataInputStream in = new DataInputStream(new BufferedInputStream(new InflaterInputStream(stream), 1 << 16)))
		{
			for (int left = in.readInt(); left > 0; left--)
			{
				final int x = in.readShort();
				final int y = in.readShort();
				final byte[] cells = new byte[TILES / 4];
				in.readFully(cells);
				map.squares.put(square(x * SIDE, y * SIDE), cells);
			}
			map.read(in, map.crossings, false);
			map.read(in, map.needing, false);
			map.read(in, map.down, false);
			map.read(in, map.downNeeding, false);
			map.read(in, map.needing, true);
			map.read(in, map.downNeeding, true);
		}
		catch (IOException ex)
		{
			throw new IllegalStateException("could not read " + RESOURCE, ex);
		}
		return map;
	}

	private void read(DataInputStream in, Map<Integer, List<Crossing>> into, boolean steps) throws IOException
	{
		for (int left = in.readInt(); left > 0; left--)
		{
			cross(into, new Crossing(in.readShort(), in.readShort(), in.readShort(), in.readShort(), in.readInt(),
				steps ? in.readInt() : 1));
		}
	}

	private static void cross(Map<Integer, List<Crossing>> into, Crossing crossing)
	{
		into.computeIfAbsent(tile(crossing.toX, crossing.toY), any -> new ArrayList<>()).add(crossing);
	}

	/** The crossings starting in a square of ground that are on the way to somewhere. */
	List<Crossing> onTheWay(Distances to, int minX, int minY, int size)
	{
		final List<Crossing> found = new ArrayList<>();
		for (Map<Integer, List<Crossing>> some : List.of(crossings, needing, down, downNeeding))
		{
			for (List<Crossing> here : some.values())
			{
				for (Crossing one : here)
				{
					if (one.fromX >= minX && one.fromY >= minY && one.fromX < minX + size && one.fromY < minY + size
						&& to.from(one.toX, one.toY) >= 0
						&& to.from(one.fromX, one.fromY) == to.from(one.toX, one.toY) + one.steps)
					{
						found.add(one);
					}
				}
			}
		}
		return found;
	}

	/** Open ground from one corner to the other, for a test. */
	void open(int minX, int minY, int maxX, int maxY)
	{
		for (int x = minX; x <= maxX; x++)
		{
			for (int y = minY; y <= maxY; y++)
			{
				final byte[] cells = squares.computeIfAbsent(square(x, y), any -> new byte[TILES / 4]);
				final int bits = (y < maxY ? 1 : 0) | (x < maxX ? 2 : 0);
				cells[at(x, y) >> 2] |= bits << ((x & 3) * 2);
			}
		}
	}

	/** A way from one tile to another, for a test. */
	void join(int fromX, int fromY, int toX, int toY, boolean needsSomething)
	{
		cross(needsSomething ? needing : crossings, new Crossing(fromX, fromY, toX, toY, 1, 1));
	}

	private static int tile(int x, int y) { return x << 16 | y; }

	private static int square(int x, int y) { return x >> 6 << 8 | y >> 6; }

	private static int at(int x, int y) { return (y & 63) * SIDE + (x & 63); }

	private boolean open(int x, int y, int bit)
	{
		final byte[] cells = x < 0 || y < 0 ? null : squares.get(square(x, y));
		return cells != null && (cells[at(x, y) >> 2] >> ((x & 3) * 2) & bit) != 0;
	}

	private boolean step(int x, int y, int dx, int dy)
	{
		if (dx == 0) { return dy > 0 ? open(x, y, 1) : open(x, y - 1, 1); }
		if (dy == 0) { return dx > 0 ? open(x, y, 2) : open(x - 1, y, 2); }
		return step(x, y, dx, 0) && step(x + dx, y, 0, dy) && step(x, y, 0, dy) && step(x, y + dy, dx, 0);
	}

	/** Something to stand on, or where a way down comes out: the Nature Grotto is all on an upper floor. */
	private boolean footing(int x, int y, boolean below)
	{
		return ground(x, y) || below && (down.containsKey(tile(x, y)) || downNeeding.containsKey(tile(x, y)));
	}

	boolean ground(int x, int y)
	{
		return open(x, y, 3) || open(x, y - 1, 1) || open(x - 1, y, 2);
	}

	/** Steps to one place, from everywhere it can be walked to. */
	static final class Distances
	{
		private final Map<Integer, short[]> steps = new HashMap<>();
		private final Set<Integer> beside = new HashSet<>();

		/** The same for the tiles of a scene. */
		PathFinder.Remaining in(int baseX, int baseY)
		{
			return new PathFinder.Remaining()
			{
				@Override
				public int from(int x, int y) { return Distances.this.from(baseX + x, baseY + y); }

				@Override
				public boolean beside(int x, int y) { return beside.contains(tile(baseX + x, baseY + y)); }
			};
		}

		/** The few tiles that are all there is to walk on around the place, or null where it is not shut in. */
		private Set<Integer> pen;

		/** Whether the place is fenced off from there: {@link #from} then leads to the fence, as near as can be. */
		boolean fencedOff(int x, int y) { return from(x, y) < 0 || pen != null && !pen.contains(tile(x, y)); }

		/** Which of several places is the nearest to walk to, by square; null where there is only one. */
		private Map<Integer, byte[]> whose;

		/** Which of the places asked for is the shortest walk from there, or negative where none can be walked to. */
		int nearest(int x, int y)
		{
			return from(x, y) < 0 ? -1 : whose == null ? 0 : whose.get(square(x, y))[at(x, y)] & 0xFF;
		}

		private boolean set(int x, int y, int distance, int place)
		{
			if (!set(x, y, distance)) { return false; }
			if (whose != null) { whose.computeIfAbsent(square(x, y), any -> new byte[TILES])[at(x, y)] = (byte) place; }
			return true;
		}

		/** Negative where there is no walking there. */
		int from(int x, int y)
		{
			final short[] cells = x < 0 || y < 0 ? null : steps.get(square(x, y));
			return cells == null ? -1 : cells[at(x, y)];
		}

		private boolean set(int x, int y, int distance)
		{
			final short[] cells = steps.computeIfAbsent(square(x, y), any ->
			{
				final short[] fresh = new short[TILES];
				Arrays.fill(fresh, (short) -1);
				return fresh;
			});
			if (cells[at(x, y)] >= 0) { return false; }
			cells[at(x, y)] = (short) Math.min(distance, Short.MAX_VALUE);
			return true;
		}
	}

	private static final class Queue
	{
		private int[] tiles = new int[1 << 16];
		private int size;

		void add(int tile)
		{
			if (size == tiles.length) { tiles = Arrays.copyOf(tiles, size * 2); }
			tiles[size++] = tile;
		}
	}

	/**
	 * Outwards from the place until everywhere that leads there is known.
	 *
	 * <p>Only places the open ways never reach are tried by the ones that need
	 * something, and the Wilderness is never on the way to anywhere outside it.
	 */
	Distances to(int toX, int toY)
	{
		final Distances found = new Distances();
		final Queue queue = new Queue();
		start(toX, toY, 0, found, queue);
		return spread(toX, toY, found, queue);
	}

	/** Steps to whichever of several places outside is the shortest walk, and which one that is. */
	Distances toNearest(List<WorldPoint> places)
	{
		final Distances found = new Distances();
		found.whose = new HashMap<>();
		final Queue queue = new Queue();
		for (int i = 0; i < places.size(); i++) { start(places.get(i).getX(), places.get(i).getY(), i, found, queue); }
		return spread(places.get(0).getX(), places.get(0).getY(), found, queue);
	}

	private void start(int toX, int toY, int place, Distances found, Queue queue)
	{
		final int before = queue.size;
		// A counter, a tree, the middle of a building: whatever ground is nearest.
		for (int ring = 0; ring <= NEAR && queue.size == before; ring++)
		{
			for (int x = toX - ring; x <= toX + ring; x++)
			{
				for (int y = toY - ring; y <= toY + ring; y++)
				{
					if (Math.max(Math.abs(x - toX), Math.abs(y - toY)) == ring && ground(x, y) && found.set(x, y, ring, place))
					{
						found.beside.add(tile(x, y));
						queue.add(tile(x, y));
					}
				}
			}
		}
	}

	private Distances spread(int toX, int toY, Distances found, Queue queue)
	{
		final boolean wild = wilderness(toX, toY);
		final boolean below = WaysOut.underground(new WorldPoint(toX, toY, 0));
		int head = 0;
		int needed = 0;
		int around = 0;
		// Where the ways that need something start, nearest first, each let in when the walk has come that far.
		final List<int[]> waiting = new ArrayList<>();
		int let = 0;
		while (true)
		{
			while (head < queue.size || let < waiting.size())
			{
				final int far = head < queue.size ? found.from(queue.tiles[head] >> 16, queue.tiles[head] & 0xFFFF) + 1
					: waiting.get(let)[0];
				for (; let < waiting.size() && waiting.get(let)[0] <= far; let++)
				{
					final int[] start = waiting.get(let);
					if (found.set(start[1] >> 16, start[1] & 0xFFFF, start[0], start[2])) { queue.add(start[1]); }
				}
				if (head == queue.size) { continue; }
				final int here = queue.tiles[head++];
				final int x = here >> 16;
				final int y = here & 0xFFFF;
				final int next = found.from(x, y) + 1;
				final int place = found.nearest(x, y);
				for (int dir = 0; dir < DX.length; dir++)
				{
					final int nx = x + DX[dir];
					final int ny = y + DY[dir];
					if (step(x, y, DX[dir], DY[dir]) && (wild || !wilderness(nx, ny)) && found.set(nx, ny, next, place))
					{
						queue.add(tile(nx, ny));
					}
				}
				follow(crossings.get(here), next, place, wild, found, queue);
				if (below) { follow(down.get(here), next, place, wild, found, queue); }
			}
			waiting.clear();
			let = 0;
			while (needed < queue.size)
			{
				final int here = queue.tiles[needed++];
				final int next = found.from(here >> 16, here & 0xFFFF) + 1;
				final int place = found.nearest(here >> 16, here & 0xFFFF);
				await(needing.get(here), next, place, wild, found, waiting);
				if (below) { await(downNeeding.get(here), next, place, wild, found, waiting); }
			}
			waiting.sort(Comparator.comparingInt(start -> start[0]));
			if (!waiting.isEmpty()) { continue; }
			// The wiki's pin for the Agility Pyramid is inside it: lead to the ground nearest to it.
			while (found.whose == null && head == queue.size && queue.size < POCKET && around < AROUND)
			{
				around++;
				if (found.pen == null)
				{
					found.pen = new HashSet<>();
					for (int i = 0; i < queue.size; i++) { found.pen.add(queue.tiles[i]); }
				}
				for (int x = toX - around; x <= toX + around; x++)
				{
					for (int y = toY - around; y <= toY + around; y++)
					{
						if (Math.max(Math.abs(x - toX), Math.abs(y - toY)) == around && footing(x, y, below)
							&& (wild || !wilderness(x, y)) && found.set(x, y, around))
						{
							found.beside.add(tile(x, y));
							queue.add(tile(x, y));
						}
					}
				}
			}
			if (head == queue.size) { return found; }
		}
	}

	private static void follow(List<Crossing> starts, int distance, int place, boolean wild, Distances found, Queue queue)
	{
		if (starts == null) { return; }
		for (Crossing start : starts)
		{
			final int x = start.fromX;
			final int y = start.fromY;
			if ((wild || !wilderness(x, y)) && found.set(x, y, distance - 1 + start.steps, place)) { queue.add(tile(x, y)); }
		}
	}

	private static void await(List<Crossing> starts, int distance, int place, boolean wild, Distances found, List<int[]> waiting)
	{
		if (starts == null) { return; }
		for (Crossing start : starts)
		{
			if ((wild || !wilderness(start.fromX, start.fromY)) && found.from(start.fromX, start.fromY) < 0)
			{
				waiting.add(new int[]{distance - 1 + start.steps, tile(start.fromX, start.fromY), place});
			}
		}
	}

	private static boolean wilderness(int x, int y)
	{
		return WaysOut.wilderness(new WorldPoint(x, y, 0));
	}
}
