package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.QuestHelperSteps;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

/** Options are marked by the guide too while Quest Helper runs the quest. */
public class QuestDialogueTest
{
	private static final int BEER = 1917;

	private static QuestHelperSteps.Instruction harlow(Map<Integer, Integer> held) throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		return guide.getQuestHelpers().get("vampyreslayer").at(2).now(new WorldPoint(3222, 3398, 0), held,
			new QuestHelperSteps.Vars()
			{
				@Override
				public int varbit(int id) { return 0; }

				@Override
				public int varplayer(int id) { return 2; }
			});
	}

	@Test
	public void harlowGetsHisBeer() throws Exception
	{
		final List<String> said = harlow(Collections.singletonMap(BEER, 1)).getDialogue();
		assertEquals(1, said.size());
		assertTrue("the game writes it with a comma",
			DialogueHighlighter.sameWords("Yes, here you go.", said.get(0)));
	}

	@Test
	public void withoutABeerTheBartenderComesFirst() throws Exception
	{
		assertTrue(harlow(Collections.emptyMap()).getDialogue().get(0).contains("finest ale"));
	}

	@Test
	public void theQuestSpeaksWhenTheGuideShowsNothing() throws Exception
	{
		final QuestHelperSteps.Instruction quest = harlow(Collections.singletonMap(BEER, 1));
		final QuestHelperSteps.Instruction own = harlow(Collections.emptyMap());
		assertSame(quest, DialogueHighlighter.speaking(null, quest));
		assertSame(own, DialogueHighlighter.speaking(own, quest));
		assertNull(DialogueHighlighter.speaking(null, null));
	}

	/** The guide's text says (3,1); Quest Helper takes the first. Only its words are gone by. */
	@Test
	public void romeoIsAnsweredTheWayQuestHelperAnswersHim() throws Exception
	{
		final List<String> said = new GuideLoader(new Gson()).loadBundled().getQuestHelpers()
			.get("romeojuliet").at(0).getDialogue();
		assertTrue(said.stream().anyMatch(one -> DialogueHighlighter.sameWords("Yes, I have seen her actually!", one)));
		assertTrue(said.stream().noneMatch(one -> DialogueHighlighter.sameWords("Perhaps I could help to find her for you?", one)));
	}
}
