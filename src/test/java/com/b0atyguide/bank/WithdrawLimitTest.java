package com.b0atyguide.bank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** Only as many as the step asks for leave the bank. */
public class WithdrawLimitTest
{
	private static final int COINS = 995;
	private static final int BEER = 1917;
	private static final int WINE = 1993;
	private static final int FEATHER = 314;
	private static final List<Integer> STACKS = Arrays.asList(COINS, FEATHER);

	private static WithdrawLimit limit(Step step, int... idsAndAmounts)
	{
		final Map<Integer, Integer> carried = new HashMap<>();
		for (int i = 0; i < idsAndAmounts.length; i += 2) { carried.put(idsAndAmounts[i], idsAndAmounts[i + 1]); }
		return new WithdrawLimit(step, carried, STACKS::contains);
	}

	private static Step step(String slots, String take)
	{
		return new Gson().fromJson("{'text':'Withdraw'," + slots + "'bankPlan':{'loadout':true,'take':[" + take + "]}}",
			Step.class);
	}

	@Test
	public void oneBeerAtBankThree() throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		final Step step = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> "8428f25589".equals(one.getId())).findFirst().get();
		assertEquals("Withdraw: Coins, Bones, Beer (3 Inventory Spaces)", step.getText());
		final WithdrawLimit limit = limit(step);
		assertTrue("three things in three spaces", limit.isSure(BEER));
		assertFalse(limit.isTooMany(BEER, 1));
		assertTrue(limit.isTooMany(BEER, 5));
		assertTrue("typing a number is never one", limit.isTooMany(BEER, WithdrawLimit.ANY));
		assertFalse("coins without a number are the player's to judge", limit.isTooMany(COINS, 100000));
		assertFalse("not on the list", limit.isTooMany(WINE, 28));
		assertTrue("has one", limit(step, BEER, 1).isTooMany(BEER, 1));
		assertEquals(4, limit(step, BEER, 5).surplus(BEER));
		assertEquals(0, limit(step, BEER, 1).surplus(BEER));
		assertEquals("Take 1", new BankAdvice(step.getBankPlan(), Collections.emptySet(), Collections.emptyMap(),
			null, Collections.emptySet(), (id, kinds) -> false).within(limit).takeWord(BEER));
	}

	@Test
	public void aNumberInTheGuideIsTheMost()
	{
		final Step step = step("", "{'name':'Jug of wine','ids':[1993],'count':10},{'name':'Feather','ids':[314],'count':50}");
		assertFalse(limit(step).isTooMany(WINE, 10));
		assertFalse("typing ten is how to take ten", limit(step).isTooMany(WINE, WithdrawLimit.ANY));
		assertFalse(limit(step, WINE, 4).isTooMany(WINE, 6));
		assertTrue(limit(step, WINE, 4).isTooMany(WINE, 10));
		assertTrue(limit(step).isTooMany(FEATHER, 51));
	}

	@Test
	public void withoutANumberOrSpacesItOnlyAsks()
	{
		final WithdrawLimit limit = limit(step("", "{'name':'Beer','ids':[1917]}"));
		assertTrue(limit.isTooMany(BEER, 5));
		assertFalse(limit.isSure(BEER));
		assertEquals("nothing to put back on a guess", 0, limit(step("", "{'name':'Beer','ids':[1917]}"), BEER, 5).surplus(BEER));
		assertFalse("four spaces for two things leaves room for more", limit(
			step("'inventorySlots':4,", "{'name':'Coins','ids':[995]},{'name':'Beer','ids':[1917]}")).isSure(BEER));
	}

	@Test
	public void allAndAtLeastHaveNoMost()
	{
		assertNull(limit(step("", "{'name':'Beer','ids':[1917],'all':true}")).total(BEER));
		assertNull(limit(step("", "{'name':'Beer','ids':[1917],'count':10,'atLeast':true}")).total(BEER));
		assertNull("on two lines", limit(step("", "{'name':'Beer','ids':[1917],'count':1},{'name':'Drink','ids':[1917,1993],'count':2}")).total(BEER));
	}

	@Test
	public void theBanksOwnWords()
	{
		assertEquals(1, WithdrawLimit.asked("Withdraw-1", 90, 28));
		assertEquals(5, WithdrawLimit.asked("Withdraw-5", 90, 28));
		assertEquals("no more than there are", 1, WithdrawLimit.asked("Withdraw-5", 1, 28));
		assertEquals("no more than fit", 3, WithdrawLimit.asked("Withdraw-All", 90, 3));
		assertEquals(89, WithdrawLimit.asked("Withdraw-All-but-1", 90, Integer.MAX_VALUE));
		assertEquals(1500, WithdrawLimit.asked("Withdraw-1,500", 9000, Integer.MAX_VALUE));
		assertEquals(WithdrawLimit.ANY, WithdrawLimit.asked("Withdraw-X", 90, 28));
		assertEquals(0, WithdrawLimit.asked("Examine", 90, 28));
		assertEquals(0, WithdrawLimit.asked("Deposit-All", 90, 28));
	}

	@Test
	public void clicksFasterThanTheGameAreCounted()
	{
		final BankHelper.JustTook took = new BankHelper.JustTook();
		assertEquals(0, took.counted(BEER, 0, 100));
		took.took(BEER, 1, 0, 100);
		assertEquals("clicked, not here yet", 1, took.counted(BEER, 0, 100));
		assertEquals("arrived, and not counted twice", 1, took.counted(BEER, 1, 101));
		assertEquals("never came, so forget it", 0, took.counted(BEER, 0, 104));
	}
}
