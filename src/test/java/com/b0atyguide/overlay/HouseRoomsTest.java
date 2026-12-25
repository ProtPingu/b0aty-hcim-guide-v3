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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.Test;

public class HouseRoomsTest
{
	private static final Set<List<Integer>> PORTAL = ImmutableSet.of(Arrays.asList(6, 6));

	@Test
	public void theGardenHasToBeNorthOfThePortal()
	{
		final List<Integer> north = Arrays.asList(0, 1);
		assertTrue(HouseRooms.stands(north, PORTAL, ImmutableSet.of(Arrays.asList(6, 7))));
		assertFalse(HouseRooms.stands(north, PORTAL, ImmutableSet.of(Arrays.asList(6, 5))));
		assertFalse(HouseRooms.stands(north, ImmutableSet.of(), ImmutableSet.of(Arrays.asList(6, 7))));
	}

	@Test
	public void aRoomWithNoSideMayBeAnywhere()
	{
		assertTrue(HouseRooms.stands(null, ImmutableSet.of(), ImmutableSet.of(Arrays.asList(1, 1))));
		assertFalse(HouseRooms.stands(null, PORTAL, ImmutableSet.of()));
	}

	@Test
	public void aRoomIsEightTilesAcross()
	{
		assertEquals(HouseRooms.roomAt(48, 55), HouseRooms.roomAt(55, 48));
		assertEquals(Arrays.asList(7, 6), HouseRooms.roomAt(56, 55));
	}
}
