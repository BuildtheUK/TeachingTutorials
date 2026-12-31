package org.btuk.teachingtutorials.userinterface;

import org.btuk.minecraft.hotbarfunctionitem.HotbarItem;
import org.btuk.minecraft.hotbarfunctionitem.PlayerItemInteractionAction;
import org.btuk.teachingtutorials.tutorialplaythrough.TutorialPlaythrough;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

/**
 * The opener icon for the lesson navigator, shown only if the player is in a lesson or location creation
 */
public class LessonNavigatorOpener extends HotbarItem {

    /** A reference to the list of active tutorial playthroughs */
    private ArrayList<TutorialPlaythrough> activePlaythroughs;

    public LessonNavigatorOpener(int slot, ItemStack item, ItemStack[] deletables, int period,
                                 PlayerItemInteractionAction action,
                                 ArrayList<TutorialPlaythrough> activePlaythroughs)
    {
        super(slot, item, deletables, period, action);
        this.activePlaythroughs = activePlaythroughs;
    }

    /**
     * Checks the list of play throughs to see if the user is there
     *
     * @param player The player to check
     * @return Whether to provide the opener to the given player
     */
    @Override
    protected boolean display(Player player)
    {
        // Check if any of the active playthroughs are associated with the given user
        return activePlaythroughs.stream().anyMatch(
                tutorialPlaythrough -> tutorialPlaythrough.getCreatorOrStudent().player == player);
    }
}
