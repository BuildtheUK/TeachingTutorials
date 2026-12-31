package org.btuk.teachingtutorials.userinterface;

import org.btuk.minecraft.hotbarfunctionitem.PlayerItemInteractionAction;
import org.btuk.teachingtutorials.TeachingTutorials;
import org.btuk.teachingtutorials.userinterface.guis.MainMenu;
import org.btuk.teachingtutorials.utils.Display;
import org.btuk.teachingtutorials.utils.User;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * A player item interact action shared by both the Learning Menu and Lesson navigator hotbar items.
 * Upon clicking or interaction, the player's current menu will be opened.
 */
public class LearningMenuLessonNavigatorAction implements PlayerItemInteractionAction
{
    /** A reference to the instance of the teaching tutorials plugin */
    private final TeachingTutorials plugin;

    public LearningMenuLessonNavigatorAction(TeachingTutorials plugin) {
        this.plugin = plugin;
    }

    /**
     * Handles player interact events by calling the common procedure to open the players main menu
     */
    @Override
    public void onInteraction(PlayerInteractEvent event)
    {
        common(event.getPlayer());
    }

    /**
     * Handles inventory click events by calling the common procedure to open the players main menu
     */
    @Override
    public void onClick(InventoryClickEvent event)
    {
        common((Player) event.getWhoClicked());
    }

    /**
     * Identifies the tutorials User based on the provided player and open's their main menu
     * @param player The player to open the menu for
     */
    private void common(Player player)
    {
        //Identifies the user for this player
        User user = User.identifyUser(plugin, player);

        if (user == null)
        {
            plugin.getLogger().severe("User " + player.getName() + " can not be found (is null)!");
            player.sendMessage(Display.errorText("Tutorials user can not be found, please relog!"));
            return;
        }

        //Check if the mainGui is not null.
        if (user.mainGui != null)
        {
            //If not then open it after refreshing its contents.
            user.mainGui.open(user.player);
        }

        //If no gui exists open the learning menu
        else
        {
            //Creates a new main menu and open
            user.mainGui = new MainMenu(plugin, user);
            user.mainGui.open(user.player);
        }
    }
}
