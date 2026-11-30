package jp.amaterasu_hyouka.core.profile;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerProfileCache {
    private PlayerProfileCache(){}

    private static final Map<UUID, PlayerProfile> CACHE = new ConcurrentHashMap<>();

    public static CompletableFuture<PlayerProfile> get(Player player) {return get(player.getUniqueId());}
    public static CompletableFuture<PlayerProfile> get(String uuid) {return get(UUID.fromString(uuid));}
    public static CompletableFuture<PlayerProfile> get(UUID uuid) {
        PlayerProfile profile = CACHE.get(uuid);
        if (profile != null) return CompletableFuture.completedFuture(profile);
        return load(uuid);
    }

    public static void remove(Player player) {remove(player.getUniqueId());}
    public static void remove(String uuid) {remove(UUID.fromString(uuid));}
    public static void remove(UUID uuid) {
        CACHE.remove(uuid);
    }

    public static void clear() {
        CACHE.clear();
    }

    public static void init(PlayerProfile profile) {
        UUID uuid = profile.getId();
        if (uuid != null && profile.hasTextures()) {
            CACHE.put(uuid, profile.clone());
        }
    }

    public static CompletableFuture<PlayerProfile> load(UUID uuid) {
        return Bukkit.createProfile(uuid).update()
                .thenApply(profile -> {
                    if (profile.hasTextures()) CACHE.put(uuid, profile);
                    return profile;
                })
                .exceptionally(e -> null);
    }
}
