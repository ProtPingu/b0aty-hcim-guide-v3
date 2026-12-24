package com.b0atyguide.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.SetupPart;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/** The guide's own step: coins first, runes on top, placeholders, PIN, Count Check. */
public class SetupProgressTest
{
	private static final int COINS = 995;
	private static final int AIR = 556;
	private static final int MIND = 558;
	private static final int SHRIMPS = 315;
	private static final Set<Integer> NOTHING = Collections.emptySet();

	private final SetupProgress progress = new SetupProgress();
	private Step step;
	private int placeholders;

	@Before
	public void load() throws Exception
	{
		for (Section section : new GuideLoader(new Gson()).loadBundled().getSections())
		{
			for (Step each : section.getSteps())
			{
				if (each.getId().equals("a90bd856f8")) { step = each; }
			}
		}
		assertNotNull(step);
		assertEquals(5, step.getSetup().size());
	}

	private static SetupProgress.Bank bank(Integer... slots)
	{
		return new SetupProgress.Bank(new ArrayList<>(Arrays.asList(slots)), NOTHING);
	}

	private SetupPart see(SetupProgress.Bank bank, boolean pin)
	{
		return progress.observe(step, varbit -> placeholders, bank, NOTHING, pin);
	}

	private SetupPart part(int index) { return step.getSetup().get(index); }

	@Test
	public void eachPartWaitsForTheOneBeforeIt()
	{
		assertEquals("bank not opened", part(0), see(null, false));
		assertEquals(part(0), see(bank(SHRIMPS, COINS, AIR, MIND), false));
		assertEquals(part(1), see(bank(COINS, SHRIMPS, 1, 2, 3, 4, 5, 6, AIR, MIND), false));
		assertEquals(part(2), see(bank(COINS, AIR, MIND, SHRIMPS), false));
		placeholders = 1;
		assertEquals(part(3), see(bank(COINS, AIR, MIND, SHRIMPS), false));
		assertEquals("the PIN is remembered", part(4), see(bank(COINS, AIR, MIND), true));
		assertEquals(part(4), see(bank(COINS, AIR, MIND), false));
		progress.heard(step, "Count Check|Then let us begin...");
		assertEquals(part(4), see(bank(COINS, AIR, MIND), false));
		progress.heard(step, "Count Check|Wonderful! You have passed my checks!");
		assertNull("all done", see(bank(COINS, AIR, MIND), false));
	}

	@Test
	public void pointsAtTheItemAndTheSlot()
	{
		final SetupProgress.Move coins = SetupProgress.nextMove(part(0), bank(SHRIMPS, COINS));
		assertEquals("Coins", coins.getItem().getName());
		assertEquals(0, coins.getSlot());
		final SetupProgress.Move rune =
			SetupProgress.nextMove(part(1), bank(COINS, AIR, 1, 2, 3, 4, 5, 6, MIND));
		assertEquals("Mind rune", rune.getItem().getName());
		assertEquals("the first slot no rune is in", 2, rune.getSlot());
	}

	@Test
	public void coinsStillInTheBagAreNotInTheBank()
	{
		assertEquals(part(0), progress.observe(step, varbit -> 0, bank(SHRIMPS),
			new HashSet<>(Collections.singletonList(COINS)), false));
	}

	@Test
	public void whatWasDoneSurvivesALogin()
	{
		placeholders = 1;
		see(bank(COINS, AIR, MIND), true);
		final List<String> remembered = progress.takeChanges();
		assertNull("only once", progress.takeChanges());
		final SetupProgress later = new SetupProgress();
		later.load(remembered);
		assertEquals(part(4), later.observe(step, varbit -> 1, null, NOTHING, false));
	}

	@Test
	public void thePartDecidesWhoTheStepIsAbout()
	{
		step.setSetupNow(part(0));
		assertNull(step.getTarget());
		assertTrue(step.isBanking());
		step.setSetupNow(part(4));
		assertEquals("Count Check", step.getTarget().getName());
		assertEquals(Collections.singletonList("Yes please."), step.getSetupNow().getDialogue());
	}
}
