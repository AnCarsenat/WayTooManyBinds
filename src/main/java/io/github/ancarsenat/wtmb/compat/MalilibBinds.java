package io.github.ancarsenat.wtmb.compat;

import java.util.List;

import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IHotkeyCallback;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.hotkeys.KeybindCategory;
import fi.dy.masa.malilib.hotkeys.KeybindMulti;
import io.github.ancarsenat.wtmb.BindingEntry;
import io.github.ancarsenat.wtmb.WTMB;
import net.minecraft.locale.Language;

/**
 * Hotkeys of MaLiLib mods (MiniHUD, Litematica, Tweakeroo, ...). They are not vanilla
 * key mappings, so they never show up in {@code KeyMapping.ALL}.
 *
 * <p>Only load this class when MaLiLib is installed: it links against MaLiLib directly.
 */
public final class MalilibBinds {
	private MalilibBinds() {
	}

	public static void addEntries(List<BindingEntry> list) {
		Language lang = Language.getInstance();

		for (KeybindCategory category : InputEventHandler.getKeybindManager().getKeybindCategories()) {
			String categoryId = category.getCategory();
			String categoryName = category.getModName() + " - " + lang.getOrDefault(categoryId, categoryId);

			for (IHotkey hotkey : category.getHotkeys()) {
				IKeybind keybind = hotkey.getKeybind();
				// The callback is only reachable through the concrete class.
				if (!(keybind instanceof KeybindMulti multi) || multi.getCallback() == null)
					continue;

				String id = category.getModName() + "." + hotkey.getName();
				list.add(new BindingEntry(() -> trigger(multi), id, hotkey.getConfigGuiDisplayName(),
						categoryId, categoryName, "malilib"));
			}
		}
	}

	/** Fires the hotkey as if its keys were used, regardless of which keys are set. */
	static void trigger(KeybindMulti keybind) {
		IHotkeyCallback callback = keybind.getCallback();
		if (callback == null)
			return;
		// Hotkeys that act on release only react to RELEASE; everything else to PRESS.
		KeyAction action = keybind.getSettings().getActivateOn() == KeyAction.RELEASE
				? KeyAction.RELEASE
				: KeyAction.PRESS;
		try {
			callback.onKeyAction(action, keybind);
		} catch (RuntimeException e) {
			WTMB.LOGGER.error("MaLiLib hotkey failed", e);
		}
	}
}
