package com.dsalexan.oa.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ClientPartyData {
    public record XPNotification(int amount, long timestamp) {}
    
    private static UUID leaderUUID;
    private static Map<UUID, String> members = new HashMap<>(); // memberUUID -> memberName
    private static Map<UUID, List<XPNotification>> xpNotifications = new HashMap<>(); // sourceUUID -> List<XPNotification>

    private static final int XP_NOTIFICATION_EXPIRATION_TIME = 3000; // 3 seconds
    
    // #region Party Management

    /**
     * Checks if a player is in a party.
     * @return true if the player is in a party, false otherwise
     */
    public static boolean isInAParty() {
        return leaderUUID != null;
    }

    /**
     * Checks if a player is the leader of the party.
     * @param memberUUID The UUID of the player to check
     * @return true if the player is the leader of the party, false otherwise
     */
    public static boolean isLeader(UUID memberUUID) {
        return leaderUUID != null && leaderUUID.equals(memberUUID);
    }

    /**
     * Checks if a player is a member of the party.
     * @param memberUUID The UUID of the player to check
     * @return true if the player is a member of the party, false otherwise
     */
    public static boolean isMember(UUID memberUUID) {
        return members.containsKey(memberUUID);
    }

    /**
     * Gets the UUID of the party leader.
     * @return The UUID of the party leader
     */
    public static UUID getLeaderUUID() {
        return leaderUUID;
    }

    /**
     * Gets the members of the party.
     * @return A map of member UUIDs to their names
     */
    public static Map<UUID, String> getMembers() {
        return new HashMap<>(members);  // Return a copy to prevent external modification
    }

    /**
     * Gets the name of a member of the party.
     * @param memberUUID The UUID of the member to get the name of
     * @return The name of the member, or null if not found
     */
    public static String getMemberName(UUID memberUUID) {
        return members.get(memberUUID);
    }

    /**
     * Gets all member UUIDs in the party.
     * @return A set of member UUIDs
     */
    public static java.util.Set<UUID> getMemberUUIDs() {
        return new java.util.HashSet<>(members.keySet());
    }


    /**
     * Sets the party data on the client.
     * @param leaderUUID The UUID of the party leader
     * @param members A map of member UUIDs to their names
     */
    public static void setParty(UUID leaderUUID, Map<UUID, String> members) {
        ClientPartyData.leaderUUID = leaderUUID;
        ClientPartyData.members.clear();
        ClientPartyData.members.putAll(members);  // Copy data, don't reassign reference
    }

    /**
     * Clears the party data on the client.
     */
    public static void clearParty() {
        leaderUUID = null;
        members.clear();
    }

    // #endregion

    // #region XP Notifications

    /**
     * Adds XP notification to the client.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @param amount The amount of XP
     */
    public static void addXPNotification(UUID sourceUUID, int amount) {
        xpNotifications.computeIfAbsent(sourceUUID, k -> new ArrayList<>()).add(new XPNotification(amount, System.currentTimeMillis()));
    }

    /**
     * Gets the most recent XP notification from the client.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @return The most recent XP notification, or null if not found
     */
    public static XPNotification getXPNotification(UUID sourceUUID) {
        List<XPNotification> notifications = xpNotifications.get(sourceUUID);
        if (notifications == null || notifications.isEmpty()) return null;

        // Get the most recent notification
        XPNotification notification = notifications.get(notifications.size() - 1);
        
        long age = System.currentTimeMillis() - notification.timestamp();
        if (age > XP_NOTIFICATION_EXPIRATION_TIME) {
            xpNotifications.remove(sourceUUID);

            return null;
        }

        return notification;  // Records are immutable, so safe to return directly
    }

    /**
     * Gets all XP notifications for a specific player.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @return A list of XP notifications, or empty list if none found
     */
    public static List<XPNotification> getAllXPNotifications(UUID sourceUUID) {
        List<XPNotification> notifications = xpNotifications.get(sourceUUID);
        if (notifications == null) return new ArrayList<>();
        
        // Filter out expired notifications
        long currentTime = System.currentTimeMillis();
        return notifications.stream()
            .filter(notification -> currentTime - notification.timestamp() <= XP_NOTIFICATION_EXPIRATION_TIME)
            .toList();
    }

    /**
     * Gets the total XP amount from all notifications for a specific player.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @return The total XP amount, or 0 if no valid notifications
     */
    public static int getTotalXPFromPlayer(UUID sourceUUID) {
        return getAllXPNotifications(sourceUUID).stream()
            .mapToInt(XPNotification::amount)
            .sum();
    }

    /**
     * Cleans up expired XP notifications.
     * Call this periodically to prevent memory leaks.
     */
    public static void cleanupExpiredNotifications() {
        long currentTime = System.currentTimeMillis();
        xpNotifications.entrySet().removeIf(entry -> {
            List<XPNotification> notifications = entry.getValue();
            
            // Remove expired notifications from the list
            notifications.removeIf(notification -> {
                boolean expired = currentTime - notification.timestamp() > XP_NOTIFICATION_EXPIRATION_TIME;
                return expired;
            });
            
            // Remove the entire entry if no notifications remain
            return notifications.isEmpty();
        });
    }

    // #endregion

}
