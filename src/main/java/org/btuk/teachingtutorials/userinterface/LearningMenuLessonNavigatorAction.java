package org.btuk.teachingtutorials.userinterface;

import org.btuk.minecraft.hotbarfunctionitem.PlayerItemInteractionAction;
import org.btuk.teachingtutorials.TeachingTutorials;
import org.btuk.teachingtutorials.userinterface.guis.MainMenu;
import org.btuk.teachingtutorials.utils.Display;
import org.btuk.teachingtutorials.utils.User;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class LearningMenuLessonNavigatorAction implements PlayerItemInteractionAction
{
    private final TeachingTutorials plugin;

    public LearningMenuLessonNavigatorAction(TeachingTutorials plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onInteraction(PlayerInteractEvent event)
    {
        common(event.getPlayer());
    }

    @Override
    public void onClick(InventoryClickEvent event)
    {
        common((Player) event.getWhoClicked());
    }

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
