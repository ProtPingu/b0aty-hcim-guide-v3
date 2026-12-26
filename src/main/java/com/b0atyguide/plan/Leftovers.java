package com.b0atyguide.plan;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.runelite.api.Quest;
import net.runelite.client.game.ItemVariationMapping;

/**
 * What the guide and its quests are done with, and only takes up room in the bank.
 *
 * <p>Keeping something for nothing costs a bank slot, and letting go of the wrong thing can cost a hardcore hours, so
 * anything in doubt is left out. An item is named only when it is for quests the game says are finished, or the guide
 * said to drop or sell it; when no step from here on, no other quest and no diary task has it; and when it is not a
 * tool, a teleport, a supply or worth much.
 */
public final class Leftovers
{
	/** What the game says about an item. */
	public static final class Facts
	{
		private final String name;
		private final BagCheck.Look look;
		private final boolean worn;
		private final boolean eaten;
		private final boolean tradeable;
		private final long price;

		public Facts(String name, String[] actions, boolean tradeable, long price)
		{
			this.name = name == null ? "" : name;
			this.look = new BagCheck.Look(this.name, actions);
			this.worn = look.offers("Wear") || look.offers("Wield") || look.offers("Equip");
			this.eaten = look.offers("Eat") || look.offers("Drink");
			this.tradeable = tradeable;
			this.price = price;
		}
	}

	/** One thing that can go. */
	public static final class Left
	{
		private final int id;
		private final String name;
		private final String why;
		private final boolean quest;
		private final long price;

		private Left(int id, String name, String why, boolean quest, long price)
		{
			this.id = id;
			this.name = name;
			this.why = why;
			this.quest = quest;
			this.price = price;
		}

		public int getId() { return id; }

		public String getName() { return name; }

		/** "Rune Mysteries is done", or "last used in Bank 9". */
		public String getWhy() { return why; }

		/** Whether it was only ever good for a quest, rather than something to sell. */
		public boolean isQuest() { return quest; }

		/** Whether this many of them are not worth keeping for the money. */
		boolean isCheap(int count) { return price * count <= WORTH_KEEPING; }

		@Override
		public boolean equals(Object other)
		{
			return other instanceof Left && ((Left) other).id == id && ((Left) other).why.equals(why);
		}

		@Override
		public int hashCode() { return 31 * id + why.hashCode(); }
	}

	private static final int WORTH_KEEPING = 10_000;
	/** More quests than this and it is not said which. */
	private static final int NAMED = 2;

	/** Good for something long after its quest, though nobody can buy it. */
	private static final Pattern STAYS_USEFUL = words("pouch", "commorb", "rock cake", "shiny key", "battered key", "slashed book",
		"battered book", "crystal-mine key", "storeroom key", "brass key", "dusty key", "maze key", "crystal key", "crystal saw", "enchanted gem",
		"cat", "kitten", "hellcat", "ferret", "whistle", "bellows", "mould", "goutweed", "lantern", "coffin", "needle", "seed", "ectophial",
		"memoirs", "teleport", "telekinetic grab", "teleorb", "orb of light", "bonecrusher", "looting bag", "pendant", "charm", "silverlight", "darklight",
		"speak amulet", "wolfbane", "dragon shield", "slayer gloves", "secateurs", "dramen", "prayer book", "wrench", "ecto-token", "symbol",
		"vial", "blisterwood logs", "elemental metal", "elemental ore", "primed bar", "primed mind bar", "dark essence", "magic essence",
		"tarn's diary", "barronite", "lyre", "karambwanji", "bucket", "bowl");

	/** Tools, supplies and skilling goods. Steps use these without saying so: a mould, a dish, a bucket. */
	private static final Pattern ALWAYS_HANDY = words("pickaxe", "axe", "hammer", "harpoon", "rod", "net", "lobster pot", "tinderbox", "chisel",
		"saw", "spade", "needle", "rake", "dibber", "secateurs", "trowel", "shears", "machete", "knife", "vessel", "pestle and mortar", "mould",
		"lockpick", "mith grapple", "pipe", "can", "lantern", "lens", "candle", "torch", "rope", "cage", "pouch", "sack", "box", "kit", "bag", "pack",
		"basket", "rune", "runes", "talisman", "tiara", "essence", "logs", "plank", "ore", "bar", "coal", "clay", "sand", "sandstone", "limestone",
		"brick", "glass", "soda ash", "orb", "nail", "leather", "hide", "fur", "wool", "flax", "thread", "string", "cloth", "silk", "feather", "bait",
		"seed", "seeds", "spore", "sapling", "compost", "supercompost", "ultracompost", "plant cure", "bones", "bone", "ashes", "vial", "bucket", "bowl",
		"jug", "pot", "lid", "dish", "tin", "tray", "flour", "egg", "milk", "grain", "grapes", "sapphire", "emerald", "ruby", "diamond", "opal", "jade",
		"topaz", "dragonstone", "onyx", "pearl", "guam", "marrentill", "tarromin", "harralander", "ranarr", "toadflax", "irit", "avantoe", "kwuarm",
		"snapdragon", "cadantine", "lantadyme", "dwarf weed", "torstol", "eye of newt", "unicorn horn", "unicorn horn dust", "limpwurt root",
		"snape grass", "seaweed", "toad's legs", "mort myre fungus", "symbol", "white berries", "red spiders' eggs", "jangerberries", "potato cactus", "swamp tar", "swamp paste", "charcoal", "papyrus",
		"goat horn dust", "chocolate dust", "arrow", "arrows", "arrowtips", "bolt", "bolts", "dart", "javelin", "cannonball", "potion", "mix",
		"dragon shield", "anti-dragon shield", "dragonfire", "wyvern shield", "desert", "climbing boots", "spiked boots", "facemask", "earmuffs",
		"nose peg", "mirror shield", "bag of salt", "ice cooler", "slayer", "fishing explosive", "insulated boots", "shantay pass", "coins", "clue");
	/** "(4)", a dose or a charge. */
	private static final Pattern CHARGED = Pattern.compile("\\(\\d+\\)$|\\((?:unf|p\\+*)\\)$");
	private static final Pattern JEWELLERY = Pattern.compile("^(?:ring|amulet|necklace|bracelet|staff|cape|book) of |^raw (?!beef|rat|bear|chicken|chompy)");

	/** Quests that Quest Helper has under another name than RuneLite. */
	private static final Map<String, String> OTHER_NAMES = Map.ofEntries(
		Map.entry("deserttreasure", "DESERT_TREASURE_I"), Map.entry("perilousmoon", "PERILOUS_MOONS"),
		Map.entry("shieldofarravphoenixgang", "SHIELD_OF_ARRAV"),
		Map.entry("recipefordisasterstart", "RECIPE_FOR_DISASTER__ANOTHER_COOKS_QUEST"),
		Map.entry("recipefordisasterdwarf", "RECIPE_FOR_DISASTER__MOUNTAIN_DWARF"),
		Map.entry("recipefordisasterwartfaceandbentnoze", "RECIPE_FOR_DISASTER__WARTFACE__BENTNOZE"),
		Map.entry("recipefordisastermonkeyambassador", "RECIPE_FOR_DISASTER__KING_AWOWOGEI"),
		Map.entry("recipefordisasterfinale", "RECIPE_FOR_DISASTER__CULINAROMANCER"));

	private final Map<Integer, Integer> last = new HashMap<>();
	private final Map<Integer, Set<Quest>> quests = new HashMap<>();
	/** For a quest this RuneLite does not know: nothing can say it is finished. */
	private final Set<Integer> undecided = new HashSet<>();
	private final Set<Integer> partedWith = new HashSet<>();
	private final List<String> texts = new ArrayList<>();
	private final List<String> places = new ArrayList<>();

	public Leftovers(Guide guide)
	{
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				for (Integer id : Mentions.of(step)) { last.put(id, texts.size()); }
				for (ItemRef item : step.getDrops()) { partedWith.addAll(item.getIds()); }
				for (ItemRef item : step.getSells()) { partedWith.addAll(item.getIds()); }
				texts.add(step.getText() == null ? "" : step.getText().toLowerCase(Locale.ROOT));
				places.add(section.getDisplayLabel());
			}
		}
		for (QuestHelperSteps.Instruction task : guide.getDiaryTasks().values()) { undecided.addAll(Mentions.of(task)); }
		for (Map.Entry<String, QuestHelperSteps> helper : guide.getQuestHelpers().entrySet())
		{
			final Quest quest = questOf(helper.getKey());
			final Set<Integer> wanted = Mentions.of(helper.getValue());
			if (quest == null) { undecided.addAll(wanted); }
			else { wanted.forEach(id -> quests.computeIfAbsent(id, any -> new HashSet<>()).add(quest)); }
		}
	}

	/** The quest a helper is for, or null. */
	static Quest questOf(String helper)
	{
		final String other = OTHER_NAMES.get(helper);
		for (Quest quest : Quest.values())
		{
			if (other != null ? quest.name().equals(other) : quest.name().replace("_", "").equalsIgnoreCase(helper)) { return quest; }
		}
		return null;
	}

	/** Whether there is anything to be said about it at all. */
	public boolean knows(int id) { return quests.containsKey(id) || partedWith.contains(id); }

	/**
	 * Why this can go, or null to say nothing.
	 *
	 * @param at   the step the player is on, in the whole guide
	 * @param done whether the game says a quest is finished; asked last, since it runs a script
	 */
	public Left judge(int id, Facts facts, int at, Predicate<Quest> done)
	{
		if (!knows(id) || at < 0 || facts.name.isEmpty()) { return null; }
		final Collection<Integer> same = new HashSet<>(ItemVariationMapping.getVariations(ItemVariationMapping.map(id)));
		same.add(id);
		int used = -1;
		final Set<Quest> wanting = new TreeSet<>();
		for (Integer one : same)
		{
			if (undecided.contains(one)) { return null; }
			used = Math.max(used, last.getOrDefault(one, -1));
			wanting.addAll(quests.getOrDefault(one, Collections.emptySet()));
		}
		if (used >= at || isUseful(id, facts, used) || isWritten(facts.name, at) || !wanting.stream().allMatch(done)) { return null; }
		return new Left(id, facts.name, why(wanting, used), !facts.tradeable, facts.price);
	}

	private boolean isUseful(int id, Facts facts, int used)
	{
		if (facts.look.isTeleport() || JEWELLERY.matcher(facts.name.toLowerCase(Locale.ROOT)).find()) { return true; }
		if (facts.tradeable)
		{
			// Something to buy is only known to be over when the guide itself has had to do with it.
			return used < 0 || facts.eaten || CHARGED.matcher(facts.name).find() || ALWAYS_HANDY.matcher(facts.name).find();
		}
		// A quest's own weapon or cape may be its reward.
		return facts.worn && !partedWith.contains(id) || STAYS_USEFUL.matcher(facts.name).find();
	}

	/** Whether a step still to come has it in its words, though the build could not tell which item was meant. */
	private boolean isWritten(String name, int at)
	{
		String plain = CHARGED.matcher(name.toLowerCase(Locale.ROOT)).replaceAll("").trim();
		if (plain.endsWith("s")) { plain = plain.substring(0, plain.length() - 1); }
		final Pattern word = Pattern.compile("\\b" + Pattern.quote(plain));
		return texts.subList(Math.min(at, texts.size()), texts.size()).stream().anyMatch(text -> word.matcher(text).find());
	}

	private String why(Set<Quest> wanting, int used)
	{
		if (wanting.isEmpty()) { return "last used in " + places.get(used); }
		if (wanting.size() > NAMED) { return "all " + wanting.size() + " quests that use it are done"; }
		final List<String> names = new ArrayList<>();
		wanting.forEach(quest -> names.add(quest.getName()));
		return String.join(" and ", names) + (names.size() == 1 ? " is done" : " are done");
	}

	private static Pattern words(String... words)
	{
		final StringBuilder any = new StringBuilder();
		for (String word : words) { any.append(any.length() == 0 ? "" : "|").append(Pattern.quote(word)); }
		return Pattern.compile("(?<![\\w-])(?:" + any + ")s?(?!\\w)", Pattern.CASE_INSENSITIVE);
	}
}
