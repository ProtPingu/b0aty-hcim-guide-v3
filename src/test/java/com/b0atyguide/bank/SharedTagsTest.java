package com.b0atyguide.bank;

import static org.junit.Assert.*;
import com.b0atyguide.B0atyGuidePlugin;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.Module;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.TagManager;
import org.junit.Test;

/**
 * RuneLite gives every plugin an injector of its own, with the modules of the
 * plugins it depends on. The list in the bank is empty unless the tags
 * registered here are the ones Bank Tags looks in.
 */
public class SharedTagsTest
{
	@Test
	public void theGuideAndBankTagsLookInTheSameTags()
	{
		final TagManager theirs = tagManager();
		final List<Module> modules = new ArrayList<>();
		for (PluginDependency on : B0atyGuidePlugin.class.getAnnotationsByType(PluginDependency.class))
		{
			// The Slayer plugin is the other one, for its list of monsters.
			if (on.value() != BankTagsPlugin.class) { continue; }
			modules.add(new AbstractModule()
			{
				@Override
				protected void configure() { bind(TagManager.class).toInstance(theirs); }
			});
		}
		final Injector ours = Guice.createInjector(modules);
		assertNotNull("no plugin shares its tags with this one", ours.getExistingBinding(Key.get(TagManager.class)));
		assertSame(theirs, ours.getInstance(TagManager.class));
	}

	private static TagManager tagManager()
	{
		try
		{
			final Constructor<?> made = TagManager.class.getDeclaredConstructors()[0];
			made.setAccessible(true);
			return (TagManager) made.newInstance(null, null);
		}
		catch (ReflectiveOperationException e) { throw new AssertionError(e); }
	}
}
