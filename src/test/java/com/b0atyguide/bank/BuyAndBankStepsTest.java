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
}
