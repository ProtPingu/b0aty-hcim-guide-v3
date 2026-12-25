package com.b0atyguide.bank;

import static org.junit.Assert.*;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import org.junit.Test;

/** What is ringed in the inventory, and the word that goes on it. */
public class DropHighlightTest
{
	private final ItemHighlightTargets targets = new ItemHighlightTargets();

	private static Step step(String json)
	{
		return new Gson().fromJson(json.replace('\'', '"'), Step.class);
	}

	/** "Complete the quest (Use page on Kharedst's Memoirs)" is the quest first, and its items are marked too. */
	@Test
	public void aWholeQuestStillMarksWhatTheQuestNeeds()
	{
		final String use = "'inventoryAction':{'kind':'interact','highlightIds':[21760]}";
		assertFalse(WithdrawOverlay.questMarksItems(step("{" + use + "}")));
		assertTrue(WithdrawOverlay.questMarksItems(step("{'questFollow':true," + use + "}")));
		assertTrue(WithdrawOverlay.questMarksItems(step("{}")));
	}

	@Test
	public void ringsOnlyWhatTheCurrentStepSaysToPartWith()
	{
		final Step step = step("{'drops':[{'name':'Jug','ids':[1935,1937]}],'sells':[{'name':'Silk','ids':[950]}]}");
		assertEquals("Drop", targets.partWord(step, 1935));
		assertEquals("Drop", targets.partWord(step, 1937));
		assertEquals("Sell", targets.partWord(step, 950));
		assertNull(targets.partWord(step, 995));
		assertNull("a drop is not a recipe input", targets.useWord(step, 1935));
		assertNull(targets.partWord(step("{}"), 1935));
		assertNull(targets.partWord(null, 1935));
	}

	@Test
	public void aStepSaysItsOwnVerb()
	{
		assertEquals("Read", targets.useWord(
			step("{'text':'read the book','inventoryAction':{'kind':'interact','highlightIds':[7]}}"), 7));
		assertEquals("Use", targets.useWord(
			step("{'text':'Make Soft Clay','inventoryAction':{'kind':'recipe','highlightIds':[7]}}"), 7));
	}

	@Test
	public void aWordOfItsOwnBeatsTheSentence()
	{
		assertEquals("Destroy", targets.useWord(
			step("{'text':'Destroy the lamp.','inventoryAction':{'kind':'interact','highlightIds':[7]}}"), 7));
		assertEquals("Use", targets.useWord(
			step("{'text':'Light a fire & use the chompy','inventoryAction':{'kind':'interact','word':'Use','highlightIds':[7]}}"), 7));
	}

	@Test
	public void aQuestItemWithNoKnownVerbIsStillRinged()
	{
		final QuestHelperSteps.Instruction instruction = new Gson().fromJson(
			"{\"inventoryHighlightIds\":[1,2],\"inventoryLabels\":{\"Use\":[1]}}",
			QuestHelperSteps.Instruction.class);
		assertEquals("Use", targets.questWord(instruction, 1));
		assertEquals(ItemHighlightTargets.NO_WORD, targets.questWord(instruction, 2));
		assertNull(targets.questWord(instruction, 3));
		assertNull(targets.questWord(null, 1));
	}

	@Test
	public void aLongInstructionIsWrappedAndItsArrowsAreNotTags()
	{
		final String wrapped = ItemDescription.wrap("Ardy Cloak -> CKS and then walk a very long way north to the church");
		assertTrue(wrapped, wrapped.contains("</br>"));
		assertFalse(wrapped, wrapped.contains("->"));
	}

	@Test
	public void anItemAlreadyTakenIsNotToBeTaken()
	{
		assertEquals("Wear", ItemHighlightTargets.wordFor("Take Leather Gloves on the table inside his house & wield"));
		assertEquals("Drink", ItemHighlightTargets.wordFor("On Floor 3, if you take 3 or more damage, drink a wine"));
		assertEquals("Bury", ItemHighlightTargets.wordFor("Take as many bones as possible & bury"));
		assertEquals("Use", ItemHighlightTargets.wordFor("Make 4 regular Birdhouses"));
	}
}
