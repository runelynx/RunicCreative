package io.github.runelynx.RunicCreative;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;

/**
 * Marks an inventory as one of RunicCreative's own menus, and says which one.
 *
 * Menus are identified by this holder, NEVER by title text: titles can collide with other menus, and any
 * player can rename a chest in an anvil to a menu's title. A holder is an object only this plugin can create.
 *
 * Use {@link #create} instead of Bukkit.createInventory(null, ...). Register {@link Guard} once: it makes
 * every one of these menus display-only (2026-12-08: the Astrid Warp Menu had no click handler at all, so
 * players could take its rose bushes and sapling out).
 */
public final class RunicMenu implements InventoryHolder {

	public enum Type {
		ASTRID_WARP
	}

	private final Type type;
	private Inventory inventory;

	private RunicMenu(Type type) {
		this.type = type;
	}

	public Type type() {
		return type;
	}

	@Override
	public Inventory getInventory() {
		return inventory;
	}

	/** Create a menu inventory tagged with its type. The title is display-only. */
	public static Inventory create(Type type, int size, String title) {
		RunicMenu menu = new RunicMenu(type);
		menu.inventory = Bukkit.createInventory(menu, size, title);
		return menu.inventory;
	}

	/** The type of RunicCreative menu shown in this view, or null if the top inventory is not one of ours. */
	public static Type of(InventoryView view) {
		if (view == null) {
			return null;
		}
		// false = don't snapshot block inventories (chests etc.); we only care whether it is our holder
		InventoryHolder holder = view.getTopInventory().getHolder(false);
		return holder instanceof RunicMenu ? ((RunicMenu) holder).type : null;
	}

	/** Keeps items from moving into or out of any of our menus. */
	public static final class Guard implements Listener {
		@EventHandler
		public void onClick(InventoryClickEvent event) {
			if (of(event.getView()) != null) {
				event.setCancelled(true);
			}
		}

		@EventHandler
		public void onDrag(InventoryDragEvent event) {
			if (of(event.getView()) != null) {
				event.setCancelled(true);
			}
		}
	}
}
