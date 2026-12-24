package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

/** When what is carried proves a step done, and when it does not. */
public class ItemGoalProgressTest
{
	private static final int DAGGER = 1205;
	private static final int SPADE = 952;
	private final ItemGoalProgress progress = new ItemGoalProgress();

	private static Step step(String goal)
	{
		return new Gson().fromJson("{\"itemGoal\":" + goal.replace('\'', '"') + "}", Step.class);
	}

	private boolean see(Step step, boolean bank, int... ids)
	{
		final Map<Integer, Integer> held = new HashMap<>();
		for (int id : ids) { held.merge(id, 1, Integer::sum); }
		return progress.observe(step, held, ids.length == 0, bank);
	}

	@Test
	public void sellingAndBuyingTicksOnlyWhenBothAreDone()
	{
		final Step step = step("{'gone':[{'name':'Dagger','ids':[1205]}],'have':[{'name':'Spade','ids':[952]}]}");
		assertFalse(see(step, false, DAGGER));
		assertFalse("sold, not bought", see(step, false));
		assertFalse("bought, not sold", see(step, false, DAGGER, SPADE));
		assertTrue(see(step, false, SPADE));
		progress.clear();
		assertTrue("already done when the client starts", see(step, false, SPADE));
	}

	@Test
	public void droppingNeedsTheItemToHaveBeenCarried()
	{
		final Step step = step("{'gone':[{'name':'Dagger','ids':[1205]}]}");
		assertFalse("never had it", see(step, false));
		assertFalse(see(step, false, DAGGER));
		assertTrue(see(step, false));
	}

	@Test
	public void bankingIsNotDropping()
	{
		final Step step = step("{'gone':[{'name':'Dagger','ids':[1205]}]}");
		assertFalse(see(step, false, DAGGER));
		assertFalse(see(step, true, DAGGER));
		assertFalse(see(step, true));
		assertFalse(see(step, false));
	}

	@Test
	public void depositingIsWhenTheStepSaysSo()
	{
		final Step step = step("{'gone':[{'name':'Dagger','ids':[1205]}],'deposit':true}");
		assertFalse(see(step, true, DAGGER));
		assertTrue(see(step, true));
	}

	@Test
	public void depositAllNeedsABankAndSomethingToDeposit()
	{
		final Step step = step("{'empty':true}");
		assertFalse("nothing to deposit", see(step, true));
		assertFalse(see(step, false, SPADE));
		assertFalse("emptied away from a bank", see(step, false));
		assertFalse(see(step, true, SPADE));
		assertTrue(see(step, true));
	}

	@Test
	public void withdrawingWaitsForTheBankToClose()
	{
		final Step step = step("{'have':[{'name':'Spade','ids':[952]}],'afterBank':true}");
		assertFalse(see(step, true, SPADE));
		assertTrue(see(step, false, SPADE));
	}

	@Test
	public void theNextStepStartsAfresh()
	{
		final Step first = step("{'gone':[{'name':'Dagger','ids':[1205]}]}");
		assertFalse(see(first, false, DAGGER));
		assertFalse(see(step("{'gone':[{'name':'Dagger','ids':[1205]}]}"), false));
	}
}
