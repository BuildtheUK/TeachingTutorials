package org.btuk.teachingtutorials.services;

import net.bteuk.teachingtutorials.services.PromotionService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.luckperms.api.context.ImmutableContextSet;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.InheritanceNode;
import net.luckperms.api.track.Track;
import org.btuk.minecraft.config.PluginConfig;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.btuk.teachingtutorials.TeachingTutorials;
import org.btuk.teachingtutorials.utils.plugins.Luckperms;

import java.util.List;
import java.util.logging.Level;

/**
 * A default promotion mechanism
 */
public class TutorialsPromotionService implements PromotionService {

    /** A reference to the instance of the TeachingTutorials plugin */
    private final TeachingTutorials plugin;

    public TutorialsPromotionService(TeachingTutorials plugin) {
        this.plugin = plugin;
    }

    @Override
    public void promote(Player player)
    {
        //Retrieves the relevant information from config
        PluginConfig config = plugin.getMainConfig();
        String szCompulsoryTutorialPromotionType = config.get("Compulsory_Tutorial.Promotion_Type", String.class);
        String szRankNew = config.get("Compulsory_Tutorial.RankNew", String.class);

        //Gets a local reference to the console sender
        ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();

        switch (szCompulsoryTutorialPromotionType.toLowerCase()) {
            case "none":
                //Do nothing
                plugin.getLogger().log(Level.INFO, "Performing no promotion for " + player.getName());
                break;
            case "track":
                //Deals with a promotion on a track
                String szTrack = config.get("Compulsory_Tutorial.Track", String.class);
                trackPromotion(player, szTrack, szRankNew);
                break;
            case "rank":
                //Deals with a promotion on a rank - will just add a rank
                plugin.getLogger().log(Level.INFO, "Performing a 'rank' promote for " + player.getName());

                Bukkit.getScheduler().runTask(plugin, () -> Bukkit.dispatchCommand(console, "lp user " + player.getName() + " parent add " + szRankNew));

                //Broadcasts the promotion to the whole server
                broadcastPromotion(player, szRankNew);
                break;
            case "manualpromote":
                // Manually exchanges two ranks
                plugin.getLogger().log(Level.INFO, "Performing a 'manual promote' for " + player.getName());

                String szRankOld = config.get("Compulsory_Tutorial.RankOld", String.class);
                if (szRankOld == null) {
                    plugin.getLogger().log(Level.SEVERE, "Cannot perform manual promotion. The old role was not specified.");
                    return;
                }

                Bukkit.getScheduler().runTask(plugin, () -> {
                    Bukkit.dispatchCommand(console, "lp user " + player.getName() + " parent remove " + szRankOld);
                    Bukkit.dispatchCommand(console, "lp user " + player.getName() + " parent add " + szRankNew);
                });

                //Broadcasts the promotion to the whole server
                broadcastPromotion(player, szRankNew);

                break;
            default:
                plugin.getLogger().log(Level.SEVERE, "Invalid promotion type specified: " + szCompulsoryTutorialPromotionType);
                break;
        }
    }

    @Override
    public String getDescription() {
        return "Tutorial's built-in promotion service.";
    }

    private void trackPromotion(Player player, String szTrack, String szTargetRank)
    {
        // Validate configs
        if (szTargetRank == null) {
            plugin.getLogger().log(Level.SEVERE, "Cannot perform track promotion. The target role was not specified.");
            return;
        }
        if (szTrack == null) {
            plugin.getLogger().log(Level.SEVERE, "Cannot perform track promotion. The track was not specified.");
            return;
        }

        plugin.getLogger().log(Level.INFO, "Performing a 'track' promote for " + player.getName() + " along track '" +szTrack+"'");

        // Gets the luckperms user
        plugin.getLogger().log(Level.FINE, "Retrieving the LuckPerms user for " + player.getName());
        net.luckperms.api.model.user.User lpUser = Luckperms.getUser(player.getUniqueId());
        if (lpUser == null) {
            plugin.getLogger().log(Level.SEVERE, "LuckPerms user not found for " + player.getName());
            return;
        }

        // Get the track
        Track track = Luckperms.getTrack(szTrack);
        if (track == null) {
            plugin.getLogger().log(Level.SEVERE, "LuckPerms track '"+szTrack+"' not found");
            return;
        }
        List<String> szGroups = track.getGroups();

        //Find the index of the new rank in the track
        int iIndexNewRank = szGroups.indexOf(szTargetRank);
        if (iIndexNewRank == -1)
        {
            plugin.getLogger().log(Level.SEVERE, "The new rank is not within the track in config");
            return;
        }

        // Get and count the user's groups
        plugin.getLogger().log(Level.FINE, "Extracting the parent groups (ranks) for " + player.getName());
        List<String> groups = lpUser.getNodes().stream()
                .filter(NodeType.INHERITANCE::matches)
                .map(NodeType.INHERITANCE::cast)
                .map(InheritanceNode::getGroupName)
                .toList();
        int iNumGroups = groups.size();
        plugin.getLogger().log(Level.FINE, iNumGroups + " parent groups (ranks) were found for " + player.getName());

        // We have a list of tracks in order, we have a target
        // Let's find the index of the highest rank the player has in the track
        plugin.getLogger().log(Level.FINE, "Find the index of the highest rank that " + player.getName() + " has on the track");
        int iHighestIndexOnTrack = -1;

        int iNumGroupsInTrack = szGroups.size();

        // Compares each of a user's groups to the groups in the relevant track
        for (int j = 0; j < iNumGroups; j++) {
            //Cycles through the ranks in the track
            for (int k = 0; k < iNumGroupsInTrack; k++) {
                //The current group of the user is on the track
                if (groups.get(j).equals(szGroups.get(k))) {
                    //Update iHighestIndexOnTrack if the rank is higher than the highest of the user's ranks already queried
                    if (k > iHighestIndexOnTrack)
                        iHighestIndexOnTrack = k;
                }
            }
        }

        //User is not currently on the track
        if (iHighestIndexOnTrack == -1) {
            //Promote the player onto the track
            plugin.getLogger().log(Level.INFO, player.getName() + " is not currently on the track, TeachingTutorials will run a promote command to put the player onto the '" + szTrack + "' track");
            ImmutableContextSet empty = ImmutableContextSet.empty();
            track.promote(lpUser, empty);
            iHighestIndexOnTrack = 0;
        }
        if (iHighestIndexOnTrack >= iIndexNewRank) {
            //No action should be taken, user is already at the new rank or higher
            plugin.getLogger().log(Level.INFO, player.getName() + " has either the required rank, or a greater rank, so TeachingTutorials will not take any promote action");
        } else {
            // Promote along the track the appropriate number of times
            int iDifference = iIndexNewRank - iHighestIndexOnTrack;
            plugin.getLogger().log(Level.INFO, "Index difference between new rank and current highest rank on track '" + szTrack + "' = " + iDifference);
            plugin.getLogger().log(Level.INFO, "TeachingTutorial will perform " +iDifference +" promotions");

            //Runs the promotions
            for (int l = 0; l < iDifference; l++) {
                ImmutableContextSet empty = ImmutableContextSet.empty();
                track.promote(lpUser, empty);
            }

            //Broadcasts the promotion to the whole server
            broadcastPromotion(player, szTargetRank);
        }
        Luckperms.saveUser(lpUser).whenComplete((ignored, error) -> {
            if (error != null) {
                plugin.getLogger().log(Level.SEVERE,
                        "Failed to save or propagate the LuckPerms update for " + player.getName(), error);
            }
        });
    }

    /**
     * Broadcasts a promotion message to the whole server
     * @param player The player that is being promoted
     * @param szRankNew The name of the rank that the player has been promoted to
     */
    private void broadcastPromotion(Player player, String szRankNew)
    {
        //Gets the display name of the rank if available
        String szDisplayname = szRankNew;
        Group group = Luckperms.getGroup(szRankNew);
        if (group != null) {
            szDisplayname = group.getDisplayName();
            if (szDisplayname == null) {
                szDisplayname = szRankNew;
            }
        }

        //Formats the promotion broadcast message
        String szMessage;
        if (szDisplayname.charAt(0) == 'A' || szDisplayname.charAt(0) == 'a' ||
                szDisplayname.charAt(0) == 'E' || szDisplayname.charAt(0) == 'e' ||
                szDisplayname.charAt(0) == 'I' || szDisplayname.charAt(0) == 'i' ||
                szDisplayname.charAt(0) == 'O' || szDisplayname.charAt(0) == 'o' ||
                szDisplayname.charAt(0) == 'U' || szDisplayname.charAt(0) == 'u')
        {
            szMessage = player.getName() +" is now an " +szDisplayname +" !";
        }
        else
        {
            szMessage = player.getName() +" is now a " +szDisplayname +" !";
        }

        //Broadcast promotion
        Bukkit.getServer().broadcast(Component.text(szMessage, NamedTextColor.AQUA));
    }
}
