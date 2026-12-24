package com.b0atyguide.overlay;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DialogueMatchTest
{
	@Test
	public void punctuationDoesNotHideTheOption()
	{
		// Father Aereck in game, against the words Quest Helper recorded.
		assertTrue(DialogueHighlighter.sameWords("I'm looking for a quest.", "I'm looking for a quest!"));
	}

	@Test
	public void aDifferentOptionIsNotMatched()
	{
		assertFalse(DialogueHighlighter.sameWords("Could you tell me more about Saradomin?",
			"I'm looking for a quest!"));
		assertFalse(DialogueHighlighter.sameWords("...", "!"));
	}

	@Test
	public void aLongSpeechKeepsThePlaceInTheConversation()
	{
		int shutFor = 0;
		for (int tick = 0; tick < 50; tick++)
		{
			shutFor = DialogueHighlighter.shutAfterTick(shutFor, true);
		}
		assertEquals(1, shutFor);
	}

	@Test
	public void walkingAwayEndsTheConversation()
	{
		int shutFor = 0;
		for (int tick = 0; tick < 5; tick++)
		{
			shutFor = DialogueHighlighter.shutAfterTick(shutFor, false);
		}
		assertEquals(5, shutFor);
		assertEquals(5, DialogueHighlighter.shutAfterTick(shutFor, true));
	}
}
