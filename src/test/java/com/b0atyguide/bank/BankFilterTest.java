package com.b0atyguide.bank;

import static org.junit.Assert.*;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.Set;
import org.junit.Test;

/** What the button in the bank leaves showing. */
public class BankFilterTest
{
	private static final Set<Integer> NONE = Collections.emptySet();

	private static Step step(String json)
	{
		return new Gson().fromJson(json.replace('\'', '"'), Step.class);
	}

	@Test
	public void aWithdrawStepShowsItsOwnListAndTheQuests()
	{
		final Step step = step("{'bankPlan':{'take':[{'name':'Rope','ids':[954]}]}}");
		assertEquals(Set.of(954, 7), BankHelper.neededIds(step, Set.of(7), Set.of(1, 2), Set.of(3)));
	}

	@Test
	public void anyOtherStepShowsWhatIsStillToComeOut()
	{
		final Step deposit = step("{'bankPlan':{'deposit':'all'}}");
		assertEquals(Set.of(1, 2, 3), BankHelper.neededIds(deposit, NONE, Set.of(1, 2), Set.of(3)));
		assertEquals(Set.of(1), BankHelper.neededIds(step("{}"), NONE, Set.of(1), NONE));
	}

	@Test
	public void nothingNeededIsNothingToShow()
	{
		assertTrue(BankHelper.neededIds(step("{}"), NONE, NONE, NONE).isEmpty());
	}
}
