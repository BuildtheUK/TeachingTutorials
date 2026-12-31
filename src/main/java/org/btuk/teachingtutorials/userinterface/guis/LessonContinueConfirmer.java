package org.btuk.teachingtutorials.userinterface.guis;

import org.btuk.minecraft.gui.*;
import org.btuk.minecraft.misc.ItemUtils;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.btuk.teachingtutorials.TeachingTutorials;
import org.btuk.teachingtutorials.tutorialobjects.LessonObject;
import org.btuk.teachingtutorials.tutorialplaythrough.Lesson;
import org.btuk.teachingtutorials.utils.User;
import org.btuk.teachingtutorials.utils.Utils;

public class LessonContinueConfirmer extends Gui
{
    /** A reference to the instance of the TeachingTutorials plugin */
    private final TeachingTutorials plugin;

    /** The user whom this menu is for */
    private final User user;

    /** The Lesson which is to be restarted or resumed */
    private final LessonObject lessonToContinue;

    /** The message to display to the user */
    private final String szMessage;

    /** A reference to the parent Gui */
    private final Gui parentGui;

    /**
     *
     * @param plugin A reference to the instance of the TeachingTutorials plugin
     * @param user The user whom this menu is for
     * @param lessonToContinue The Lesson which is to be restarted or resumed
     * @param szMessage The message to display to the user
     */
    public LessonContinueConfirmer(TeachingTutorials plugin, User user, Gui parentGui, LessonObject lessonToContinue, String szMessage)
    {
        super(plugin.getTutGuiManager(), 27, TutorialGUIUtils.inventoryTitle("Resume or continue lesson?"));
        this.plugin = plugin;
        this.parentGui = parentGui;
        this.user = user;
        this.lessonToContinue = lessonToContinue;
        this.szMessage = szMessage;

        addItems();
    }

    /**
     * Adds the icons and actions to the menu
     */
    private void addItems()
    {
        //Info
        super.setItem(4, ItemUtils.createItem(Material.KNOWLEDGE_BOOK, 1,
                TutorialGUIUtils.optionLore(szMessage)));

        //Restart lesson
        super.setItem(12 - 1, ItemUtils.createItem(Material.BOOK, 1, TutorialGUIUtils.optionTitle("Restart the lesson")), new GuiAction() {
            @Override
            public void click(InventoryClickEvent event) {
                Lesson lessonPlaythrough = new Lesson(user, plugin, lessonToContinue);
                lessonPlaythrough.startLesson(true);
            }
        });

        //Resume compulsory
        ItemStack resumeCompulsory = ItemUtils.createItem(Material.WRITABLE_BOOK, 1,
                TutorialGUIUtils.optionTitle("Resume the lesson"));

        super.setItem(16 - 1, resumeCompulsory, new GuiAction() {
            @Override
            public void click(InventoryClickEvent event) {
                Lesson lessonPlaythrough = new Lesson(user, plugin, lessonToContinue);
                lessonPlaythrough.startLesson(false);
            }
        });
        
        //Back button
        ItemStack back = ItemUtils.createItem(Material.SPRUCE_DOOR, 1,
                TutorialGUIUtils.optionTitle("Back"));
        super.setItem(26, back, new GuiAction() {
            @Override
            public void click(InventoryClickEvent event) {
                user.mainGui = parentGui;
                user.mainGui.open(user.player);
                delete();
            }
        });
    }
}
