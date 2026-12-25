/*
 * Copyright (c) 2026, Previn <https://github.com/previns>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.b0atyguide.quest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class QuestGuideTest
{
	private static final class Fake implements QuestGuide.Helper
	{
		private Object open;
		private int starts;
		private boolean refuses;

		@Override
		public Object find(String key)
		{
			return "unknown".equals(key) ? null : key;
		}

		@Override
		public Object selected()
		{
			return open;
		}

		@Override
		public void start(Object quest)
		{
			starts++;
			open = refuses ? null : quest;
		}

		@Override
		public void stop()
		{
			open = null;
		}
	}

	private final Fake helper = new Fake();
	private final QuestGuide guide = new QuestGuide(null);

	private void ticks(String key, int count) throws Exception
	{
		for (int i = 0; i < count; i++) { guide.follow(key, helper); }
	}

	@Test
	public void opensOnTheQuestAndClosesWhereTheGuideGetsOff() throws Exception
	{
		ticks("watchtower", 2);
		assertEquals("watchtower", helper.open);
		assertTrue(guide.isGuiding());
		ticks("watchtower", 50);
		assertEquals("more of the same quest leaves it running", 1, helper.starts);
		ticks(null, 1);
		assertNull(helper.open);
		assertFalse(guide.isGuiding());
	}

	@Test
	public void leavesAQuestThePlayerPicked() throws Exception
	{
		ticks("watchtower", 2);
		helper.open = "cooksassistant";
		ticks("watchtower", 20);
		assertFalse(guide.isGuiding());
		ticks(null, 1);
		assertEquals("cooksassistant", helper.open);
	}

	@Test
	public void staysClosedOnceThePlayerClosesIt() throws Exception
	{
		ticks("watchtower", 2);
		helper.open = null;
		ticks("watchtower", 50);
		assertNull(helper.open);
		ticks("regicide", 2);
		assertEquals("the next quest opens again", "regicide", helper.open);
	}

	@Test
	public void triesAgainAfterALoginButNotForever() throws Exception
	{
		helper.refuses = true;
		ticks("watchtower", 100);
		assertEquals(4, helper.starts);
		guide.forget();
		helper.refuses = false;
		ticks("watchtower", 2);
		assertTrue(guide.isGuiding());
	}

	@Test
	public void anUnknownQuestClosesTheLastOne() throws Exception
	{
		ticks("watchtower", 2);
		ticks("unknown", 3);
		assertNull(helper.open);
		assertFalse(guide.isGuiding());
	}

	/** The guide forgets which quest is open on a world hop; Quest Helper keeps it open. */
	@Test
	public void closesItsQuestAfterAWorldHop() throws Exception
	{
		ticks("gertrudescat", 5);
		guide.forget();
		ticks(null, 1);
		assertNull(helper.open);
	}

	/** Quest Helper opens a quest itself on "You've started a new quest", just as the guide gets off. */
	@Test
	public void closesAQuestThatOpenedItselfAsTheGuideLeft() throws Exception
	{
		ticks("shieldofarravphoenixgang", 5);
		ticks(null, 1);
		helper.open = "shieldofarravphoenixgang";
		ticks(null, 1);
		assertNull(helper.open);
		helper.open = "shieldofarravblackarmgang";
		ticks(null, 1);
		assertNull("it picks a gang at random", helper.open);
	}

	@Test
	public void theNextQuestReplacesTheOneThatCameBack() throws Exception
	{
		ticks("gertrudescat", 5);
		ticks("childrenofthesun", 5);
		assertEquals("childrenofthesun", helper.open);
		helper.open = "gertrudescat";
		ticks("childrenofthesun", 2);
		assertEquals("childrenofthesun", helper.open);
		assertTrue(guide.isGuiding());
	}

	@Test
	public void aQuestPickedLaterOnStays() throws Exception
	{
		ticks("gertrudescat", 5);
		ticks(null, 30);
		helper.open = "gertrudescat";
		ticks(null, 30);
		assertEquals("gertrudescat", helper.open);
		helper.open = "cooksassistant";
		ticks(null, 5);
		assertEquals("cooksassistant", helper.open);
	}

	@Test
	public void quest_names_match_however_they_are_written()
	{
		assertEquals("recipefordisasterskrachuglogwee",
			QuestGuide.keyOf("RECIPE_FOR_DISASTER_SKRACH_UGLOGWEE"));
	}

	@Test
	public void saysOnceThatItClosedAQuest() throws ReflectiveOperationException
	{
		final Fake helper = new Fake();
		final QuestGuide guide = new QuestGuide(null);
		guide.follow("a", helper);
		guide.follow("a", helper);
		assertFalse(guide.takeClosed());
		guide.follow(null, helper);
		assertTrue(guide.takeClosed());
		assertFalse(guide.takeClosed());
	}
}
