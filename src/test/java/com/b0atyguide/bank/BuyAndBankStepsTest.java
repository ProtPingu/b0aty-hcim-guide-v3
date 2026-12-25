package com.b0atyguide.bank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.DoneProgress;
import com.b0atyguide.progress.ItemGoalProgress;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/** Bank 13 at Shantay Pass, one purchase and one deposit at a time, on the guide as it ships. */
public class BuyAndBankStepsTest
{
	private static final int SHIRT = 1833;
	private static final int ROBE = 1835;
	private static final int BOOTS = 1837;
	private static final int BAR = 2349;
	private static final int ROPE = 954;
	private Guide guide;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			guide = new Gson().fromJson(reader, Guide.class);
		}
	}

	private Step step(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> id.equals(one.getId())).findFirst().get();
	}

	private static Map<Integer, Integer> amounts(int... pairs)
	{
		final Map<Integer, Integer> map = new HashMap<>();
		for (int i = 0; i < pairs.length; i += 2) { map.put(pairs[i], pairs[i + 1]); }
		return map;
	}

	@Test
	public void theOtherRobePiecesStayMarkedOnceOneIsBought()
	{
		final Step robes = step("98144bce9f");
		assertEquals(new HashSet<>(Arrays.asList(SHIRT, ROBE, BOOTS)), ShopOverlay.wantedIds(robes, amounts()));
		assertEquals(new HashSet<>(Arrays.asList(ROBE, BOOTS)), ShopOverlay.wantedIds(robes, amounts(SHIRT, 1)));
		assertEquals(Collections.singleton(BOOTS), ShopOverlay.wantedIds(robes, amounts(SHIRT, 1, ROBE, 1)));
		assertTrue(ShopOverlay.wantedIds(robes, amounts(SHIRT, 1, ROBE, 1, BOOTS, 1)).isEmpty());
	}

	private static boolean worn(DoneProgress progress, Map<Integer, Integer> held, Map<Integer, Integer> worn)
	{
		return progress.observe(null, false, false, held, worn, skill -> 0, var -> false);
	}

	@Test
	public void theRobesTickOnceAllThreeAreWorn()
	{
		final DoneProgress progress = new DoneProgress();
		progress.watch(step("98144bce9f"));
		final Map<Integer, Integer> all = amounts(SHIRT, 1, ROBE, 1, BOOTS, 1);
		assertFalse("in the bag", worn(progress, all, amounts()));
		assertFalse("two of three", worn(progress, all, amounts(SHIRT, 1, ROBE, 1)));
		assertTrue(worn(progress, all, all));
	}

	private BankAdvice advice(int... held)
	{
		final Map<Integer, Integer> bag = amounts(held);
		return new BankAdvice(step("3cfe17d57b").getBankPlan(), bag.keySet(), bag, null, Collections.emptySet(), (id, kinds) -> false);
	}

	@Test
	public void sevenBarsAreMarkedAndThreeStay()
	{
		final BankAdvice full = advice(BAR, 10, ROPE, 10, 995, 500);
		assertTrue(full.isDeposit(BAR));
		assertEquals("Bank 7", full.depositWord(BAR));
		assertTrue(full.isDeposit(ROPE));
		assertEquals("Deposit", full.depositWord(ROPE));
		assertFalse("coins stay", full.isDeposit(995));
		assertFalse("not the button that empties the bag", full.isDepositInventory());
		assertEquals("Bank 2", advice(BAR, 5).depositWord(BAR));
		assertFalse("the three to keep", advice(BAR, 3).isDeposit(BAR));
	}

	@Test
	public void theBarsAndRopesTickOnceBanked()
	{
		final Step bank = step("3cfe17d57b");
		final ItemGoalProgress progress = new ItemGoalProgress();
		assertFalse(progress.observe(bank, amounts(BAR, 10, ROPE, 10), false, false));
		assertFalse("bank opened", progress.observe(bank, amounts(BAR, 10, ROPE, 10), false, true));
		assertFalse("ropes only", progress.observe(bank, amounts(BAR, 10), false, true));
		assertFalse("one bar too many", progress.observe(bank, amounts(BAR, 4), false, true));
		assertTrue(progress.observe(bank, amounts(BAR, 3), false, true));
	}

	/** "Waterskin (4)" is four doses. It said "chat 4". */
	@Test
	public void dosesAreNotThingsToSay()
	{
		for (String id : Arrays.asList("7d794cbb18", "2c4a8a5d46", "889f52ce1c", "34d0e98d73", "b04d8a76bf", "70c7dd131d"))
		{
			assertTrue(id, step(id).getDialogue().isEmpty());
		}
		assertFalse("Talk to Gertrude (1)", step("f6037a3008").getDialogue().isEmpty());
	}

	/** "Buy Full Inventory of Balls of wool": the mark went after the first of them. */
	@Test
	public void aFullInventoryIsMarkedUntilTheBagIsFull()
	{
		final Step wool = step("047a850f65");
		assertEquals(27, ShopOverlay.left(wool, amounts(), amounts(), 1759, 27));
		assertEquals(26, ShopOverlay.left(wool, amounts(1759, 1), amounts(), 1759, 26));
		assertEquals(Collections.singleton(1759), ShopOverlay.wantedIds(wool, amounts(1759, 26), amounts(), 1));
		assertTrue(ShopOverlay.wantedIds(wool, amounts(1759, 27), amounts(), 0).isEmpty());
		final Step pies = step("e3bfd4594a");
		assertEquals("room for the fish pie", 26, ShopOverlay.left(pies, amounts(), amounts(), 7178, 27));
		assertEquals(1, ShopOverlay.left(pies, amounts(), amounts(), 7188, 27));
		assertEquals(20, ShopOverlay.left(pies, amounts(7188, 1, 7178, 6), amounts(), 7178, 20));
	}

	/** One orange and one lemon are cut; the others go in the Fruit Blast whole. */
	@Test
	public void oneOfEachFruitIsToBeCut()
	{
		final com.b0atyguide.data.InventoryAction cut = step("bc3925ef6c").getInventoryAction();
		assertTrue(cut.isValid());
		assertFalse(cut.isSettled(2108, amounts(2108, 2, 2102, 3)));
		assertTrue("the second orange stays whole", cut.isSettled(2108, amounts(2108, 1, 2112, 1, 2102, 3)));
		assertFalse("the lemon is still to do", cut.isSettled(2102, amounts(2108, 1, 2112, 1, 2102, 3)));
		assertFalse("the knife", cut.isSettled(946, amounts(2112, 1, 2106, 1)));
	}

	/** The crew are sold from at their own docks, not at Trader Stan's in Port Sarim. */
	@Test
	public void theCharterCrewHaveTheirDocks()
	{
		for (String id : Arrays.asList("ec0ec38436", "1fb97fe8d2", "aa8cb771cd", "afa3c4c833", "c8cda31515", "9cf3457fbf"))
		{
			assertTrue(id, step(id).getSellers().stream().anyMatch(one ->
				"Trader Crewmember".equals(one.getName()) && one.getPoints().contains(Arrays.asList(2673, 3144, 0))));
			assertEquals(id, 2, step(id).getSellers().size());
		}
	}

	@Test
	public void drinksBoughtByTalkingHaveTheirAnswer()
	{
		assertEquals(Collections.singletonList("Can I have some Greenman's Ale?"), step("1363dba5ff").getAnswers());
		for (String id : Arrays.asList("f830715aa3", "a105dbea91", "e3d67fad7b", "3761ed8759", "92e1d8872d"))
		{
			assertFalse(id, step(id).getAnswers().isEmpty());
		}
	}
}
