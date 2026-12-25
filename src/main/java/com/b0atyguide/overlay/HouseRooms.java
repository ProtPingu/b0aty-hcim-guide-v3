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

import com.b0atyguide.data.DoneWhen;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.coords.LocalPoint;

/** Which rooms stand in the player's house, told by the furniture and hotspots in them. */
@Singleton
public final class HouseRooms
{
	/** The exit portal every house has, whose room the others are counted from. */
	static final int PORTAL = 4525;
	/** Rooms are eight tiles across and keep to the map's own grid. */
	private static final int TILES = 8;

	private final Client client;

	@Inject
	HouseRooms(Client client)
	{
		this.client = client;
	}

	public boolean has(DoneWhen.Room wanted)
	{
		final Set<List<Integer>> portals = new HashSet<>();
		final Set<List<Integer>> rooms = new HashSet<>();
		SceneObjects.forEach(client, object ->
		{
			if (object == null) { return; }
			final LocalPoint at = object.getLocalLocation();
			if (object.getId() == PORTAL) { portals.add(roomAt(at.getSceneX(), at.getSceneY())); }
			if (wanted.getIds().contains(object.getId())) { rooms.add(roomAt(at.getSceneX(), at.getSceneY())); }
		});
		return stands(wanted.getSide(), portals, rooms);
	}

	static List<Integer> roomAt(int sceneX, int sceneY)
	{
		return Arrays.asList(sceneX / TILES, sceneY / TILES);
	}

	/** Whether any of the rooms is where it should be, seen from a portal. */
	static boolean stands(List<Integer> side, Set<List<Integer>> portals, Set<List<Integer>> rooms)
	{
		return side == null ? !rooms.isEmpty() : portals.stream().anyMatch(portal ->
			rooms.contains(Arrays.asList(portal.get(0) + side.get(0), portal.get(1) + side.get(1))));
	}
}
