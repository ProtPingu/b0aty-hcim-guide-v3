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
package com.b0atyguide.path;

import java.util.Collection;
import java.util.Collections;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.events.PluginMessage;

/**
 * Knows what route Shortest Path was last asked for, by anyone, so that only one
 * line leads to a place.
 *
 * <p>Quest Helper can send its own routes there. This plugin's line to the same
 * spot then ran beside it, and a route Quest Helper asked for as it was being
 * closed stayed behind: Shortest Path draws a request a moment later but clears
 * at once, so a clear in the same moment is overtaken by the route it was for.
 *
 * <p>Client thread only.
 */
@Singleton
public final class RouteWatch
{
	private static final String NAMESPACE = "shortestpath";
	/** Two plugins rarely name the same tile for one person or door. */
	private static final int SAME_PLACE = 10;

	private WorldPoint target;
	/** Ticks until a clear is sent once more; zero when none is due. */
	private int clearIn;
	private boolean covering;
	/** Taken off the screen while the guide leads to stairs, to be asked for again after them. */
	private WorldPoint held;
	/** Ticks without stairs: a new floor takes one or two to load. */
	private int sinceStairs;
	/** The clear about to be heard is this plugin's own. */
	private boolean ownClear;
	private static final int STAIRS_OVER = 3;

	/** Every message on the bus, this plugin's own included. */
	public void onMessage(PluginMessage message)
	{
		if (!NAMESPACE.equals(message.getNamespace()))
		{
			return;
		}
		if ("clear".equals(message.getName()))
		{
			target = null;
			if (!ownClear) { held = null; }
			ownClear = false;
		}
		else if ("path".equals(message.getName()) && message.getData() != null
			&& message.getData().get("target") instanceof WorldPoint)
		{
			target = (WorldPoint) message.getData().get("target");
			clearIn = 0;
			held = null;
		}
	}

	/** The guide closed a quest this tick: a route it had just asked for is drawn after this one. */
	public void questClosed()
	{
		clearIn = target == null ? 2 : 0;
	}

	/**
	 * Once a tick.
	 *
	 * @param drawn whether Shortest Path is there to draw anything
	 * @param questRunning whether Quest Helper is open for the guide
	 * @param guideLeads whether this plugin, not Quest Helper, is showing the way
	 * @param places where the guide's own step is
	 * @param finish how near Shortest Path counts as arrived
	 * @param toStairs whether this plugin marks stairs to take and draws the way to them
	 * @return a message to send, or null
	 */
	public PluginMessage tick(boolean drawn, boolean questRunning, boolean guideLeads,
		Collection<WorldPoint> places, WorldPoint player, int finish, boolean toStairs)
	{
		covering = false;
		ownClear = false;
		sinceStairs = toStairs ? 0 : sinceStairs + 1;
		if (!drawn)
		{
			target = null;
			clearIn = 0;
			held = null;
			return null;
		}
		if (clearIn > 0 && --clearIn == 0)
		{
			return clear();
		}
		if (held != null && sinceStairs >= STAIRS_OVER)
		{
			final WorldPoint next = held;
			held = null;
			return guideLeads && near(places, next)
				? new PluginMessage(NAMESPACE, "path", Collections.singletonMap("target", next)) : null;
		}
		if (target == null)
		{
			return null;
		}
		// Right underneath the player is not there yet.
		if (player != null && player.getPlane() == target.getPlane() && distance(player, target) < finish)
		{
			// It stops drawing there, so this plugin's line takes over.
			target = null;
			return null;
		}
		if (!guideLeads || places.isEmpty())
		{
			return null;
		}
		if (near(places, target))
		{
			if (!toStairs)
			{
				covering = true;
				return null;
			}
			// It picks its own way down, which need not be the one marked: from
			// the roof of Varrock Castle it led to the ladder in one corner and
			// the mark was on the staircase in the other.
			held = target;
			target = null;
			clearIn = 1;
			return clear();
		}
		if (!questRunning)
		{
			return null;
		}
		// Quest Helper is already leading on to its next stop, and the guide
		// wants something done here first.
		target = null;
		clearIn = 1;
		return clear();
	}

	private PluginMessage clear()
	{
		ownClear = true;
		return ShortestPathBridge.clearMessage();
	}

	private static boolean near(Collection<WorldPoint> places, WorldPoint at)
	{
		return places.stream().anyMatch(place -> distance(place, at) <= SAME_PLACE);
	}

	/** Where Shortest Path's line leads, whoever asked for it, or null. */
	public WorldPoint getTarget()
	{
		return target;
	}

	/** Whether Shortest Path's line already leads where this plugin's would. */
	public boolean isCovering()
	{
		return covering;
	}

	public void reset()
	{
		target = null;
		clearIn = 0;
		covering = false;
		held = null;
		ownClear = false;
	}

	private static int distance(WorldPoint a, WorldPoint b)
	{
		return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
	}
}
