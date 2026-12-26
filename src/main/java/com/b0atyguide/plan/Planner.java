package com.b0atyguide.plan;

import com.b0atyguide.B0atyGuideConfig;
import com.b0atyguide.bank.BankHelper;
import com.b0atyguide.bank.WithdrawTracker;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.look.Look;
import com.b0atyguide.progress.Progress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;

/**
 * What the plugin knows of the account beyond the step it is on: what is in the bank, what is still
 * wanted later, and how long each bank took. On the client thread, all of it.
 */
@Singleton
public class Planner
{
	public static final String BANK_KEY = "bankSeen";
	public static final String TIME_KEY = "bankTime";
	/** Between saves of the time, in ticks: a minute, which is the most that closing the client can lose. */
	private static final int SAVE_EVERY = 100;
	private static final Pattern SELL = Pattern.compile("Sell[ -](\\d+)");
	private static final String KEEP = " (keep ";

	private final Client client;
	private final B0atyGuideConfig config;
	private final ConfigManager configManager;
	private final WithdrawTracker withdrawTracker;
	private final BankHelper bankHelper;
	private final ItemManager itemManager;

	private final PlayTime time = new PlayTime();
	private final Map<Integer, Integer> bank = new HashMap<>();
	private Map<Integer, Integer> owned = Collections.emptyMap();
	/** The reading of the bag last looked at. It is a new one each time, and comes a little after the change. */
	private Map<Integer, Integer> carried;
	private Guide guide;
	private ItemPlan plan;
	/** What the quests look for in the bank. */
	private final Set<Integer> asked = new HashSet<>();
	private Leftovers leftovers;
	/** What has been looked at since the player last moved on; nothing to say is null. */
	private final Map<Integer, Leftovers.Left> judged = new HashMap<>();
	private List<Leftovers.Left> left = Collections.emptyList();
	/** A quest once finished stays so, and asking runs a script. */
	private final Set<Quest> finished = EnumSet.noneOf(Quest.class);
	private final Set<Quest> unfinished = EnumSet.noneOf(Quest.class);
	private boolean bankWasOpen;
	private String account;
	private boolean bankKnown;
	private boolean bankDirty;
	private boolean changed;
	private int at = -1;
	private int sinceSave;
	private BagCheck bag;

	@Inject
	Planner(Client client, B0atyGuideConfig config, ConfigManager configManager, WithdrawTracker withdrawTracker,
		BankHelper bankHelper, ItemManager itemManager)
	{
		this.client = client;
		this.config = config;
		this.configManager = configManager;
		this.withdrawTracker = withdrawTracker;
		this.bankHelper = bankHelper;
		this.itemManager = itemManager;
	}

	/** Null when the plugin stops. */
	public void setGuide(Guide guide)
	{
		this.guide = guide;
		plan = guide == null ? null : new ItemPlan(guide);
		asked.clear();
		if (guide != null)
		{
			guide.getQuestHelpers().values().forEach(quest -> quest.getSteps().values().forEach(one -> one.bankedItems(asked)));
		}
		leftovers = guide == null ? null : new Leftovers(guide);
		forget();
	}

	/** Whose bank and time this is; null for nobody, once logged out. */
	public void load(String account)
	{
		if (account != null && account.equals(this.account)) { return; }
		save();
		this.account = account;
		final String seen = account == null ? null
			: configManager.getConfiguration(B0atyGuideConfig.GROUP, account, BANK_KEY);
		bankKnown = seen != null;
		bank.clear();
		Counts.read(seen).forEach((id, count) ->
		{
			try { bank.put(Integer.parseInt(id), count); }
			catch (NumberFormatException ignored) { /* not an item */ }
		});
		time.load(account == null ? null : configManager.getConfiguration(B0atyGuideConfig.GROUP, account, TIME_KEY));
		bankDirty = false;
		sinceSave = 0;
		at = -1;
		owned = Collections.emptyMap();
		finished.clear();
		forget();
		bag = null;
		changed = true;
	}

	/** Write down what is not saved yet, for the account it belongs to. */
	public void save()
	{
		if (account == null) { return; }
		if (bankDirty) { configManager.setConfiguration(B0atyGuideConfig.GROUP, account, BANK_KEY, Counts.write(bank)); }
		if (time.isDirty()) { configManager.setConfiguration(B0atyGuideConfig.GROUP, account, TIME_KEY, time.save()); }
		bankDirty = false;
		sinceSave = 0;
	}

	/** Only what the guide has a use for is remembered. */
	public void bankChanged(ItemContainer container)
	{
		if (plan == null || account == null || container == null) { return; }
		bank.clear();
		for (Item item : container.getItems())
		{
			// A placeholder is an item with none of it there.
			if (item.getId() < 0 || item.getQuantity() < 1) { continue; }
			final int id = bankHelper.plain(item.getId());
			if (plan.ids().contains(id) || leftovers.knows(id) || asked.contains(id)) { bank.merge(id, item.getQuantity(), Planner::add); }
		}
		bankKnown = true;
		bankDirty = true;
		changed = true;
	}

	/** @return whether anything about what the player owns, or where they are, is different */
	public boolean tick(Step step, Section section, boolean bankOpen)
	{
		if (plan == null || account == null) { return false; }
		time.tick(section);
		if (++sinceSave >= SAVE_EVERY || bankDirty && !bankOpen) { save(); }
		final int now = plan.at(step);
		// A quest may have been finished since, with the step still the same.
		if (now != at || bankOpen && !bankWasOpen)
		{
			forget();
			changed = true;
		}
		bankWasOpen = bankOpen;
		if (!changed && now == at && carried == withdrawTracker.carried()) { return false; }
		changed = false;
		carried = withdrawTracker.carried();
		at = now;
		final Map<Integer, Integer> all = new HashMap<>(bank);
		withdrawTracker.unnoted().forEach((id, count) -> all.merge(id, count, Planner::add));
		owned = all;
		bag = BagCheck.of(carried, this::look);
		left = findLeft();
		return true;
	}

	private void forget()
	{
		judged.clear();
		unfinished.clear();
		left = Collections.emptyList();
	}

	/** What is in the bank and can go, quest items first. From the game tick: a quest's state is asked of a script. */
	private List<Leftovers.Left> findLeft()
	{
		for (Integer id : carried.keySet()) { judge(id); }
		final List<Leftovers.Left> found = new ArrayList<>();
		bank.forEach((id, count) ->
		{
			final Leftovers.Left one = judge(id);
			if (one != null && one.isCheap(owned.getOrDefault(id, count))) { found.add(one); }
		});
		found.sort(Comparator.comparing((Leftovers.Left one) -> !one.isQuest()).thenComparing(Leftovers.Left::getName)
			.thenComparing(Leftovers.Left::getId));
		return found;
	}

	private Leftovers.Left judge(int id)
	{
		if (!leftovers.knows(id)) { return null; }
		if (!judged.containsKey(id))
		{
			final ItemComposition item = client.getItemDefinition(id);
			judged.put(id, leftovers.judge(id, new Leftovers.Facts(item.getName(), item.getInventoryActions(), item.isTradeable(),
				itemManager.getItemPrice(id)), at, this::isFinished));
		}
		return judged.get(id);
	}

	private boolean isFinished(Quest quest)
	{
		if (finished.contains(quest)) { return true; }
		if (unfinished.contains(quest)) { return false; }
		final boolean done = quest.getState(client) == QuestState.FINISHED;
		(done ? finished : unfinished).add(quest);
		return done;
	}

	/** What is in the bank and is not needed any more. */
	public List<Leftovers.Left> leftovers() { return left; }

	/** The same by id, for the bank's own search. */
	public Set<Integer> leftoverIds()
	{
		final Set<Integer> ids = new HashSet<>();
		left.forEach(one -> ids.add(one.getId()));
		return ids;
	}

	/** Why this one can go, or null. Only what was looked at on the last tick is known. */
	public String doneWith(int itemId)
	{
		if (plan == null || at < 0 || !config.showLeftovers() || itemId < 0) { return null; }
		final int id = bankHelper.plain(itemId);
		final Leftovers.Left one = judged.get(id);
		return one == null || !one.isCheap(owned.getOrDefault(id, 1)) ? null : one.getWhy();
	}

	private static int add(int a, int b) { return (int) Math.min(Integer.MAX_VALUE, (long) a + b); }

	private BagCheck.Look look(int id)
	{
		final ItemComposition item = client.getItemDefinition(id);
		return new BagCheck.Look(item.getName(), item.getInventoryActions());
	}

	/** What is or is not in the bag before a risky step; null before the first tick. */
	public BagCheck getBag() { return bag; }

	public boolean isBankKnown() { return bankKnown; }

	/** How many were in the bank when it was last open. */
	public int banked(int itemId) { return bank.getOrDefault(bankHelper.plain(itemId), 0); }

	public List<ItemPlan.Coming> coming(ToIntFunction<String> level)
	{
		return plan == null || at < 0 ? Collections.emptyList()
			: plan.coming(at, config.lookAheadBanks(), bankKnown ? owned : null, level);
	}

	public String[] pace(Progress progress, Section now)
	{
		return guide == null ? new String[]{"", ""} : time.say(guide, progress, now);
	}

	/**
	 * What this is still wanted for, as in "for Bank 57", or null when it can go.
	 *
	 * @param losing how many would be gone; the rest may be enough
	 */
	public String keepFor(int itemId, int losing)
	{
		if (plan == null || at < 0 || !config.keepWarnings() || itemId < 0) { return null; }
		final ItemPlan.Need need = plan.need(bankHelper.plain(itemId), at);
		return need == null || need.isSpare(owned, losing) ? null : need.getText();
	}

	/** Say it on the option itself, where the player is about to click. The option still does what it did. */
	public void markMenu(MenuEntry entry)
	{
		final Widget slot = entry.getWidget();
		if (slot == null || !config.keepWarnings()
			|| slot.getId() != InterfaceID.Inventory.ITEMS && slot.getId() != InterfaceID.Shopside.ITEMS) { return; }
		final int losing = losing(entry, slot);
		final String wanted = losing < 1 ? null : keepFor(slot.getItemId(), losing);
		if (wanted != null) { entry.setTarget(entry.getTarget() + ColorUtil.wrapWithColorTag(KEEP + wanted + ")", Look.BEAK)); }
	}

	private int losing(MenuEntry entry, Widget slot)
	{
		if (entry.getType() == MenuAction.WIDGET_TARGET_ON_WIDGET)
		{
			final Widget spell = client.getSelectedWidget();
			return spell != null && (spell.getId() == InterfaceID.MagicSpellbook.HIGH_ALCHEMY
				|| spell.getId() == InterfaceID.MagicSpellbook.LOW_ALCHEMY) ? 1 : 0;
		}
		return losing(Text.removeTags(entry.getOption()).trim(), slot.getItemQuantity());
	}

	/** How many of the stack this option gets rid of. */
	static int losing(String option, int stack)
	{
		if ("Drop".equals(option) || "Destroy".equals(option)) { return Math.max(1, stack); }
		final Matcher sell = SELL.matcher(option);
		return sell.matches() ? Integer.parseInt(sell.group(1)) : 0;
	}

	/** A menu target as the game wrote it. */
	public static String withoutNote(String target)
	{
		final int from = target.indexOf(KEEP);
		return from < 0 ? target : target.substring(0, from);
	}
}
