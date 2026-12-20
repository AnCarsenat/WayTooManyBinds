package io.github.ancarsenat.wtmb;

import java.util.Locale;

/** One searchable bind: a vanilla key mapping or a hotkey from another mod. */
public class BindingEntry {
	/** Runs the bind. Called at the end of a client tick, after the search screen has closed. */
	public final Runnable action;

	public final String id;
	public final String name;

	public final String categoryId;
	public final String categoryName;

	/**
	 * Where a non-vanilla entry comes from (like {@code "malilib"}), or null for a vanilla
	 * key mapping. Shown as a tinted category and searchable, since such entries run an
	 * action instead of pressing a key.
	 */
	public final String source;

	/** Every searchable field, lower-cased once instead of on every keystroke. */
	private final String haystack;

	public BindingEntry(Runnable action, String id, String name, String categoryId, String categoryName) {
		this(action, id, name, categoryId, categoryName, null);
	}

	public BindingEntry(Runnable action, String id, String name, String categoryId, String categoryName,
			String source) {
		this.action = action;
		this.source = source;

		this.id = id;
		this.name = name;

		this.categoryId = categoryId;
		this.categoryName = categoryName;

		this.haystack = String.join("\n", name, id, categoryName, categoryId, source == null ? "" : source)
				.toLowerCase(Locale.ROOT);
	}

	public boolean isExternal() {
		return source != null;
	}

	public String getName() {
		return name;
	}

	/**
	 * Every term has to appear somewhere in the name, id, category name or category id,
	 * so "inventory movement" finds a bind named "Inventory" in the Movement category, and
	 * "malilib zoom" finds MaLiLib hotkeys about zooming.
	 */
	boolean matches(String[] terms) {
		for (String term : terms) {
			if (!haystack.contains(term))
				return false;
		}
		return true;
	}
}
