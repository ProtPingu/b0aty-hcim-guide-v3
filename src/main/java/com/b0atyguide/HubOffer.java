package com.b0atyguide;

import com.b0atyguide.data.Step;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarClientID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.externalplugins.ExternalPluginManager;
import net.runelite.client.game.chatbox.ChatboxPanelManager;

/**
 * Offers a plugin the guide itself recommends, on the step that recommends it.
 *
 * <p>Asked in the chatbox and only ever installed on a yes: what runs in
 * somebody's client is theirs to choose.
 */
@Singleton
public final class HubOffer
{
	private static final String NO_KEY = "noThanks.";

	private final Client client;
	private final B0atyGuideConfig config;
	private final ConfigManager configManager;
	private final ExternalPluginManager plugins;
	private final ChatboxPanelManager chatbox;
	/** Asked since the client started, so closing the question does not bring it straight back. */
	private final Set<String> asked = new HashSet<>();

	@Inject
	HubOffer(Client client, B0atyGuideConfig config, ConfigManager configManager, ExternalPluginManager plugins,
		ChatboxPanelManager chatbox)
	{
		this.client = client;
		this.config = config;
		this.configManager = configManager;
		this.plugins = plugins;
		this.chatbox = chatbox;
	}

	/** @param busy whether the player is talking or at a bank, and needs the chatbox */
	public void onTick(Step step, boolean busy)
	{
		final Step.HubPlugin wanted = step == null ? null : step.getHubPlugin();
		if (wanted == null || busy || !config.offerPlugins() || asked.contains(wanted.getId())
			|| chatbox.getCurrentInput() != null || client.getVarcIntValue(VarClientID.MESLAYERMODE) != 0) { return; }
		asked.add(wanted.getId());
		if (plugins.getInstalledExternalPlugins().contains(wanted.getId())
			|| configManager.getConfiguration(B0atyGuideConfig.GROUP, NO_KEY + wanted.getId()) != null) { return; }
		chatbox.openTextMenuInput("Install the " + wanted.getName() + " plugin from the Plugin Hub?")
			.option("Yes, install it", () -> plugins.install(wanted.getId()))
			.option("No thanks", () -> configManager.setConfiguration(B0atyGuideConfig.GROUP, NO_KEY + wanted.getId(), true))
			.build();
	}
}
