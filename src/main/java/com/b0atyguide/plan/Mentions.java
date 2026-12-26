package com.b0atyguide.plan;

import com.b0atyguide.data.DoneWhen;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.SetupPart;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.Target;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Every item a step or a quest has anything to do with, for whatever reason.
 *
 * <p>Wider than {@link ItemPlan} on purpose. That one asks what an item is for; this only has to know
 * that it comes up at all, since an item wrongly called finished with is one the player throws away.
 */
final class Mentions
{
	private final Set<Integer> found = new HashSet<>();

	private Mentions() { }

	static Set<Integer> of(Step step)
	{
		final Mentions all = new Mentions();
		all.items(step.getItems());
		all.items(step.getUsesUp());
		all.items(step.getDrops());
		all.items(step.getSells());
		all.items(step.getPickUps());
		all.items(step.getPutOn());
		all.items(step.getBring());
		all.items(step.getMakes());
		all.needs(step.getQuestStopItems());
		all.requirement(step.getQuestStopCondition());
		all.instruction(step.getJourney());
		for (Step.Spawn spawn : step.getSpawns()) { all.found.addAll(spawn.getIds()); }
		if (step.getTarget() != null && Target.KIND_ITEM.equals(step.getTarget().getKind())) { all.found.addAll(step.getTarget().getIds()); }
		if (step.getTeleport() != null) { all.found.addAll(step.getTeleport().getIds()); }
		if (step.getBankPlan() != null)
		{
			all.items(step.getBankPlan().getTake());
			all.items(step.getBankPlan().getItems());
		}
		if (step.getItemGoal() != null)
		{
			all.items(step.getItemGoal().getHave());
			all.items(step.getItemGoal().getGone());
		}
		if (step.getInventoryAction() != null)
		{
			all.found.addAll(step.getInventoryAction().getHighlightIds());
			all.items(step.getInventoryAction().getConsumed());
			if (step.getInventoryAction().getProduced() != null) { all.found.addAll(step.getInventoryAction().getProduced().getIds()); }
		}
		if (step.getQuestLead() != null) { all.needs(step.getQuestLead().getItems()); }
		for (SetupPart part : step.getSetup())
		{
			all.items(part.getOrder());
			all.items(part.getRow());
		}
		all.goal(step.getDoneWhen());
		return all.found;
	}

	static Set<Integer> of(QuestHelperSteps quest)
	{
		final Mentions all = new Mentions();
		for (QuestHelperSteps.Wanted item : quest.getItems()) { all.found.add(item.getId()); }
		quest.getSteps().values().forEach(all::instruction);
		return all.found;
	}

	static Set<Integer> of(QuestHelperSteps.Instruction instruction)
	{
		final Mentions all = new Mentions();
		all.instruction(instruction);
		return all.found;
	}

	private void goal(DoneWhen goal)
	{
		if (goal == null) { return; }
		items(goal.getHave());
		items(goal.getGone());
		items(goal.getOwned());
		items(goal.getWear());
		items(goal.getOnly());
		items(goal.getNoneLeft());
		if (goal.getHaveUntil() != null) { items(goal.getHaveUntil().getHave()); }
		if (goal.getOrHolding() != null) { items(goal.getOrHolding().getHave()); }
	}

	private void instruction(QuestHelperSteps.Instruction one)
	{
		if (one == null) { return; }
		needs(one.getItems());
		found.addAll(one.getInventoryHighlightIds());
		one.getInventoryLabels().values().forEach(found::addAll);
		requirement(one.getWhen());
		one.getWhenIn().forEach(this::instruction);
	}

	private void requirement(QuestHelperSteps.Requirement one)
	{
		if (one == null) { return; }
		one.visit(part ->
		{
			if (part.getItem() != null) { found.addAll(part.getItem().getIds()); }
		});
	}

	private void items(Collection<? extends ItemRef> items) { items.forEach(item -> found.addAll(item.getIds())); }

	private void needs(Collection<QuestHelperSteps.Need> items) { items.forEach(item -> found.addAll(item.getIds())); }
}
