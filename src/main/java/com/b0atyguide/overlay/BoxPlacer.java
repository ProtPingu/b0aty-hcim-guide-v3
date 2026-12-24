/*
 * Copyright (c) 2026, Previn <https://github.com/previns>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.b0atyguide.overlay;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps a box that grows with its text off the parts of the screen in use.
 *
 * <p>A box is held by its top left corner, so more text pushes it down into
 * whatever is below: put it above the chat and one long step covers the chat.
 */
final class BoxPlacer
{
	private BoxPlacer()
	{
	}

	/**
	 * Where to draw the box, moved as little as possible.
	 *
	 * <p>A corner the player put on top of something is a choice, so that thing
	 * is not avoided.
	 */
	static Point place(Rectangle box, Rectangle screen, List<Rectangle> taken)
	{
		final List<Rectangle> avoid = new ArrayList<>();
		for (Rectangle area : taken)
		{
			if (!area.contains(box.getLocation())) { avoid.add(area); }
		}
		if (clear(box, avoid) && screen.contains(box)) { return box.getLocation(); }

		// Every place that just clears something, plus straight up and across.
		final List<Integer> xs = new ArrayList<>();
		final List<Integer> ys = new ArrayList<>();
		xs.add(box.x);
		ys.add(box.y);
		xs.add(screen.x + screen.width - box.width);
		ys.add(screen.y + screen.height - box.height);
		for (Rectangle area : avoid)
		{
			xs.add(area.x - box.width);
			xs.add(area.x + area.width);
			ys.add(area.y - box.height);
			ys.add(area.y + area.height);
		}
		Point best = null;
		long nearest = Long.MAX_VALUE;
		for (int x : xs)
		{
			for (int y : ys)
			{
				final Rectangle there = new Rectangle(x, y, box.width, box.height);
				final long far = Math.abs((long) x - box.x) + Math.abs((long) y - box.y);
				if (far < nearest && screen.contains(there) && clear(there, avoid))
				{
					nearest = far;
					best = there.getLocation();
				}
			}
		}
		return best == null ? box.getLocation() : best;
	}

	/** Wide enough that a long step stays a box and not a column. */
	static int widthFor(long textPixels, int lineHeight, int least, int most)
	{
		// Three times as wide as it is tall.
		final int wanted = (int) Math.ceil(Math.sqrt(3.0 * textPixels * lineHeight));
		return Math.max(least, Math.min(most, wanted));
	}

	private static boolean clear(Rectangle box, List<Rectangle> avoid)
	{
		return avoid.stream().noneMatch(box::intersects);
	}
}
