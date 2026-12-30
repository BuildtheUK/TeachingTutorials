package org.btuk.teachingtutorials.userinterface;

import org.btuk.minecraft.hotbarfunctionitem.HotbarItem;
import org.btuk.minecraft.hotbarfunctionitem.PlayerItemInteractionAction;
import org.btuk.teachingtutorials.tutorialplaythrough.TutorialPlaythrough;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class LearningMenuOpener extends HotbarItem {

    private ArrayList<TutorialPlaythrough> activePlaythroughs;

    public LearningMenuOpener(int slot, ItemStack item, ItemStack[] deletables, int period,
                              PlayerItemInteractionAction action,
                              ArrayList<TutorialPlaythrough> activePlaythroughs)
    {
        super(slot, item, deletables, period, action);
        this.activePlaythroughs = activePlaythroughs;
    }

    /**
     * Checks that they are not in a playthrough and do not have the permission node to hide the menu
     *
     * @param player The player to check
     * @return Whether to provide the opener to the given player
     */
    @Override
    protected boolean display(Player player)
    {
        // Check if any of the active playthroughs are associated with the given user
        boolean bActivePlaythrough = activePlaythroughs.stream().anyMatch(
            tutorialPlaythrough -> tutorialPlaythrough.getCreatorOrStudent().player == player);

        //Return true only if they are not in a playthrough and do not have the permission node to hide the learning menu
        return (!bActivePlaythrough && !player.hasPermission("TeachingTutorials.HideHotbarIcon"));
    }
}
