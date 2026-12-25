package com.b0atyguide.bank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class FetchTest
{
	private static final int AMULET = 552;
	private static final Map<Integer, Integer> NOTHING = Map.of();
	private static final Step COFFIN = new Gson().fromJson(
		"{'bring':[{'name':'Ghostspeak amulet','ids':[552,4250],'wear':true}]}", Step.class);
	private static final Step PLAIN = new Gson().fromJson("{}", Step.class);

	private static QuestHelperSteps.Instruction quest(String items)
	{
		return new Gson().fromJson("{'items':" + items + "}", QuestHelperSteps.Instruction.class);
	}

	@Test
	public void theAmuletIsAskedForBeforeTheBankHasBeenSeen()
	{
		final List<Fetch> wanted = Fetch.of(COFFIN, null, NOTHING, null);
		assertEquals(1, wanted.size());
		assertEquals("Ghostspeak amulet", wanted.get(0).getName());
		assertEquals("Take", wanted.get(0).getWord());
		assertTrue(Fetch.of(COFFIN, null, Map.of(4250, 1), null).isEmpty());
	}

	@Test
	public void theQuestDoesNotAskForItTwice()
	{
		final QuestHelperSteps.Instruction quest = quest("[{'name':'Ghostspeak amulet','count':1,'ids':[552]}]");
		assertEquals(1, Fetch.of(COFFIN, quest, NOTHING, Map.of(AMULET, 1)).size());
	}

	@Test
	public void whatTheQuestNeedsIsOnlyFetchedFromABankThatHasIt()
	{
		final QuestHelperSteps.Instruction quest = quest("[{'name':'Bucket of milk','count':3,'ids':[1927]}]");
		assertTrue(Fetch.of(PLAIN, quest, NOTHING, null).isEmpty());
		assertTrue(Fetch.of(PLAIN, quest, NOTHING, Map.of(1927, 0)).isEmpty());
		final List<Fetch> wanted = Fetch.of(PLAIN, quest, Map.of(1927, 1), Map.of(1927, 5));
		assertEquals("2 x Bucket of milk", wanted.get(0).getName());
		assertEquals("Take 2", wanted.get(0).getWord());
		assertTrue(Fetch.of(PLAIN, quest, Map.of(1927, 3), Map.of(1927, 5)).isEmpty());
	}

	@Test
	public void carriedIsNotWorn()
	{
		assertEquals("Ghostspeak amulet", Fetch.toPutOn(COFFIN, Map.of(AMULET, 1), NOTHING));
		assertNull(Fetch.toPutOn(COFFIN, NOTHING, Map.of(AMULET, 1)));
		assertNull(Fetch.toPutOn(COFFIN, NOTHING, NOTHING));
		assertEquals("Wear", new ItemHighlightTargets().useWord(COFFIN, AMULET));
	}

	@Test
	public void theStaffComesOutOfTheBankAndGoesOn()
	{
		final Step step = new Gson().fromJson("{'putOn':[{'name':'Staff of air','ids':[1381]},"
			+ "{'name':'Leather gloves','ids':[1059]}]}", Step.class);
		assertNull("nothing taken out yet", Fetch.toPutOn(step, NOTHING, NOTHING));
		assertEquals("Staff of air, Leather gloves",
			Fetch.toPutOn(step, Map.of(1381, 1, 1059, 1), NOTHING));
		assertEquals("Leather gloves", Fetch.toPutOn(step, Map.of(1059, 1), Map.of(1381, 1)));
		assertNull(Fetch.toPutOn(step, NOTHING, Map.of(1381, 1, 1059, 1)));
	}

	@Test
	public void aFairyRingWantsTheStaffInHand()
	{
		final Step ring = new Gson().fromJson("{'fairyRing':'AJR'}", Step.class);
		assertEquals("Dramen staff", Fetch.toPutOn(ring, Map.of(772, 1), NOTHING));
		assertNull(Fetch.toPutOn(ring, NOTHING, Map.of(772, 1)));
		assertNull("without one there is nothing to put on", Fetch.toPutOn(ring, NOTHING, NOTHING));
		assertNull(Fetch.toPutOn(PLAIN, Map.of(772, 1), NOTHING));
	}
}
