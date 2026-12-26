package com.b0atyguide.plan;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.QuestHelperSteps;
import com.google.gson.Gson;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** A quest that looks in the bank has to be told what was in it once it is shut, so those items are noted. */
public class BankMemoryTest
{
	private static Set<Integer> looksFor(Guide guide, String quest)
	{
		final Set<Integer> found = new HashSet<>();
		final QuestHelperSteps steps = guide.getQuestHelpers().get(quest);
		steps.getSteps().values().forEach(one -> one.bankedItems(found));
		return found;
	}

	@Test
	public void whatAQuestCountsInTheBankIsKnown() throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		assertTrue(looksFor(guide, "waterfallquest").containsAll(Set.of(295, 296)));
		assertTrue(looksFor(guide, "dragonslayeri").containsAll(Set.of(1535, 1536, 1537, 1538)));
	}
}
