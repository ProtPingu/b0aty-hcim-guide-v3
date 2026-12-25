package com.b0atyguide.bank;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.GuideLoader;
import com.google.gson.Gson;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

/** What is ringed in an open shop. */
public class ShopOverlayTest
{
	private static final int KIT = 28136;

	private static Step step(String json)
	{
		return new Gson().fromJson(json.replace('\'', '"'), Step.class);
	}

	@Test
	public void theForestryKitIsRingedUntilItIsBought() throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		Step forester = null;
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps()) { if ("f46e24b9c3".equals(step.getId())) { forester = step; } }
		}
		assertNotNull(forester);
		assertEquals(Set.of(KIT), ShopOverlay.wantedIds(forester, Collections.emptyMap()));
		assertTrue(ShopOverlay.wantedIds(forester, Map.of(KIT, 1)).isEmpty());
	}

	/** "Trade Oronwen 2x Red, Yellow, Blue, Green dye" buys without saying buy. */
	@Test
	public void whatIsTradedForIsRingedToo() throws Exception
	{
		for (Section section : new GuideLoader(new Gson()).loadBundled().getSections())
		{
			for (Step step : section.getSteps())
			{
				if ("2111f18d93".equals(step.getId()))
				{
					assertEquals(Set.of(1763, 1765, 1767, 1771), ShopOverlay.wantedIds(step, Map.of()));
					assertEquals(Set.of(1767, 1771), ShopOverlay.wantedIds(step, Map.of(1763, 2, 1765, 2, 1767, 1)));
				}
				// Death runes for a cat are handed over, not bought.
				if ("4f815e118d".equals(step.getId())) { assertEquals(Set.of(), ShopOverlay.wantedIds(step, Map.of())); }
			}
		}
	}

	@Test
	public void aGoalSettlesWhatIsStillToBuy()
	{
		final Step step = step("{'target':{'name':'Cake tin','kind':'item','ids':[1887]},"
			+ "'itemGoal':{'have':[{'name':'Cake tin','ids':[1887]},{'name':'Egg','ids':[1944],'count':2}]}}");
		assertEquals(Set.of(1887, 1944), ShopOverlay.wantedIds(step, Map.of(1944, 1)));
		assertEquals("bought, so not ringed as the target either",
			Set.of(1944), ShopOverlay.wantedIds(step, Map.of(1887, 1)));
	}

	@Test
	public void aNameHasToBeTheWholeName()
	{
		final Set<String> names = Set.of("Forestry kit");
		assertTrue(ShopOverlay.matches(KIT, null, Set.of(KIT), Collections.emptySet()));
		assertTrue(ShopOverlay.matches(-1, "<col=ff981f>Forestry kit</col>", Set.of(KIT), names));
		assertFalse(ShopOverlay.matches(-1, "Forestry kit upgrade", Set.of(KIT), names));
		assertFalse(ShopOverlay.matches(-1, "", Set.of(KIT), names));
	}

	@Test
	public void aRowScrolledAwayIsNotRinged()
	{
		final Rectangle list = new Rectangle(0, 100, 200, 100);
		assertNull(ShopOverlay.inView(new Rectangle(0, 210, 200, 30), list));
		assertEquals(new Rectangle(0, 180, 200, 20), ShopOverlay.inView(new Rectangle(0, 180, 200, 30), list));
		assertEquals(new Rectangle(0, 210, 200, 30), ShopOverlay.inView(new Rectangle(0, 210, 200, 30), null));
	}
}
