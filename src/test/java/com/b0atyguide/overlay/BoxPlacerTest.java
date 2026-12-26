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

import net.runelite.api.gameval.InterfaceID;
import java.util.ArrayList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class BoxPlacerTest
{
	private static final Rectangle SCREEN = new Rectangle(0, 0, 1000, 700);
	private static final Rectangle CHAT = new Rectangle(0, 535, 519, 165);
	private static final Rectangle SIDE = new Rectangle(760, 360, 240, 340);
	private static final List<Rectangle> TAKEN = Arrays.asList(CHAT, SIDE);

	@Test
	public void staysWhereItWasPutWhenItFits()
	{
		assertEquals(new Point(100, 400), BoxPlacer.place(new Rectangle(100, 400, 220, 100), SCREEN, TAKEN));
	}

	@Test
	public void longTextGrowsUpInsteadOfOverTheChat()
	{
		assertEquals(new Point(100, 385), BoxPlacer.place(new Rectangle(100, 476, 220, 150), SCREEN, TAKEN));
	}

	@Test
	public void movesSidewaysOffTheSidePanel()
	{
		assertEquals(new Point(540, 400), BoxPlacer.place(new Rectangle(600, 400, 220, 100), SCREEN, TAKEN));
	}

	@Test
	public void aBoxPutOnTheChatStaysThere()
	{
		assertEquals(new Point(10, 540), BoxPlacer.place(new Rectangle(10, 540, 220, 100), SCREEN, TAKEN));
	}

	private static final Dimension WIDE = new Dimension(1550, 700);

	/** Put above the character: "Complete Monks Friend" and its three more lines came down over them. */
	@Test
	public void aboveTheMiddleItGrowsUpAndToBothSides()
	{
		final Rectangle put = new Rectangle(691, 289, 168, 45);
		final Rectangle now = BoxPlacer.hold(put, new Dimension(230, 110), WIDE);
		assertEquals(put.y + put.height, now.y + now.height);
		assertEquals(put.getCenterX(), now.getCenterX(), 1);
	}

	@Test
	public void besideAndBelowTheMiddleItGrowsAwayToo()
	{
		assertEquals(new Rectangle(530, 214, 230, 90),
			BoxPlacer.hold(new Rectangle(600, 259, 160, 45), new Dimension(230, 90), WIDE));
		assertEquals(new Rectangle(800, 400, 230, 90),
			BoxPlacer.hold(new Rectangle(800, 400, 160, 45), new Dimension(230, 90), WIDE));
	}

	@Test
	public void byTheSidesItKeepsTheNearEdge()
	{
		final Dimension now = new Dimension(230, 90);
		assertEquals(new Point(10, 10), BoxPlacer.hold(new Rectangle(10, 10, 160, 45), now, WIDE).getLocation());
		assertEquals(new Point(1310, 600), BoxPlacer.hold(new Rectangle(1380, 645, 160, 45), now, WIDE).getLocation());
	}

	/** However the text goes, it comes back to exactly where it was put. */
	@Test
	public void theSameSizeIsTheSamePlace()
	{
		for (int x = 0; x <= 1390; x += 10)
		{
			for (int y = 0; y <= 655; y += 5)
			{
				final Rectangle put = new Rectangle(x, y, 160, 45);
				assertEquals(put, BoxPlacer.hold(put, put.getSize(), WIDE));
				assertTrue(new Rectangle(WIDE).contains(BoxPlacer.hold(put, new Dimension(230, 200), WIDE)));
			}
		}
	}

	@Test
	public void aBoxThatGrewUpOffTheChatStillBelongsOnIt()
	{
		assertEquals(new Point(10, 500), BoxPlacer.place(new Rectangle(10, 500, 220, 145), new Point(10, 600), SCREEN, TAKEN));
	}

	@Test
	public void theSizeIsOnlyForThePlaceItWasNotedFor()
	{
		final String saved = CurrentStepOverlay.putAs(new Point(-84, -61), new Dimension(168, 45));
		assertEquals(new Dimension(168, 45), CurrentStepOverlay.sizeWhenPut(saved, new Point(-84, -61)));
		assertNull(CurrentStepOverlay.sizeWhenPut(saved, new Point(-84, -60)));
		assertNull(CurrentStepOverlay.sizeWhenPut(null, new Point(0, 0)));
		assertNull(CurrentStepOverlay.sizeWhenPut("nonsense", new Point(0, 0)));
	}

	@Test
	public void staysPutWhenNothingIsFree()
	{
		assertEquals(new Point(5, 5), BoxPlacer.place(new Rectangle(5, 5, 900, 680), SCREEN,
			Collections.singletonList(new Rectangle(400, 300, 100, 100))));
	}

	@Test
	public void theBoxWidensWithTheText()
	{
		assertEquals(220, BoxPlacer.widthFor(300, 16, 220, 340));
		assertEquals(340, BoxPlacer.widthFor(9000, 16, 220, 340));
		final int middle = BoxPlacer.widthFor(1500, 16, 220, 340);
		assertTrue(middle > 220 && middle < 340);
	}

	/** Fixed mode, 765 by 503: the box lay across the inventory and the item counts showed through it. */
	@Test
	public void inFixedModeItStaysInTheGameView()
	{
		final Rectangle box = new Rectangle(353, 199, 306, 108);
		final Rectangle screen = new Rectangle(0, 0, 765, 503);
		final List<Rectangle> panels = Arrays.asList(new Rectangle(516, 168, 249, 335),
			new Rectangle(516, 0, 249, 168), new Rectangle(0, 338, 516, 165));
		final Rectangle there = new Rectangle(BoxPlacer.place(box, screen, panels), box.getSize());
		assertEquals(new Rectangle(210, 199, 306, 108), there);
	}

	@Test
	public void everyLayoutHasItsSidePanelListed()
	{
		final List<Integer> taken = new ArrayList<>();
		for (int id : CurrentStepOverlay.TAKEN) { taken.add(id); }
		assertTrue(taken.containsAll(Arrays.asList(InterfaceID.Toplevel.SIDE,
			InterfaceID.ToplevelOsrsStretch.SIDE_BACKGROUND, InterfaceID.ToplevelPreEoc.SIDE_BACKGROUND)));
	}
}
