package com.b0atyguide.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** "Buy 200" is two hundred bought, not two hundred carried. */
public class BuyProgressTest
{
	private static final int MIND = 558;
	private static final int MIND_PACK = 12736;
	private static final int NEWT = 221;
	private static final Map<Integer, Integer> NONE = Collections.emptyMap();

	private final BuyProgress buying = new BuyProgress();

	private static Section section(String id, String... steps)
	{
		return new Gson().fromJson("{'id':'" + id + "','title':'Bank','steps':[" + String.join(",", steps) + "]}", Section.class);
	}

	private static String runes(int ordinal, String text)
	{
		return "{'id':'s" + ordinal + "','ordinal':" + ordinal + ",'kind':'step','acquires':true,'text':'" + text
			+ "','items':[{'name':'mind runes','ids':[558],'count':200}]}";
	}

	private boolean done(Step step, Map<Integer, Integer> held)
	{
		return HeldItems.satisfied(step, buying.counted(step, held, false));
	}

	@Test
	public void whatIsCarriedAlreadyDoesNotCount()
	{
		final Section bank = section("b9", runes(1, "Buy 200 mind runes"));
		final Step step = bank.getSteps().get(0);
		buying.observe(bank, step, Map.of(MIND, 200), false, false);
		assertFalse(done(step, Map.of(MIND, 200)));
		assertEquals(List.of("200 x mind runes"), buying.stillToBuy(step, Map.of(MIND, 200)));
		buying.observe(bank, step, Map.of(MIND, 350), true, false);
		assertFalse(done(step, Map.of(MIND, 350)));
		assertEquals(List.of("50 x mind runes"), buying.stillToBuy(step, Map.of(MIND, 350)));
		buying.observe(bank, step, Map.of(MIND, 400), true, false);
		assertTrue(done(step, Map.of(MIND, 400)));
	}

	@Test
	public void packsCountAsWhatIsInThemAndOpeningOneIsNotBuyingMore()
	{
		final Section bank = section("b9", runes(1, "Buy 200 mind runes"));
		final Step step = bank.getSteps().get(0);
		buying.observe(bank, step, NONE, true, false);
		buying.observe(bank, step, Map.of(MIND_PACK, 1), true, false);
		buying.observe(bank, step, Map.of(MIND_PACK, 1), false, false);
		buying.observe(bank, step, Map.of(MIND, 100), false, false);
		buying.observe(bank, step, Map.of(MIND, 100), false, false);
		assertFalse(done(step, Map.of(MIND, 100)));
		buying.observe(bank, step, Map.of(MIND, 100, MIND_PACK, 1), true, false);
		assertTrue(done(step, Map.of(MIND, 100, MIND_PACK, 1)));
	}

	@Test
	public void theBankAndDroppedThingsAreNotPurchases()
	{
		final Section bank = section("b9", runes(1, "Buy 200 mind runes"));
		final Step step = bank.getSteps().get(0);
		buying.observe(bank, step, NONE, false, true);
		buying.observe(bank, step, Map.of(MIND, 500), false, true);
		buying.observe(bank, step, Map.of(MIND, 700), false, false);
		buying.observe(bank, step, NONE, false, false);
		buying.observe(bank, step, Map.of(MIND, 700), false, false);
		assertFalse(done(step, Map.of(MIND, 700)));
	}

	@Test
	public void castingThemDoesNotUndoTheBuying()
	{
		final Section bank = section("b9", runes(1, "Buy 200 mind runes"));
		final Step step = bank.getSteps().get(0);
		buying.observe(bank, step, Map.of(MIND, 50), true, false);
		buying.observe(bank, step, Map.of(MIND, 200), true, false);
		buying.observe(bank, step, Map.of(MIND, 200), false, false);
		buying.observe(bank, step, Map.of(MIND, 180), false, false);
		buying.observe(bank, step, Map.of(MIND, 230), true, false);
		assertTrue(done(step, Map.of(MIND, 230)));
	}

	@Test
	public void boughtBeforeTheStepComesUpCountsOnceOnly()
	{
		final Section bank = section("b9", "{'id':'a','ordinal':0,'kind':'step','text':'Talk to Betty'}",
			runes(1, "Buy 200 mind runes"), runes(2, "Buy 200 mind runes"));
		final Step talk = bank.getSteps().get(0);
		final Step first = bank.getSteps().get(1);
		final Step second = bank.getSteps().get(2);
		buying.observe(bank, talk, NONE, true, false);
		buying.observe(bank, talk, Map.of(MIND, 200), true, false);
		buying.observe(bank, first, Map.of(MIND, 200), true, false);
		assertTrue(done(first, Map.of(MIND, 200)));
		buying.observe(bank, second, Map.of(MIND, 200), true, false);
		assertFalse(done(second, Map.of(MIND, 200)));
	}

	@Test
	public void aRestartKeepsWhatWasBought()
	{
		final Section bank = section("b9", runes(1, "Buy 200 mind runes"));
		final Step step = bank.getSteps().get(0);
		buying.observe(bank, step, NONE, true, false);
		buying.observe(bank, step, Map.of(MIND, 150), true, false);
		assertTrue(buying.isDirty());
		final String saved = buying.save();
		assertFalse(buying.isDirty());
		buying.load(saved);
		buying.observe(bank, step, Map.of(MIND, 150), false, false);
		buying.observe(bank, step, Map.of(MIND, 200), true, false);
		assertTrue(done(step, Map.of(MIND, 200)));
		buying.load("nonsense");
		buying.load(null);
	}

	@Test
	public void oneOfAThingAndTotalsGoByWhatIsHeld()
	{
		final Step spade = new Gson().fromJson("{'acquires':true,'text':'Buy a Spade','items':[{'name':'Spade','ids':[952]}]}", Step.class);
		assertTrue(done(spade, Map.of(952, 1)));
		final Step total = section("b", runes(1, "Buy mind runes, 200 in total")).getSteps().get(0);
		assertTrue(done(total, Map.of(MIND, 200)));
		assertTrue(buying.stillToBuy(total, Map.of(MIND, 20)).isEmpty());
		final Step withdraw = new Gson().fromJson("{'text':'Withdraw: Coins (buy food)','withdraw':true}", Step.class);
		assertFalse(withdraw.isBuying());
	}

	/** "Buy 150 Steel Warhammers ... (150 total)": they do not stack, so they are banked on the way. */
	@Test
	public void aTotalCountsWhatWasBankedOnTheWay()
	{
		final Section bank = section("b85", "{'id':'s1','ordinal':1,'kind':'step','text':'Buy 60 Steel Warhammers (60 total)',"
			+ "'itemGoal':{'have':[{'name':'Steel warhammers and battleaxes','ids':[1339,1365],'count':60}]}}");
		final Step step = bank.getSteps().get(0);
		final Map<Integer, Integer> full = Map.of(1339, 20, 1365, 8);
		for (int trip = 1; trip <= 3; trip++)
		{
			assertEquals("before trip " + trip, 28 * (trip - 1),
				HeldItems.heldCount(step.getItemGoal().getHave().get(0), buying.counted(step, NONE, false)));
			buying.observe(bank, step, NONE, false, false);
			buying.observe(bank, step, full, true, false);
			buying.observe(bank, step, full, false, true);
			buying.observe(bank, step, NONE, false, true);
			buying.observe(bank, step, NONE, false, false);
			buying.observe(bank, step, NONE, false, false);
		}
		// Taking some back out of the bank is not buying more.
		buying.observe(bank, step, full, false, true);
		assertEquals(84, HeldItems.heldCount(step.getItemGoal().getHave().get(0), buying.counted(step, full, false)));
		// Whoever has them all in the bag as notes is done as well.
		assertEquals(99, HeldItems.heldCount(step.getItemGoal().getHave().get(0), buying.counted(step, Map.of(1339, 99), false)));
	}
}
