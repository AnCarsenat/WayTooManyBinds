package io.github.ancarsenat.wtmb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;*/
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.platform.InputConstants;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class WTMB implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("wtmb");
	static ArrayList<KeyMapping> toPress = new ArrayList<>();
	static ArrayList<KeyMapping> toRelease = new ArrayList<>();
	static ArrayList<Runnable> actions = new ArrayList<>();
	/** The bind that opens the search screen; kept out of the search results. */
	static KeyMapping searchScreenBind;

	@Override
	public void onInitializeClient() {
		Config.loadConfig();

		Category category = Category.register(Identifier.fromNamespaceAndPath("wtmb", "wtmb"));
		// The (name, key, category) constructor defaults to a keyboard key on every
		// version, so it sidesteps the 26.3 rename of InputConstants.Type.KEYSYM to KEYBOARD.
		// Key codes come from InputConstants rather than GLFW: 26.3 replaced GLFW with SDL,
		// and InputConstants carries the right value for each version.
		searchScreenBind = new KeyMapping(
				"key.wtmb.search",
				InputConstants.KEY_RETURN,
				category);
		//? if >=26 {
		KeyMappingHelper.registerKeyMapping(searchScreenBind);
		//?} else
		/*KeyBindingHelper.registerKeyBinding(searchScreenBind);*/
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if (searchScreenBind.consumeClick()) {
				SearchScreen s = new SearchScreen();
				// setScreenAndShow() renders an out-of-band frame, which shows up as a flash.
				//? if >=26.2 {
				client.gui.setScreen(s);
				//?} else
				/*client.setScreen(s);*/
			}
		});

		KeyMapping reloadConfigBind = new KeyMapping(
				"key.wtmb.reloadConfig",
				InputConstants.UNKNOWN.getValue(),
				category);
		//? if >=26 {
		KeyMappingHelper.registerKeyMapping(reloadConfigBind);
		//?} else
		/*KeyBindingHelper.registerKeyBinding(reloadConfigBind);*/
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if (reloadConfigBind.consumeClick()) {
				Config.loadConfig();
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			for (KeyMapping bind : toRelease) {
				// Leave a bind down if the player is holding its key, otherwise a
				// simulated press cuts off e.g. walking forward.
				if (!isPhysicallyHeld(bind))
					bind.setDown(false);
			}
			toRelease.clear();

			// Actions run before presses so the vanilla binds they queue fire this tick.
			ArrayList<Runnable> run = new ArrayList<>(actions);
			actions.clear();
			for (Runnable action : run) {
				try {
					action.run();
				} catch (RuntimeException e) {
					LOGGER.error("Bind action failed", e);
				}
			}

			for (KeyMapping bind : toPress) {
				bind.clickCount++;
				bind.setDown(true);
				// The same bind can be queued twice in a tick; release it only once.
				if (!toRelease.contains(bind))
					toRelease.add(bind);
			}
			toPress.clear();
		});
	}

	/**
	 * Whether the keyboard key a bind is set to is held right now. Mouse buttons are
	 * reported as not held: vanilla offers no per-button query for them.
	 */
	static boolean isPhysicallyHeld(KeyMapping bind) {
		if (bind.isUnbound() || bind.key.getType() == InputConstants.Type.MOUSE)
			return false;
		int code = bind.key.getValue();
		//? if >=26.3 {
		return InputConstants.isKeyDown(code);
		//?} else
		/*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), code);*/
	}

	/** Runs {@code action} at the end of the current client tick. */
	public static void queueAction(Runnable action)
	{
		actions.add(action);
	}

	public static void queuePress(KeyMapping bind)
	{
		toPress.add(bind);
	}

	public static class Config
	{
		public static boolean showBindIDs = false;
		public static boolean drawUndeflowSuggestions = false;
	
		public static final Path configDir = FabricLoader.getInstance().getConfigDir().resolve("waytoomanybinds");
		public static final Path configFile = configDir.resolve("config.json");

		public static void loadConfig()
		{
			try
			{
				if(!Files.exists(configFile)) return;

				JsonElement root = JsonParser.parseString(Files.readString(configFile));
				if (!root.isJsonObject()) {
					LOGGER.warn("Ignoring config {}: expected a JSON object", configFile);
					return;
				}
				JsonObject jo = root.getAsJsonObject();

				if(jo.has("showBindIDs"))
					showBindIDs = jo.get("showBindIDs").getAsBoolean();

				if(jo.has("drawUndeflowSuggestions"))
					drawUndeflowSuggestions = jo.get("drawUndeflowSuggestions").getAsBoolean();
			}catch(Exception e){
				LOGGER.error("Failed to load config", e);
			}
		}

		public static void saveConfig()
		{
			JsonObject jo = new JsonObject();
			jo.addProperty("showBindIDs", showBindIDs);
			jo.addProperty("drawUndeflowSuggestions", drawUndeflowSuggestions);

			try
			{
				Files.createDirectories(configDir);
				Files.writeString(configFile, new GsonBuilder().setPrettyPrinting().create().toJson(jo));
			}catch(Exception e)
			{
				LOGGER.error("Failed to save config", e);
			}
		}
	}
}
