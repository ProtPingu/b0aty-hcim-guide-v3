package com.b0atyguide.bank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.BankPlan;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

public class BankAdviceTest
{
	private static final int COINS = 995;
	private static final int WINE = 1993;
	private static final int SPADE = 952;
	private static final int ROPE = 954;

	private static final int SHARK = 385;
	private static final BankAdvice.ItemKinds KINDS = (id, kinds) -> id == SHARK && kinds.contains("food");

	private static BankPlan plan(String json)
	{
		final BankPlan plan = new Gson().fromJson(json.replace('\'', '"'), BankPlan.class);
		assertTrue(json, plan.isValid());
		return plan;
	}

	private static Map<Integer, Integer> amounts(int... pairs)
	{
		final Map<Integer, Integer> map = new HashMap<>();
		for (int i = 0; i < pairs.length; i += 2) { map.put(pairs[i], pairs[i + 1]); }
		return map;
	}

	private static BankAdvice advice(BankPlan plan, Map<Integer, Integer> held, Integer... keep)
	{
		return new BankAdvice(plan, held.keySet(), held, null, new HashSet<>(Arrays.asList(keep)), KINDS);
	}

	private static final String LIST =
		"'take':[{'name':'Coins','ids':[995]},{'name':'Jug of wine','ids':[1993],'count':10}]";

	@Test
	public void saysHowManyAreStillToTake()
	{
		final BankPlan plan = plan("{'loadout':true," + LIST + "}");
		assertEquals("Take 10", advice(plan, amounts()).takeWord(WINE));
		assertEquals("Take", advice(plan, amounts()).takeWord(COINS));
		assertEquals("Take 7", advice(plan, amounts(WINE, 3)).takeWord(WINE));
		assertEquals("Withdraw 7 x Jug of wine", advice(plan, amounts(WINE, 3)).takeDescription(WINE));
		assertNull("enough of it", advice(plan, amounts(WINE, 10)).takeWord(WINE));
		assertNull("not on the list", advice(plan, amounts()).takeWord(SPADE));
		assertFalse(advice(plan, amounts(COINS, 5, WINE, 9)).isStocked());
		assertTrue(advice(plan, amounts(COINS, 5, WINE, 10)).isStocked());
	}

	@Test
	public void depositsWhatAWholeLoadoutDoesNotList()
	{
		final BankAdvice advice = advice(plan("{'loadout':true," + LIST + "}"),
			amounts(COINS, 5, SPADE, 1, ROPE, 1), ROPE);
		assertTrue(advice.isDeposit(SPADE));
		assertFalse("on the list", advice.isDeposit(COINS));
		assertFalse("a later step uses it", advice.isDeposit(ROPE));
		assertFalse("not carried", advice.isDeposit(WINE));
		assertFalse("the button would bank the coins too", advice.isDepositInventory());
	}

	@Test
	public void aTopUpLeavesTheInventoryAlone()
	{
		assertFalse(advice(plan("{" + LIST + "}"), amounts(SPADE, 1)).hasDeposits());
	}

	@Test
	public void nothingIsUnneededWhileTheListIsPartlyThePlayersChoice()
	{
		final BankAdvice advice = advice(plan("{'loadout':true,'open':['Food']," + LIST + "}"),
			amounts(SPADE, 1));
		assertFalse(advice.hasDeposits());
		assertEquals(Collections.singletonList("Food"), advice.getOpen());
	}

	@Test
	public void theRestCanGoWhenTheChoiceCanBeTold()
	{
		final BankPlan plan = plan("{'loadout':true,'open':['Food'],'openKinds':[['food']]," + LIST + "}");
		final BankAdvice advice = advice(plan, amounts(SPADE, 1, SHARK, 2));
		assertTrue(advice.isDeposit(SPADE));
		assertFalse("it is food", advice.isDeposit(SHARK));
		assertTrue(advice.isChosen());
		assertFalse("no food yet", advice(plan, amounts(SPADE, 1)).isChosen());
	}

	@Test
	public void withdrawNothingIsAnEmptyLoadout()
	{
		final BankPlan plan = plan("{'loadout':true}");
		assertTrue(advice(plan, amounts(SPADE, 1)).isDepositInventory());
		assertTrue(advice(plan, amounts()).isStocked());
	}

	@Test
	public void depositAllLightsTheButton()
	{
		final BankPlan plan = plan("{'deposit':'all'}");
		assertTrue(advice(plan, amounts(SPADE, 1, ROPE, 1)).isDepositInventory());
		assertFalse("nothing to deposit", advice(plan, amounts()).isDepositInventory());
	}

	@Test
	public void exceptionsAndNamedItemsAreRespected()
	{
		final BankAdvice except = advice(
			plan("{'deposit':'except','items':[{'name':'Coins','ids':[995]}]}"), amounts(COINS, 5, SPADE, 1));
		assertTrue(except.isDeposit(SPADE));
		assertFalse(except.isDeposit(COINS));
		assertFalse(except.isDepositInventory());

		final BankAdvice named = advice(
			plan("{'deposit':'items','items':[{'name':'Spade','ids':[952]}]}"), amounts(COINS, 5, SPADE, 1));
		assertTrue(named.isDeposit(SPADE));
		assertFalse(named.isDeposit(COINS));
	}

	@Test
	public void takingAllNeedsTheBankToHaveNoneLeft()
	{
		final BankPlan plan = plan("{'take':[{'name':'Jug of wine','ids':[1993],'all':true}]}");
		final Map<Integer, Integer> held = amounts(WINE, 5);
		final Set<Integer> none = Collections.emptySet();
		assertEquals("Take all", new BankAdvice(plan, held.keySet(), held, amounts(WINE, 2), none, KINDS).takeWord(WINE));
		assertFalse("bank not seen yet", new BankAdvice(plan, held.keySet(), held, null, none, KINDS).isStocked());
		assertTrue(new BankAdvice(plan, held.keySet(), held, amounts(WINE, 0), none, KINDS).isStocked());
	}

	/** "14x Lockpick, 36x Noted Lockpick": notes count as the item, but not for both lines. */
	@Test
	public void aNotedLineIsNotMetByTheOther()
	{
		final BankPlan plan = plan("{'take':[{'name':'Spade','ids':[952],'count':14},"
			+ "{'name':'Spade (noted)','ids':[952],'count':36,'noted':true}]}");
		assertFalse(advice(plan, amounts(SPADE, 36)).isStocked());
		assertEquals("Take 14", advice(plan, amounts(SPADE, 36)).takeWord(SPADE));
		assertTrue(advice(plan, amounts(SPADE, 50)).isStocked());
	}

	@Test
	public void aChoiceOrADepositAloneIsNothingToTake()
	{
		assertTrue(advice(plan("{'open':['Food'],'openKinds':[['food']]}"), amounts()).isNothingToTake());
		assertTrue(advice(plan("{'deposit':'all'}"), amounts()).isNothingToTake());
		assertFalse(advice(plan("{'loadout':true}"), amounts()).isNothingToTake());
		assertFalse(advice(plan("{" + LIST + "}"), amounts()).isNothingToTake());
	}

	@Test
	public void anUnusablePlanIsRefused()
	{
		for (String bad : new String[]{"{}", "{'deposit':'except'}", "{'deposit':'some'}",
			"{'deposit':'all','items':[{'name':'Coins','ids':[995]}]}", "{'take':[{'name':'Food'}]}"})
		{
			assertFalse(bad, new Gson().fromJson(bad.replace('\'', '"'), BankPlan.class).isValid());
		}
	}
}
