package com.b0atyguide.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.Quest;
import org.junit.BeforeClass;
import org.junit.Test;

/** Wrongly saying an item can go is what must not happen. */
public class LeftoversTest
{
	private static Guide guide;
	private static JsonObject raw;
	private static Leftovers leftovers;
	private static List<Step> steps;
	private static List<String> places;

	@BeforeClass
	public static void read() throws Exception
	{
		guide = new GuideLoader(new Gson()).loadBundled();
		raw = new Gson().fromJson(new InputStreamReader(
			LeftoversTest.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8), JsonObject.class);
		leftovers = new Leftovers(guide);
		steps = new ArrayList<>();
		places = new ArrayList<>();
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				steps.add(step);
				places.add(section.getDisplayLabel());
			}
		}
	}

	private static Leftovers.Facts quest(String name, String... actions) { return new Leftovers.Facts(name, actions, false, 0); }

	private static Leftovers.Facts goods(String name, long price, String... actions) { return new Leftovers.Facts(name, actions, true, price); }

	private static Leftovers.Left judge(int id, Leftovers.Facts facts, String bank)
	{
		return leftovers.judge(id, facts, places.indexOf(bank), quest -> true);
	}

	@Test
	public void aQuestItemGoesOnceItsQuestIsDone()
	{
		final Leftovers.Left left = judge(290, quest("Research package"), "Bank 17");
		assertEquals("Rune Mysteries is done", left.getWhy());
		assertTrue(left.isQuest());
		assertNull("the game says it is not", leftovers.judge(290, quest("Research package"), places.indexOf("Bank 17"), quest -> false));
		assertNull("the guide is not past it", judge(290, quest("Research package"), "Bank 1"));
	}

	@Test
	public void everyQuestThatUsesItHasToBeDone()
	{
		final int at = places.indexOf("Bank 17");
		assertNull("Animal Magnetism has its notes too", leftovers.judge(291, quest("Research notes"), at, quest -> quest == Quest.RUNE_MYSTERIES));
	}

	@Test
	public void whatTheGuideUsesLaterStays()
	{
		// Ratcatchers, long after the Clock Tower.
		assertNull(judge(24, quest("Rat poison"), "Bank 18"));
		assertNull("a spade", judge(952, goods("Spade", 3), "Bank 17"));
	}

	@Test
	public void toolsAndSuppliesAndTeleportsStay()
	{
		final String end = places.get(places.size() - 1);
		assertNull("no step says so, but bracelets are made later", judge(11065, goods("Bracelet mould", 5), "Bank 17"));
		assertNull(judge(1540, goods("Anti-dragon shield", 20, "Wield"), end));
		assertNull(judge(5509, quest("Small pouch", "Fill", "Empty"), end));
		assertNull(judge(8009, goods("Falador teleport", 500, "Break"), end));
		assertNull(judge(6714, quest("Holy wrench"), end));
		assertNull("a quest's reward to wear", judge(35, quest("Excalibur", "Wield"), end));
		assertNull("nobody knows it", judge(4151, goods("Abyssal whip", 1), end));
	}

	@Test
	public void whatIsWorthMoneyStays()
	{
		final Leftovers.Left left = judge(1005, goods("White apron", 2), "Bank 17");
		assertNotNull(left);
		assertTrue(left.isCheap(1));
		assertFalse(left.isCheap(10_000));
	}

	@Test
	public void everyQuestIsKnownToRuneLite()
	{
		for (String helper : guide.getQuestHelpers().keySet()) { assertNotNull(helper, Leftovers.questOf(helper)); }
	}

	/** A new field for items in the guide's data has to be looked at as well. */
	@Test
	public void noItemOfAStepIsOverlooked()
	{
		int at = 0;
		for (JsonElement section : raw.getAsJsonArray("sections"))
		{
			for (JsonElement step : section.getAsJsonObject().getAsJsonArray("steps"))
			{
				final Set<Integer> there = new HashSet<>();
				gather(step.getAsJsonObject(), there);
				final Set<Integer> seen = Mentions.of(steps.get(at));
				there.removeAll(seen);
				assertTrue(steps.get(at).getId() + " " + steps.get(at).getText() + " " + there, there.isEmpty());
				at++;
			}
		}
	}

	private static final Set<String> NOT_ITEMS = Set.of("sellers", "approach", "departures", "npc", "room", "vars", "var", "anyVars", "here", "travel");

	private static void gather(JsonObject from, Set<Integer> into)
	{
		final String kind = from.has("kind") ? from.get("kind").getAsString() : "item";
		if ("item".equals(kind) && from.has("ids")) { from.getAsJsonArray("ids").forEach(id -> into.add(id.getAsInt())); }
		from.entrySet().forEach(entry ->
		{
			if (NOT_ITEMS.contains(entry.getKey())) { return; }
			if ("inventoryHighlightIds".equals(entry.getKey()) || "highlightIds".equals(entry.getKey()))
			{
				entry.getValue().getAsJsonArray().forEach(id -> into.add(id.getAsInt()));
			}
			else if (entry.getValue().isJsonObject()) { gather(entry.getValue().getAsJsonObject(), into); }
			else if (entry.getValue().isJsonArray())
			{
				final JsonArray list = entry.getValue().getAsJsonArray();
				list.forEach(one -> { if (one.isJsonObject()) { gather(one.getAsJsonObject(), into); } });
			}
		});
	}

	@Test
	public void theBankFindsThem()
	{
		final com.b0atyguide.bank.GuideBankSearch search = new com.b0atyguide.bank.GuideBankSearch(guide);
		assertEquals("none yet", false, search.matches("not needed", 290));
		search.setLeftovers(Set.of(290));
		assertEquals(true, search.matches("Not needed", 290));
		assertEquals(true, search.matches("leftovers", 290));
		assertEquals(false, search.matches("not needed", 952));
		assertNull("any other search is the game's own", search.matches("rope", 290));
	}
}
