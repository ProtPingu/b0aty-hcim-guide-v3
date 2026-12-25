package com.b0atyguide.data;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import org.junit.BeforeClass;
import org.junit.Test;

/** The Witch's House shed: each move that leads the experiment into the corner, by where it stands. */
public class ShedFightTest
{
	private static final int[] CORNER = {2937, 3466};
	private static final int[] SOUTH = {2937, 3465};
	private static final int[] PAST = {2937, 3464};
	private static final int[] SAFE = {2936, 3465};

	private static Guide guide;

	@BeforeClass
	public static void load() throws Exception
	{
		guide = new GuideLoader(new Gson()).loadBundled();
	}

	private static String shown(int form, int[] it, int[] you)
	{
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int id)
			{
				return 0;
			}

			@Override
			public int varplayer(int id)
			{
				return id == 226 ? 5 : 0;
			}

			@Override
			public boolean here(String kind, List<Integer> ids, List<List<Integer>> zone)
			{
				return "npc".equals(kind) && ids.contains(form) && (zone.isEmpty() || zone.stream().anyMatch(b ->
					b.get(0) <= it[0] && it[0] <= b.get(3) && b.get(1) <= it[1] && it[1] <= b.get(4)));
			}
		};
		final QuestHelperSteps.Instruction now = guide.getQuestHelpers().get("witchshouse").at(5)
			.now(new WorldPoint(you[0], you[1], 0), Collections.emptyMap(), vars);
		assertEquals(Integer.valueOf(11), now.getPanel());
		return now.getTileSays() + " " + now.getTiles();
	}

	private static String says(String words, int[] at)
	{
		return words + " " + Arrays.asList(Arrays.asList(at[0], at[1], 0));
	}

	@Test
	public void eachMoveFollowsTheExperiment()
	{
		for (int form : new int[]{3996, 3997})
		{
			assertEquals(says("1. Stand here", CORNER), shown(form, new int[]{2935, 3463}, new int[]{2935, 3461}));
			assertEquals(says("1. Stand here", CORNER), shown(form, SAFE, CORNER));
			assertEquals(says("2. Run here", PAST), shown(form, SOUTH, CORNER));
			assertEquals(says("3. Walk under it", SOUTH), shown(form, SOUTH, PAST));
			assertEquals(says("3. Wait here", SOUTH), shown(form, SOUTH, SOUTH));
			assertEquals(says("1. Stand here", CORNER), shown(form, SAFE, SOUTH));
			assertEquals(says("Safe spot", SAFE), shown(form, CORNER, SOUTH));
			assertEquals(says("Safe spot", SAFE), shown(form, CORNER, SAFE));
		}
	}

	@Test
	public void theBigFormsUseTheSouthWall()
	{
		for (int form : new int[]{3998, 3999})
		{
			assertEquals(says("Safe spot", new int[]{2936, 3459}), shown(form, new int[]{2935, 3462}, SAFE));
		}
	}
}
