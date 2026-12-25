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
package com.b0atyguide.overlay;

import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.Target;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * What to say to the person a step sends the player to, as the quests under way have it.
 *
 * <p>"Give Chancy the Honey, Da Vinci Ethenea &amp; Hops Sulphuric Broline" is the
 * guide's own line and not "do Biohazard", so nothing about the quest is on
 * screen, and the same three options come up with each of the three men. Quest
 * Helper has the answer for each of them at the stage the quest is at.
 */
final class PersonAnswers
{
	/** As deep as a branch may nest; the data is generated, and a cycle in it must not hang. */
	private static final int MAX_NESTING = 8;

	private PersonAnswers()
	{
	}

	/**
	 * Whose answers count: the one being talked to, if the step names them.
	 *
	 * <p>Of several people only that one's, because the others' answers are wrong
	 * for them. A step about one person has nobody to mix them up with.
	 *
	 * @param talkingTo ids of the npc in the conversation, empty if unknown
	 */
	static Set<Integer> who(Step step, Set<Integer> talkingTo)
	{
		final Target target = step == null || step.isQuestStep() ? null : step.getTarget();
		if (target == null || !Target.KIND_NPC.equals(target.getKind()))
		{
			return Collections.emptySet();
		}
		final Set<Integer> named = new HashSet<>(target.getIds());
		if (target.getNames().size() < 2)
		{
			return named;
		}
		named.retainAll(talkingTo);
		return named;
	}

	/** Every option the quests under way have for this person at the stage they are at. */
	static Set<String> of(Set<Integer> who, Collection<QuestHelperSteps> quests,
		ToIntFunction<QuestHelperSteps.Var> progress)
	{
		final Set<String> said = new LinkedHashSet<>();
		if (who.isEmpty())
		{
			return said;
		}
		for (QuestHelperSteps quest : quests)
		{
			final int value = quest.getVar() == null ? 0 : progress.applyAsInt(quest.getVar());
			// Nothing at 0: the guide says so itself where it wants a quest started.
			if (value > 0)
			{
				collect(quest.at(value), who, said, 0);
			}
		}
		return said;
	}

	private static void collect(QuestHelperSteps.Instruction instruction, Set<Integer> who, Set<String> said,
		int depth)
	{
		if (instruction == null || depth > MAX_NESTING)
		{
			return;
		}
		if (instruction.isNpc() && !Collections.disjoint(instruction.getIds(), who))
		{
			said.addAll(instruction.getDialogue());
		}
		for (QuestHelperSteps.Instruction branch : instruction.getWhenIn())
		{
			collect(branch, who, said, depth + 1);
		}
	}

	/** The one option on screen that is among them, or null if it is none or more than one. */
	static String only(List<String> visible, Set<String> said)
	{
		String found = null;
		for (String shown : visible)
		{
			if (said.stream().noneMatch(wanted -> DialogueHighlighter.sameWords(shown, wanted)))
			{
				continue;
			}
			if (found != null && !DialogueHighlighter.sameWords(found, shown))
			{
				return null;
			}
			found = shown;
		}
		return found;
	}
}
