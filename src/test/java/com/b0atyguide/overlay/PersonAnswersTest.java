package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/** Bank 12: three men, three vials, and the same three options from each of them. */
public class PersonAnswersTest
{
	private static final String VIALS = "d9b197cd65";
	private static final String SANFEW = "9455408cda";
	private static final int CHANCY = 1105;
	private static final int DA_VINCI = 1103;
	private static final int HOPS = 1107;

	private static final String ETHENEA = "You give him the vial of ethenea...";
	private static final String HONEY = "You give him the vial of liquid honey...";
	private static final String BROLINE = "You give him the vial of sulphuric broline...";
	private static final List<String> MENU = List.of("Select an option", ETHENEA, HONEY, BROLINE);

	private final Guide guide;

	public PersonAnswersTest() throws Exception
	{
		guide = new GuideLoader(new Gson()).loadBundled();
	}

	private Step step(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> id.equals(step.getId())).findFirst().get();
	}

	/** What is marked with this one quest at this stage and every other one not begun. */
	private String marked(String step, Set<Integer> talkingTo, String quest, int stage, List<String> menu)
	{
		final int id = guide.getQuestHelpers().get(quest).getVar().getId();
		return PersonAnswers.only(menu, PersonAnswers.of(PersonAnswers.who(step(step), talkingTo),
			guide.getQuestHelpers().values(), var -> var.getId() == id ? stage : 0));
	}

	@Test
	public void eachOfTheThreeGetsHisOwnVial()
	{
		assertEquals(HONEY, marked(VIALS, Set.of(CHANCY), "biohazard", 12, MENU));
		assertEquals(ETHENEA, marked(VIALS, Set.of(DA_VINCI), "biohazard", 12, MENU));
		assertEquals(BROLINE, marked(VIALS, Set.of(HOPS), "biohazard", 12, MENU));
	}

	@Test
	public void nothingIsMarkedWhenItIsNotKnownWhoItIs()
	{
		assertNull(marked(VIALS, Collections.emptySet(), "biohazard", 12, MENU));
		assertNull("somebody else", marked(VIALS, Set.of(1), "biohazard", 12, MENU));
	}

	@Test
	public void aStepAboutOnePersonNeedsNoTelling()
	{
		final String answer = "I've been sent to help purify the Varrock stone circle.";
		assertEquals(answer, marked(SANFEW, Collections.emptySet(), "druidicritual", 1,
			List.of(answer, "Actually, I don't need to speak to you.")));
		assertNull("not begun", marked(SANFEW, Collections.emptySet(), "druidicritual", 0, List.of(answer)));
	}

	@Test
	public void twoThatCouldBothBeRightAreLeftAlone()
	{
		assertNull(PersonAnswers.only(MENU, Set.of(HONEY, ETHENEA)));
		assertNull(PersonAnswers.only(MENU, Set.of("Yes.")));
	}

	@Test
	public void aQuestStepKeepsToWhatTheQuestAsksForNow()
	{
		final Step quest = step("dea73557d9");
		assertTrue(quest.isQuestStep());
		assertTrue(PersonAnswers.who(quest, Set.of(CHANCY)).isEmpty());
	}
}
