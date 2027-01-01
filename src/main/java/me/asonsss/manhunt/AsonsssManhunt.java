package me.asonsss.manhunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.StructureType;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Ambient;
import org.bukkit.entity.Animals;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowman;
import org.bukkit.entity.WaterMob;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.StructurePiece;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.StructureSearchResult;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Полный исходный код плагина: Asonsss_manhunt (Версия 1.8.9 — Совместимость с Paper 26.3)
 */
public class AsonsssManhunt extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    public enum GameState {
        IDLE,
        PREPARE,
        DIFFICULTY_SELECTED,
        PICKING_PLACE,
        WAITING_READY,
        COUNTDOWN,
        PRE_HIT_WAIT,
        IN_GAME,
        REPLAYING_DEATH,
        ENDED
    }

    public enum DifficultyMode {
        EASY("EASY", ChatColor.GREEN, 30.0, 10000.0, 1000.0, 300),
        MEDIUM("MEDIUM", ChatColor.YELLOW, 30.0, 9000.0, 1000.0, 240),
        HARD("HARD", ChatColor.RED, 20.0, 8000.0, 1000.0, 180),
        IMPOSSIBLE("IMPOSSIBLE", ChatColor.DARK_PURPLE, 20.0, 30000000.0, 1000.0, 120);

        private final String displayName;
        private final ChatColor color;
        private final double speedrunnerMaxHealth;
        private final double gameBorderSize;
        private final double pickPlaceBorderSize;
        private final int pickPlaceInitialSeconds;

        DifficultyMode(String displayName, ChatColor color, double speedrunnerMaxHealth, double gameBorderSize, double pickPlaceBorderSize, int pickPlaceInitialSeconds) {
            this.displayName = displayName;
            this.color = color;
            this.speedrunnerMaxHealth = speedrunnerMaxHealth;
            this.gameBorderSize = gameBorderSize;
            this.pickPlaceBorderSize = pickPlaceBorderSize;
            this.pickPlaceInitialSeconds = pickPlaceInitialSeconds;
        }

        public String getDisplayName() {
            return displayName;
        }

        public ChatColor getColor() {
            return color;
        }

        public String getColoredDisplayName() {
            return color + displayName;
        }

        public double getSpeedrunnerMaxHealth() {
            return speedrunnerMaxHealth;
        }

        public double getGameBorderSize() {
            return gameBorderSize;
        }

        public double getPickPlaceBorderSize() {
            return pickPlaceBorderSize;
        }

        public int getPickPlaceInitialSeconds() {
            return pickPlaceInitialSeconds;
        }

        public static DifficultyMode fromString(String input) {
            if (input == null) return null;
            switch (input.toLowerCase(Locale.ROOT)) {
                case "easy":
                    return EASY;
                case "medium":
                    return MEDIUM;
                case "hard":
                    return HARD;
                case "impossible":
                    return IMPOSSIBLE;
                default:
                    return null;
            }
        }
    }

    private static final class BlockPos {
        private final String worldName;
        private final int x;
        private final int y;
        private final int z;

        public BlockPos(String worldName, int x, int y, int z) {
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public static BlockPos of(Block block) {
            return new BlockPos(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }

        public Block toBlock() {
            World w = Bukkit.getWorld(worldName);
            return w != null ? w.getBlockAt(x, y, z) : null;
        }

        public String serialize() {
            return worldName + ":" + x + ":" + y + ":" + z;
        }

        public static BlockPos deserialize(String s) {
            if (s == null) return null;
            String[] parts = s.split(":");
            if (parts.length != 4) return null;
            try {
                return new BlockPos(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof BlockPos)) return false;
            BlockPos that = (BlockPos) o;
            return x == that.x && y == that.y && z == that.z && Objects.equals(worldName, that.worldName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(worldName, x, y, z);
        }
    }

    // =========================================================================
    // СТРУКТУРЫ ДАННЫХ ДЛЯ 10-СЕКУНДНОГО ПОВТОРА СМЕРТИ (DEATH REPLAY)
    // =========================================================================

    private static final class CachedEquipment {
        final ItemStack helmet;
        final ItemStack chestplate;
        final ItemStack leggings;
        final ItemStack boots;
        final ItemStack mainHand;
        final ItemStack offHand;
        int ticksSinceRefresh;

        CachedEquipment(EntityEquipment eq) {
            // EntityEquipment.get*() в Paper/CraftBukkit уже возвращает копию — повторный .clone() не нужен
            this.helmet = eq != null ? eq.getHelmet() : null;
            this.chestplate = eq != null ? eq.getChestplate() : null;
            this.leggings = eq != null ? eq.getLeggings() : null;
            this.boots = eq != null ? eq.getBoots() : null;
            this.mainHand = eq != null ? eq.getItemInMainHand() : null;
            this.offHand = eq != null ? eq.getItemInOffHand() : null;
            this.ticksSinceRefresh = 0;
        }
    }

    private static final class PlayerSnapshot {
        final UUID uuid;
        final String name;
        final String displayName;
        final World world;
        final double x;
        final double y;
        final double z;
        final float yaw;
        final float pitch;
        final boolean sneaking;
        final Pose pose;
        final Object playerProfile;
        final boolean swungHand;
        final boolean hurt;
        final ItemStack helmet;
        final ItemStack chestplate;
        final ItemStack leggings;
        final ItemStack boots;
        final ItemStack mainHand;
        final ItemStack offHand;

        PlayerSnapshot(Player p, Location loc, boolean swungHand, boolean hurt, Object cachedProfile, CachedEquipment eq) {
            this.uuid = p.getUniqueId();
            this.name = p.getName();
            this.displayName = p.getDisplayName();
            this.world = loc.getWorld();
            this.x = loc.getX();
            this.y = loc.getY();
            this.z = loc.getZ();
            this.yaw = loc.getYaw();
            this.pitch = loc.getPitch();
            this.sneaking = p.isSneaking();
            this.pose = p.getPose();
            this.playerProfile = cachedProfile;
            this.swungHand = swungHand;
            this.hurt = hurt;
            this.helmet = eq != null ? eq.helmet : null;
            this.chestplate = eq != null ? eq.chestplate : null;
            this.leggings = eq != null ? eq.leggings : null;
            this.boots = eq != null ? eq.boots : null;
            this.mainHand = eq != null ? eq.mainHand : null;
            this.offHand = eq != null ? eq.offHand : null;
        }

        Location toLocation() {
            return new Location(world, x, y, z, yaw, pitch);
        }
    }

    private static final class EntitySnapshot {
        final UUID uuid;
        final EntityType type;
        final World world;
        final double x;
        final double y;
        final double z;
        final float yaw;
        final float pitch;
        final ItemStack droppedItem;
        final ItemStack helmet;
        final ItemStack chestplate;
        final ItemStack leggings;
        final ItemStack boots;
        final ItemStack mainHand;

        EntitySnapshot(Entity entity, Location loc, CachedEquipment eq) {
            this.uuid = entity.getUniqueId();
            this.type = entity.getType();
            this.world = loc.getWorld();
            this.x = loc.getX();
            this.y = loc.getY();
            this.z = loc.getZ();
            this.yaw = loc.getYaw();
            this.pitch = loc.getPitch();
            this.droppedItem = null;
            this.helmet = eq != null ? eq.helmet : null;
            this.chestplate = eq != null ? eq.chestplate : null;
            this.leggings = eq != null ? eq.leggings : null;
            this.boots = eq != null ? eq.boots : null;
            this.mainHand = eq != null ? eq.mainHand : null;
        }

        Location toLocation() {
            return new Location(world, x, y, z, yaw, pitch);
        }
    }

    private static final class BlockChangeRecord {
        final BlockPos pos;
        final BlockData beforeData;
        final BlockData afterData;

        BlockChangeRecord(BlockPos pos, BlockData beforeData, BlockData afterData) {
            this.pos = pos;
            this.beforeData = beforeData;
            this.afterData = afterData;
        }
    }

    private static final class ReplayFrame {
        final List<PlayerSnapshot> players = new ArrayList<>();
        final List<EntitySnapshot> entities = new ArrayList<>();
        final List<BlockChangeRecord> blockChanges = new ArrayList<>();
    }

    private static final class DisconnectedPlayerSnapshot {
        final Location location;
        final ItemStack[] contents;
        final ItemStack[] armorContents;
        final ItemStack offHand;
        final ItemStack[] enderChestContents;
        final double health;
        final int foodLevel;
        final float saturation;
        final float exhaustion;
        final int level;
        final float exp;
        final int fireTicks;
        final GameMode gameMode;
        final boolean hadAnyItems;

        DisconnectedPlayerSnapshot(Player p, boolean hadAnyNonPluginItems) {
            this.location = p.getLocation().clone();
            this.contents = cloneItemStackArray(p.getInventory().getStorageContents());
            this.armorContents = cloneItemStackArray(p.getInventory().getArmorContents());
            ItemStack off = p.getInventory().getItemInOffHand();
            this.offHand = (off != null && off.getType() != Material.AIR) ? off.clone() : null;
            this.enderChestContents = cloneItemStackArray(p.getEnderChest().getContents());
            this.health = p.getHealth();
            this.foodLevel = p.getFoodLevel();
            this.saturation = p.getSaturation();
            this.exhaustion = p.getExhaustion();
            this.level = p.getLevel();
            this.exp = p.getExp();
            this.fireTicks = p.getFireTicks();
            this.gameMode = p.getGameMode();
            this.hadAnyItems = hadAnyNonPluginItems;
        }
    }

    private static final String PLUGIN_VERSION = "1.8.9";
    private static final String WORLD_RESET_FLAG_NAME = "pending_world_reset.flag";
    private static final String[] REQUIRED_PLAYER_DATA_SUBDIRS = {
            "playerdata",
            "players/data",
            "players/advancements",
            "players/stats",
            "advancements",
            "stats",
            "data"
    };
    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private static final float STARTING_SPEED_V_WALK_SPEED = 0.4f;

    private static final String SOUND_ELECTRIC_PIANO = "block.note_block.pling";
    private static final String SOUND_LEVELUP = "entity.player.levelup";
    private static final String SOUND_WITHER_SPAWN = "entity.wither.spawn";
    private static final String SOUND_CHALLENGE_COMPLETE = "ui.toast.challenge_complete";
    private static final String SOUND_PLAYER_HURT = "entity.player.hurt";

    private static final float PITCH_C_OCTAVE_1 = 0.707107f;
    private static final float PITCH_E_OCTAVE_1 = 0.890899f;
    private static final float PITCH_G_OCTAVE_2 = 1.059463f;
    private static final float PITCH_C_OCTAVE_2 = 1.414214f;
    private static final float PITCH_E_OCTAVE_2 = 1.781797f;

    private static final String TEAM_SPEEDRUNNER = "mh_speedrunner";
    private static final String TEAM_HUNTERS = "mh_hunters";
    private static final String OBJECTIVE_SIDEBAR = "mh_sidebar";
    private static final String SIDEBAR_TEAM_PREFIX = "mh_sb_";
    private static final String SIDEBAR_DIVIDER = ChatColor.DARK_GRAY + "==============================";
    private static final String[] SIDEBAR_ENTRIES = {
            "§0§r", "§1§r", "§2§r", "§3§r", "§4§r", "§5§r", "§6§r", "§7§r", "§8§r"
    };

    // Теги интерактивных предметов хотбара (v1.8.0)
    private static final String UI_ROLE_HUNTER = "ROLE_HUNTER";
    private static final String UI_ROLE_SPEEDRUNNER = "ROLE_SPEEDRUNNER";
    private static final String UI_ROLE_LEAVE = "ROLE_LEAVE";
    private static final String UI_DIFF_EASY = "DIFF_EASY";
    private static final String UI_DIFF_MEDIUM = "DIFF_MEDIUM";
    private static final String UI_DIFF_HARD = "DIFF_HARD";
    private static final String UI_DIFF_IMPOSSIBLE = "DIFF_IMPOSSIBLE";
    private static final String UI_PICKPLACE_START = "PICKPLACE_START";
    private static final String UI_READY_YES = "READY_YES";
    private static final String UI_READY_NO = "READY_NO";

    private static final double PRE_GAME_BORDER_SIZE = 30.0;
    private static final double COUNTDOWN_FINAL_BORDER_SIZE = 10.0;
    private static final double DEFAULT_MINECRAFT_BORDER = 30000000.0;
    private static final long IMPOSSIBLE_TIME_LIMIT_SECONDS = 4L * 60L * 60L;
    private static final int MAX_PAUSE_SECONDS = 180;
    private static final long PAUSE_COOLDOWN_MILLIS = 10L * 60L * 1000L;
    private static final long COMBAT_PAUSE_LOCK_MILLIS = 60L * 1000L;
    private static final int REPLAY_BUFFER_TICKS = 200;
    private static final double REPLAY_CAPTURE_RADIUS = 18.0;
    private static final double REPLAY_BLOCK_CAPTURE_RADIUS = 20.0;
    private static final long REPLAY_INTERACTION_WINDOW_MILLIS = 15_000L;
    private static final int OCEAN_CHECK_RADIUS = 200;

    // Константы v1.8.0–v1.8.5
    private static final int PICK_PLACE_INITIAL_SECONDS = 120; // Базовое значение (IMPOSSIBLE: 2 мин; EASY: 5, MEDIUM: 4, HARD: 3)
    private static final int PICK_PLACE_RESTART_BONUS_SECONDS = 120; // +2 минуты после перезапуска мира (/sp restart)
    private static final int MAX_SP_RESTARTS = 2;
    private static final int SPEEDRUNNER_LOCK_SECONDS = 10;
    private static final double PORTAL_HIGHLIGHT_RADIUS = 64.0;
    private static final int PORTAL_HIGHLIGHT_DURATION_TICKS = 100; // 5 секунд
    private static final double STRONGHOLD_MAX_DISTANCE = 500.0;
    private static final int REPLAY_EQUIPMENT_REFRESH_TICKS = 5;
    private static final int REPLAY_MOB_EQUIPMENT_REFRESH_TICKS = 10;
    private static final int COMPASS_FAR_MOVE_THRESHOLD_SQ = 9; // >= 3 блока по XZ для обновления на дальней дистанции
    private static final int COMPASS_CLOSE_CHASE_RADIUS_SQ = 144; // <= 12 блоков — точное обновление на каждый 1 блок

    private static final int BOX_MIN_X = -10;
    private static final int BOX_MAX_X = 9;
    private static final int BOX_MIN_Y = 250;
    private static final int BOX_MAX_Y = 269;
    private static final int BOX_MIN_Z = -10;
    private static final int BOX_MAX_Z = 9;

    private GameState gameState = GameState.IDLE;
    private DifficultyMode selectedDifficulty = null;

    private UUID speedrunnerUuid = null;
    private final Set<UUID> hunterUuids = new HashSet<>();
    private final Set<UUID> readyPlayers = new HashSet<>();

    // Самостоятельный выбор ролей и 10-секундное закрепление спидранера (v1.8.0)
    private final Set<UUID> speedrunnerCandidates = new LinkedHashSet<>();
    private BukkitTask speedrunnerLockTask = null;
    private BossBar speedrunnerLockBossBar = null;
    private int speedrunnerLockSecondsLeft = 0;

    // Таймер выбора места и лимит /sp restart (v1.8.0)
    private BukkitTask pickPlaceTimerTask = null;
    private BossBar pickPlaceBossBar = null;
    private int pickPlaceSecondsLeft = 0;
    private int pickPlaceMaxSeconds = PICK_PLACE_INITIAL_SECONDS;
    private boolean pickPlaceRestartInProgress = false;
    private int spRestartsUsed = 0;
    private Location lastPickPlaceRunnerLocation = null;

    // Подсветка портала (/portal, /pr) (v1.8.0)
    private BukkitTask portalHighlightTask = null;
    private final List<Entity> activePortalHighlightEntities = new ArrayList<>();

    // Правило входа в Энд раньше спидранера (проверка при переходе в мир, без сканирования блоков isNearEndPortal)
    private boolean speedrunnerEnteredNether = false;
    private boolean speedrunnerEnteredEnd = false;
    private final Set<UUID> wipeDropsOnNextDeath = new HashSet<>();

    private final Map<World.Environment, Location> lastRunnerLocations = new EnumMap<>(World.Environment.class);
    private final Map<UUID, Location> lastRunnerLocationsByWorld = new HashMap<>();
    private final Map<UUID, BlockPos> lastHunterCompassTarget = new HashMap<>();
    private final Map<UUID, Integer> lastHunterCompassSlot = new HashMap<>();
    private final Set<PotionEffectType> trackedRunnerEffects = new HashSet<>();
    private int startingSpeedRemainingTicks = 0;

    private final Set<BlockPos> runnerOverworldPortalBlocks = new HashSet<>();
    private Location runnerOverworldPortalCenter = null;
    private final Set<BlockPos> runnerInitialNetherPortalBlocks = new HashSet<>();
    private Location runnerInitialNetherPortalCenter = null;
    private long lastWrongPortalWarningMillis = 0L;
    private long lastBorderWarningMillis = 0L;
    private final Map<UUID, Long> lastPreGameZoneReturnNoticeMillis = new HashMap<>();

    private World activeOverworld = null;
    private Location chosenStartLocation = null;
    private boolean waitingBoxBuilt = false;
    private final Random random = new Random();

    private BukkitTask countdownTask = null;
    private BukkitTask preHitWaitTask = null;
    private BukkitTask gameLoopTask = null;
    private BukkitTask scoreboardAndTimerTask = null;
    private BukkitTask replayRecordingTask = null;
    private BukkitTask replayPlaybackTask = null;

    private final LinkedList<ReplayFrame> replayFrames = new LinkedList<>();
    private final List<BlockChangeRecord> pendingBlockChangesThisTick = new ArrayList<>();
    private final Set<UUID> swungHandThisTick = new HashSet<>();
    private final Set<UUID> hurtThisTick = new HashSet<>();
    private final Map<UUID, Long> runnerInteractedEntities = new HashMap<>();
    private final Map<UUID, Object> cachedPlayerProfiles = new HashMap<>();
    private final Map<UUID, CachedEquipment> replayEquipmentCache = new HashMap<>();
    private final Set<UUID> replayEquipmentDirty = new HashSet<>();
    private Method cachedGetPlayerProfileMethod = null;
    private boolean getPlayerProfileMethodChecked = false;
    private final Map<UUID, LivingEntity> replayPlayerClones = new HashMap<>();
    private final Map<UUID, Entity> replayEntityClones = new HashMap<>();
    private final Map<UUID, ItemStack> cachedPlayerSkulls = new HashMap<>();
    private final Set<String> replayTeamEntries = new HashSet<>();
    private boolean huntersWinAnnouncedThisGame = false;
    private boolean speedrunnerDiedThisGame = false;
    private boolean gameHasEnded = false;
    private final Set<UUID> gameEndVotes = new HashSet<>();
    private final Set<UUID> gameRestartVotes = new HashSet<>();
    private Location lastReplaySpectatorLoc = null;

    private long elapsedGameSeconds = 0L;
    private boolean scoreboardActive = false;
    private final String[] lastSidebarLines = new String[SIDEBAR_ENTRIES.length];
    private String cachedRunnerName = "Не выбран";

    private boolean prePauseActive = false;
    private boolean gamePaused = false;
    private boolean longTermStopped = false;
    private long pauseCooldownEndMillis = 0L;
    private long combatCooldownEndMillis = 0L;
    private BukkitTask pauseTask = null;
    private BossBar pauseBossBar = null;
    private BossBar stopBossBar = null;
    private final Map<UUID, Collection<PotionEffect>> savedEffectsDuringPause = new HashMap<>();
    private final Map<UUID, Location> frozenLocationsDuringStop = new HashMap<>();
    private final Map<UUID, DisconnectedPlayerSnapshot> disconnectedPlayerSnapshots = new HashMap<>();

    private NamespacedKey compassKey;
    private NamespacedKey uiItemKey;
    private File savedStateFile;

    @Override
    public void onLoad() {
        File dataFolder = getDataFolder();
        File resetFlag = new File(dataFolder, WORLD_RESET_FLAG_NAME);
        if (!resetFlag.exists()) {
            return;
        }

        String baseWorldName = readLevelNameFromFlagOrProperties(resetFlag);
        if (!resetFlag.delete()) {
            getLogger().warning("Не удалось удалить флаг сброса мира: " + resetFlag.getAbsolutePath());
        }
        File savedState = new File(dataFolder, "saved_state.yml");
        if (savedState.exists()) {
            savedState.delete();
        }

        File worldContainer = Bukkit.getWorldContainer();
        if (worldContainer == null || !worldContainer.exists()) {
            worldContainer = new File(".");
        }

        getLogger().info("[Asonsss_manhunt] Выполняется полный сброс мира (/manhunt game restart): удаляем "
                + baseWorldName + ", " + baseWorldName + "_nether, " + baseWorldName + "_the_end и данные игроков...");

        File baseWorldDir = new File(worldContainer, baseWorldName);
        deleteDirectoryContentsPreservingSessionLock(baseWorldDir);
        ensureWorldDataDirectories(baseWorldDir);
        deleteDirectoryContentsPreservingSessionLock(new File(worldContainer, baseWorldName + "_nether"));
        deleteDirectoryContentsPreservingSessionLock(new File(worldContainer, baseWorldName + "_the_end"));

        File[] children = worldContainer.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory() && child.getName().startsWith("manhunt_world_")) {
                    deleteDirectoryRecursive(child);
                }
            }
        }
        getLogger().info("[Asonsss_manhunt] Все 3 измерения, достижения, статистика и данные игроков очищены; каталоги playerdata и players/data восстановлены для сохранения игроков!");
    }

    @Override
    public void onEnable() {
        this.compassKey = new NamespacedKey(this, "hunter_compass");
        this.uiItemKey = new NamespacedKey(this, "manhunt_ui_item");
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        this.savedStateFile = new File(getDataFolder(), "saved_state.yml");

        Bukkit.getPluginManager().registerEvents(this, this);

        registerCommand("manhunt");
        registerCommand("sp");
        registerCommand("ready");
        registerCommand("unready");
        registerCommand("fortrest");
        registerCommand("portal");
        registerCommand("stronghold");
        registerCommand("pause");
        registerCommand("compass");
        registerCommand("stop");
        registerCommand("resume");

        setupScoreboardTeams();
        startCompassAndEffectTask();
        startScoreboardAndTimerTask();
        startReplayRecordingTask();

        loadSavedGameStateIfPresent();
        ensureBaseWorldDataDirectoriesExist();
        disableWorldBorderRedWarningAllWorlds();

        getLogger().info("Asonsss_manhunt v" + PLUGIN_VERSION + " успешно запущен!");
    }

    @Override
    public void onDisable() {
        cleanupPortalHighlight();
        cancelSpeedrunnerLockCountdown();
        cancelPickPlaceTimer();

        File resetFlag = new File(getDataFolder(), WORLD_RESET_FLAG_NAME);
        if (resetFlag.exists()) {
            clearSavedGameStateFile();
        } else if (longTermStopped && gameState == GameState.IN_GAME) {
            saveGameStateToDisk();
        } else {
            cancelCountdown();
            stopPauseImmediately(false);
            cleanupReplayEntities();
            removeWaitingBox();
            clearSidebarScoreboard();
            resetAllPlayerStates();
        }
        if (gameLoopTask != null) {
            gameLoopTask.cancel();
            gameLoopTask = null;
        }
        if (scoreboardAndTimerTask != null) {
            scoreboardAndTimerTask.cancel();
            scoreboardAndTimerTask = null;
        }
        if (replayRecordingTask != null) {
            replayRecordingTask.cancel();
            replayRecordingTask = null;
        }
        if (replayPlaybackTask != null) {
            replayPlaybackTask.cancel();
            replayPlaybackTask = null;
        }
    }

    private void registerCommand(String name) {
        PluginCommand cmd = getCommand(name);
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
    }

    private void setupScoreboardTeams() {
        try {
            Scoreboard mainBoard = Bukkit.getScoreboardManager() != null
                    ? Bukkit.getScoreboardManager().getMainScoreboard()
                    : null;
            if (mainBoard == null) return;

            Team srTeam = mainBoard.getTeam(TEAM_SPEEDRUNNER);
            if (srTeam == null) {
                srTeam = mainBoard.registerNewTeam(TEAM_SPEEDRUNNER);
            }
            srTeam.setColor(ChatColor.RED);
            srTeam.setPrefix(ChatColor.RED.toString());

            Team hunterTeam = mainBoard.getTeam(TEAM_HUNTERS);
            if (hunterTeam == null) {
                hunterTeam = mainBoard.registerNewTeam(TEAM_HUNTERS);
            }
            hunterTeam.setColor(ChatColor.BLUE);
            hunterTeam.setPrefix(ChatColor.BLUE.toString());
        } catch (Throwable t) {
            getLogger().warning("Не удалось инициализировать команды Scoreboard: " + t.getMessage());
        }
    }

    // =========================================================================
    // ИНТЕРАКТИВНЫЕ ПРЕДМЕТЫ ХОТБАРА (РОЛИ, СЛОЖНОСТЬ, ЗВЕЗДА НЕЗЕРА, ГОТОВНОСТЬ)
    // =========================================================================

    private ItemStack createUiItem(Material material, String displayName, String tag, List<String> lore) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            if (lore != null && !lore.isEmpty()) {
                meta.setLore(lore);
            }
            meta.getPersistentDataContainer().set(uiItemKey, PersistentDataType.STRING, tag);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String getUiItemTag(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(uiItemKey, PersistentDataType.STRING);
    }

    private boolean isManhuntUiItem(ItemStack item) {
        return getUiItemTag(item) != null;
    }

    private void removeAllUiItems(Player player) {
        if (player == null) return;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isManhuntUiItem(contents[i])) {
                player.getInventory().setItem(i, null);
            }
        }
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if (isManhuntUiItem(offhand)) {
            player.getInventory().setItemInOffHand(null);
        }
    }

    private void giveRoleSelectionHotbar(Player player) {
        if (player == null) return;
        player.getInventory().clear();
        player.getInventory().setItem(0, createUiItem(
                Material.BLUE_CONCRETE,
                ChatColor.BLUE + "" + ChatColor.BOLD + "Охотник (ПКМ)",
                UI_ROLE_HUNTER,
                Collections.singletonList(ChatColor.GRAY + "Нажмите ПКМ, чтобы стать охотником")
        ));
        player.getInventory().setItem(1, createUiItem(
                Material.RED_CONCRETE,
                ChatColor.RED + "" + ChatColor.BOLD + "Спидранер (ПКМ)",
                UI_ROLE_SPEEDRUNNER,
                Arrays.asList(
                        ChatColor.GRAY + "Нажмите ПКМ, чтобы стать спидранером",
                        ChatColor.GRAY + "Запускает 10-сек. отсчёт (при споре — рандом)"
                )
        ));
        player.getInventory().setItem(2, createUiItem(
                Material.BARRIER,
                ChatColor.GRAY + "" + ChatColor.BOLD + "Выйти из роли (ПКМ)",
                UI_ROLE_LEAVE,
                Collections.singletonList(ChatColor.GRAY + "Нажмите ПКМ, чтобы сбросить текущую роль")
        ));
    }

    private void giveDifficultySelectionHotbar(Player speedrunner) {
        if (speedrunner == null) return;
        speedrunner.getInventory().clear();
        speedrunner.getInventory().setItem(0, createUiItem(
                Material.LIME_CONCRETE,
                ChatColor.GREEN + "" + ChatColor.BOLD + "Сложность: EASY (ПКМ)",
                UI_DIFF_EASY,
                Collections.singletonList(ChatColor.GRAY + "30 HP (+1 HP/охотник), баффы, /fortrest, /portal, /stronghold")
        ));
        speedrunner.getInventory().setItem(1, createUiItem(
                Material.YELLOW_CONCRETE,
                ChatColor.YELLOW + "" + ChatColor.BOLD + "Сложность: MEDIUM (ПКМ)",
                UI_DIFF_MEDIUM,
                Collections.singletonList(ChatColor.GRAY + "30 HP, Скорость V, Сила II, Регенерация II")
        ));
        speedrunner.getInventory().setItem(2, createUiItem(
                Material.RED_CONCRETE,
                ChatColor.RED + "" + ChatColor.BOLD + "Сложность: HARD (ПКМ)",
                UI_DIFF_HARD,
                Collections.singletonList(ChatColor.GRAY + "20 HP, только Скорость V (+20с/охотник)")
        ));
        speedrunner.getInventory().setItem(3, createUiItem(
                Material.PURPLE_CONCRETE,
                ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "Сложность: IMPOSSIBLE (ПКМ)",
                UI_DIFF_IMPOSSIBLE,
                Collections.singletonList(ChatColor.GRAY + "20 HP, без баффов, лимит 4 часа")
        ));
    }

    private void givePickPlaceStarHotbar(Player speedrunner) {
        if (speedrunner == null) return;
        speedrunner.getInventory().clear();
        speedrunner.getInventory().setItem(0, createUiItem(
                Material.NETHER_STAR,
                ChatColor.GOLD + "" + ChatColor.BOLD + "Выбор места старта (ПКМ)",
                UI_PICKPLACE_START,
                Arrays.asList(
                        ChatColor.GRAY + "Нажмите ПКМ для начала выбора места",
                        ChatColor.GRAY + "(аналог /sp pickplace start)"
                )
        ));
    }

    private void giveReadyUnreadyHotbar(Player player) {
        if (player == null) return;
        player.getInventory().clear();
        player.getInventory().setItem(0, createUiItem(
                Material.LIME_CONCRETE,
                ChatColor.GREEN + "" + ChatColor.BOLD + "Готов (ПКМ)",
                UI_READY_YES,
                Collections.singletonList(ChatColor.GRAY + "Заменяет команду /ready")
        ));
        player.getInventory().setItem(1, createUiItem(
                Material.RED_CONCRETE,
                ChatColor.RED + "" + ChatColor.BOLD + "Не готов (ПКМ)",
                UI_READY_NO,
                Collections.singletonList(ChatColor.GRAY + "Заменяет команду /unready")
        ));
    }

    private boolean isRoleSelectionStage() {
        return gameState == GameState.PREPARE
                || gameState == GameState.DIFFICULTY_SELECTED
                || gameState == GameState.PICKING_PLACE;
    }

    private void handleUiItemRightClick(Player player, String tag) {
        UUID uuid = player.getUniqueId();

        switch (tag) {
            case UI_ROLE_HUNTER: {
                if (!isRoleSelectionStage()) {
                    player.sendMessage(ChatColor.RED + "Выбор ролей уже завершён.");
                    return;
                }
                if (speedrunnerUuid != null && speedrunnerUuid.equals(uuid)) {
                    player.sendMessage(ChatColor.RED + "Вы уже закреплены как спидранер и не можете сменить роль!");
                    return;
                }
                if (speedrunnerCandidates.remove(uuid)) {
                    checkSpeedrunnerCandidatesAfterRemoval();
                }
                if (hunterUuids.contains(uuid)) {
                    player.sendMessage(ChatColor.YELLOW + "Вы уже находитесь в команде охотников.");
                    return;
                }
                hunterUuids.add(uuid);
                assignPlayerToTeam(player, TEAM_HUNTERS, ChatColor.BLUE);
                updateSidebarScoreboard();
                player.sendTitle(ChatColor.BLUE + "Вы охотник", ChatColor.AQUA + "Ожидайте начала игры", 5, 40, 10);
                Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.BLUE + player.getName() + ChatColor.YELLOW + " присоединился к Охотникам!");
                playSoundSafe(player, SOUND_ELECTRIC_PIANO, 1.0f, 1.2f);
                return;
            }

            case UI_ROLE_SPEEDRUNNER: {
                if (!isRoleSelectionStage()) {
                    player.sendMessage(ChatColor.RED + "Выбор ролей уже завершён.");
                    return;
                }
                if (speedrunnerUuid != null) {
                    if (speedrunnerUuid.equals(uuid)) {
                        player.sendMessage(ChatColor.YELLOW + "Вы уже закреплены как спидранер!");
                    } else {
                        player.sendMessage(ChatColor.RED + "Спидранер уже закреплён!");
                    }
                    return;
                }
                if (speedrunnerCandidates.contains(uuid)) {
                    player.sendMessage(ChatColor.YELLOW + "Вы уже подали заявку на спидранера! Дождитесь окончания 10-секундного отсчёта.");
                    return;
                }
                if (hunterUuids.remove(uuid)) {
                    removePlayerFromScoreboardTeam(player);
                    updateSidebarScoreboard();
                }
                speedrunnerCandidates.add(uuid);
                Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.RED + player.getName()
                        + ChatColor.YELLOW + " претендует на роль Спидранера! (Претендентов: "
                        + ChatColor.AQUA + speedrunnerCandidates.size() + ChatColor.YELLOW + ")");
                playSoundSafe(player, SOUND_ELECTRIC_PIANO, 1.0f, 1.5f);

                if (speedrunnerLockTask == null) {
                    startSpeedrunnerLockCountdown();
                } else {
                    updateSpeedrunnerLockBossBar();
                }
                return;
            }

            case UI_ROLE_LEAVE: {
                if (!isRoleSelectionStage()) {
                    player.sendMessage(ChatColor.RED + "Сейчас нельзя сбросить роль.");
                    return;
                }
                if (speedrunnerUuid != null && speedrunnerUuid.equals(uuid)) {
                    player.sendMessage(ChatColor.RED + "Вы уже закреплены как спидранер и не можете сменить или сбросить роль!");
                    return;
                }
                boolean removedHunter = hunterUuids.remove(uuid);
                boolean removedCandidate = speedrunnerCandidates.remove(uuid);
                if (removedCandidate) {
                    checkSpeedrunnerCandidatesAfterRemoval();
                }
                if (removedHunter) {
                    removePlayerFromScoreboardTeam(player);
                    updateSidebarScoreboard();
                }
                if (removedHunter || removedCandidate) {
                    player.sendMessage(ChatColor.YELLOW + "Вы исключены из выбранной роли.");
                    Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GRAY + player.getName() + " вышел из своей роли.");
                } else {
                    player.sendMessage(ChatColor.GRAY + "У вас сейчас нет выбранной роли.");
                }
                playSoundSafe(player, SOUND_ELECTRIC_PIANO, 0.8f, 0.8f);
                return;
            }

            case UI_DIFF_EASY:
                handleDifficultySelectionBySpeedrunner(player, DifficultyMode.EASY);
                return;
            case UI_DIFF_MEDIUM:
                handleDifficultySelectionBySpeedrunner(player, DifficultyMode.MEDIUM);
                return;
            case UI_DIFF_HARD:
                handleDifficultySelectionBySpeedrunner(player, DifficultyMode.HARD);
                return;
            case UI_DIFF_IMPOSSIBLE:
                handleDifficultySelectionBySpeedrunner(player, DifficultyMode.IMPOSSIBLE);
                return;

            case UI_PICKPLACE_START: {
                if (speedrunnerUuid == null || !speedrunnerUuid.equals(uuid)) {
                    player.sendMessage(ChatColor.RED + "Этот предмет доступен только спидранеру!");
                    return;
                }
                if (gameState != GameState.DIFFICULTY_SELECTED) {
                    player.sendMessage(ChatColor.RED + "Сначала выберите сложность игры!");
                    return;
                }
                startPickPlace(player);
                return;
            }

            case UI_READY_YES:
                handleReadyCommand(player, true);
                return;

            case UI_READY_NO:
                handleReadyCommand(player, false);
                return;

            default:
                break;
        }
    }

    private void startSpeedrunnerLockCountdown() {
        cancelSpeedrunnerLockCountdown();
        speedrunnerLockSecondsLeft = SPEEDRUNNER_LOCK_SECONDS;
        speedrunnerLockBossBar = Bukkit.createBossBar(
                ChatColor.RED + "Закрепление спидранера через: " + speedrunnerLockSecondsLeft + " сек.",
                BarColor.RED,
                BarStyle.SOLID
        );
        for (Player p : Bukkit.getOnlinePlayers()) {
            speedrunnerLockBossBar.addPlayer(p);
        }
        updateSpeedrunnerLockBossBar();

        speedrunnerLockTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!isRoleSelectionStage() || speedrunnerUuid != null) {
                    cancelSpeedrunnerLockCountdown();
                    return;
                }

                // Оставляем только онлайн-претендентов
                speedrunnerCandidates.removeIf(id -> Bukkit.getPlayer(id) == null);
                if (speedrunnerCandidates.isEmpty()) {
                    cancelSpeedrunnerLockCountdown();
                    Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GRAY
                            + "Отсчёт закрепления спидранера отменён: не осталось претендентов.");
                    return;
                }

                if (speedrunnerLockSecondsLeft > 0) {
                    updateSpeedrunnerLockBossBar();
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        playSoundSafe(p, SOUND_ELECTRIC_PIANO, 0.7f, speedrunnerLockSecondsLeft <= 3 ? 1.5f : 1.0f);
                    }
                    speedrunnerLockSecondsLeft--;
                    return;
                }

                // Время вышло: определяем одного спидранера (рандом, если претендентов больше одного)
                List<UUID> onlineCandidates = new ArrayList<>(speedrunnerCandidates);
                cancelSpeedrunnerLockCountdown();
                speedrunnerCandidates.clear();

                if (onlineCandidates.isEmpty()) {
                    return;
                }

                UUID chosenId = onlineCandidates.get(random.nextInt(onlineCandidates.size()));
                Player winner = Bukkit.getPlayer(chosenId);
                if (winner == null) {
                    return;
                }

                if (onlineCandidates.size() > 1) {
                    Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                            + "Случайный выбор среди " + onlineCandidates.size() + " претендентов выбрал: "
                            + ChatColor.RED + ChatColor.BOLD + winner.getName() + ChatColor.YELLOW + "!");
                }
                lockSpeedrunner(winner);
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    private void updateSpeedrunnerLockBossBar() {
        if (speedrunnerLockBossBar == null) return;
        int sec = Math.max(0, speedrunnerLockSecondsLeft);
        String suffix = speedrunnerCandidates.size() > 1
                ? ChatColor.YELLOW + " (претендентов: " + speedrunnerCandidates.size() + ", рандом)"
                : "";
        speedrunnerLockBossBar.setTitle(ChatColor.RED + "Закрепление спидранера через " + sec + " сек." + suffix);
        speedrunnerLockBossBar.setProgress(Math.max(0.0, Math.min(1.0, sec / (double) SPEEDRUNNER_LOCK_SECONDS)));
    }

    private void checkSpeedrunnerCandidatesAfterRemoval() {
        speedrunnerCandidates.removeIf(id -> Bukkit.getPlayer(id) == null);
        if (speedrunnerCandidates.isEmpty()) {
            if (speedrunnerLockTask != null) {
                cancelSpeedrunnerLockCountdown();
                Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GRAY
                        + "Отсчёт закрепления спидранера отменён: претендентов больше нет.");
            }
        } else {
            updateSpeedrunnerLockBossBar();
        }
    }

    private void cancelSpeedrunnerLockCountdown() {
        if (speedrunnerLockTask != null) {
            speedrunnerLockTask.cancel();
            speedrunnerLockTask = null;
        }
        if (speedrunnerLockBossBar != null) {
            speedrunnerLockBossBar.removeAll();
            speedrunnerLockBossBar = null;
        }
        speedrunnerLockSecondsLeft = 0;
    }

    private void lockSpeedrunner(Player target) {
        if (target == null) return;
        cancelSpeedrunnerLockCountdown();
        speedrunnerCandidates.clear();

        if (hunterUuids.remove(target.getUniqueId())) {
            removeHunterCompass(target);
            removePlayerFromScoreboardTeam(target);
        }

        speedrunnerUuid = target.getUniqueId();
        cachedRunnerName = target.getName();
        spRestartsUsed = 0;
        assignPlayerToTeam(target, TEAM_SPEEDRUNNER, ChatColor.RED);
        giveDifficultySelectionHotbar(target);
        updateSidebarScoreboard();

        target.sendTitle(ChatColor.RED + "Вы спидранер", ChatColor.YELLOW + "Выберите сложность блоками в хотбаре!", 10, 70, 20);
        target.sendMessage(ChatColor.GREEN + "Вы закреплены как Спидранер и больше не можете менять роль.");
        target.sendMessage(ChatColor.YELLOW + "Нажмите ПКМ по одному из 4 цветных блоков сложности (или используйте /sp difficulty select).");
        playSoundSafe(target, SOUND_LEVELUP, 1.0f, 1.2f);

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.RED + target.getName()
                + ChatColor.YELLOW + " закреплён как Спидранер! Ожидается выбор сложности.");
    }

    private void handleDifficultySelectionBySpeedrunner(Player player, DifficultyMode mode) {
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Сложность может выбрать только закреплённый спидранер!");
            return;
        }
        if (gameState != GameState.PREPARE && gameState != GameState.DIFFICULTY_SELECTED) {
            player.sendMessage(ChatColor.RED + "Сейчас нельзя выбрать сложность.");
            return;
        }

        selectedDifficulty = mode;
        gameState = GameState.DIFFICULTY_SELECTED;
        givePickPlaceStarHotbar(player);
        updateSidebarScoreboard();

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.RED + player.getName()
                + ChatColor.YELLOW + " выбрал сложность: " + mode.getColoredDisplayName());
        player.sendMessage(ChatColor.GREEN + "Сложность выбрана! Нажмите ПКМ по "
                + ChatColor.GOLD + "Звезде Незера " + ChatColor.GREEN + "(или введите "
                + ChatColor.YELLOW + "/sp pickplace start" + ChatColor.GREEN + "), чтобы начать выбор места старта.");
        playSoundSafe(player, SOUND_LEVELUP, 1.0f, 1.3f);
    }

    // =========================================================================
    // ТАЙМЕР ВЫБОРА МЕСТА СТАРТА (ЗАВИСИТ ОТ СЛОЖНОСТИ: 5/4/3/2 МИН) И /sp restart (+2 МИН)
    // =========================================================================

    private int getPickPlaceInitialSecondsForDifficulty(DifficultyMode difficulty) {
        return difficulty != null ? difficulty.getPickPlaceInitialSeconds() : PICK_PLACE_INITIAL_SECONDS;
    }

    private String formatMinutesRussian(int minutes) {
        int mod100 = minutes % 100;
        int mod10 = minutes % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return minutes + " минут";
        }
        if (mod10 == 1) {
            return minutes + " минута";
        }
        if (mod10 >= 2 && mod10 <= 4) {
            return minutes + " минуты";
        }
        return minutes + " минут";
    }

    private void startPickPlaceTimer() {
        cancelPickPlaceTimer();
        int initialSeconds = getPickPlaceInitialSecondsForDifficulty(selectedDifficulty);
        pickPlaceSecondsLeft = initialSeconds;
        pickPlaceMaxSeconds = initialSeconds;
        pickPlaceRestartInProgress = false;

        pickPlaceBossBar = Bukkit.createBossBar(
                ChatColor.GREEN + "Осталось секунд: " + pickPlaceSecondsLeft,
                BarColor.GREEN,
                BarStyle.SOLID
        );
        for (Player p : Bukkit.getOnlinePlayers()) {
            pickPlaceBossBar.addPlayer(p);
        }
        updatePickPlaceBossBar();

        pickPlaceTimerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (gameState != GameState.PICKING_PLACE) {
                    cancelPickPlaceTimer();
                    return;
                }
                if (pickPlaceRestartInProgress) {
                    return;
                }

                pickPlaceSecondsLeft--;
                if (pickPlaceSecondsLeft <= 0) {
                    cancelPickPlaceTimer();
                    Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.RED
                            + "Время на выбор места истекло! Спавн установлен на последнем месте спидранера.");
                    endPickPlaceOnTimeout();
                    return;
                }

                updatePickPlaceBossBar();
                if (pickPlaceSecondsLeft <= 10 && speedrunnerUuid != null) {
                    Player runner = Bukkit.getPlayer(speedrunnerUuid);
                    if (runner != null) {
                        playSoundSafe(runner, SOUND_ELECTRIC_PIANO, 0.9f, 1.6f);
                    }
                }
            }
        }.runTaskTimer(this, 20L, 20L);
    }

    private void updatePickPlaceBossBar() {
        if (pickPlaceBossBar == null) return;
        int sec = Math.max(0, pickPlaceSecondsLeft);
        BarColor barColor;
        ChatColor textColor;
        if (sec < 10) {
            barColor = BarColor.RED;
            textColor = ChatColor.RED;
        } else if (sec < 30) {
            barColor = BarColor.YELLOW;
            textColor = ChatColor.YELLOW;
        } else {
            barColor = BarColor.GREEN;
            textColor = ChatColor.GREEN;
        }
        pickPlaceBossBar.setColor(barColor);
        pickPlaceBossBar.setTitle(textColor + "Осталось секунд: " + sec);
        double progress = Math.max(0.0, Math.min(1.0, sec / (double) Math.max(1, pickPlaceMaxSeconds)));
        pickPlaceBossBar.setProgress(progress);
    }

    private void cancelPickPlaceTimer() {
        if (pickPlaceTimerTask != null) {
            pickPlaceTimerTask.cancel();
            pickPlaceTimerTask = null;
        }
        if (pickPlaceBossBar != null) {
            pickPlaceBossBar.removeAll();
            pickPlaceBossBar = null;
        }
        pickPlaceRestartInProgress = false;
    }

    private void endPickPlaceOnTimeout() {
        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
        if (runner != null && runner.isOnline()) {
            endPickPlace(runner);
        } else {
            World world = getMainOverworld();
            Location fallbackLoc = lastPickPlaceRunnerLocation != null && lastPickPlaceRunnerLocation.getWorld() != null
                    ? lastPickPlaceRunnerLocation
                    : new Location(world, 0.5, getHighestSurfaceYIgnoringBarriers(world, 0, 0) + 1.0, 0.5);
            finalizePickPlaceAtLocation(fallbackLoc, null);
        }
    }

    // =========================================================================
    // ФИЛЬТРАЦИЯ СИДОВ (ОТСУТСТВИЕ ОКЕАНА В РАДИУСЕ 200 БЛОКОВ ОТ 0:0) И /sp restart
    // =========================================================================

    private boolean isWorldOceanFreeInRadius200(World world) {
        if (world == null) return false;
        int step = 40;
        int rSq = OCEAN_CHECK_RADIUS * OCEAN_CHECK_RADIUS;
        try {
            Method getBiomeMethod = world.getClass().getMethod("getBiome", int.class, int.class, int.class);
            for (int x = -OCEAN_CHECK_RADIUS; x <= OCEAN_CHECK_RADIUS; x += step) {
                for (int z = -OCEAN_CHECK_RADIUS; z <= OCEAN_CHECK_RADIUS; z += step) {
                    if (x * x + z * z > rSq) continue;
                    Object biomeObj = getBiomeMethod.invoke(world, x, 64, z);
                    if (biomeObj != null) {
                        String biomeKey = extractBiomeNameSafe(biomeObj);
                        if (biomeKey.contains("OCEAN")) {
                            return false;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    private String extractBiomeNameSafe(Object biomeObj) {
        if (biomeObj == null) return "";
        try {
            Method getKey = biomeObj.getClass().getMethod("getKey");
            Object nsKey = getKey.invoke(biomeObj);
            if (nsKey != null) {
                return nsKey.toString().toUpperCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }
        return String.valueOf(biomeObj).toUpperCase(Locale.ROOT);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void disableKeepSpawnLoadedSafe(WorldCreator creator) {
        try {
            Class<?> triStateClass = Class.forName("net.kyori.adventure.util.TriState");
            Object falseState = Enum.valueOf((Class<Enum>) triStateClass, "FALSE");
            Method keepSpawnLoaded = WorldCreator.class.getMethod("keepSpawnLoaded", triStateClass);
            keepSpawnLoaded.invoke(creator, falseState);
        } catch (Throwable ignored) {
        }
    }

    private World createFilteredManhuntWorld(CommandSender notifyTarget) {
        World previousCustomWorld = (activeOverworld != null && activeOverworld.getName().startsWith("manhunt_world_"))
                ? activeOverworld
                : null;

        World fallbackWorld = Bukkit.getWorlds().get(0);
        Location tempSafeLoc = fallbackWorld.getSpawnLocation();

        if (previousCustomWorld != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getWorld().equals(previousCustomWorld)) {
                    p.teleport(tempSafeLoc);
                }
            }
            unloadAndDeleteWorld(previousCustomWorld);
        }

        World acceptedWorld = null;
        int maxAttempts = 12;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            long candidateSeed = random.nextLong();
            String worldName = "manhunt_world_" + (System.currentTimeMillis() % 100000L) + "_" + attempt;

            WorldCreator creator = new WorldCreator(worldName);
            creator.environment(World.Environment.NORMAL);
            creator.seed(candidateSeed);
            disableKeepSpawnLoadedSafe(creator);

            World candidate = Bukkit.createWorld(creator);
            if (candidate == null) continue;

            if (isWorldOceanFreeInRadius200(candidate) || attempt == maxAttempts) {
                acceptedWorld = candidate;
                if (notifyTarget != null) {
                    notifyTarget.sendMessage(ChatColor.GREEN + "[Manhunt] Создан новый мир без океана в радиусе 200 блоков!");
                }
                break;
            } else {
                unloadAndDeleteWorld(candidate);
            }
        }

        if (acceptedWorld == null) {
            acceptedWorld = fallbackWorld;
        }

        activeOverworld = acceptedWorld;
        disableWorldBorderRedWarning(acceptedWorld);
        return acceptedWorld;
    }

    private void unloadAndDeleteWorld(World world) {
        if (world == null) return;
        File worldFolder = world.getWorldFolder();
        try {
            Bukkit.unloadWorld(world, false);
        } catch (Throwable ignored) {
        }
        deleteDirectoryRecursive(worldFolder);
    }

    private void deleteDirectoryContentsPreservingSessionLock(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if ("session.lock".equalsIgnoreCase(f.getName())) {
                    continue;
                }
                if (f.isDirectory()) {
                    deleteDirectoryRecursive(f);
                } else {
                    f.delete();
                }
            }
        }
    }

    private void ensureWorldDataDirectories(File worldDir) {
        if (worldDir == null) return;
        try {
            if (!worldDir.exists()) {
                worldDir.mkdirs();
            }
            for (String sub : REQUIRED_PLAYER_DATA_SUBDIRS) {
                File subDir = new File(worldDir, sub);
                if (!subDir.isDirectory()) {
                    subDir.mkdirs();
                }
            }
        } catch (Throwable t) {
            getLogger().warning("[Asonsss_manhunt] Не удалось проверить/создать каталоги playerdata в " + worldDir + ": " + t.getMessage());
        }
    }

    private void ensureBaseWorldDataDirectoriesExist() {
        try {
            File worldContainer = Bukkit.getWorldContainer();
            if (worldContainer == null || !worldContainer.exists()) {
                worldContainer = new File(".");
            }
            String baseWorldName = resolveBaseLevelName();
            ensureWorldDataDirectories(new File(worldContainer, baseWorldName));

            List<World> worlds = Bukkit.getWorlds();
            if (worlds != null && !worlds.isEmpty()) {
                World primary = worlds.get(0);
                if (primary != null && primary.getWorldFolder() != null) {
                    ensureWorldDataDirectories(primary.getWorldFolder());
                }
            }
        } catch (Throwable t) {
            getLogger().warning("[Asonsss_manhunt] Ошибка проверки каталогов сохранения игроков: " + t.getMessage());
        }
    }

    private static ItemStack[] cloneItemStackArray(ItemStack[] source) {
        if (source == null) return new ItemStack[0];
        ItemStack[] copy = new ItemStack[source.length];
        for (int i = 0; i < source.length; i++) {
            ItemStack item = source[i];
            copy[i] = (item != null && item.getType() != Material.AIR) ? item.clone() : null;
        }
        return copy;
    }

    private static boolean hasAnyRealItem(ItemStack[] items) {
        if (items == null) return false;
        for (ItemStack item : items) {
            if (item != null && item.getType() != Material.AIR && item.getAmount() > 0) {
                return true;
            }
        }
        return false;
    }

    private boolean isPlayerInventoryEmptyIgnoringPluginItems(Player p) {
        if (p == null) return true;
        for (ItemStack item : p.getInventory().getStorageContents()) {
            if (item != null && item.getType() != Material.AIR && item.getAmount() > 0
                    && !isHunterCompass(item) && !isManhuntUiItem(item)) {
                return false;
            }
        }
        for (ItemStack armor : p.getInventory().getArmorContents()) {
            if (armor != null && armor.getType() != Material.AIR && armor.getAmount() > 0) {
                return false;
            }
        }
        ItemStack off = p.getInventory().getItemInOffHand();
        return off == null || off.getType() == Material.AIR || off.getAmount() <= 0
                || isHunterCompass(off) || isManhuntUiItem(off);
    }

    @SuppressWarnings("deprecation")
    private void restoreDisconnectedPlayerSnapshotIfReset(Player p) {
        if (p == null || gameState != GameState.IN_GAME || p.isDead()) {
            return;
        }
        DisconnectedPlayerSnapshot snap = disconnectedPlayerSnapshots.remove(p.getUniqueId());
        if (snap == null) {
            return;
        }

        boolean currentInvEmpty = isPlayerInventoryEmptyIgnoringPluginItems(p);
        boolean movedUnexpectedly = false;
        if (snap.location != null && snap.location.getWorld() != null && p.getWorld() != null) {
            movedUnexpectedly = !snap.location.getWorld().getUID().equals(p.getWorld().getUID())
                    || snap.location.distanceSquared(p.getLocation()) > 9.0;
        }
        boolean xpReset = (snap.level > 0 || snap.exp > 0.01f) && p.getLevel() == 0 && p.getExp() < 0.001f;

        boolean looksWipedByServer = (snap.hadAnyItems && currentInvEmpty)
                || (movedUnexpectedly && currentInvEmpty && (xpReset || snap.hadAnyItems || snap.location != null));

        if (!looksWipedByServer) {
            return;
        }

        try {
            p.getInventory().setStorageContents(cloneItemStackArray(snap.contents));
            p.getInventory().setArmorContents(cloneItemStackArray(snap.armorContents));
            p.getInventory().setItemInOffHand(snap.offHand != null ? snap.offHand.clone() : null);
            p.getEnderChest().setContents(cloneItemStackArray(snap.enderChestContents));
            p.setFoodLevel(snap.foodLevel);
            p.setSaturation(snap.saturation);
            p.setExhaustion(snap.exhaustion);
            p.setLevel(snap.level);
            p.setExp(snap.exp);
            p.setFireTicks(snap.fireTicks);
            if (snap.gameMode != null) {
                p.setGameMode(snap.gameMode);
            }
            double maxHp = p.getMaxHealth();
            if (snap.health > 0.0) {
                p.setHealth(Math.min(maxHp, snap.health));
            }
            if (snap.location != null && snap.location.getWorld() != null) {
                p.teleport(snap.location);
            }
            p.updateInventory();
            getLogger().warning("[Asonsss_manhunt] Обнаружен сброс данных игрока " + p.getName()
                    + " при перезаходе — инвентарь и позиция восстановлены из резервного снимка!");
        } catch (Throwable t) {
            getLogger().warning("[Asonsss_manhunt] Не удалось восстановить резервный снимок игрока " + p.getName() + ": " + t.getMessage());
        }
    }

    private void deleteDirectoryRecursive(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteDirectoryRecursive(f);
                } else {
                    f.delete();
                }
            }
        }
        dir.delete();
    }

    private void handleSpRestart(Player speedrunner) {
        if (gameState != GameState.PICKING_PLACE) {
            speedrunner.sendMessage(ChatColor.RED + "Команда /sp restart доступна только во время выбора места старта (после /sp pickplace start)!");
            return;
        }

        if (spRestartsUsed >= MAX_SP_RESTARTS) {
            speedrunner.sendMessage(ChatColor.RED + "Вы уже использовали все попытки /sp restart! Осталось попыток: 0/" + MAX_SP_RESTARTS + ".");
            return;
        }

        pickPlaceRestartInProgress = true;
        spRestartsUsed++;
        int remainingRestarts = MAX_SP_RESTARTS - spRestartsUsed;

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.RED + speedrunner.getName()
                + ChatColor.YELLOW + " запустил пересоздание мира (/sp restart). Ищем новый мир без океана...");

        try {
            waitingBoxBuilt = false;
            World newWorld = createFilteredManhuntWorld(speedrunner);

            Location boxSpawn = buildWaitingBox(newWorld);
            applyPreparationWorldRules(newWorld, boxSpawn);

            WorldBorder border = newWorld.getWorldBorder();
            border.setCenter(0.0, 0.0);
            border.setSize(selectedDifficulty.getPickPlaceBorderSize());
            dispatchWorldBorderCommand(newWorld, "center 0 0");
            dispatchWorldBorderCommand(newWorld, "set " + (int) selectedDifficulty.getPickPlaceBorderSize());
            disableWorldBorderRedWarning(newWorld);

            int highestY = getHighestSurfaceYIgnoringBarriers(newWorld, 0, 0);
            Location centerLoc = new Location(newWorld, 0.5, highestY + 10.0, 0.5);
            lastPickPlaceRunnerLocation = centerLoc.clone();

            speedrunner.setGameMode(GameMode.SPECTATOR);
            speedrunner.setAllowFlight(true);
            speedrunner.setFlying(true);
            speedrunner.teleport(centerLoc);

            // Добавляем +2 минуты ТОЛЬКО после того, как мир полностью перезапустился (v1.8.5)
            pickPlaceSecondsLeft += PICK_PLACE_RESTART_BONUS_SECONDS;
            pickPlaceMaxSeconds = Math.max(pickPlaceMaxSeconds, pickPlaceSecondsLeft);
            updatePickPlaceBossBar();

            updateSidebarScoreboard();

            Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GREEN
                    + "Новый мир успешно создан! К таймеру выбора места добавлены +2 минуты.");
            Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                    + "Осталось попыток /sp restart: " + ChatColor.AQUA + remainingRestarts
                    + ChatColor.YELLOW + " из " + MAX_SP_RESTARTS + ".");
        } finally {
            pickPlaceRestartInProgress = false;
        }
    }

    // =========================================================================
    // КОМАНДЫ /portal (/pr) И /stronghold (/st) (v1.8.0)
    // =========================================================================

    private boolean handlePortalCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Команда доступна только игроку.");
            return true;
        }
        Player player = (Player) sender;

        if (gameState != GameState.IN_GAME) {
            player.sendMessage(ChatColor.RED + "Команда /portal доступна только во время активной игры!");
            return true;
        }
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Команда /portal доступна только спидранеру!");
            return true;
        }
        if (selectedDifficulty != DifficultyMode.EASY) {
            player.sendMessage(ChatColor.RED + "Команда /portal доступна только на сложности EASY!");
            return true;
        }

        World.Environment env = player.getWorld().getEnvironment();
        Location portalCenter;
        Set<BlockPos> portalBlocks;
        String dimLabel;

        if (env == World.Environment.NETHER) {
            portalCenter = runnerInitialNetherPortalCenter != null
                    ? runnerInitialNetherPortalCenter
                    : computeCenterFromBlockSet(runnerInitialNetherPortalBlocks);
            portalBlocks = runnerInitialNetherPortalBlocks;
            dimLabel = "в Незере";
        } else if (env == World.Environment.NORMAL) {
            portalCenter = runnerOverworldPortalCenter != null
                    ? runnerOverworldPortalCenter
                    : computeCenterFromBlockSet(runnerOverworldPortalBlocks);
            portalBlocks = runnerOverworldPortalBlocks;
            dimLabel = "в Обычном мире";
        } else {
            player.sendMessage(ChatColor.RED + "[Manhunt] В измерении Энд нет вашего портала Незера.");
            return true;
        }

        if (portalCenter == null || portalCenter.getWorld() == null) {
            player.sendMessage(ChatColor.RED + "[Manhunt] Ваш портал " + dimLabel + " ещё не зафиксирован!");
            return true;
        }

        player.sendMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.LIGHT_PURPLE
                + "Координаты вашего портала (" + dimLabel + "): "
                + ChatColor.GREEN + "X: " + portalCenter.getBlockX()
                + ", Y: " + portalCenter.getBlockY()
                + ", Z: " + portalCenter.getBlockZ());

        if (portalCenter.getWorld().equals(player.getWorld())
                && portalCenter.distanceSquared(player.getLocation()) <= PORTAL_HIGHLIGHT_RADIUS * PORTAL_HIGHLIGHT_RADIUS) {
            highlightPortalFramePurple(player, portalCenter, portalBlocks);
            player.sendMessage(ChatColor.LIGHT_PURPLE + "[Manhunt] Окантовка вашего портала подсвечена фиолетовым на 5 секунд!");
        }
        return true;
    }

    private Location computeCenterFromBlockSet(Set<BlockPos> blocks) {
        if (blocks == null || blocks.isEmpty()) return null;
        double sumX = 0, sumY = 0, sumZ = 0;
        int count = 0;
        World world = null;
        for (BlockPos bp : blocks) {
            Block b = bp.toBlock();
            if (b != null) {
                world = b.getWorld();
                sumX += b.getX() + 0.5;
                sumY += b.getY() + 0.5;
                sumZ += b.getZ() + 0.5;
                count++;
            }
        }
        if (world == null || count == 0) return null;
        return new Location(world, sumX / count, sumY / count, sumZ / count);
    }

    private void highlightPortalFramePurple(Player speedrunner, Location portalCenter, Set<BlockPos> recordedBlocks) {
        cleanupPortalHighlight();
        World world = portalCenter.getWorld();
        if (world == null) return;

        // Собираем блоки обсидиановой окантовки портала
        Set<Block> frameBlocks = new HashSet<>();
        if (recordedBlocks != null) {
            for (BlockPos bp : recordedBlocks) {
                Block b = bp.toBlock();
                if (b != null && b.getWorld().equals(world) && b.getType() == Material.OBSIDIAN) {
                    frameBlocks.add(b);
                }
            }
        }

        // Дополнительный поиск обсидиановой рамки вокруг центра портала, если список неполный
        if (frameBlocks.isEmpty()) {
            int cx = portalCenter.getBlockX();
            int cy = portalCenter.getBlockY();
            int cz = portalCenter.getBlockZ();
            for (int x = cx - 5; x <= cx + 5; x++) {
                for (int y = Math.max(world.getMinHeight(), cy - 5); y <= Math.min(world.getMaxHeight() - 1, cy + 5); y++) {
                    for (int z = cz - 5; z <= cz + 5; z++) {
                        Block b = world.getBlockAt(x, y, z);
                        if (b.getType() == Material.OBSIDIAN) {
                            frameBlocks.add(b);
                        }
                    }
                }
            }
        }

        Color purpleColor = Color.fromRGB(175, 40, 255);

        // Создаём фиолетовое свечение (BlockDisplay) для каждого блока окантовки, видимое только спидранеру
        for (Block frameBlock : frameBlocks) {
            try {
                BlockDisplay display = world.spawn(frameBlock.getLocation(), BlockDisplay.class);
                display.setBlock(Material.OBSIDIAN.createBlockData());
                display.setGlowing(true);
                display.setGlowColorOverride(purpleColor);
                display.setInvulnerable(true);
                display.setPersistent(false);
                for (Player other : Bukkit.getOnlinePlayers()) {
                    if (!other.getUniqueId().equals(speedrunner.getUniqueId())) {
                        try {
                            other.hideEntity(this, display);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                activePortalHighlightEntities.add(display);
            } catch (Throwable ignored) {
            }
        }

        final List<Location> particleLocations = new ArrayList<>();
        for (Block b : frameBlocks) {
            particleLocations.add(b.getLocation().add(0.5, 0.5, 0.5));
        }
        final Particle dustParticle = resolveDustParticle();

        portalHighlightTask = new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                if (ticksElapsed >= PORTAL_HIGHLIGHT_DURATION_TICKS || gameState != GameState.IN_GAME || !speedrunner.isOnline()) {
                    cleanupPortalHighlight();
                    return;
                }
                if (dustParticle != null) {
                    Particle.DustOptions options = new Particle.DustOptions(purpleColor, 1.5f);
                    for (Location loc : particleLocations) {
                        try {
                            speedrunner.spawnParticle(dustParticle, loc, 4, 0.45, 0.45, 0.45, 0.0, options);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                ticksElapsed += 4;
            }
        }.runTaskTimer(this, 0L, 4L);
    }

    private Particle resolveDustParticle() {
        try {
            return Particle.valueOf("DUST");
        } catch (Throwable ignored) {
        }
        try {
            return Particle.valueOf("REDSTONE");
        } catch (Throwable ignored) {
        }
        return null;
    }

    private void cleanupPortalHighlight() {
        if (portalHighlightTask != null) {
            portalHighlightTask.cancel();
            portalHighlightTask = null;
        }
        for (Entity entity : activePortalHighlightEntities) {
            if (entity != null && entity.isValid()) {
                entity.remove();
            }
        }
        activePortalHighlightEntities.clear();
    }

    @SuppressWarnings("deprecation")
    private boolean handleStrongholdCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Команда доступна только игроку.");
            return true;
        }
        Player player = (Player) sender;

        if (gameState != GameState.IN_GAME) {
            player.sendMessage(ChatColor.RED + "Команда /stronghold доступна только во время активной игры!");
            return true;
        }
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Команда /stronghold доступна только спидранеру!");
            return true;
        }
        if (selectedDifficulty != DifficultyMode.EASY) {
            player.sendMessage(ChatColor.RED + "Команда /stronghold доступна только на сложности EASY!");
            return true;
        }

        World world = player.getWorld();
        if (world.getEnvironment() != World.Environment.NORMAL) {
            player.sendMessage(ChatColor.RED + "Команду /stronghold нужно использовать в Обычном мире (Overworld)!");
            return true;
        }

        Location origin = player.getLocation();
        Location strongholdLoc = null;
        try {
            StructureSearchResult result = world.locateNearestStructure(origin, Structure.STRONGHOLD, 64, false);
            if (result != null) {
                strongholdLoc = result.getLocation();
            }
        } catch (Throwable ignored) {
        }

        if (strongholdLoc == null) {
            try {
                strongholdLoc = world.locateNearestStructure(origin, StructureType.STRONGHOLD, 64, false);
            } catch (Throwable ignored) {
            }
        }

        if (strongholdLoc == null) {
            player.sendMessage(ChatColor.RED + "[Manhunt] Вы находитесь слишком далеко от крепости в Энд! Команда работает только в пределах 500 блоков.");
            return true;
        }

        double px = origin.getX();
        double pz = origin.getZ();

        GeneratedStructure matchedStructure = findGeneratedStrongholdAt(world, strongholdLoc);
        double distanceToStronghold = computeDistanceToStrongholdXZ(px, pz, strongholdLoc, matchedStructure);

        if (distanceToStronghold > STRONGHOLD_MAX_DISTANCE) {
            player.sendMessage(ChatColor.RED + "[Manhunt] Вы находитесь слишком далеко от крепости в Энд! Команда работает только на расстоянии до 500 блоков.");
            return true;
        }

        int[] farthestXZ = computeFarthestStrongholdBlockFromPortalXZ(world, strongholdLoc, matchedStructure);
        player.sendMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.AQUA
                + "На координатах "
                + ChatColor.GREEN + "X: " + farthestXZ[0] + ", Z: " + farthestXZ[1]
                + ChatColor.AQUA + " найдена крепость в энд!");
        return true;
    }

    private GeneratedStructure findGeneratedStrongholdAt(World world, Location strongholdLoc) {
        try {
            int cx = strongholdLoc.getBlockX() >> 4;
            int cz = strongholdLoc.getBlockZ() >> 4;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Chunk chunk = world.getChunkAt(cx + dx, cz + dz);
                    Collection<GeneratedStructure> structures = chunk.getStructures(Structure.STRONGHOLD);
                    if (structures != null && !structures.isEmpty()) {
                        return structures.iterator().next();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private double computeDistanceToStrongholdXZ(double px, double pz, Location fallbackLoc, GeneratedStructure structure) {
        if (structure != null) {
            BoundingBox box = structure.getBoundingBox();
            double clampedX = Math.max(box.getMinX(), Math.min(px, box.getMaxX()));
            double clampedZ = Math.max(box.getMinZ(), Math.min(pz, box.getMaxZ()));
            return Math.hypot(px - clampedX, pz - clampedZ);
        }
        return Math.hypot(px - fallbackLoc.getX(), pz - fallbackLoc.getZ());
    }

    private boolean isPortalRoomStructurePiece(StructurePiece piece) {
        if (piece == null) return false;
        try {
            Object handle = null;
            try {
                Method getHandle = piece.getClass().getMethod("getHandle");
                handle = getHandle.invoke(piece);
            } catch (Throwable ignored) {
            }
            if (handle == null) {
                Class<?> cls = piece.getClass();
                while (cls != null && handle == null) {
                    for (Field f : cls.getDeclaredFields()) {
                        if (f.getName().equals("handle") || f.getName().equals("piece")) {
                            f.setAccessible(true);
                            handle = f.get(piece);
                            break;
                        }
                    }
                    cls = cls.getSuperclass();
                }
            }
            if (handle != null) {
                String className = handle.getClass().getName().toLowerCase(Locale.ROOT);
                if (className.contains("portalroom") || className.contains("portal_room")) {
                    return true;
                }
                try {
                    Method getType = handle.getClass().getMethod("getType");
                    Object pieceType = getType.invoke(handle);
                    if (pieceType != null) {
                        String typeStr = pieceType.toString().toLowerCase(Locale.ROOT);
                        if (typeStr.contains("portal_room") || typeStr.contains("portalroom") || typeStr.contains("shpr")) {
                            return true;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private boolean matchesPortalRoomDimensions(BoundingBox box) {
        if (box == null) return false;
        double wx = box.getWidthX();
        double wy = box.getHeight();
        double wz = box.getWidthZ();
        if (wy < 6.5 || wy > 8.5) return false;
        boolean orientA = wx >= 9.5 && wx <= 11.5 && wz >= 14.5 && wz <= 16.5;
        boolean orientB = wx >= 14.5 && wx <= 16.5 && wz >= 9.5 && wz <= 11.5;
        return orientA || orientB;
    }

    private double[] scanPieceForEndPortalFramesXZ(World world, BoundingBox box) {
        if (world == null || box == null) return null;
        int minX = (int) Math.floor(box.getMinX());
        int maxX = Math.max(minX, (int) Math.ceil(box.getMaxX()));
        int minY = Math.max(world.getMinHeight(), (int) Math.floor(box.getMinY()));
        int maxY = Math.min(world.getMaxHeight() - 1, (int) Math.ceil(box.getMaxY()));
        int minZ = (int) Math.floor(box.getMinZ());
        int maxZ = Math.max(minZ, (int) Math.ceil(box.getMaxZ()));

        double sumX = 0.0;
        double sumZ = 0.0;
        int count = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (world.getBlockAt(x, y, z).getType() == Material.END_PORTAL_FRAME) {
                        sumX += x + 0.5;
                        sumZ += z + 0.5;
                        count++;
                    }
                }
            }
        }
        if (count > 0) {
            return new double[]{sumX / count, sumZ / count};
        }
        return null;
    }

    private int[] computeFarthestStrongholdBlockFromPortalXZ(World world, Location fallbackLoc, GeneratedStructure structure) {
        int bestX = fallbackLoc.getBlockX();
        int bestZ = fallbackLoc.getBlockZ();

        if (structure == null) {
            return new int[]{bestX, bestZ};
        }

        Collection<StructurePiece> pieces = structure.getPieces();
        if (pieces == null || pieces.isEmpty()) {
            return new int[]{bestX, bestZ};
        }

        // 1. Определяем координаты портальной комнаты (3 уровня надёжности: NMS-тип, размеры 11x8x16, поиск END_PORTAL_FRAME)
        StructurePiece portalPiece = null;
        double portalX = Double.NaN;
        double portalZ = Double.NaN;

        // Уровень 1: мгновенное определение по NMS-классу PortalRoom (без прогрузки лишних чанков)
        for (StructurePiece piece : pieces) {
            if (isPortalRoomStructurePiece(piece)) {
                portalPiece = piece;
                BoundingBox pb = piece.getBoundingBox();
                portalX = pb.getCenterX();
                portalZ = pb.getCenterZ();
                break;
            }
        }

        // Уровень 2: поиск по уникальным ванильным габаритам портальной комнаты (11x8x16 / 16x8x11)
        if (portalPiece == null) {
            List<StructurePiece> sizeCandidates = new ArrayList<>();
            for (StructurePiece piece : pieces) {
                if (matchesPortalRoomDimensions(piece.getBoundingBox())) {
                    sizeCandidates.add(piece);
                }
            }
            for (StructurePiece candidate : sizeCandidates) {
                double[] frameCenter = scanPieceForEndPortalFramesXZ(world, candidate.getBoundingBox());
                if (frameCenter != null) {
                    portalPiece = candidate;
                    portalX = frameCenter[0];
                    portalZ = frameCenter[1];
                    break;
                }
            }
            if (portalPiece == null && sizeCandidates.size() == 1) {
                portalPiece = sizeCandidates.get(0);
                BoundingBox pb = portalPiece.getBoundingBox();
                portalX = pb.getCenterX();
                portalZ = pb.getCenterZ();
            }
        }

        // Уровень 3: резервный поиск блоков END_PORTAL_FRAME в крупных комнатах крепости
        if (portalPiece == null) {
            for (StructurePiece piece : pieces) {
                BoundingBox pb = piece.getBoundingBox();
                if (pb.getWidthX() >= 7.0 && pb.getWidthZ() >= 7.0 && pb.getHeight() >= 5.0) {
                    double[] frameCenter = scanPieceForEndPortalFramesXZ(world, pb);
                    if (frameCenter != null) {
                        portalPiece = piece;
                        portalX = frameCenter[0];
                        portalZ = frameCenter[1];
                        break;
                    }
                }
            }
        }

        // Уровень 4: если портальная комната повреждена генерацией, берём стартовую лестницу крепости (НЕ игрока!)
        if (Double.isNaN(portalX) || Double.isNaN(portalZ)) {
            portalX = fallbackLoc.getX();
            portalZ = fallbackLoc.getZ();
        }

        // 2. Ищем самый дальний блок XZ всей крепости ИМЕННО ОТ ПОРТАЛЬНОЙ КОМНАТЫ
        double maxDistSq = -1.0;
        for (StructurePiece piece : pieces) {
            if (piece == portalPiece && pieces.size() > 1) {
                continue;
            }
            BoundingBox box = piece.getBoundingBox();
            int minX = (int) Math.floor(box.getMinX());
            int maxX = Math.max(minX, (int) Math.ceil(box.getMaxX()) - 1);
            int minZ = (int) Math.floor(box.getMinZ());
            int maxZ = Math.max(minZ, (int) Math.ceil(box.getMaxZ()) - 1);
            int[][] corners = {{minX, minZ}, {minX, maxZ}, {maxX, minZ}, {maxX, maxZ}};
            for (int[] c : corners) {
                double dx = (c[0] + 0.5) - portalX;
                double dz = (c[1] + 0.5) - portalZ;
                double distSq = dx * dx + dz * dz;
                if (distSq > maxDistSq) {
                    maxDistSq = distSq;
                    bestX = c[0];
                    bestZ = c[1];
                }
            }
        }
        return new int[]{bestX, bestZ};
    }

    // =========================================================================
    // ПРАВИЛО ЭНД-ПОРТАЛА ДЛЯ ОХОТНИКОВ (без тяжёлого скана блоков isNearEndPortal)
    // =========================================================================

    private void punishHunterForEarlyEndEntry(Player hunter) {
        if (hunter == null || !hunter.isOnline() || hunter.isDead()) return;

        wipeDropsOnNextDeath.add(hunter.getUniqueId());
        hunter.getInventory().clear();
        hunter.getInventory().setArmorContents(null);
        hunter.getInventory().setItemInOffHand(null);
        try {
            hunter.setItemOnCursor(null);
        } catch (Throwable ignored) {
        }

        Bukkit.broadcastMessage(ChatColor.DARK_RED + "[Manhunt] " + ChatColor.BLUE + hunter.getName()
                + ChatColor.RED + " вошёл в Энд раньше спидранера! Он моментально погиб, и все его вещи пропали.");
        hunter.sendTitle(ChatColor.DARK_RED + "Вы погибли!",
                ChatColor.RED + "Нельзя входить в Энд раньше спидранера!", 5, 60, 10);
        hunter.setHealth(0.0);
    }

    // =========================================================================
    // ОБРАБОТКА КОМАНД
    // =========================================================================

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmdName = command.getName().toLowerCase(Locale.ROOT);

        try {
            switch (cmdName) {
                case "manhunt":
                    return handleManhuntCommand(sender, args);
                case "sp":
                    return handleSpCommand(sender, args);
                case "ready":
                    return handleReadyCommand(sender, true);
                case "unready":
                    return handleReadyCommand(sender, false);
                case "fortrest":
                    return handleFortrestCommand(sender);
                case "portal":
                    return handlePortalCommand(sender);
                case "stronghold":
                    return handleStrongholdCommand(sender);
                case "pause":
                    return handlePauseCommand(sender, args);
                case "compass":
                    return handleCompassCommand(sender);
                case "stop":
                    return handleLongStopCommand(sender);
                case "resume":
                    return handleResumeCommand(sender);
                default:
                    return false;
            }
        } catch (Throwable t) {
            sender.sendMessage(ChatColor.RED + "Ошибка при выполнении команды: " + t.getClass().getSimpleName() + ": " + t.getMessage());
            getLogger().severe("Ошибка при выполнении команды /" + label + ":");
            t.printStackTrace();
            return true;
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage().trim();
        String lower = msg.toLowerCase(Locale.ROOT);
        String firstToken = lower.split("\\s+")[0];
        if (firstToken.startsWith("/")) {
            firstToken = firstToken.substring(1);
        }
        int colonIdx = firstToken.indexOf(':');
        String baseCmd = colonIdx >= 0 ? firstToken.substring(colonIdx + 1) : firstToken;

        if (baseCmd.equals("seed") && gameState != GameState.IDLE) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "Команда /seed запрещена во время Manhunt!");
            return;
        }

        if (baseCmd.equals("stop")) {
            if (gameState == GameState.IN_GAME) {
                event.setCancelled(true);
                handleLongStopCommand(event.getPlayer());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onServerCommand(ServerCommandEvent event) {
        String cmd = event.getCommand().trim().toLowerCase(Locale.ROOT);
        if (cmd.equals("stop") && gameState == GameState.IN_GAME && !longTermStopped) {
            event.setCancelled(true);
            handleLongStopCommand(event.getSender());
        }
    }

    private boolean handleManhuntCommand(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sendManhuntHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);

        if (sub.equals("info")) {
            sendFullModInfo(sender);
            return true;
        }

        if (sub.equals("difficulty")) {
            if (args.length >= 2 && args[1].equalsIgnoreCase("info")) {
                sendDifficultyInfo(sender);
                return true;
            }
            sender.sendMessage(ChatColor.RED + "Использование: /manhunt difficulty info");
            return true;
        }

        if (sub.equals("game")) {
            if (args.length < 2) {
                sender.sendMessage(ChatColor.RED + "Использование: /manhunt game <start_prepare|start|reset|end|restart>");
                return true;
            }
            String action = args[1].toLowerCase(Locale.ROOT);
            boolean isAdmin = isAdminOrOp(sender);

            switch (action) {
                case "start_prepare":
                case "start":
                    if (!isAdmin && gameState != GameState.IDLE && gameState != GameState.ENDED) {
                        sender.sendMessage(ChatColor.RED + "Игра уже запущена! Для принудительного перезапуска подготовки нужны права оператора.");
                        return true;
                    }
                    startPreparePhase(sender);
                    return true;
                case "reset":
                    if (!isAdmin) {
                        sender.sendMessage(ChatColor.RED + "У вас нет прав администратора для выполнения этой команды.");
                        return true;
                    }
                    resetGameFull(sender);
                    return true;
                case "end":
                    handleGameEndCommand(sender, isAdmin);
                    return true;
                case "restart":
                    handleGameRestartCommand(sender, isAdmin);
                    return true;
                default:
                    sender.sendMessage(ChatColor.RED + "Неизвестное действие. Используйте: start_prepare (или start), reset, end или restart.");
                    return true;
            }
        }

        if (!isAdminOrOp(sender)) {
            sender.sendMessage(ChatColor.RED + "У вас нет прав администратора для выполнения этой команды.");
            return true;
        }

        if (sub.equals("speedruner") || sub.equals("speedrunner")) {
            if (args.length < 3) {
                sender.sendMessage(ChatColor.RED + "Использование: /manhunt speedruner <add|remove> <Игрок>");
                return true;
            }
            if (!isPreparationStage()) {
                sender.sendMessage(ChatColor.RED + "Менять спидранера можно только на этапе подготовки (после /manhunt game start_prepare и до начала игры).");
                return true;
            }
            String action = args[1].toLowerCase(Locale.ROOT);
            Player target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Игрок " + args[2] + " не найден на сервере.");
                return true;
            }

            if (action.equals("add")) {
                addSpeedrunner(sender, target);
            } else if (action.equals("remove")) {
                removeSpeedrunner(sender, target);
            } else {
                sender.sendMessage(ChatColor.RED + "Использование: /manhunt speedruner <add|remove> <Игрок>");
            }
            return true;
        }

        if (sub.equals("hunter")) {
            if (args.length < 3) {
                sender.sendMessage(ChatColor.RED + "Использование: /manhunt hunter <add|remove> <Игрок>");
                return true;
            }
            if (!isPreparationStage()) {
                sender.sendMessage(ChatColor.RED + "Менять охотников можно только на этапе подготовки (до начала игры).");
                return true;
            }
            String action = args[1].toLowerCase(Locale.ROOT);
            Player target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Игрок " + args[2] + " не найден на сервере.");
                return true;
            }

            if (action.equals("add")) {
                addHunter(sender, target);
            } else if (action.equals("remove")) {
                removeHunter(sender, target);
            } else {
                sender.sendMessage(ChatColor.RED + "Использование: /manhunt hunter <add|remove> <Игрок>");
            }
            return true;
        }

        sendManhuntHelp(sender);
        return true;
    }

    private boolean isAdminOrOp(CommandSender sender) {
        return !(sender instanceof Player) || sender.isOp() || sender.hasPermission("manhunt.admin");
    }

    private List<Player> getOnlineNonAdminPlayers() {
        List<Player> list = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!isAdminOrOp(p)) {
                list.add(p);
            }
        }
        return list;
    }

    private void handleGameEndCommand(CommandSender sender, boolean isAdmin) {
        if (isAdmin) {
            gameEndVotes.clear();
            endGameCleanup(sender);
            return;
        }

        if (!speedrunnerDiedThisGame) {
            sender.sendMessage(ChatColor.RED + "Команда /manhunt game end без прав оператора доступна только после смерти спидранера!");
            return;
        }

        Player player = (Player) sender;
        gameEndVotes.add(player.getUniqueId());

        List<Player> nonAdmins = getOnlineNonAdminPlayers();
        boolean allNonAdminsVoted = true;
        for (Player nonAdmin : nonAdmins) {
            if (!gameEndVotes.contains(nonAdmin.getUniqueId())) {
                allNonAdminsVoted = false;
                break;
            }
        }

        if (allNonAdminsVoted) {
            gameEndVotes.clear();
            endGameCleanup(sender);
            return;
        }

        if (Bukkit.getOnlinePlayers().size() > 1) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "Для завершения игры все игроки без прав должны прописать /manhunt game end");
        }
    }

    private void handleGameRestartCommand(CommandSender sender, boolean isAdmin) {
        if (isAdmin) {
            gameRestartVotes.clear();
            restartWorldFull(sender);
            return;
        }

        boolean ended = gameHasEnded || gameState == GameState.ENDED;
        if (!ended) {
            sender.sendMessage(ChatColor.RED + "Команда /manhunt game restart без прав оператора доступна только после завершения игры!");
            return;
        }

        Player player = (Player) sender;
        gameRestartVotes.add(player.getUniqueId());

        List<Player> nonAdmins = getOnlineNonAdminPlayers();
        boolean allNonAdminsVoted = true;
        for (Player nonAdmin : nonAdmins) {
            if (!gameRestartVotes.contains(nonAdmin.getUniqueId())) {
                allNonAdminsVoted = false;
                break;
            }
        }

        if (allNonAdminsVoted) {
            gameRestartVotes.clear();
            restartWorldFull(sender);
            return;
        }

        if (Bukkit.getOnlinePlayers().size() > 1) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "Для перезапуска сервера, команду /manhunt game restart должны прописать все игроки без прав.");
        }
    }

    private boolean handleSpCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Эту команду может использовать только игрок-спидранер.");
            return true;
        }
        Player player = (Player) sender;

        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Эта команда доступна только назначенному спидранеру!");
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("restart")) {
            handleSpRestart(player);
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(ChatColor.YELLOW + "Доступные команды спидранера (в строгой последовательности):");
            player.sendMessage(ChatColor.GRAY + "1. /sp difficulty select <easy|medium|hard|impossible>");
            player.sendMessage(ChatColor.GRAY + "2. /sp pickplace start");
            player.sendMessage(ChatColor.GRAY + "   • /sp restart — пересоздать мир во время выбора места (макс. 2 раза, +2 мин)");
            player.sendMessage(ChatColor.GRAY + "3. /sp pickplace end");
            return true;
        }

        String category = args[0].toLowerCase(Locale.ROOT);
        String action = args[1].toLowerCase(Locale.ROOT);

        // Шаг 1: /sp difficulty select <mode>
        if (category.equals("difficulty") && action.equals("select")) {
            if (gameState != GameState.PREPARE && gameState != GameState.DIFFICULTY_SELECTED) {
                player.sendMessage(ChatColor.RED + "Сейчас нельзя выбрать сложность. Требуется этап подготовки (Шаг 1).");
                return true;
            }
            if (args.length < 3) {
                player.sendMessage(ChatColor.RED + "Использование: /sp difficulty select <easy|medium|hard|impossible>");
                return true;
            }
            DifficultyMode mode = DifficultyMode.fromString(args[2]);
            if (mode == null) {
                player.sendMessage(ChatColor.RED + "Неверная сложность! Доступны: easy, medium, hard, impossible.");
                return true;
            }

            handleDifficultySelectionBySpeedrunner(player, mode);
            return true;
        }

        // Шаг 2: /sp pickplace start
        if (category.equals("pickplace") && action.equals("start")) {
            if (gameState != GameState.DIFFICULTY_SELECTED) {
                player.sendMessage(ChatColor.RED + "Сначала необходимо выбрать сложность командой: "
                        + ChatColor.YELLOW + "/sp difficulty select <easy|medium|hard|impossible>");
                return true;
            }
            startPickPlace(player);
            return true;
        }

        // Шаг 3: /sp pickplace end
        if (category.equals("pickplace") && action.equals("end")) {
            if (gameState != GameState.PICKING_PLACE) {
                player.sendMessage(ChatColor.RED + "Сначала начните выбор места командой: "
                        + ChatColor.YELLOW + "/sp pickplace start");
                return true;
            }
            endPickPlace(player);
            return true;
        }

        player.sendMessage(ChatColor.RED + "Неизвестная подкоманда /sp.");
        return true;
    }

    private boolean handleReadyCommand(CommandSender sender, boolean readyState) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Команда доступна только игрокам.");
            return true;
        }
        Player player = (Player) sender;

        if (gameState != GameState.WAITING_READY && gameState != GameState.COUNTDOWN) {
            player.sendMessage(ChatColor.RED + "Команды /ready и /unready сейчас недоступны. Ожидайте завершения выбора места старта спидранером.");
            return true;
        }

        UUID uuid = player.getUniqueId();
        if (readyState) {
            if (readyPlayers.contains(uuid)) {
                player.sendMessage(ChatColor.YELLOW + "Вы уже находитесь в режиме готовности.");
                return true;
            }
            readyPlayers.add(uuid);
            player.setGlowing(true);
            Bukkit.broadcastMessage(ChatColor.GREEN + "[Manhunt] Игрок " + player.getDisplayName()
                    + ChatColor.GREEN + " готов к игре! (" + readyPlayers.size() + "/" + getRequiredPlayersCount() + ")");
            checkAllPlayersReady();
        } else {
            if (!readyPlayers.contains(uuid)) {
                player.sendMessage(ChatColor.YELLOW + "Вы ещё не в режиме готовности.");
                return true;
            }
            readyPlayers.remove(uuid);
            player.setGlowing(false);
            Bukkit.broadcastMessage(ChatColor.RED + "[Manhunt] Игрок " + player.getDisplayName()
                    + ChatColor.RED + " отменил готовность. (" + readyPlayers.size() + "/" + getRequiredPlayersCount() + ")");
            if (gameState == GameState.COUNTDOWN) {
                cancelCountdownAndRestoreBorder();
            }
        }
        return true;
    }

    @SuppressWarnings("deprecation")
    private boolean handleFortrestCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Команда доступна только игроку.");
            return true;
        }
        Player player = (Player) sender;

        if (gameState != GameState.IN_GAME) {
            player.sendMessage(ChatColor.RED + "Команда /fortrest доступна только во время активной игры!");
            return true;
        }
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Команда /fortrest доступна только спидранеру!");
            return true;
        }
        if (selectedDifficulty != DifficultyMode.EASY) {
            player.sendMessage(ChatColor.RED + "Команда /fortrest доступна только на уровне сложности EASY!");
            return true;
        }

        World world = player.getWorld();
        Location origin = player.getLocation();

        if (world.getEnvironment() != World.Environment.NETHER) {
            World nether = getNetherWorld();
            if (nether != null) {
                world = nether;
                origin = new Location(nether, origin.getX() / 8.0, origin.getY(), origin.getZ() / 8.0);
            }
        }

        Location fortressLoc = null;
        try {
            fortressLoc = world.locateNearestStructure(origin, StructureType.NETHER_FORTRESS, 100, false);
        } catch (Throwable ignored) {
        }

        if (fortressLoc == null) {
            player.sendMessage(ChatColor.RED + "[Manhunt] Не удалось найти ближайшую крепость Незера поблизости.");
        } else {
            player.sendMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                    + "Координаты ближайшей крепости Ада (Nether Fortress): "
                    + ChatColor.GREEN + "X: " + fortressLoc.getBlockX()
                    + ", Z: " + fortressLoc.getBlockZ()
                    + ChatColor.GRAY + " (в измерении Незера)");
        }
        return true;
    }

    // =========================================================================
    // КОМАНДА /compass (/c) ДЛЯ ОХОТНИКОВ
    // =========================================================================

    private boolean handleCompassCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Команду может использовать только игрок.");
            return true;
        }
        Player player = (Player) sender;

        if (gameState != GameState.IN_GAME) {
            player.sendMessage(ChatColor.RED + "Команда /compass доступна только во время активной игры!");
            return true;
        }

        if (!hunterUuids.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Эта команда доступна только охотникам!");
            return true;
        }

        if (hasHunterCompass(player)) {
            player.sendMessage(ChatColor.YELLOW + "Вы уже имеете компас");
            return true;
        }

        player.getInventory().addItem(createHunterCompass());
        lastHunterCompassSlot.remove(player.getUniqueId());
        lastHunterCompassTarget.remove(player.getUniqueId());
        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
        updateAllHunterCompasses(runner, true);
        player.sendMessage(ChatColor.GREEN + "Вам выдан Компас Охотника!");
        return true;
    }

    // =========================================================================
    // ДЛИТЕЛЬНАЯ ОСТАНОВКА ИГРЫ (/stop И /resume) С СОХРАНЕНИЕМ НА ДИСК
    // =========================================================================

    private boolean handleLongStopCommand(CommandSender sender) {
        if (gameState != GameState.IN_GAME) {
            sender.sendMessage(ChatColor.RED + "Команда /stop для заморозки Manhunt доступна только во время активной игры!");
            return true;
        }
        if (longTermStopped) {
            sender.sendMessage(ChatColor.YELLOW + "Игра уже остановлена! Для продолжения введите: /resume");
            return true;
        }

        activateLongTermStop("Игра Manhunt поставлена на длительную паузу (/stop)!", null);
        return true;
    }

    private void activateLongTermStop(String headline, Player quittingPlayer) {
        if (gameState != GameState.IN_GAME || longTermStopped) {
            return;
        }

        UUID quittingUuid = quittingPlayer != null ? quittingPlayer.getUniqueId() : null;

        if (pauseTask != null) {
            pauseTask.cancel();
            pauseTask = null;
        }
        if (pauseBossBar != null) {
            pauseBossBar.removeAll();
            pauseBossBar = null;
        }
        prePauseActive = false;

        if (!gamePaused) {
            applyFreezeState(3600 * 24, quittingUuid);
        }
        gamePaused = true;
        longTermStopped = true;

        frozenLocationsDuringStop.clear();
        for (Player p : Bukkit.getOnlinePlayers()) {
            frozenLocationsDuringStop.put(p.getUniqueId(), p.getLocation().clone());
            if (quittingUuid == null || !quittingUuid.equals(p.getUniqueId())) {
                freezePlayerInPlaceSafely(p);
            }
        }
        if (quittingPlayer != null) {
            frozenLocationsDuringStop.put(quittingPlayer.getUniqueId(), quittingPlayer.getLocation().clone());
        }

        if (stopBossBar != null) {
            stopBossBar.removeAll();
        }
        stopBossBar = Bukkit.createBossBar(
                ChatColor.RED + "" + ChatColor.BOLD + "ИГРА ОСТАНОВЛЕНА (/stop) "
                        + ChatColor.GRAY + "— " + ChatColor.YELLOW + "Для возобновления пропишите /resume",
                BarColor.RED,
                BarStyle.SOLID
        );
        stopBossBar.setProgress(1.0);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (quittingUuid == null || !quittingUuid.equals(p.getUniqueId())) {
                stopBossBar.addPlayer(p);
                if (quittingPlayer != null) {
                    p.sendTitle(ChatColor.RED + "ИГРА НА /stop",
                            ChatColor.YELLOW + "Спидранер " + quittingPlayer.getName() + " вышел с сервера",
                            5, 50, 15);
                }
            }
        }

        saveGameStateToDisk();
        updateSidebarScoreboard();

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.RED + headline);
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Все позиции, роли, эффекты и компасы сохранены.");
        Bukkit.broadcastMessage(ChatColor.GREEN + "Чтобы возобновить игру в любой момент, пропишите: /resume");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
    }

    private boolean handleResumeCommand(CommandSender sender) {
        if (!longTermStopped) {
            sender.sendMessage(ChatColor.RED + "Игра сейчас не остановлена командой /stop.");
            return true;
        }

        longTermStopped = false;
        frozenLocationsDuringStop.clear();
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }

        stopPauseImmediately(true);
        clearSavedGameStateFile();
        disableLocatorBarEverywhere();

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GREEN
                + "Игра возобновлена командой /resume! Все таймеры и компасы продолжают работу.");
        for (Player p : Bukkit.getOnlinePlayers()) {
            restorePlayerMovement(p);
            p.sendTitle(ChatColor.GREEN + "Игра возобновлена!", "", 5, 30, 10);
            playSoundSafe(p, SOUND_LEVELUP, 1.0f, 1.2f);
        }
        return true;
    }

    private void saveGameStateToDisk() {
        try {
            YamlConfiguration cfg = new YamlConfiguration();
            cfg.set("active", true);
            cfg.set("gameState", gameState.name());
            cfg.set("longTermStopped", longTermStopped);
            cfg.set("selectedDifficulty", selectedDifficulty != null ? selectedDifficulty.name() : null);
            cfg.set("speedrunnerUuid", speedrunnerUuid != null ? speedrunnerUuid.toString() : null);
            cfg.set("hunterUuids", hunterUuids.stream().map(UUID::toString).collect(Collectors.toList()));
            cfg.set("elapsedGameSeconds", elapsedGameSeconds);
            cfg.set("startingSpeedRemainingTicks", startingSpeedRemainingTicks);
            cfg.set("activeOverworld", activeOverworld != null ? activeOverworld.getName() : null);
            cfg.set("speedrunnerEnteredNether", speedrunnerEnteredNether);
            cfg.set("speedrunnerEnteredEnd", speedrunnerEnteredEnd);

            if (chosenStartLocation != null && chosenStartLocation.getWorld() != null) {
                cfg.set("chosenStart.world", chosenStartLocation.getWorld().getName());
                cfg.set("chosenStart.x", chosenStartLocation.getX());
                cfg.set("chosenStart.y", chosenStartLocation.getY());
                cfg.set("chosenStart.z", chosenStartLocation.getZ());
            }

            if (runnerOverworldPortalCenter != null && runnerOverworldPortalCenter.getWorld() != null) {
                cfg.set("overworldPortalCenter.world", runnerOverworldPortalCenter.getWorld().getName());
                cfg.set("overworldPortalCenter.x", runnerOverworldPortalCenter.getX());
                cfg.set("overworldPortalCenter.y", runnerOverworldPortalCenter.getY());
                cfg.set("overworldPortalCenter.z", runnerOverworldPortalCenter.getZ());
            }

            if (runnerInitialNetherPortalCenter != null && runnerInitialNetherPortalCenter.getWorld() != null) {
                cfg.set("netherPortalCenter.world", runnerInitialNetherPortalCenter.getWorld().getName());
                cfg.set("netherPortalCenter.x", runnerInitialNetherPortalCenter.getX());
                cfg.set("netherPortalCenter.y", runnerInitialNetherPortalCenter.getY());
                cfg.set("netherPortalCenter.z", runnerInitialNetherPortalCenter.getZ());
            }

            for (Map.Entry<World.Environment, Location> entry : lastRunnerLocations.entrySet()) {
                Location loc = entry.getValue();
                if (loc != null && loc.getWorld() != null) {
                    String path = "lastRunnerLocations." + entry.getKey().name();
                    cfg.set(path + ".world", loc.getWorld().getName());
                    cfg.set(path + ".x", loc.getX());
                    cfg.set(path + ".y", loc.getY());
                    cfg.set(path + ".z", loc.getZ());
                }
            }

            for (Map.Entry<UUID, Location> entry : frozenLocationsDuringStop.entrySet()) {
                Location loc = entry.getValue();
                if (loc != null && loc.getWorld() != null) {
                    String path = "frozenLocations." + entry.getKey().toString();
                    cfg.set(path + ".world", loc.getWorld().getName());
                    cfg.set(path + ".x", loc.getX());
                    cfg.set(path + ".y", loc.getY());
                    cfg.set(path + ".z", loc.getZ());
                    cfg.set(path + ".yaw", (double) loc.getYaw());
                    cfg.set(path + ".pitch", (double) loc.getPitch());
                }
            }

            cfg.set("overworldPortals", runnerOverworldPortalBlocks.stream().map(BlockPos::serialize).collect(Collectors.toList()));
            cfg.set("netherPortals", runnerInitialNetherPortalBlocks.stream().map(BlockPos::serialize).collect(Collectors.toList()));

            cfg.save(savedStateFile);
        } catch (Throwable t) {
            getLogger().warning("Не удалось сохранить состояние игры на диск: " + t.getMessage());
        }
    }

    private void loadSavedGameStateIfPresent() {
        if (savedStateFile == null || !savedStateFile.exists()) return;
        try {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(savedStateFile);
            if (!cfg.getBoolean("active", false)) return;

            String worldName = cfg.getString("activeOverworld");
            if (worldName != null && !worldName.isEmpty()) {
                World w = Bukkit.getWorld(worldName);
                if (w == null && new File(Bukkit.getWorldContainer(), worldName).exists()) {
                    WorldCreator wc = new WorldCreator(worldName);
                    disableKeepSpawnLoadedSafe(wc);
                    w = Bukkit.createWorld(wc);
                }
                if (w != null) {
                    activeOverworld = w;
                }
            }

            this.gameState = GameState.valueOf(cfg.getString("gameState", "IN_GAME"));
            this.longTermStopped = cfg.getBoolean("longTermStopped", true);
            this.gamePaused = this.longTermStopped;
            this.scoreboardActive = true;
            this.speedrunnerEnteredNether = cfg.getBoolean("speedrunnerEnteredNether", false);
            this.speedrunnerEnteredEnd = cfg.getBoolean("speedrunnerEnteredEnd", false);

            String diffStr = cfg.getString("selectedDifficulty");
            if (diffStr != null) {
                this.selectedDifficulty = DifficultyMode.valueOf(diffStr);
            }

            String srStr = cfg.getString("speedrunnerUuid");
            if (srStr != null && !srStr.isEmpty()) {
                this.speedrunnerUuid = UUID.fromString(srStr);
                Player srOnline = Bukkit.getPlayer(this.speedrunnerUuid);
                String resolvedName = srOnline != null ? srOnline.getName() : Bukkit.getOfflinePlayer(this.speedrunnerUuid).getName();
                this.cachedRunnerName = resolvedName != null ? resolvedName : "Выбран";
            } else {
                this.cachedRunnerName = "Не выбран";
            }

            this.hunterUuids.clear();
            for (String h : cfg.getStringList("hunterUuids")) {
                this.hunterUuids.add(UUID.fromString(h));
            }

            this.elapsedGameSeconds = cfg.getLong("elapsedGameSeconds", 0L);
            this.startingSpeedRemainingTicks = cfg.getInt("startingSpeedRemainingTicks", 0);

            if (cfg.contains("chosenStart.world")) {
                World cw = Bukkit.getWorld(cfg.getString("chosenStart.world", "world"));
                if (cw != null) {
                    this.chosenStartLocation = new Location(
                            cw,
                            cfg.getDouble("chosenStart.x"),
                            cfg.getDouble("chosenStart.y"),
                            cfg.getDouble("chosenStart.z")
                    );
                }
            }

            if (cfg.contains("overworldPortalCenter.world")) {
                World ow = Bukkit.getWorld(cfg.getString("overworldPortalCenter.world", "world"));
                if (ow != null) {
                    this.runnerOverworldPortalCenter = new Location(
                            ow,
                            cfg.getDouble("overworldPortalCenter.x"),
                            cfg.getDouble("overworldPortalCenter.y"),
                            cfg.getDouble("overworldPortalCenter.z")
                    );
                }
            }

            if (cfg.contains("netherPortalCenter.world")) {
                World nw = Bukkit.getWorld(cfg.getString("netherPortalCenter.world", "world_nether"));
                if (nw != null) {
                    this.runnerInitialNetherPortalCenter = new Location(
                            nw,
                            cfg.getDouble("netherPortalCenter.x"),
                            cfg.getDouble("netherPortalCenter.y"),
                            cfg.getDouble("netherPortalCenter.z")
                    );
                }
            }

            ConfigurationSection lastLocSec = cfg.getConfigurationSection("lastRunnerLocations");
            if (lastLocSec != null) {
                for (String envKey : lastLocSec.getKeys(false)) {
                    World lw = Bukkit.getWorld(lastLocSec.getString(envKey + ".world", "world"));
                    if (lw != null) {
                        Location loc = new Location(
                                lw,
                                lastLocSec.getDouble(envKey + ".x"),
                                lastLocSec.getDouble(envKey + ".y"),
                                lastLocSec.getDouble(envKey + ".z")
                        );
                        lastRunnerLocations.put(World.Environment.valueOf(envKey), loc);
                        lastRunnerLocationsByWorld.put(lw.getUID(), loc.clone());
                    }
                }
            }

            ConfigurationSection frozenSec = cfg.getConfigurationSection("frozenLocations");
            if (frozenSec != null) {
                for (String uuidStr : frozenSec.getKeys(false)) {
                    World fw = Bukkit.getWorld(frozenSec.getString(uuidStr + ".world", "world"));
                    if (fw != null) {
                        Location loc = new Location(
                                fw,
                                frozenSec.getDouble(uuidStr + ".x"),
                                frozenSec.getDouble(uuidStr + ".y"),
                                frozenSec.getDouble(uuidStr + ".z"),
                                (float) frozenSec.getDouble(uuidStr + ".yaw"),
                                (float) frozenSec.getDouble(uuidStr + ".pitch")
                        );
                        frozenLocationsDuringStop.put(UUID.fromString(uuidStr), loc);
                    }
                }
            }

            runnerOverworldPortalBlocks.clear();
            for (String s : cfg.getStringList("overworldPortals")) {
                BlockPos bp = BlockPos.deserialize(s);
                if (bp != null) runnerOverworldPortalBlocks.add(bp);
            }
            runnerInitialNetherPortalBlocks.clear();
            for (String s : cfg.getStringList("netherPortals")) {
                BlockPos bp = BlockPos.deserialize(s);
                if (bp != null) runnerInitialNetherPortalBlocks.add(bp);
            }

            if (longTermStopped) {
                dispatchConsoleCommandSafe("tick freeze");
                stopBossBar = Bukkit.createBossBar(
                        ChatColor.RED + "" + ChatColor.BOLD + "ИГРА ОСТАНОВЛЕНА (/stop) "
                                + ChatColor.GRAY + "— " + ChatColor.YELLOW + "Для возобновления пропишите /resume",
                        BarColor.RED,
                        BarStyle.SOLID
                );
                stopBossBar.setProgress(1.0);
            }

            disableLocatorBarEverywhere();
            disableWorldBorderRedWarningAllWorlds();
            updateSidebarScoreboard();
            getLogger().info("Состояние игры Manhunt восстановлено из saved_state.yml!");
        } catch (Throwable t) {
            getLogger().warning("Не удалось загрузить saved_state.yml: " + t.getMessage());
        }
    }

    private void clearSavedGameStateFile() {
        if (savedStateFile != null && savedStateFile.exists()) {
            savedStateFile.delete();
        }
    }

    // =========================================================================
    // МЕХАНИКА ПАУЗЫ (/pause и /p) И ИСПРАВЛЕНИЕ ПЕРЕЗАХОДА ВО ВРЕМЯ ПАУЗЫ
    // =========================================================================

    private boolean handlePauseCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Команду /pause может использовать только игрок.");
            return true;
        }
        Player player = (Player) sender;

        if (gameState != GameState.IN_GAME) {
            player.sendMessage(ChatColor.RED + "Команду /pause можно использовать только во время активной игры!");
            return true;
        }

        if (prePauseActive || gamePaused || longTermStopped) {
            player.sendMessage(ChatColor.RED + "Пауза уже активна или готовится к запуску!");
            return true;
        }

        long now = System.currentTimeMillis();

        if (now < pauseCooldownEndMillis) {
            long remainingSeconds = Math.max(1L, (pauseCooldownEndMillis - now + 999L) / 1000L);
            player.sendMessage(ChatColor.RED + "Команда станет снова доступна через " + formatCooldownTime(remainingSeconds) + ".");
            return true;
        }

        if (now < combatCooldownEndMillis) {
            long remainingCombatSeconds = Math.max(1L, (combatCooldownEndMillis - now + 999L) / 1000L);
            player.sendMessage(ChatColor.RED + "Команда будет доступна через "
                    + formatCooldownTime(remainingCombatSeconds) + " из-за недавней схватки");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Использование: /pause <время в секундах (максимум 180)>");
            return true;
        }

        int pauseDuration;
        try {
            pauseDuration = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Укажите корректное число секунд (от 1 до 180)!");
            return true;
        }

        if (pauseDuration <= 0 || pauseDuration > MAX_PAUSE_SECONDS) {
            player.sendMessage(ChatColor.RED + "Время паузы должно быть от 1 до " + MAX_PAUSE_SECONDS + " секунд!");
            return true;
        }

        startPauseSequence(player.getName(), pauseDuration);
        return true;
    }

    private void startPauseSequence(String initiatorName, int pauseSeconds) {
        stopPauseImmediately(false);
        prePauseActive = true;

        pauseBossBar = Bukkit.createBossBar(
                ChatColor.YELLOW + "Через 10 сек. игра будет заморожена на " + pauseSeconds + " сек.",
                BarColor.YELLOW,
                BarStyle.SOLID
        );
        pauseBossBar.setProgress(1.0);
        for (Player p : Bukkit.getOnlinePlayers()) {
            pauseBossBar.addPlayer(p);
        }

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.AQUA + initiatorName
                + ChatColor.YELLOW + " запросил паузу на " + ChatColor.GREEN + pauseSeconds + " сек."
                + ChatColor.YELLOW + " Заморозка через 10 секунд!");

        pauseTask = new BukkitRunnable() {
            int preCountdown = 10;
            int remainingPause = pauseSeconds;
            boolean inFreezePhase = false;

            @Override
            public void run() {
                if (gameState != GameState.IN_GAME || longTermStopped) {
                    if (!longTermStopped) {
                        stopPauseImmediately(true);
                    }
                    return;
                }

                if (!inFreezePhase) {
                    if (preCountdown > 0) {
                        if (pauseBossBar != null) {
                            pauseBossBar.setTitle(ChatColor.YELLOW + "Через " + preCountdown
                                    + " сек. игра будет заморожена на " + pauseSeconds + " сек.");
                            pauseBossBar.setProgress(Math.max(0.0, Math.min(1.0, preCountdown / 10.0)));
                        }
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            playSoundSafe(p, SOUND_ELECTRIC_PIANO, 1.0f, 2.0f);
                        }
                        preCountdown--;
                        return;
                    }

                    inFreezePhase = true;
                    prePauseActive = false;
                    gamePaused = true;
                    applyFreezeState(pauseSeconds);
                }

                if (remainingPause > 0) {
                    if (pauseBossBar != null) {
                        pauseBossBar.setColor(BarColor.BLUE);
                        pauseBossBar.setTitle(ChatColor.AQUA + initiatorName + ChatColor.WHITE
                                + " начал перерыв. Окончание через " + ChatColor.YELLOW + remainingPause + " сек.");
                        pauseBossBar.setProgress(Math.max(0.0, Math.min(1.0, remainingPause / (double) pauseSeconds)));
                    }

                    if (remainingPause <= 5) {
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            p.sendTitle(ChatColor.AQUA + String.valueOf(remainingPause),
                                    ChatColor.YELLOW + "До возобновления игры...", 0, 25, 5);
                            playSoundSafe(p, SOUND_ELECTRIC_PIANO, 1.0f, 1.5f);
                        }
                    }

                    remainingPause--;
                } else {
                    finishPauseNormally();
                }
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    private void applyFreezeState(int pauseSeconds) {
        applyFreezeState(pauseSeconds, null);
    }

    private void applyFreezeState(int pauseSeconds, UUID excludePlayerUuid) {
        dispatchConsoleCommandSafe("tick freeze");

        savedEffectsDuringPause.clear();
        PotionEffectType slowType = resolvePotionEffect("slowness", "SLOWNESS", "SLOW");
        int ticks = (pauseSeconds + 5) * 20;

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (excludePlayerUuid != null && excludePlayerUuid.equals(p.getUniqueId())) {
                continue;
            }
            List<PotionEffect> copy = new ArrayList<>(p.getActivePotionEffects());
            savedEffectsDuringPause.put(p.getUniqueId(), copy);
            for (PotionEffect eff : copy) {
                p.removePotionEffect(eff.getType());
            }
            if (slowType != null) {
                p.addPotionEffect(new PotionEffect(slowType, ticks, 250, false, false, false));
            }
            freezePlayerInPlaceSafely(p);
        }
    }

    private void freezePlayerInPlaceSafely(Player p) {
        if (p == null) return;
        try {
            p.setWalkSpeed(0.0f);
            p.setFlySpeed(0.0f);
            p.setFallDistance(0.0f);
            p.setVelocity(new Vector(0, 0, 0));
            p.setAllowFlight(true);
            p.setFlying(true);
        } catch (Throwable ignored) {
        }
    }

    private void finishPauseNormally() {
        stopPauseImmediately(true);
        pauseCooldownEndMillis = System.currentTimeMillis() + PAUSE_COOLDOWN_MILLIS;

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GREEN
                + "Пауза окончена! Игра продолжается. Следующая пауза будет доступна через 10 минут.");
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle(ChatColor.GREEN + "Игра продолжается!", "", 5, 30, 10);
            playSoundSafe(p, SOUND_LEVELUP, 1.0f, 1.2f);
        }
    }

    private void stopPauseImmediately(boolean unfreezeWorld) {
        if (pauseTask != null) {
            pauseTask.cancel();
            pauseTask = null;
        }
        if (pauseBossBar != null) {
            pauseBossBar.removeAll();
            pauseBossBar = null;
        }

        boolean wasPaused = gamePaused;
        prePauseActive = false;
        gamePaused = false;

        if (wasPaused || unfreezeWorld) {
            dispatchConsoleCommandSafe("tick unfreeze");

            for (Player p : Bukkit.getOnlinePlayers()) {
                restorePlayerMovement(p);
            }
            savedEffectsDuringPause.clear();
        }
    }

    private void restorePlayerMovement(Player p) {
        if (p == null) return;
        try {
            boolean keepStartingSpeed = gameState == GameState.IN_GAME
                    && !gamePaused
                    && !longTermStopped
                    && startingSpeedRemainingTicks > 0
                    && speedrunnerUuid != null
                    && speedrunnerUuid.equals(p.getUniqueId());
            p.setWalkSpeed(keepStartingSpeed ? STARTING_SPEED_V_WALK_SPEED : DEFAULT_WALK_SPEED);
            p.setFlySpeed(0.1f);
            p.setFallDistance(0.0f);
            if (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE) {
                p.setFlying(false);
                p.setAllowFlight(false);
            }
            PotionEffectType slowType = resolvePotionEffect("slowness", "SLOWNESS", "SLOW");
            if (slowType != null) {
                PotionEffect activeSlow = p.getPotionEffect(slowType);
                if (activeSlow != null && activeSlow.getAmplifier() >= 10) {
                    p.removePotionEffect(slowType);
                }
            }
            Collection<PotionEffect> saved = savedEffectsDuringPause.remove(p.getUniqueId());
            if (saved != null) {
                for (PotionEffect eff : saved) {
                    p.addPotionEffect(eff);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private String formatCooldownTime(long totalSeconds) {
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        if (minutes > 0) {
            return minutes + " мин. " + seconds + " сек";
        }
        return seconds + " сек";
    }

    // =========================================================================
    // 10-СЕКУНДНЫЙ ПОВТОР СМЕРТИ СПИДРАНЕРА (DEATH REPLAY / KILLCAM)
    // =========================================================================

    private boolean isExcludedReplayEntity(Entity ent) {
        if (ent == null || !ent.isValid()) return true;
        // Исключаем игроков, технические сущности, валяющиеся предметы, сферы опыта и мирных мобов
        if (ent instanceof Player
                || ent instanceof ArmorStand
                || ent instanceof Display
                || ent instanceof Item
                || ent instanceof ExperienceOrb
                || ent instanceof Hanging
                || ent instanceof AreaEffectCloud
                || isMannequinEntity(ent)) {
            return true;
        }
        return ent instanceof Animals
                || ent instanceof Ambient
                || ent instanceof WaterMob
                || ent instanceof AbstractVillager
                || ent instanceof Allay
                || ent instanceof Snowman;
    }

    private void markEntityInteractedWithRunner(Entity ent) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped) return;
        if (isExcludedReplayEntity(ent)) return;
        runnerInteractedEntities.put(ent.getUniqueId(), System.currentTimeMillis());
    }

    private Object getCachedPlayerProfile(Player p) {
        if (p == null) return null;
        UUID uuid = p.getUniqueId();
        if (cachedPlayerProfiles.containsKey(uuid)) {
            return cachedPlayerProfiles.get(uuid);
        }
        if (!getPlayerProfileMethodChecked) {
            getPlayerProfileMethodChecked = true;
            try {
                cachedGetPlayerProfileMethod = p.getClass().getMethod("getPlayerProfile");
            } catch (Throwable ignored) {
            }
        }
        Object prof = null;
        if (cachedGetPlayerProfileMethod != null) {
            try {
                prof = cachedGetPlayerProfileMethod.invoke(p);
            } catch (Throwable ignored) {
            }
        }
        cachedPlayerProfiles.put(uuid, prof);
        return prof;
    }

    private CachedEquipment getOrRefreshReplayEquipment(UUID uuid, LivingEntity entity, int refreshIntervalTicks) {
        CachedEquipment cached = replayEquipmentCache.get(uuid);
        boolean dirty = replayEquipmentDirty.remove(uuid);
        if (cached == null || dirty || ++cached.ticksSinceRefresh >= refreshIntervalTicks) {
            cached = new CachedEquipment(entity.getEquipment());
            replayEquipmentCache.put(uuid, cached);
        }
        return cached;
    }

    private void startReplayRecordingTask() {
        replayRecordingTask = new BukkitRunnable() {
            int pruneCounter = 0;
            final Location runnerLocBuf = new Location(null, 0, 0, 0);
            final Location tempLocBuf = new Location(null, 0, 0, 0);

            @Override
            public void run() {
                if (gameState != GameState.IN_GAME || gamePaused || longTermStopped) {
                    pendingBlockChangesThisTick.clear();
                    swungHandThisTick.clear();
                    hurtThisTick.clear();
                    return;
                }

                Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
                if (runner == null || !runner.isOnline() || runner.isDead()) {
                    return;
                }

                // Нулевые аллокации Location каждый тик через переиспользуемые буферы (v1.8.4)
                runner.getLocation(runnerLocBuf);
                World world = runnerLocBuf.getWorld();
                if (world == null) return;

                double cx = runnerLocBuf.getX();
                double cy = runnerLocBuf.getY();
                double cz = runnerLocBuf.getZ();
                double radiusSq = REPLAY_CAPTURE_RADIUS * REPLAY_CAPTURE_RADIUS;
                ReplayFrame frame = new ReplayFrame();

                // Записываем игроков и ВСЕ их анимации в радиусе 18 блоков без двойного клонирования ItemStack каждый тик
                for (Player p : world.getPlayers()) {
                    p.getLocation(tempLocBuf);
                    double dx = tempLocBuf.getX() - cx;
                    double dy = tempLocBuf.getY() - cy;
                    double dz = tempLocBuf.getZ() - cz;
                    if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                        UUID pid = p.getUniqueId();
                        boolean swung = swungHandThisTick.contains(pid);
                        boolean hurt = hurtThisTick.contains(pid);
                        CachedEquipment eq = getOrRefreshReplayEquipment(pid, p, REPLAY_EQUIPMENT_REFRESH_TICKS);
                        frame.players.add(new PlayerSnapshot(p, tempLocBuf, swung, hurt, getCachedPlayerProfile(p), eq));
                    }
                }

                // Оптимизация v1.8.3–1.8.4: без getNearbyEntities каждый тик и без лишних аллокаций Location/ItemStack
                if (!runnerInteractedEntities.isEmpty()) {
                    long now = System.currentTimeMillis();
                    boolean shouldPrune = (++pruneCounter >= 20);
                    if (shouldPrune) pruneCounter = 0;

                    Iterator<Map.Entry<UUID, Long>> it = runnerInteractedEntities.entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry<UUID, Long> entry = it.next();
                        UUID entId = entry.getKey();
                        if (now - entry.getValue() > REPLAY_INTERACTION_WINDOW_MILLIS) {
                            it.remove();
                            replayEquipmentCache.remove(entId);
                            continue;
                        }
                        Entity ent = Bukkit.getEntity(entId);
                        if (ent == null || !ent.isValid() || ent.isDead() || isExcludedReplayEntity(ent)) {
                            if (shouldPrune || ent == null || !ent.isValid() || ent.isDead()) {
                                it.remove();
                                replayEquipmentCache.remove(entId);
                            }
                            continue;
                        }
                        if (ent.getWorld().equals(world)) {
                            ent.getLocation(tempLocBuf);
                            double dx = tempLocBuf.getX() - cx;
                            double dy = tempLocBuf.getY() - cy;
                            double dz = tempLocBuf.getZ() - cz;
                            if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                                CachedEquipment mobEq = (ent instanceof LivingEntity)
                                        ? getOrRefreshReplayEquipment(entId, (LivingEntity) ent, REPLAY_MOB_EQUIPMENT_REFRESH_TICKS)
                                        : null;
                                frame.entities.add(new EntitySnapshot(ent, tempLocBuf, mobEq));
                            }
                        }
                    }
                }

                if (!pendingBlockChangesThisTick.isEmpty()) {
                    frame.blockChanges.addAll(pendingBlockChangesThisTick);
                    pendingBlockChangesThisTick.clear();
                }

                swungHandThisTick.clear();
                hurtThisTick.clear();

                replayFrames.addLast(frame);
                while (replayFrames.size() > REPLAY_BUFFER_TICKS) {
                    replayFrames.removeFirst();
                }
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private void recordBlockChange(Block block, BlockData beforeData, BlockData afterData) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped || block == null) return;
        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
        if (runner != null && runner.getWorld().equals(block.getWorld())) {
            Location rl = runner.getLocation();
            double dx = rl.getX() - (block.getX() + 0.5);
            double dy = rl.getY() - (block.getY() + 0.5);
            double dz = rl.getZ() - (block.getZ() + 0.5);
            if (dx * dx + dy * dy + dz * dz <= REPLAY_BLOCK_CAPTURE_RADIUS * REPLAY_BLOCK_CAPTURE_RADIUS) {
                pendingBlockChangesThisTick.add(new BlockChangeRecord(BlockPos.of(block), beforeData, afterData));
            }
        }
    }

    private void startDeathReplayAndThenHuntersWin(Location deathLocation) {
        if (gameState == GameState.REPLAYING_DEATH || gameState == GameState.ENDED) return;
        stopPauseImmediately(false);
        cleanupPortalHighlight();

        if (replayFrames.isEmpty() || deathLocation == null || deathLocation.getWorld() == null) {
            triggerHuntersWinFinal();
            return;
        }

        gameState = GameState.REPLAYING_DEATH;
        final List<ReplayFrame> framesToPlay = new ArrayList<>(replayFrames);
        replayFrames.clear();
        runnerInteractedEntities.clear();
        replayEquipmentCache.clear();
        replayEquipmentDirty.clear();

        rollbackReplayBlocks(framesToPlay);

        Location spectatorViewLoc = deathLocation.clone().add(0.0, 2.5, 0.0);
        lastReplaySpectatorLoc = spectatorViewLoc;
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setGlowing(false);
            restorePlayerMovement(p);
            p.setGameMode(GameMode.SPECTATOR);
            p.teleport(spectatorViewLoc);
            p.sendTitle(ChatColor.RED + "ПОВТОР СМЕРТИ", ChatColor.YELLOW + "Последние 10 секунд перед гибелью спидранера", 5, 45, 10);
        }
        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.AQUA
                + "Воспроизведение зацикленного повтора последних 10 секунд перед смертью спидранера...");
        Bukkit.broadcastMessage(ChatColor.GRAY + "Повтор будет крутиться до ввода команды /manhunt game end.");

        cleanupReplayEntities();

        replayPlaybackTask = new BukkitRunnable() {
            int frameIndex = 0;
            int pauseBetweenLoopsTicks = 0;

            @Override
            public void run() {
                if (gameState != GameState.REPLAYING_DEATH) {
                    this.cancel();
                    replayPlaybackTask = null;
                    cleanupReplayEntities();
                    return;
                }

                if (pauseBetweenLoopsTicks > 0) {
                    pauseBetweenLoopsTicks--;
                    if (pauseBetweenLoopsTicks == 0) {
                        cleanupReplayEntities();
                        rollbackReplayBlocks(framesToPlay);
                        frameIndex = 0;
                    }
                    return;
                }

                if (frameIndex >= framesToPlay.size()) {
                    announceHuntersWinOnce();
                    pauseBetweenLoopsTicks = 30;
                    return;
                }

                ReplayFrame frame = framesToPlay.get(frameIndex++);
                renderReplayFrame(frame);
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private void rollbackReplayBlocks(List<ReplayFrame> framesToPlay) {
        for (int i = framesToPlay.size() - 1; i >= 0; i--) {
            ReplayFrame f = framesToPlay.get(i);
            for (int j = f.blockChanges.size() - 1; j >= 0; j--) {
                BlockChangeRecord rec = f.blockChanges.get(j);
                Block b = rec.pos.toBlock();
                if (b != null && rec.beforeData != null) {
                    b.setBlockData(rec.beforeData, false);
                }
            }
        }
    }

    private void renderReplayFrame(ReplayFrame frame) {
        for (BlockChangeRecord rec : frame.blockChanges) {
            Block b = rec.pos.toBlock();
            if (b != null && rec.afterData != null) {
                b.setBlockData(rec.afterData, false);
            }
        }

        Set<UUID> activePlayersInFrame = new HashSet<>();
        for (PlayerSnapshot snap : frame.players) {
            activePlayersInFrame.add(snap.uuid);
            LivingEntity clone = replayPlayerClones.get(snap.uuid);
            if (clone == null || !clone.isValid()) {
                World w = snap.world;
                if (w == null) continue;
                clone = spawnReplayMannequinOrFallback(w, snap);
                if (clone == null) continue;
                replayPlayerClones.put(snap.uuid, clone);
            } else {
                clone.teleport(snap.toLocation());
                try {
                    clone.setRotation(snap.yaw, snap.pitch);
                } catch (Throwable ignored) {
                }
            }

            if (clone instanceof ArmorStand) {
                ArmorStand stand = (ArmorStand) clone;
                stand.setHeadPose(new EulerAngle(Math.toRadians(snap.pitch), 0, 0));
                if (snap.swungHand) {
                    stand.setRightArmPose(new EulerAngle(Math.toRadians(-75), 0, 0));
                } else {
                    stand.setRightArmPose(new EulerAngle(Math.toRadians(-15), 0, 0));
                }
            } else {
                applyMannequinPoseSafe(clone, snap.pose);
                if (snap.swungHand) {
                    try {
                        clone.swingMainHand();
                    } catch (Throwable ignored) {
                    }
                }
            }

            EntityEquipment eq = clone.getEquipment();
            if (eq != null) {
                if (clone instanceof ArmorStand) {
                    if (snap.helmet != null && snap.helmet.getType() != Material.AIR) {
                        eq.setHelmet(snap.helmet);
                    } else {
                        eq.setHelmet(getOrCreatePlayerSkull(snap.uuid, snap.name));
                    }
                } else {
                    eq.setHelmet(snap.helmet);
                }
                eq.setChestplate(snap.chestplate);
                eq.setLeggings(snap.leggings);
                eq.setBoots(snap.boots);
                eq.setItemInMainHand(snap.mainHand);
                eq.setItemInOffHand(snap.offHand);
            }

            if (speedrunnerUuid != null && speedrunnerUuid.equals(snap.uuid)) {
                applyRedGlowToEntity(clone);
            }

            if (snap.hurt) {
                try {
                    Method playHurt = clone.getClass().getMethod("playHurtAnimation", float.class);
                    playHurt.invoke(clone, 0.0f);
                } catch (Throwable ignored) {
                }
                for (Player viewer : Bukkit.getOnlinePlayers()) {
                    playSoundSafe(viewer, SOUND_PLAYER_HURT, 1.0f, 1.0f);
                }
            }
        }

        Iterator<Map.Entry<UUID, LivingEntity>> playerIt = replayPlayerClones.entrySet().iterator();
        while (playerIt.hasNext()) {
            Map.Entry<UUID, LivingEntity> entry = playerIt.next();
            if (!activePlayersInFrame.contains(entry.getKey())) {
                if (entry.getValue() != null) {
                    removeEntityFromSpeedrunnerTeam(entry.getValue());
                    entry.getValue().remove();
                }
                playerIt.remove();
            }
        }

        Set<UUID> activeEntitiesInFrame = new HashSet<>();
        for (EntitySnapshot es : frame.entities) {
            activeEntitiesInFrame.add(es.uuid);
            Entity clone = replayEntityClones.get(es.uuid);
            if (clone == null || !clone.isValid()) {
                World w = es.world;
                if (w == null) continue;
                Location esLoc = es.toLocation();
                try {
                    if (es.droppedItem != null) {
                        Item dropped = w.dropItem(esLoc, es.droppedItem);
                        dropped.setPickupDelay(Integer.MAX_VALUE);
                        dropped.setGravity(false);
                        dropped.setVelocity(new Vector(0, 0, 0));
                        clone = dropped;
                    } else if (es.type.isSpawnable()) {
                        clone = w.spawnEntity(esLoc, es.type);
                        clone.setGravity(false);
                        clone.setInvulnerable(true);
                        clone.setVelocity(new Vector(0, 0, 0));
                        if (clone instanceof Mob) {
                            ((Mob) clone).setAI(false);
                        }
                        if (clone instanceof LivingEntity) {
                            EntityEquipment eq = ((LivingEntity) clone).getEquipment();
                            if (eq != null) {
                                eq.setHelmet(es.helmet);
                                eq.setChestplate(es.chestplate);
                                eq.setLeggings(es.leggings);
                                eq.setBoots(es.boots);
                                eq.setItemInMainHand(es.mainHand);
                            }
                        }
                    }
                    if (clone != null) {
                        replayEntityClones.put(es.uuid, clone);
                    }
                } catch (Throwable ignored) {
                }
            } else {
                clone.teleport(es.toLocation());
                clone.setVelocity(new Vector(0, 0, 0));
            }
        }

        Iterator<Map.Entry<UUID, Entity>> entIt = replayEntityClones.entrySet().iterator();
        while (entIt.hasNext()) {
            Map.Entry<UUID, Entity> entry = entIt.next();
            if (!activeEntitiesInFrame.contains(entry.getKey())) {
                if (entry.getValue() != null) entry.getValue().remove();
                entIt.remove();
            }
        }
    }

    private boolean isMannequinEntity(Entity ent) {
        if (ent == null || ent.getType() == null) return false;
        return "MANNEQUIN".equalsIgnoreCase(ent.getType().name());
    }

    @SuppressWarnings("deprecation")
    private LivingEntity spawnReplayMannequinOrFallback(World w, PlayerSnapshot snap) {
        LivingEntity clone = null;
        Location snapLoc = snap.toLocation();
        try {
            EntityType mannequinType = EntityType.valueOf("MANNEQUIN");
            Entity spawned = w.spawnEntity(snapLoc, mannequinType);
            if (spawned instanceof LivingEntity) {
                clone = (LivingEntity) spawned;
                clone.setGravity(false);
                clone.setInvulnerable(true);
                clone.setSilent(true);
                try {
                    clone.setCollidable(false);
                } catch (Throwable ignored) {
                }
                try {
                    clone.setAI(false);
                } catch (Throwable ignored) {
                }
                configureMannequinViaReflection(clone, snap);
            }
        } catch (Throwable ignored) {
        }

        if (clone == null) {
            ArmorStand stand = w.spawn(snapLoc, ArmorStand.class);
            stand.setBasePlate(false);
            stand.setArms(true);
            stand.setGravity(false);
            stand.setInvulnerable(true);
            clone = stand;
        }

        clone.setCustomName(snap.displayName);
        clone.setCustomNameVisible(true);
        if (speedrunnerUuid != null && speedrunnerUuid.equals(snap.uuid)) {
            applyRedGlowToEntity(clone);
        }
        return clone;
    }

    private void configureMannequinViaReflection(LivingEntity mannequin, PlayerSnapshot snap) {
        try {
            Method setImmovable = mannequin.getClass().getMethod("setImmovable", boolean.class);
            setImmovable.invoke(mannequin, true);
        } catch (Throwable ignored) {
        }

        try {
            Class<?> componentClass = Class.forName("net.kyori.adventure.text.Component");
            Method setDesc = mannequin.getClass().getMethod("setDescription", componentClass);
            setDesc.invoke(mannequin, new Object[]{null});
        } catch (Throwable ignored) {
            try {
                Method setHideDesc = mannequin.getClass().getMethod("setHideDescription", boolean.class);
                setHideDesc.invoke(mannequin, true);
            } catch (Throwable ignored2) {
            }
        }

        if (snap.playerProfile != null) {
            boolean applied = false;
            try {
                Class<?> resolvableClass = Class.forName("io.papermc.paper.datacomponent.item.ResolvableProfile");
                Class<?> paperProfileClass = Class.forName("com.destroystokyo.paper.profile.PlayerProfile");
                if (paperProfileClass.isInstance(snap.playerProfile)) {
                    Method factory = resolvableClass.getMethod("resolvableProfile", paperProfileClass);
                    Object resolvable = factory.invoke(null, snap.playerProfile);
                    Method setProfile = mannequin.getClass().getMethod("setProfile", resolvableClass);
                    setProfile.invoke(mannequin, resolvable);
                    applied = true;
                }
            } catch (Throwable ignored) {
            }

            if (!applied) {
                try {
                    for (Method m : mannequin.getClass().getMethods()) {
                        if (m.getName().equals("setPlayerProfile") && m.getParameterCount() == 1
                                && m.getParameterTypes()[0].isInstance(snap.playerProfile)) {
                            m.invoke(mannequin, snap.playerProfile);
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private void applyMannequinPoseSafe(LivingEntity mannequin, Pose pose) {
        if (mannequin == null || pose == null) return;
        Pose targetPose = (pose == Pose.STANDING || pose == Pose.SNEAKING || pose == Pose.SWIMMING
                || pose == Pose.FALL_FLYING || pose == Pose.SLEEPING) ? pose : Pose.STANDING;
        try {
            Method setPoseFixed = mannequin.getClass().getMethod("setPose", Pose.class, boolean.class);
            setPoseFixed.invoke(mannequin, targetPose, true);
            return;
        } catch (Throwable ignored) {
        }
        try {
            Method setPose = mannequin.getClass().getMethod("setPose", Pose.class);
            setPose.invoke(mannequin, targetPose);
        } catch (Throwable ignored) {
        }
    }

    private void applyRedGlowToEntity(Entity entity) {
        if (entity == null) return;
        try {
            entity.setGlowing(true);
            Scoreboard board = Bukkit.getScoreboardManager() != null
                    ? Bukkit.getScoreboardManager().getMainScoreboard()
                    : null;
            if (board != null) {
                Team srTeam = board.getTeam(TEAM_SPEEDRUNNER);
                if (srTeam == null) {
                    srTeam = board.registerNewTeam(TEAM_SPEEDRUNNER);
                    srTeam.setColor(ChatColor.RED);
                }
                String entry = entity.getUniqueId().toString();
                if (!srTeam.hasEntry(entry)) {
                    srTeam.addEntry(entry);
                }
                replayTeamEntries.add(entry);
            }
        } catch (Throwable ignored) {
        }
    }

    private void removeEntityFromSpeedrunnerTeam(Entity entity) {
        if (entity == null) return;
        try {
            String entry = entity.getUniqueId().toString();
            replayTeamEntries.remove(entry);
            Scoreboard board = Bukkit.getScoreboardManager() != null
                    ? Bukkit.getScoreboardManager().getMainScoreboard()
                    : null;
            if (board != null) {
                Team srTeam = board.getTeam(TEAM_SPEEDRUNNER);
                if (srTeam != null && srTeam.hasEntry(entry)) {
                    srTeam.removeEntry(entry);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    private ItemStack getOrCreatePlayerSkull(UUID uuid, String playerName) {
        ItemStack cached = cachedPlayerSkulls.get(uuid);
        if (cached != null) return cached.clone();
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD, 1);
        try {
            SkullMeta meta = (SkullMeta) skull.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(Bukkit.getOfflinePlayer(uuid));
                skull.setItemMeta(meta);
            }
        } catch (Throwable ignored) {
        }
        cachedPlayerSkulls.put(uuid, skull);
        return skull.clone();
    }

    private void cleanupReplayEntities() {
        for (LivingEntity clone : replayPlayerClones.values()) {
            if (clone != null) {
                removeEntityFromSpeedrunnerTeam(clone);
                clone.remove();
            }
        }
        replayPlayerClones.clear();
        try {
            Scoreboard board = Bukkit.getScoreboardManager() != null
                    ? Bukkit.getScoreboardManager().getMainScoreboard()
                    : null;
            if (board != null) {
                Team srTeam = board.getTeam(TEAM_SPEEDRUNNER);
                if (srTeam != null) {
                    for (String entry : new ArrayList<>(replayTeamEntries)) {
                        if (srTeam.hasEntry(entry)) {
                            srTeam.removeEntry(entry);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        replayTeamEntries.clear();
        for (Entity ent : replayEntityClones.values()) {
            if (ent != null) ent.remove();
        }
        replayEntityClones.clear();
    }

    // =========================================================================
    // SCOREBOARD СПРАВА И ТАЙМЕР ИГРЫ (С УСЛОВИЕМ IMPOSSIBLE 4 ЧАСА)
    // =========================================================================

    private void startScoreboardAndTimerTask() {
        scoreboardAndTimerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (isPreparationStage() || gameState == GameState.COUNTDOWN || gameState == GameState.PRE_HIT_WAIT) {
                    World overworld = getMainOverworld();
                    if (overworld != null) {
                        overworld.setTime(0L);
                    }
                }

                if (!gamePaused && !longTermStopped) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (p.getWalkSpeed() < 0.05f) {
                            restorePlayerMovement(p);
                        }
                    }
                }

                if (gameState == GameState.IN_GAME && !gamePaused && !longTermStopped) {
                    elapsedGameSeconds++;

                    if (selectedDifficulty == DifficultyMode.IMPOSSIBLE
                            && elapsedGameSeconds >= IMPOSSIBLE_TIME_LIMIT_SECONDS) {
                        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
                        Bukkit.broadcastMessage(ChatColor.DARK_PURPLE + "[Manhunt] Истекли 4 часа в режиме IMPOSSIBLE! Спидранер погибает!");
                        if (runner != null && runner.isOnline() && !runner.isDead()) {
                            runner.setHealth(0.0);
                        } else {
                            triggerHuntersWinFinal();
                        }
                    }
                }

                if (scoreboardActive) {
                    updateSidebarScoreboard();
                }
            }
        }.runTaskTimer(this, 20L, 20L);
    }

    private void setSidebarTeamText(Team team, String text) {
        if (team == null) return;
        String safeText = text != null ? text : "";
        if (safeText.length() <= 64) {
            team.setPrefix(safeText);
            team.setSuffix("");
        } else {
            int splitIdx = 64;
            if (safeText.charAt(splitIdx - 1) == '§') {
                splitIdx--;
            }
            String prefix = safeText.substring(0, splitIdx);
            String colors = ChatColor.getLastColors(prefix);
            String rest = colors + safeText.substring(splitIdx);
            if (rest.length() > 64) {
                rest = rest.substring(0, 64);
            }
            team.setPrefix(prefix);
            team.setSuffix(rest);
        }
    }

    private void updateSidebarScoreboard() {
        if (!scoreboardActive || Bukkit.getScoreboardManager() == null) return;
        try {
            Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
            Objective obj = board.getObjective(OBJECTIVE_SIDEBAR);

            // Оптимизация v1.8.4: регистрируем Objective ОДИН РАЗ и обновляем через Team только реально изменившиеся строки (обычно 1 строка таймера)
            if (obj == null) {
                obj = board.registerNewObjective(
                        OBJECTIVE_SIDEBAR,
                        "dummy",
                        ChatColor.GOLD + "" + ChatColor.BOLD + "✦ "
                                + ChatColor.RED + ChatColor.BOLD + "ᴀꜱᴏɴꜱꜱꜱ "
                                + ChatColor.BLUE + ChatColor.BOLD + "ᴍᴀɴʜᴜɴᴛ"
                                + ChatColor.GOLD + ChatColor.BOLD + " ✦"
                );
                obj.setDisplaySlot(DisplaySlot.SIDEBAR);
                Arrays.fill(lastSidebarLines, null);

                int score = SIDEBAR_ENTRIES.length;
                for (int i = 0; i < SIDEBAR_ENTRIES.length; i++) {
                    String entry = SIDEBAR_ENTRIES[i];
                    Team lineTeam = board.getTeam(SIDEBAR_TEAM_PREFIX + i);
                    if (lineTeam == null) {
                        lineTeam = board.registerNewTeam(SIDEBAR_TEAM_PREFIX + i);
                    }
                    if (!lineTeam.hasEntry(entry)) {
                        lineTeam.addEntry(entry);
                    }
                    obj.getScore(entry).setScore(score--);
                }
            } else if (obj.getDisplaySlot() != DisplaySlot.SIDEBAR) {
                obj.setDisplaySlot(DisplaySlot.SIDEBAR);
            }

            String diffText = selectedDifficulty != null
                    ? selectedDifficulty.getColoredDisplayName()
                    : ChatColor.GRAY + "Не выбран";

            String runnerName = "Не выбран";
            if (speedrunnerUuid != null) {
                Player sr = Bukkit.getPlayer(speedrunnerUuid);
                if (sr != null) {
                    runnerName = sr.getName();
                    cachedRunnerName = runnerName;
                } else {
                    runnerName = cachedRunnerName != null ? cachedRunnerName : "Выбран";
                }
            }

            ChatColor timerColor = getTimerDimensionColor();
            String timerLabel;
            String timerValue;
            if (selectedDifficulty == DifficultyMode.IMPOSSIBLE) {
                long remaining = Math.max(0L, IMPOSSIBLE_TIME_LIMIT_SECONDS - elapsedGameSeconds);
                timerLabel = ChatColor.LIGHT_PURPLE + "Осталось времени до конца: ";
                timerValue = timerColor + formatHhMmSs(remaining);
            } else {
                timerLabel = ChatColor.YELLOW + "Время: ";
                timerValue = timerColor + formatHhMmSs(elapsedGameSeconds);
            }

            String[] lines = new String[]{
                    ChatColor.WHITE + "Сложность: " + diffText,
                    SIDEBAR_DIVIDER,
                    ChatColor.WHITE + "Спидранер: " + ChatColor.RED + runnerName,
                    ChatColor.WHITE + "Охотники: " + ChatColor.BLUE + hunterUuids.size(),
                    SIDEBAR_DIVIDER,
                    timerLabel + timerValue,
                    SIDEBAR_DIVIDER,
                    ChatColor.GOLD + "/manhunt info - команды",
                    ChatColor.GRAY + "Asonsss_manhunt v" + PLUGIN_VERSION + " Beta"
            };

            for (int i = 0; i < SIDEBAR_ENTRIES.length; i++) {
                String newLine = lines[i];
                if (!newLine.equals(lastSidebarLines[i])) {
                    Team lineTeam = board.getTeam(SIDEBAR_TEAM_PREFIX + i);
                    if (lineTeam == null) {
                        lineTeam = board.registerNewTeam(SIDEBAR_TEAM_PREFIX + i);
                        lineTeam.addEntry(SIDEBAR_ENTRIES[i]);
                    }
                    obj.getScore(SIDEBAR_ENTRIES[i]).setScore(SIDEBAR_ENTRIES.length - i);
                    setSidebarTeamText(lineTeam, newLine);
                    lastSidebarLines[i] = newLine;
                }
            }

            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getScoreboard() != board) {
                    p.setScoreboard(board);
                }
            }
        } catch (Throwable t) {
            getLogger().warning("Ошибка обновления Scoreboard: " + t.getMessage());
        }
    }

    private ChatColor getTimerDimensionColor() {
        if (speedrunnerEnteredEnd) {
            return ChatColor.LIGHT_PURPLE;
        }
        if (speedrunnerEnteredNether) {
            return ChatColor.RED;
        }
        return ChatColor.GREEN;
    }

    private void clearSidebarScoreboard() {
        scoreboardActive = false;
        Arrays.fill(lastSidebarLines, null);
        try {
            if (Bukkit.getScoreboardManager() == null) return;
            Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
            Objective obj = board.getObjective(OBJECTIVE_SIDEBAR);
            if (obj != null) {
                obj.unregister();
            }
            for (int i = 0; i < SIDEBAR_ENTRIES.length; i++) {
                Team lineTeam = board.getTeam(SIDEBAR_TEAM_PREFIX + i);
                if (lineTeam != null) {
                    lineTeam.unregister();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private String formatHhMmSs(long totalSeconds) {
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
    }

    // =========================================================================
    // ЗОНА ОЖИДАНИЯ (КОРОБКА 20x20x20 ИЗ БАРЬЕРОВ НА ВЫСОТЕ 250) И ПРАВИЛА МИРА
    // =========================================================================

    private Location buildWaitingBox(World world) {
        for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
                Chunk chunk = world.getChunkAt(cx, cz);
                if (!chunk.isLoaded()) {
                    chunk.load(true);
                }
            }
        }

        for (int x = BOX_MIN_X; x <= BOX_MAX_X; x++) {
            for (int y = BOX_MIN_Y; y <= BOX_MAX_Y; y++) {
                for (int z = BOX_MIN_Z; z <= BOX_MAX_Z; z++) {
                    boolean isWall = (x == BOX_MIN_X || x == BOX_MAX_X
                            || y == BOX_MIN_Y || y == BOX_MAX_Y
                            || z == BOX_MIN_Z || z == BOX_MAX_Z);
                    Block block = world.getBlockAt(x, y, z);
                    block.setType(isWall ? Material.BARRIER : Material.AIR, false);
                }
            }
        }
        waitingBoxBuilt = true;
        return new Location(world, 0.5, BOX_MIN_Y + 1.0, 0.5, 0.0f, 0.0f);
    }

    private void removeWaitingBox() {
        if (!waitingBoxBuilt) return;
        World world = getMainOverworld();
        if (world != null) {
            for (int x = BOX_MIN_X; x <= BOX_MAX_X; x++) {
                for (int y = BOX_MIN_Y; y <= BOX_MAX_Y; y++) {
                    for (int z = BOX_MIN_Z; z <= BOX_MAX_Z; z++) {
                        Block block = world.getBlockAt(x, y, z);
                        if (block.getType() == Material.BARRIER) {
                            block.setType(Material.AIR, false);
                        }
                    }
                }
            }
        }
        waitingBoxBuilt = false;
    }

    private int getHighestSurfaceYIgnoringBarriers(World world, int x, int z) {
        Chunk chunk = world.getChunkAt(x >> 4, z >> 4);
        if (!chunk.isLoaded()) {
            chunk.load(true);
        }
        int maxY = world.getMaxHeight() - 1;
        int minY = world.getMinHeight();
        for (int y = maxY; y >= minY; y--) {
            Material type = world.getBlockAt(x, y, z).getType();
            if (type != Material.AIR && type != Material.CAVE_AIR && type != Material.VOID_AIR && type != Material.BARRIER) {
                return y;
            }
        }
        return 64;
    }

    @SuppressWarnings("deprecation")
    private void applyPreparationWorldRules(World overworld, Location boxSpawn) {
        for (World w : Bukkit.getWorlds()) {
            try {
                w.setPVP(false);
                w.setTime(0L);
                w.setGameRuleValue("doDaylightCycle", "false");
                w.setGameRuleValue("do_daylight_cycle", "false");
                w.setGameRuleValue("spawnRadius", "0");
                w.setGameRuleValue("spawn_radius", "0");
            } catch (Throwable ignored) {
            }
            disableWorldBorderRedWarning(w);
        }

        chosenStartLocation = boxSpawn.clone();
        try {
            overworld.setSpawnLocation(boxSpawn);
        } catch (Throwable ignored) {
            overworld.setSpawnLocation(boxSpawn.getBlockX(), boxSpawn.getBlockY(), boxSpawn.getBlockZ());
        }
        dispatchInWorldCommand(overworld, "setworldspawn 0 " + boxSpawn.getBlockY() + " 0");

        PotionEffectType saturationType = resolvePotionEffect("saturation", "SATURATION");
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setGameMode(GameMode.ADVENTURE);
            p.setFallDistance(0f);
            p.teleport(boxSpawn);
            setPlayerRespawnPoint(p, boxSpawn);
            p.setFoodLevel(20);
            p.setSaturation(20f);
            if (saturationType != null) {
                p.addPotionEffect(new PotionEffect(saturationType, 20 * 60 * 60 * 24, 255, false, false, false));
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void applyActiveGameWorldRules() {
        PotionEffectType saturationType = resolvePotionEffect("saturation", "SATURATION");
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (saturationType != null) {
                p.removePotionEffect(saturationType);
            }
        }

        for (World w : Bukkit.getWorlds()) {
            try {
                w.setPVP(true);
                w.setGameRuleValue("doDaylightCycle", "true");
                w.setGameRuleValue("do_daylight_cycle", "true");
            } catch (Throwable ignored) {
            }
        }
        disableLocatorBarEverywhere();
    }

    private void disableLocatorBarEverywhere() {
        setLocatorBarAllWorlds(false);
    }

    private void setLocatorBarAllWorlds(boolean enabled) {
        for (World w : Bukkit.getWorlds()) {
            setLocatorBarInWorld(w, enabled);
        }
    }

    @SuppressWarnings("deprecation")
    private void setLocatorBarInWorld(World w, boolean enabled) {
        if (w == null) return;
        String valStr = String.valueOf(enabled);
        try {
            w.setGameRuleValue("locator_bar", valStr);
        } catch (Throwable ignored) {
        }
        try {
            w.setGameRuleValue("locatorBar", valStr);
        } catch (Throwable ignored) {
        }
        try {
            String keyStr = w.getKey().toString();
            dispatchConsoleCommandSafe("execute in " + keyStr + " run gamerule locator_bar " + valStr);
        } catch (Throwable ignored) {
        }
    }

    private void disableWorldBorderRedWarningAllWorlds() {
        for (World w : Bukkit.getWorlds()) {
            disableWorldBorderRedWarning(w);
        }
    }

    private void disableWorldBorderRedWarning(World world) {
        if (world == null) return;
        try {
            WorldBorder border = world.getWorldBorder();
            border.setWarningDistance(0);
            border.setWarningTime(0);
        } catch (Throwable ignored) {
        }
        dispatchWorldBorderCommand(world, "warning distance 0");
        dispatchWorldBorderCommand(world, "warning time 0");
    }

    private void ensureWorldBorderRedWarningDisabled(World world) {
        if (world == null) return;
        try {
            WorldBorder border = world.getWorldBorder();
            if (border.getWarningDistance() != 0 || border.getWarningTime() != 0) {
                disableWorldBorderRedWarning(world);
            }
        } catch (Throwable ignored) {
        }
    }

    private void dispatchWorldBorderCommand(World world, String subCommand) {
        dispatchInWorldCommand(world, "worldborder " + subCommand);
    }

    private void dispatchInWorldCommand(World world, String command) {
        if (world != null) {
            try {
                String keyStr = world.getKey().toString();
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "execute in " + keyStr + " run " + command);
                return;
            } catch (Throwable ignored) {
            }
        }
        dispatchConsoleCommandSafe(command);
    }

    @SuppressWarnings("deprecation")
    private void setPlayerRespawnPoint(Player player, Location location) {
        try {
            Method setRespawn = player.getClass().getMethod("setRespawnLocation", Location.class, boolean.class);
            setRespawn.invoke(player, location, true);
            return;
        } catch (Throwable ignored) {
        }
        try {
            player.setBedSpawnLocation(location, true);
        } catch (Throwable ignored) {
        }
    }

    private void dispatchConsoleCommandSafe(String commandLine) {
        try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), commandLine);
        } catch (Throwable ignored) {
        }
    }

    private void playSoundSafe(Player player, String soundKey, float volume, float pitch) {
        try {
            player.playSound(player.getLocation(), soundKey, volume, pitch);
        } catch (Throwable ignored) {
        }
    }

    // =========================================================================
    // ЭТАП 1: УПРАВЛЕНИЕ ПОДГОТОВКОЙ И РОЛЯМИ (С АВТОФИЛЬТРАЦИЕЙ МИРА И ХОТБАРОМ)
    // =========================================================================

    private boolean isPreparationStage() {
        return gameState == GameState.PREPARE
                || gameState == GameState.DIFFICULTY_SELECTED
                || gameState == GameState.PICKING_PLACE
                || gameState == GameState.WAITING_READY;
    }

    private void startPreparePhase(CommandSender sender) {
        resetInternalState(false);
        gameState = GameState.PREPARE;
        elapsedGameSeconds = 0L;
        spRestartsUsed = 0;
        scoreboardActive = true;

        World defaultWorld = getMainOverworld();
        if (isWorldOceanFreeInRadius200(defaultWorld)) {
            activeOverworld = defaultWorld;
            sender.sendMessage(ChatColor.GREEN + "[Manhunt] Текущий мир прошёл проверку (океана в радиусе 200 блоков от 0:0 нет).");
        } else {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "[Manhunt] На (0, 0) обнаружен океан в радиусе 200 блоков! Генерируем новый мир без океана...");
            activeOverworld = createFilteredManhuntWorld(sender);
        }

        Location boxSpawn = buildWaitingBox(activeOverworld);
        applyPreparationWorldRules(activeOverworld, boxSpawn);

        // Очищаем всем инвентарь и выдаём блоки самостоятельного выбора ролей
        for (Player p : Bukkit.getOnlinePlayers()) {
            giveRoleSelectionHotbar(p);
        }

        updateSidebarScoreboard();

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.GREEN + "Подготовка к Manhunt начата!");
        Bukkit.broadcastMessage(ChatColor.AQUA + "Все игроки перенесены в коробку ожидания (0, 250, 0).");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Выберите роль блоками в хотбаре (ПКМ):");
        Bukkit.broadcastMessage(ChatColor.BLUE + " • Синий бетон " + ChatColor.GRAY + "— присоединиться к Охотникам");
        Bukkit.broadcastMessage(ChatColor.RED + " • Красный бетон " + ChatColor.GRAY + "— стать Спидранером (10-сек. отсчёт; при споре — рандом)");
        Bukkit.broadcastMessage(ChatColor.GRAY + " • Барьер — выйти из текущей роли");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
    }

    private void addSpeedrunner(CommandSender sender, Player target) {
        if (speedrunnerUuid != null) {
            Player current = Bukkit.getPlayer(speedrunnerUuid);
            String currentName = current != null ? current.getName() : speedrunnerUuid.toString();
            sender.sendMessage(ChatColor.RED + "Спидранер уже выбран (" + currentName + ")! Сначала удалите его: /manhunt speedruner remove " + currentName);
            return;
        }

        lockSpeedrunner(target);
    }

    private void removeSpeedrunner(CommandSender sender, Player target) {
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(target.getUniqueId())) {
            sender.sendMessage(ChatColor.RED + "Игрок " + target.getName() + " не является спидранером.");
            return;
        }

        cancelPickPlaceTimer();
        speedrunnerUuid = null;
        cachedRunnerName = "Не выбран";
        selectedDifficulty = null;
        spRestartsUsed = 0;
        if (gameState == GameState.DIFFICULTY_SELECTED || gameState == GameState.PICKING_PLACE) {
            gameState = GameState.PREPARE;
        }

        resetPlayerHealthAndMode(target);
        if (isPreparationStage()) {
            target.setGameMode(GameMode.ADVENTURE);
            PotionEffectType sat = resolvePotionEffect("saturation", "SATURATION");
            if (sat != null) {
                target.addPotionEffect(new PotionEffect(sat, 20 * 60 * 60 * 24, 255, false, false, false));
            }
            if (chosenStartLocation != null) {
                target.teleport(chosenStartLocation);
            }
            if (isRoleSelectionStage()) {
                giveRoleSelectionHotbar(target);
            }
        }
        removePlayerFromScoreboardTeam(target);
        updateSidebarScoreboard();

        sender.sendMessage(ChatColor.GREEN + "Игрок " + target.getName() + " больше не спидранер.");
        target.sendMessage(ChatColor.YELLOW + "С вас снята роль спидранера.");
    }

    private void addHunter(CommandSender sender, Player target) {
        if (speedrunnerUuid != null && speedrunnerUuid.equals(target.getUniqueId())) {
            sender.sendMessage(ChatColor.RED + "Этот игрок уже назначен спидранером! Сначала снимите с него роль спидранера.");
            return;
        }
        if (hunterUuids.contains(target.getUniqueId())) {
            sender.sendMessage(ChatColor.RED + "Игрок " + target.getName() + " уже является охотником.");
            return;
        }

        if (speedrunnerCandidates.remove(target.getUniqueId())) {
            checkSpeedrunnerCandidatesAfterRemoval();
        }
        hunterUuids.add(target.getUniqueId());
        assignPlayerToTeam(target, TEAM_HUNTERS, ChatColor.BLUE);
        if (gameState == GameState.IN_GAME) {
            giveHunterCompass(target);
        }
        syncSpeedrunnerMaxHealthIfActive();
        updateSidebarScoreboard();

        target.sendTitle(ChatColor.BLUE + "Вы охотник", ChatColor.AQUA + "Ваша задача — остановить спидранера!", 10, 70, 20);
        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.BLUE + target.getName() + ChatColor.YELLOW + " назначен Охотником!");
    }

    private void removeHunter(CommandSender sender, Player target) {
        if (!hunterUuids.remove(target.getUniqueId())) {
            sender.sendMessage(ChatColor.RED + "Игрок " + target.getName() + " не является охотником.");
            return;
        }

        removeHunterCompass(target);
        removePlayerFromScoreboardTeam(target);
        syncSpeedrunnerMaxHealthIfActive();
        updateSidebarScoreboard();

        sender.sendMessage(ChatColor.GREEN + "Игрок " + target.getName() + " удалён из команды охотников.");
        target.sendMessage(ChatColor.YELLOW + "С вас снята роль охотника.");
    }

    private void syncSpeedrunnerMaxHealthIfActive() {
        if (speedrunnerUuid == null || selectedDifficulty == null) return;
        if (gameState != GameState.WAITING_READY && gameState != GameState.COUNTDOWN && gameState != GameState.PRE_HIT_WAIT && gameState != GameState.IN_GAME) {
            return;
        }
        Player runner = Bukkit.getPlayer(speedrunnerUuid);
        if (runner != null && runner.isOnline()) {
            double maxHp = getSpeedrunnerEffectiveMaxHealth(selectedDifficulty);
            setPlayerMaxHealth(runner, maxHp);
            if (gameState != GameState.IN_GAME) {
                runner.setHealth(maxHp);
            } else if (runner.getHealth() > maxHp) {
                runner.setHealth(maxHp);
            }
        }
    }

    private double getSpeedrunnerEffectiveMaxHealth(DifficultyMode difficulty) {
        if (difficulty == null) return 20.0;
        if (difficulty == DifficultyMode.EASY) {
            return difficulty.getSpeedrunnerMaxHealth() + hunterUuids.size();
        }
        return difficulty.getSpeedrunnerMaxHealth();
    }

    private String resolveBaseLevelName() {
        File[] candidates = new File[]{
                new File("server.properties"),
                new File(Bukkit.getWorldContainer() != null ? Bukkit.getWorldContainer() : new File("."), "server.properties")
        };
        for (File propsFile : candidates) {
            if (propsFile.exists() && propsFile.isFile()) {
                Properties props = new Properties();
                try (FileInputStream fis = new FileInputStream(propsFile)) {
                    props.load(fis);
                    String levelName = props.getProperty("level-name");
                    if (levelName != null) {
                        levelName = levelName.trim();
                        if (!levelName.isEmpty() && !levelName.contains("/") && !levelName.contains("\\") && !levelName.contains("..")) {
                            return levelName;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        for (World w : Bukkit.getWorlds()) {
            if (w.getEnvironment() == World.Environment.NORMAL && !w.getName().startsWith("manhunt_world_")) {
                return w.getName();
            }
        }
        return "world";
    }

    private String readLevelNameFromFlagOrProperties(File resetFlag) {
        try {
            String content = new String(Files.readAllBytes(resetFlag.toPath()), StandardCharsets.UTF_8).trim();
            if (!content.isEmpty() && !content.contains("/") && !content.contains("\\") && !content.contains("..")) {
                return content;
            }
        } catch (Throwable ignored) {
        }
        return resolveBaseLevelName();
    }

    private void restartWorldFull(CommandSender sender) {
        String baseWorldName = resolveBaseLevelName();
        File dataFolder = getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        File resetFlag = new File(dataFolder, WORLD_RESET_FLAG_NAME);
        try {
            Files.write(resetFlag.toPath(), baseWorldName.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable t) {
            sender.sendMessage(ChatColor.RED + "Не удалось создать флаг полного сброса мира: " + t.getMessage());
            getLogger().severe("Ошибка записи флага сброса мира: " + t.getMessage());
            return;
        }

        cancelCountdown();
        cancelSpeedrunnerLockCountdown();
        cancelPickPlaceTimer();
        cleanupPortalHighlight();
        if (replayPlaybackTask != null) {
            replayPlaybackTask.cancel();
            replayPlaybackTask = null;
        }
        cleanupReplayEntities();
        longTermStopped = false;
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }
        stopPauseImmediately(true);
        removeWaitingBox();
        clearSidebarScoreboard();
        clearSavedGameStateFile();
        startingSpeedRemainingTicks = 0;
        gameState = GameState.IDLE;

        for (World w : Bukkit.getWorlds()) {
            try {
                w.setAutoSave(false);
            } catch (Throwable ignored) {
            }
        }

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "ПОЛНАЯ ПЕРЕЗАГРУЗКА МИРА (/manhunt game restart)!");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Все 3 измерения (" + baseWorldName + ", " + baseWorldName + "_nether, " + baseWorldName + "_the_end), достижения и данные игроков будут удалены.");
        Bukkit.broadcastMessage(ChatColor.GRAY + "Сервер перезапускается для генерации полностью чистого мира...");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");

        String kickReason = ChatColor.GOLD + "[Asonsss_manhunt]\n"
                + ChatColor.YELLOW + "Выполняется полная перезагрузка мира!\n"
                + ChatColor.GRAY + "Все 3 измерения, достижения и данные игроков будут сброшены.\n"
                + ChatColor.GREEN + "Перезайдите после запуска сервера.";
        for (Player p : new ArrayList<>(Bukkit.getOnlinePlayers())) {
            try {
                p.kickPlayer(kickReason);
            } catch (Throwable ignored) {
            }
        }

        Bukkit.getScheduler().runTaskLater(this, () -> {
            try {
                Bukkit.spigot().restart();
            } catch (Throwable t) {
                getLogger().warning("Bukkit.spigot().restart() недоступен (" + t.getMessage() + "), выполняется Bukkit.shutdown().");
                Bukkit.shutdown();
            }
        }, 5L);
    }

    private void resetGameFull(CommandSender sender) {
        resetInternalState(true);
        gameHasEnded = false;
        clearSidebarScoreboard();
        clearSavedGameStateFile();
        gameState = GameState.IDLE;
        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.RED
                + "Весь процесс подготовки и настройки игры полностью сброшены администратором.");
    }

    @SuppressWarnings("deprecation")
    private void endGameCleanup(CommandSender sender) {
        cancelCountdown();
        cancelSpeedrunnerLockCountdown();
        cancelPickPlaceTimer();
        cleanupPortalHighlight();

        if (replayPlaybackTask != null) {
            replayPlaybackTask.cancel();
            replayPlaybackTask = null;
        }
        cleanupReplayEntities();
        longTermStopped = false;
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }
        stopPauseImmediately(true);
        removeWaitingBox();
        clearSidebarScoreboard();
        clearSavedGameStateFile();

        World overworld = getMainOverworld();
        int surfaceY = getHighestSurfaceYIgnoringBarriers(overworld, 0, 0) + 1;
        Location defaultSpawn = new Location(overworld, 0.5, surfaceY, 0.5);
        try {
            overworld.setSpawnLocation(defaultSpawn);
        } catch (Throwable ignored) {
            overworld.setSpawnLocation(0, surfaceY, 0);
        }
        dispatchInWorldCommand(overworld, "setworldspawn 0 " + surfaceY + " 0");

        resetWorldBorder(overworld);
        for (World w : Bukkit.getWorlds()) {
            try {
                w.setPVP(true);
                w.setGameRuleValue("doDaylightCycle", "true");
                w.setGameRuleValue("do_daylight_cycle", "true");
            } catch (Throwable ignored) {
            }
        }
        setLocatorBarAllWorlds(true);

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setGlowing(false);
            restorePlayerMovement(p);
            removePlayerFromScoreboardTeam(p);
            removeHunterCompass(p);
            removeAllUiItems(p);
            for (PotionEffect effect : p.getActivePotionEffects()) {
                p.removePotionEffect(effect.getType());
            }
            setPlayerMaxHealth(p, 20.0);
            p.setGameMode(GameMode.SURVIVAL);
            setPlayerRespawnPoint(p, defaultSpawn);
            p.setHealth(0.0);
            p.teleport(defaultSpawn);
        }

        huntersWinAnnouncedThisGame = false;
        speedrunnerDiedThisGame = false;
        gameEndVotes.clear();
        gameRestartVotes.clear();
        gameHasEnded = true;
        lastReplaySpectatorLoc = null;
        speedrunnerUuid = null;
        cachedRunnerName = "Не выбран";
        hunterUuids.clear();
        speedrunnerCandidates.clear();
        readyPlayers.clear();
        selectedDifficulty = null;
        chosenStartLocation = null;
        lastPickPlaceRunnerLocation = null;
        spRestartsUsed = 0;
        speedrunnerEnteredNether = false;
        speedrunnerEnteredEnd = false;
        wipeDropsOnNextDeath.clear();
        lastRunnerLocations.clear();
        lastRunnerLocationsByWorld.clear();
        lastHunterCompassTarget.clear();
        lastHunterCompassSlot.clear();
        lastPreGameZoneReturnNoticeMillis.clear();
        trackedRunnerEffects.clear();
        startingSpeedRemainingTicks = 0;
        runnerOverworldPortalBlocks.clear();
        runnerOverworldPortalCenter = null;
        runnerInitialNetherPortalBlocks.clear();
        runnerInitialNetherPortalCenter = null;
        replayFrames.clear();
        runnerInteractedEntities.clear();
        cachedPlayerProfiles.clear();
        replayEquipmentCache.clear();
        replayEquipmentDirty.clear();
        frozenLocationsDuringStop.clear();
        disconnectedPlayerSnapshots.clear();
        elapsedGameSeconds = 0L;
        pauseCooldownEndMillis = 0L;
        combatCooldownEndMillis = 0L;
        gameState = GameState.IDLE;

        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.GREEN
                + "Игра завершена. Все роли и команды сброшены.");
    }

    // =========================================================================
    // ЭТАП 2: ВЫБОР МЕСТА СТАРТА И ГОТОВНОСТЬ
    // =========================================================================

    private void startPickPlace(Player speedrunner) {
        gameState = GameState.PICKING_PLACE;
        removeAllUiItems(speedrunner);

        World overworld = getMainOverworld();
        WorldBorder border = overworld.getWorldBorder();
        border.setCenter(0.0, 0.0);
        border.setSize(selectedDifficulty.getPickPlaceBorderSize());
        dispatchWorldBorderCommand(overworld, "center 0 0");
        dispatchWorldBorderCommand(overworld, "set " + (int) selectedDifficulty.getPickPlaceBorderSize());
        disableWorldBorderRedWarning(overworld);

        int highestY = getHighestSurfaceYIgnoringBarriers(overworld, 0, 0);
        Location centerLoc = new Location(overworld, 0.5, highestY + 10.0, 0.5);
        lastPickPlaceRunnerLocation = centerLoc.clone();

        speedrunner.setGameMode(GameMode.SPECTATOR);
        speedrunner.setAllowFlight(true);
        speedrunner.setFlying(true);
        speedrunner.teleport(centerLoc);

        startPickPlaceTimer();

        int zoneSize = (int) selectedDifficulty.getPickPlaceBorderSize();
        int initialMinutes = Math.max(1, getPickPlaceInitialSecondsForDifficulty(selectedDifficulty) / 60);
        int remainingRestarts = Math.max(0, MAX_SP_RESTARTS - spRestartsUsed);
        speedrunner.sendMessage(ChatColor.GREEN + "Вы переведены в режим Наблюдателя в зоне "
                + zoneSize + "x" + zoneSize + " блоков от (0, 0). У вас есть " + formatMinutesRussian(initialMinutes) + "!");
        speedrunner.sendMessage(ChatColor.AQUA + "Если мир не понравился, введите: " + ChatColor.GOLD + "/sp restart"
                + ChatColor.GRAY + " (осталось попыток: " + remainingRestarts + "/" + MAX_SP_RESTARTS + ", +2 мин после перезапуска)");
        speedrunner.sendMessage(ChatColor.YELLOW + "Когда выберете место старта, введите: " + ChatColor.GOLD + "/sp pickplace end");
    }

    private void endPickPlace(Player speedrunner) {
        Location runnerLoc = speedrunner.getLocation();
        finalizePickPlaceAtLocation(runnerLoc, speedrunner);
    }

    private void finalizePickPlaceAtLocation(Location runnerLoc, Player speedrunner) {
        cancelPickPlaceTimer();
        cancelSpeedrunnerLockCountdown();
        speedrunnerCandidates.clear();

        World world = runnerLoc != null && runnerLoc.getWorld() != null ? runnerLoc.getWorld() : getMainOverworld();
        removeWaitingBox();

        double halfZone = selectedDifficulty != null ? (selectedDifficulty.getPickPlaceBorderSize() / 2.0 - 0.5) : 499.5;
        double rawX = runnerLoc != null ? runnerLoc.getX() : 0.5;
        double rawZ = runnerLoc != null ? runnerLoc.getZ() : 0.5;
        float yaw = runnerLoc != null ? runnerLoc.getYaw() : 0.0f;
        float pitch = runnerLoc != null ? runnerLoc.getPitch() : 0.0f;

        double exactX = Math.max(-halfZone, Math.min(halfZone, rawX));
        double exactZ = Math.max(-halfZone, Math.min(halfZone, rawZ));
        int blockX = Location.locToBlock(exactX);
        int blockZ = Location.locToBlock(exactZ);
        int topY = getHighestSurfaceYIgnoringBarriers(world, blockX, blockZ) + 1;

        chosenStartLocation = new Location(world, exactX, topY, exactZ, yaw, pitch);

        try {
            world.setSpawnLocation(chosenStartLocation);
        } catch (Throwable ignored) {
            world.setSpawnLocation(blockX, topY, blockZ);
        }
        dispatchInWorldCommand(world, "setworldspawn " + blockX + " " + topY + " " + blockZ);

        PotionEffectType saturationType = resolvePotionEffect("saturation", "SATURATION");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setFallDistance(0f);
            p.teleport(chosenStartLocation);
            setPlayerRespawnPoint(p, chosenStartLocation);
            if (!p.getUniqueId().equals(speedrunnerUuid)) {
                p.setGameMode(GameMode.ADVENTURE);
                setPlayerMaxHealth(p, 20.0);
                p.setHealth(20.0);
                p.setFoodLevel(20);
            }
            if (saturationType != null) {
                p.addPotionEffect(new PotionEffect(saturationType, 20 * 60 * 60 * 24, 255, false, false, false));
            }
            // Всем игрокам выдаются Зелёный (/ready) и Красный (/unready) блоки
            giveReadyUnreadyHotbar(p);
        }

        if (speedrunner != null && speedrunner.isOnline()) {
            speedrunner.setGameMode(GameMode.ADVENTURE);
            double maxHp = getSpeedrunnerEffectiveMaxHealth(selectedDifficulty);
            setPlayerMaxHealth(speedrunner, maxHp);
            speedrunner.setHealth(maxHp);
            speedrunner.setFoodLevel(20);
            speedrunner.setSaturation(20f);
        }

        WorldBorder border = world.getWorldBorder();
        border.setCenter(exactX, exactZ);
        border.setSize(PRE_GAME_BORDER_SIZE);
        dispatchWorldBorderCommand(world, "center " + exactX + " " + exactZ);
        dispatchWorldBorderCommand(world, "set 30");
        disableWorldBorderRedWarning(world);

        readyPlayers.clear();
        gameState = GameState.WAITING_READY;

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.GREEN + "Спидранер выбрал стартовую локацию!");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Ломать блоки запрещено до самого начала игры.");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Используйте блоки в хотбаре (или команды):");
        Bukkit.broadcastMessage(ChatColor.GREEN + "• Зелёный блок / /ready " + ChatColor.GRAY + "— подтвердить готовность");
        Bukkit.broadcastMessage(ChatColor.RED + "• Красный блок / /unready " + ChatColor.GRAY + "— отменить готовность");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
    }

    private int getRequiredPlayersCount() {
        Set<UUID> participants = new HashSet<>(hunterUuids);
        if (speedrunnerUuid != null) {
            participants.add(speedrunnerUuid);
        }
        int onlineParticipants = 0;
        for (UUID uuid : participants) {
            if (Bukkit.getPlayer(uuid) != null) {
                onlineParticipants++;
            }
        }
        return onlineParticipants > 0 ? onlineParticipants : Bukkit.getOnlinePlayers().size();
    }

    private void checkAllPlayersReady() {
        Set<UUID> required = new HashSet<>(hunterUuids);
        if (speedrunnerUuid != null) {
            required.add(speedrunnerUuid);
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (required.isEmpty() || required.contains(p.getUniqueId())) {
                if (!readyPlayers.contains(p.getUniqueId())) {
                    return;
                }
            }
        }

        if (gameState == GameState.WAITING_READY) {
            startCountdown();
        }
    }

    private void startCountdown() {
        cancelCountdown();
        gameState = GameState.COUNTDOWN;

        World world = getGameBorderWorld();
        WorldBorder border = world.getWorldBorder();
        if (chosenStartLocation != null && world.equals(chosenStartLocation.getWorld())) {
            border.setCenter(chosenStartLocation.getX(), chosenStartLocation.getZ());
            dispatchWorldBorderCommand(world, "center " + chosenStartLocation.getX() + " " + chosenStartLocation.getZ());
        }
        border.setSize(PRE_GAME_BORDER_SIZE);
        border.setSize(COUNTDOWN_FINAL_BORDER_SIZE, 15L);
        dispatchWorldBorderCommand(world, "set " + (int) PRE_GAME_BORDER_SIZE);
        dispatchWorldBorderCommand(world, "set " + (int) COUNTDOWN_FINAL_BORDER_SIZE + " 15s");
        disableWorldBorderRedWarning(world);

        countdownTask = new BukkitRunnable() {
            int secondsLeft = 15;

            @Override
            public void run() {
                enforcePreGameZoneForOnlinePlayers();
                if (secondsLeft > 0) {
                    ChatColor color = secondsLeft <= 3 ? ChatColor.RED
                            : (secondsLeft <= 5 ? ChatColor.GOLD : ChatColor.GREEN);
                    float notePitch = getCountdownPianoPitch(secondsLeft);

                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.sendTitle(color + String.valueOf(secondsLeft),
                                ChatColor.YELLOW + "Приготовьтесь к старту!", 0, 25, 5);
                        playSoundSafe(p, SOUND_ELECTRIC_PIANO, 1.0f, notePitch);
                    }
                    secondsLeft--;
                } else {
                    this.cancel();
                    countdownTask = null;
                    if (hunterUuids.isEmpty()) {
                        beginActiveGame();
                    } else {
                        startPreHitWaitPhase();
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    private float getCountdownPianoPitch(int secondsLeft) {
        if (secondsLeft >= 5) {
            return PITCH_C_OCTAVE_1;
        }
        switch (secondsLeft) {
            case 4:
                return PITCH_E_OCTAVE_1;
            case 3:
                return PITCH_G_OCTAVE_2;
            case 2:
                return PITCH_C_OCTAVE_2;
            case 1:
                return PITCH_E_OCTAVE_2;
            default:
                return PITCH_C_OCTAVE_1;
        }
    }

    private void cancelCountdown() {
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        cancelPreHitWait();
    }

    private void cancelPreHitWait() {
        if (preHitWaitTask != null) {
            preHitWaitTask.cancel();
            preHitWaitTask = null;
        }
    }

    private void startPreHitWaitPhase() {
        cancelPreHitWait();
        gameState = GameState.PRE_HIT_WAIT;
        readyPlayers.clear();
        removeWaitingBox();

        World borderWorld = getGameBorderWorld();
        if (borderWorld != null) {
            WorldBorder border = borderWorld.getWorldBorder();
            if (chosenStartLocation != null && borderWorld.equals(chosenStartLocation.getWorld())) {
                border.setCenter(chosenStartLocation.getX(), chosenStartLocation.getZ());
            }
            border.setSize(COUNTDOWN_FINAL_BORDER_SIZE);
            dispatchWorldBorderCommand(borderWorld, "set " + (int) COUNTDOWN_FINAL_BORDER_SIZE);
            disableWorldBorderRedWarning(borderWorld);
        }
        enforcePreGameZoneForOnlinePlayers();

        for (World w : Bukkit.getWorlds()) {
            try {
                w.setPVP(true);
            } catch (Throwable ignored) {
            }
        }

        // Как только 15-секундный отсчёт закончился — забираем у всех блоки готовности
        for (Player p : Bukkit.getOnlinePlayers()) {
            removeAllUiItems(p);
            p.setGlowing(false);
            restorePlayerMovement(p);
            p.sendTitle(ChatColor.GREEN + "Игра начинается...", "", 5, 40, 10);
            playSoundSafe(p, SOUND_LEVELUP, 1.0f, 1.0f);
        }

        preHitWaitTask = new BukkitRunnable() {
            @Override
            public void run() {
                preHitWaitTask = null;
                if (gameState == GameState.PRE_HIT_WAIT) {
                    beginActiveGame();
                }
            }
        }.runTaskLater(this, 30L * 20L);
    }

    private void cancelCountdownAndRestoreBorder() {
        cancelCountdown();
        gameState = GameState.WAITING_READY;
        World world = getGameBorderWorld();
        if (world != null) {
            world.getWorldBorder().setSize(PRE_GAME_BORDER_SIZE, 1L);
            dispatchWorldBorderCommand(world, "set " + (int) PRE_GAME_BORDER_SIZE + " 1s");
            disableWorldBorderRedWarning(world);
        }
    }

    private World getGameBorderWorld() {
        return chosenStartLocation != null && chosenStartLocation.getWorld() != null
                ? chosenStartLocation.getWorld()
                : getMainOverworld();
    }

    // =========================================================================
    // АВТОМАТИЧЕСКИЙ ВОЗВРАТ ИГРОКОВ В ГРАНИЦЫ СТАРТОВОЙ / БЕЗОПАСНОЙ ЗОНЫ (v1.8.5)
    // =========================================================================

    private boolean isPreGameBorderZoneState() {
        return gameState == GameState.WAITING_READY
                || gameState == GameState.COUNTDOWN
                || gameState == GameState.PRE_HIT_WAIT;
    }

    private void enforcePreGameZoneForOnlinePlayers() {
        if (gamePaused || longTermStopped) return;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p == null || !p.isOnline() || p.isDead()) continue;
            returnPlayerInsidePreGameZoneIfOutside(p, p.getLocation(), null);
        }
    }

    private boolean returnPlayerInsidePreGameZoneIfOutside(Player player, Location checkLoc, PlayerMoveEvent moveEvent) {
        if (player == null || !player.isOnline() || player.isDead() || checkLoc == null) return false;

        // 1. Стартовая зона без PvP / до первого удара (WAITING_READY 30x30, COUNTDOWN 30->10, PRE_HIT_WAIT 10x10)
        if (isPreGameBorderZoneState()) {
            World borderWorld = getGameBorderWorld();
            if (borderWorld == null) return false;

            WorldBorder border = borderWorld.getWorldBorder();
            Location center = border.getCenter();
            double centerX = (chosenStartLocation != null && borderWorld.equals(chosenStartLocation.getWorld()))
                    ? chosenStartLocation.getX()
                    : center.getX();
            double centerZ = (chosenStartLocation != null && borderWorld.equals(chosenStartLocation.getWorld()))
                    ? chosenStartLocation.getZ()
                    : center.getZ();

            double activeSize = border.getSize();
            if (gameState == GameState.PRE_HIT_WAIT) {
                activeSize = Math.min(activeSize, COUNTDOWN_FINAL_BORDER_SIZE);
            } else {
                activeSize = Math.min(activeSize, PRE_GAME_BORDER_SIZE);
            }

            double allowedHalf = Math.max(1.0, activeSize / 2.0 - 0.6);
            boolean wrongWorld = checkLoc.getWorld() == null || !borderWorld.equals(checkLoc.getWorld());
            double dx = wrongWorld ? Double.MAX_VALUE : (checkLoc.getX() - centerX);
            double dz = wrongWorld ? Double.MAX_VALUE : (checkLoc.getZ() - centerZ);

            if (!wrongWorld && Math.abs(dx) <= allowedHalf && Math.abs(dz) <= allowedHalf) {
                return false;
            }

            double returnHalf = Math.max(0.5, allowedHalf - 0.5);
            double clampedX = wrongWorld ? centerX : Math.max(centerX - returnHalf, Math.min(centerX + returnHalf, checkLoc.getX()));
            double clampedZ = wrongWorld ? centerZ : Math.max(centerZ - returnHalf, Math.min(centerZ + returnHalf, checkLoc.getZ()));
            double refY = (wrongWorld && chosenStartLocation != null) ? chosenStartLocation.getY() : checkLoc.getY();

            Location safeLoc = findSafeLocationInsideZone(borderWorld, clampedX, refY, clampedZ, checkLoc.getYaw(), checkLoc.getPitch());
            player.setFallDistance(0.0f);
            if (moveEvent != null && !wrongWorld) {
                moveEvent.setTo(safeLoc);
            } else {
                player.teleport(safeLoc);
            }
            notifyPreGameZoneReturnThrottled(player);
            return true;
        }

        // 2. Коробка ожидания (PREPARE / DIFFICULTY_SELECTED / PICKING_PLACE для всех, кроме спидранера в PICKING_PLACE)
        if (waitingBoxBuilt && chosenStartLocation != null && chosenStartLocation.getWorld() != null
                && (gameState == GameState.PREPARE || gameState == GameState.DIFFICULTY_SELECTED || gameState == GameState.PICKING_PLACE)) {
            if (gameState == GameState.PICKING_PLACE && speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId())) {
                return false;
            }
            World boxWorld = chosenStartLocation.getWorld();
            boolean wrongWorld = checkLoc.getWorld() == null || !boxWorld.equals(checkLoc.getWorld());
            boolean outsideBox = wrongWorld
                    || checkLoc.getX() <= BOX_MIN_X + 0.5 || checkLoc.getX() >= BOX_MAX_X + 0.5
                    || checkLoc.getY() <= BOX_MIN_Y + 0.5 || checkLoc.getY() >= BOX_MAX_Y
                    || checkLoc.getZ() <= BOX_MIN_Z + 0.5 || checkLoc.getZ() >= BOX_MAX_Z + 0.5;
            if (outsideBox) {
                player.setFallDistance(0.0f);
                if (moveEvent != null && !wrongWorld) {
                    moveEvent.setTo(chosenStartLocation);
                } else {
                    player.teleport(chosenStartLocation);
                }
                notifyPreGameZoneReturnThrottled(player);
                return true;
            }
        }

        return false;
    }

    private Location findSafeLocationInsideZone(World world, double targetX, double currentY, double targetZ, float yaw, float pitch) {
        int bx = Location.locToBlock(targetX);
        int bz = Location.locToBlock(targetZ);
        int baseY = Math.max(world.getMinHeight() + 1, Math.min(world.getMaxHeight() - 2, Location.locToBlock(currentY)));

        for (int dy = 0; dy <= 4; dy++) {
            int[] offsets = dy == 0 ? new int[]{0} : new int[]{dy, -dy};
            for (int off : offsets) {
                int y = baseY + off;
                if (y <= world.getMinHeight() || y >= world.getMaxHeight() - 1) continue;
                Block feet = world.getBlockAt(bx, y, bz);
                Block head = world.getBlockAt(bx, y + 1, bz);
                Block below = world.getBlockAt(bx, y - 1, bz);
                if (feet.isPassable() && head.isPassable() && !feet.isLiquid() && !head.isLiquid()
                        && !below.isPassable() && below.getType() != Material.LAVA && below.getType() != Material.FIRE) {
                    return new Location(world, targetX, y, targetZ, yaw, pitch);
                }
            }
        }

        int surfaceY = getHighestSurfaceYIgnoringBarriers(world, bx, bz) + 1;
        return new Location(world, targetX, surfaceY, targetZ, yaw, pitch);
    }

    private void notifyPreGameZoneReturnThrottled(Player player) {
        long now = System.currentTimeMillis();
        UUID pid = player.getUniqueId();
        Long last = lastPreGameZoneReturnNoticeMillis.get(pid);
        if (last == null || now - last > 2000L) {
            lastPreGameZoneReturnNoticeMillis.put(pid, now);
            player.sendMessage(ChatColor.YELLOW + "[Manhunt] Вы находились вне границ зоны и были автоматически возвращены внутрь.");
        }
    }

    // =========================================================================
    // ЭТАП 3: НАЧАЛО И ХОД ИГРЫ
    // =========================================================================

    private void beginActiveGame() {
        if (gameState == GameState.IN_GAME) return;
        cancelPreHitWait();
        gameState = GameState.IN_GAME;
        elapsedGameSeconds = 0L;
        pauseCooldownEndMillis = 0L;
        combatCooldownEndMillis = 0L;
        speedrunnerEnteredNether = false;
        speedrunnerEnteredEnd = false;
        speedrunnerDiedThisGame = false;
        gameHasEnded = false;
        gameEndVotes.clear();
        gameRestartVotes.clear();
        wipeDropsOnNextDeath.clear();
        runnerOverworldPortalBlocks.clear();
        runnerOverworldPortalCenter = null;
        runnerInitialNetherPortalBlocks.clear();
        runnerInitialNetherPortalCenter = null;
        replayFrames.clear();
        runnerInteractedEntities.clear();
        cachedPlayerProfiles.clear();
        replayEquipmentCache.clear();
        replayEquipmentDirty.clear();
        pendingBlockChangesThisTick.clear();
        disconnectedPlayerSnapshots.clear();

        removeWaitingBox();
        applyActiveGameWorldRules();

        for (Player p : Bukkit.getOnlinePlayers()) {
            removeAllUiItems(p);
            p.setGameMode(GameMode.SURVIVAL);
            p.setGlowing(false);
            restorePlayerMovement(p);
            p.sendTitle(ChatColor.GREEN + "ИГРА НАЧАЛАСЬ!", ChatColor.YELLOW + "Удачи!", 5, 40, 10);
            playSoundSafe(p, SOUND_WITHER_SPAWN, 1.0f, 1.0f);
        }
        readyPlayers.clear();

        World world = getGameBorderWorld();
        WorldBorder border = world.getWorldBorder();
        if (chosenStartLocation != null) {
            border.setCenter(chosenStartLocation.getX(), chosenStartLocation.getZ());
            dispatchWorldBorderCommand(world, "center " + chosenStartLocation.getX() + " " + chosenStartLocation.getZ());
        }

        if (selectedDifficulty != null) {
            int targetSize = (int) selectedDifficulty.getGameBorderSize();
            dispatchWorldBorderCommand(world, "set " + targetSize + " 200s");
            disableWorldBorderRedWarning(world);

            if (selectedDifficulty == DifficultyMode.IMPOSSIBLE) {
                Bukkit.broadcastMessage(ChatColor.DARK_PURPLE + "[Manhunt] Режим IMPOSSIBLE: зона расширяется до 30 000 000 блоков за 200 сек.! У спидранера есть 4 часа!");
            } else {
                Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                        + "Граница мира расширяется до " + ChatColor.AQUA + targetSize
                        + " блоков " + ChatColor.YELLOW + "за 200 секунд!");
            }
        }

        lastRunnerLocations.clear();
        lastRunnerLocationsByWorld.clear();
        lastHunterCompassTarget.clear();
        lastHunterCompassSlot.clear();
        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
        if (runner != null && selectedDifficulty != null) {
            double maxHp = getSpeedrunnerEffectiveMaxHealth(selectedDifficulty);
            setPlayerMaxHealth(runner, maxHp);
            runner.setHealth(maxHp);
            applyStartingEffects(runner, selectedDifficulty);
            recordRunnerLocation(runner.getLocation());
        }

        for (UUID hunterId : hunterUuids) {
            Player hunter = Bukkit.getPlayer(hunterId);
            if (hunter != null) {
                giveHunterCompass(hunter);
            }
        }
        updateAllHunterCompasses(runner, true);

        updateSidebarScoreboard();
    }

    private void applyStartingEffects(Player runner, DifficultyMode difficulty) {
        trackedRunnerEffects.clear();
        startingSpeedRemainingTicks = 0;
        int hunterCount = Math.max(1, hunterUuids.size());

        PotionEffectType strengthType = resolvePotionEffect("strength", "STRENGTH", "INCREASE_DAMAGE");
        PotionEffectType regenType = resolvePotionEffect("regeneration", "REGENERATION");

        List<PotionEffect> effectsToAdd = new ArrayList<>();
        int startingSpeedSeconds = 0;

        switch (difficulty) {
            case EASY:
                startingSpeedSeconds = 60 * hunterCount;
                if (strengthType != null) {
                    effectsToAdd.add(new PotionEffect(strengthType, 20 * 600 * hunterCount, 1, false, true, true));
                }
                if (regenType != null) {
                    effectsToAdd.add(new PotionEffect(regenType, 20 * 900 * hunterCount, 1, false, true, true));
                }
                break;

            case MEDIUM:
                startingSpeedSeconds = 30 * hunterCount;
                if (strengthType != null) {
                    effectsToAdd.add(new PotionEffect(strengthType, 20 * 300 * hunterCount, 1, false, true, true));
                }
                if (regenType != null) {
                    effectsToAdd.add(new PotionEffect(regenType, 20 * 300 * hunterCount, 1, false, true, true));
                }
                break;

            case HARD:
                startingSpeedSeconds = 20 * hunterCount;
                break;

            case IMPOSSIBLE:
                break;
        }

        // Стартовая Скорость V выдаётся через walkSpeed (0.4f = 2.0x скорости как у Speed V),
        // что полностью убирает увеличение FOV на клиенте, не затрагивая обычные зелья скорости.
        if (startingSpeedSeconds > 0) {
            startingSpeedRemainingTicks = startingSpeedSeconds * 20;
            try {
                runner.setWalkSpeed(STARTING_SPEED_V_WALK_SPEED);
            } catch (Throwable ignored) {
            }
            runner.sendMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.AQUA
                    + "Активирована стартовая Скорость V (без увеличения FOV) на "
                    + ChatColor.GREEN + formatCooldownTime(startingSpeedSeconds) + ChatColor.AQUA + "!");
        } else {
            try {
                runner.setWalkSpeed(DEFAULT_WALK_SPEED);
            } catch (Throwable ignored) {
            }
        }

        for (PotionEffect effect : effectsToAdd) {
            runner.addPotionEffect(effect);
            trackedRunnerEffects.add(effect.getType());
        }
    }

    @SuppressWarnings("deprecation")
    private PotionEffectType resolvePotionEffect(String... names) {
        for (String name : names) {
            try {
                PotionEffectType byKey = Registry.EFFECT.get(NamespacedKey.minecraft(name.toLowerCase(Locale.ROOT)));
                if (byKey != null) return byKey;
            } catch (Throwable ignored) {
            }
            try {
                PotionEffectType byKey = PotionEffectType.getByKey(NamespacedKey.minecraft(name.toLowerCase(Locale.ROOT)));
                if (byKey != null) return byKey;
            } catch (Throwable ignored) {
            }
            try {
                PotionEffectType byName = PotionEffectType.getByName(name);
                if (byName != null) return byName;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private void recordRunnerLocation(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        World w = loc.getWorld();
        double x = loc.getX();
        double y = loc.getY();
        double z = loc.getZ();

        // Обновляем существующие Location на месте без лишних аллокаций (v1.8.4)
        Location existingByWorld = lastRunnerLocationsByWorld.get(w.getUID());
        if (existingByWorld != null) {
            existingByWorld.setWorld(w);
            existingByWorld.setX(x);
            existingByWorld.setY(y);
            existingByWorld.setZ(z);
        } else {
            lastRunnerLocationsByWorld.put(w.getUID(), new Location(w, x, y, z));
        }

        World.Environment env = w.getEnvironment();
        Location existingByEnv = lastRunnerLocations.get(env);
        if (existingByEnv != null) {
            existingByEnv.setWorld(w);
            existingByEnv.setX(x);
            existingByEnv.setY(y);
            existingByEnv.setZ(z);
        } else {
            lastRunnerLocations.put(env, new Location(w, x, y, z));
        }
    }

    private void startCompassAndEffectTask() {
        gameLoopTask = new BukkitRunnable() {
            int compassCycle = 0;

            @Override
            public void run() {
                if (gamePaused || longTermStopped) {
                    return;
                }

                // Автовозврат игроков в границы безопасной зоны (каждые 0.5 сек на этапах подготовки / отсчёта / до первого удара)
                if (isPreGameBorderZoneState()
                        || (waitingBoxBuilt && (gameState == GameState.PREPARE || gameState == GameState.DIFFICULTY_SELECTED || gameState == GameState.PICKING_PLACE))) {
                    enforcePreGameZoneForOnlinePlayers();
                }

                if (gameState != GameState.IN_GAME && gameState != GameState.WAITING_READY && gameState != GameState.COUNTDOWN && gameState != GameState.PRE_HIT_WAIT) {
                    return;
                }

                Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
                if (runner != null && runner.isOnline() && !runner.isDead()) {
                    recordRunnerLocation(runner.getLocation());

                    if (gameState == GameState.IN_GAME && !trackedRunnerEffects.isEmpty()) {
                        Iterator<PotionEffectType> it = trackedRunnerEffects.iterator();
                        while (it.hasNext()) {
                            PotionEffectType type = it.next();
                            if (!runner.hasPotionEffect(type)) {
                                it.remove();
                                announceEffectExpired(type);
                            }
                        }
                    }
                }

                if (gameState == GameState.IN_GAME && startingSpeedRemainingTicks > 0) {
                    startingSpeedRemainingTicks = Math.max(0, startingSpeedRemainingTicks - 10);
                    if (startingSpeedRemainingTicks <= 0) {
                        if (runner != null && runner.isOnline()) {
                            try {
                                runner.setWalkSpeed(DEFAULT_WALK_SPEED);
                            } catch (Throwable ignored) {
                            }
                        }
                        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                                + "У спидранера закончился эффект: " + ChatColor.RED + "Скорость" + ChatColor.YELLOW + "!");
                    } else if (runner != null && runner.isOnline() && !runner.isDead()) {
                        try {
                            if (Math.abs(runner.getWalkSpeed() - STARTING_SPEED_V_WALK_SPEED) > 0.001f) {
                                runner.setWalkSpeed(STARTING_SPEED_V_WALK_SPEED);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }

                // Оптимизация v1.8.4: проверка isNearEndPortal полностью удалена; компасы обновляются раз в 20 тиков (1 сек) с порогом смещения и кэшем слота
                if (++compassCycle >= 2) {
                    compassCycle = 0;
                    updateAllHunterCompasses(runner, false);
                }
            }
        }.runTaskTimer(this, 10L, 10L);
    }

    private boolean isSameBlockLocation(Location a, Location b) {
        if (a == null || b == null || a.getWorld() == null || b.getWorld() == null) return false;
        return a.getWorld().getUID().equals(b.getWorld().getUID())
                && a.getBlockX() == b.getBlockX()
                && a.getBlockY() == b.getBlockY()
                && a.getBlockZ() == b.getBlockZ();
    }

    /**
     * Обновляет компас охотника за один вызов getItemMeta() без лишних клонирований ItemStack.
     * Возвращает: 0 — не компас охотника; 1 — компас уже указывает на эту точку; 2 — компас обновлён.
     */
    private int updateCompassItemInPlace(ItemStack item, Location blockTarget) {
        if (item == null || item.getType() != Material.COMPASS || !item.hasItemMeta()) return 0;
        ItemMeta rawMeta = item.getItemMeta();
        if (!(rawMeta instanceof CompassMeta)) return 0;
        if (!rawMeta.getPersistentDataContainer().has(compassKey, PersistentDataType.BYTE)) return 0;

        CompassMeta meta = (CompassMeta) rawMeta;
        if (meta.hasLodestone() && !meta.isLodestoneTracked() && isSameBlockLocation(meta.getLodestone(), blockTarget)) {
            return 1;
        }
        meta.setLodestone(blockTarget);
        meta.setLodestoneTracked(false);
        item.setItemMeta(meta);
        return 2;
    }

    private void updateAllHunterCompasses(Player runner) {
        updateAllHunterCompasses(runner, false);
    }

    private void updateAllHunterCompasses(Player runner, boolean force) {
        for (UUID hunterId : hunterUuids) {
            Player hunter = Bukkit.getPlayer(hunterId);
            if (hunter == null || !hunter.isOnline()) continue;

            try {
                Location targetLoc = resolveCompassTargetForHunter(hunter, runner);
                if (targetLoc == null || targetLoc.getWorld() == null) continue;

                World hunterWorld = hunter.getWorld();
                if (!targetLoc.getWorld().getUID().equals(hunterWorld.getUID())) continue;

                int tx = targetLoc.getBlockX();
                int ty = targetLoc.getBlockY();
                int tz = targetLoc.getBlockZ();
                String worldName = hunterWorld.getName();

                if (!force) {
                    BlockPos prevTarget = lastHunterCompassTarget.get(hunterId);
                    if (prevTarget != null && prevTarget.worldName.equals(worldName)) {
                        int dx = tx - prevTarget.x;
                        int dy = ty - prevTarget.y;
                        int dz = tz - prevTarget.z;
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        Location hunterLoc = hunter.getLocation();
                        int hdx = hunterLoc.getBlockX() - tx;
                        int hdz = hunterLoc.getBlockZ() - tz;
                        boolean farAway = (hdx * hdx + hdz * hdz) > COMPASS_CLOSE_CHASE_RADIUS_SQ;
                        if (farAway && (dx * dx + dz * dz) < COMPASS_FAR_MOVE_THRESHOLD_SQ && Math.abs(dy) < 4) {
                            continue;
                        }
                    }
                }

                lastHunterCompassTarget.put(hunterId, new BlockPos(worldName, tx, ty, tz));
                Location blockTarget = new Location(hunterWorld, tx, ty, tz);

                if (hunterWorld.getEnvironment() == World.Environment.NORMAL) {
                    hunter.setCompassTarget(blockTarget);
                }

                org.bukkit.inventory.PlayerInventory inv = hunter.getInventory();
                Integer cachedSlot = lastHunterCompassSlot.get(hunterId);
                boolean foundInCachedSlot = false;

                // Быстрый путь: проверяем закэшированный слот без обхода всех 41 слотов инвентаря
                if (cachedSlot != null) {
                    if (cachedSlot == -1) {
                        ItemStack offHand = inv.getItemInOffHand();
                        int res = updateCompassItemInPlace(offHand, blockTarget);
                        if (res > 0) {
                            if (res == 2) {
                                inv.setItemInOffHand(offHand);
                            }
                            foundInCachedSlot = true;
                        }
                    } else if (cachedSlot >= 0 && cachedSlot < inv.getSize()) {
                        ItemStack item = inv.getItem(cachedSlot);
                        int res = updateCompassItemInPlace(item, blockTarget);
                        if (res > 0) {
                            if (res == 2) {
                                inv.setItem(cachedSlot, item);
                            }
                            foundInCachedSlot = true;
                        }
                    }
                }

                if (!foundInCachedSlot) {
                    int foundSlot = Integer.MIN_VALUE;
                    int size = inv.getSize();
                    for (int slot = 0; slot < size; slot++) {
                        ItemStack item = inv.getItem(slot);
                        int res = updateCompassItemInPlace(item, blockTarget);
                        if (res > 0) {
                            if (res == 2) {
                                inv.setItem(slot, item);
                            }
                            if (foundSlot == Integer.MIN_VALUE) {
                                foundSlot = slot;
                            }
                        }
                    }
                    ItemStack offHand = inv.getItemInOffHand();
                    int offRes = updateCompassItemInPlace(offHand, blockTarget);
                    if (offRes > 0) {
                        if (offRes == 2) {
                            inv.setItemInOffHand(offHand);
                        }
                        if (foundSlot == Integer.MIN_VALUE) {
                            foundSlot = -1;
                        }
                    }
                    if (foundSlot != Integer.MIN_VALUE) {
                        lastHunterCompassSlot.put(hunterId, foundSlot);
                    } else {
                        lastHunterCompassSlot.remove(hunterId);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private Location resolveCompassTargetForHunter(Player hunter, Player runner) {
        World hunterWorld = hunter.getWorld();
        UUID hunterWorldUid = hunterWorld.getUID();

        // 1. Если спидранер онлайн, жив и в том же мире — показываем его текущую позицию
        if (runner != null && runner.isOnline() && !runner.isDead()
                && runner.getWorld().getUID().equals(hunterWorldUid)) {
            return runner.getLocation();
        }

        // 2. Если охотник в Обычном мире, а спидранер сейчас в Незере — показываем портал спидранера в Обычном мире
        if (hunterWorld.getEnvironment() == World.Environment.NORMAL
                && runner != null && runner.isOnline()
                && runner.getWorld().getEnvironment() == World.Environment.NETHER
                && runnerOverworldPortalCenter != null
                && runnerOverworldPortalCenter.getWorld() != null
                && runnerOverworldPortalCenter.getWorld().getUID().equals(hunterWorldUid)) {
            return runnerOverworldPortalCenter;
        }

        // 3. Последняя сохранённая позиция спидранера именно в этом мире (по UUID мира)
        Location lastInExactWorld = lastRunnerLocationsByWorld.get(hunterWorldUid);
        if (lastInExactWorld != null && lastInExactWorld.getWorld() != null
                && lastInExactWorld.getWorld().getUID().equals(hunterWorldUid)) {
            return lastInExactWorld;
        }

        // 4. Запасной вариант по типу измерения (если совпадает мир)
        Location lastInDimension = lastRunnerLocations.get(hunterWorld.getEnvironment());
        if (lastInDimension != null && lastInDimension.getWorld() != null
                && lastInDimension.getWorld().getUID().equals(hunterWorldUid)) {
            return lastInDimension;
        }

        // 5. Если спидранер уже был в портале этого измерения — показываем его портал
        if (hunterWorld.getEnvironment() == World.Environment.NORMAL
                && runnerOverworldPortalCenter != null
                && runnerOverworldPortalCenter.getWorld() != null
                && runnerOverworldPortalCenter.getWorld().getUID().equals(hunterWorldUid)) {
            return runnerOverworldPortalCenter;
        }
        if (hunterWorld.getEnvironment() == World.Environment.NETHER
                && runnerInitialNetherPortalCenter != null
                && runnerInitialNetherPortalCenter.getWorld() != null
                && runnerInitialNetherPortalCenter.getWorld().getUID().equals(hunterWorldUid)) {
            return runnerInitialNetherPortalCenter;
        }

        // 6. Если спидранер ещё ни разу не был в этом мире — точка старта или спавн мира
        if (chosenStartLocation != null && chosenStartLocation.getWorld() != null
                && chosenStartLocation.getWorld().getUID().equals(hunterWorldUid)) {
            return chosenStartLocation;
        }
        return hunterWorld.getSpawnLocation();
    }

    private void announceEffectExpired(PotionEffectType type) {
        String effectName = formatEffectName(type);
        Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                + "У спидранера закончился эффект: " + ChatColor.RED + effectName + ChatColor.YELLOW + "!");
    }

    @SuppressWarnings("deprecation")
    private String formatEffectName(PotionEffectType type) {
        String name = "";
        try {
            name = type.getKey().getKey().toUpperCase(Locale.ROOT);
        } catch (Throwable ignored) {
            try {
                name = type.getName().toUpperCase(Locale.ROOT);
            } catch (Throwable ignored2) {
            }
        }
        if (name.contains("SPEED")) return "Скорость";
        if (name.contains("DAMAGE") || name.contains("STRENGTH")) return "Сила";
        if (name.contains("REGENERATION")) return "Регенерация";
        return name.isEmpty() ? "Эффект" : name;
    }

    private void sendWrongPortalWarning(Player player) {
        long now = System.currentTimeMillis();
        if (now - lastWrongPortalWarningMillis > 1200L) {
            lastWrongPortalWarningMillis = now;
            player.sendMessage(ChatColor.RED + "Для возращения войдите в свой первоначальный портал");
            playSoundSafe(player, SOUND_ELECTRIC_PIANO, 1.0f, 1.0f);
        }
    }

    private void collectPortalBlocksAround(Location center, int radius, Set<BlockPos> destinationSet) {
        if (center == null || center.getWorld() == null) return;
        World world = center.getWorld();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();

        List<Block> portalBlocks = new ArrayList<>();
        for (int x = cx - radius; x <= cx + radius; x++) {
            for (int y = Math.max(world.getMinHeight(), cy - radius); y <= Math.min(world.getMaxHeight() - 1, cy + radius); y++) {
                for (int z = cz - radius; z <= cz + radius; z++) {
                    Block b = world.getBlockAt(x, y, z);
                    if (b.getType() == Material.NETHER_PORTAL) {
                        portalBlocks.add(b);
                        destinationSet.add(BlockPos.of(b));
                    }
                }
            }
        }

        for (Block pb : portalBlocks) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        Block neighbor = pb.getRelative(dx, dy, dz);
                        if (neighbor.getType() == Material.OBSIDIAN || neighbor.getType() == Material.NETHER_PORTAL) {
                            destinationSet.add(BlockPos.of(neighbor));
                        }
                    }
                }
            }
        }
    }

    private boolean isLocationInInitialNetherPortal(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;
        if (runnerInitialNetherPortalBlocks.isEmpty() && runnerInitialNetherPortalCenter == null) {
            return true;
        }
        String worldName = loc.getWorld().getName();
        int bx = loc.getBlockX();
        int by = loc.getBlockY();
        int bz = loc.getBlockZ();
        // Прямая проверка по координатам без 125 вызовов getRelative() и аллокаций BlockPos (v1.8.4)
        for (BlockPos bp : runnerInitialNetherPortalBlocks) {
            if (Math.abs(bp.x - bx) <= 2
                    && Math.abs(bp.y - by) <= 2
                    && Math.abs(bp.z - bz) <= 2
                    && bp.worldName.equals(worldName)) {
                return true;
            }
        }
        if (runnerInitialNetherPortalCenter != null
                && runnerInitialNetherPortalCenter.getWorld() != null
                && runnerInitialNetherPortalCenter.getWorld().equals(loc.getWorld())) {
            return runnerInitialNetherPortalCenter.distanceSquared(loc) <= 25.0;
        }
        return false;
    }

    private boolean isLocationTouchingNetherPortal(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;
        World world = loc.getWorld();
        // Без 27 Location.clone(): проверяем только уникальные блоки хитбокса игрока напрямую (2–8 проверок)
        int minBx = (int) Math.floor(loc.getX() - 0.35);
        int maxBx = (int) Math.floor(loc.getX() + 0.35);
        int minBz = (int) Math.floor(loc.getZ() - 0.35);
        int maxBz = (int) Math.floor(loc.getZ() + 0.35);
        int minBy = Math.max(world.getMinHeight(), loc.getBlockY());
        int maxBy = Math.min(world.getMaxHeight() - 1, loc.getBlockY() + 1);
        for (int bx = minBx; bx <= maxBx; bx++) {
            for (int bz = minBz; bz <= maxBz; bz++) {
                for (int by = minBy; by <= maxBy; by++) {
                    if (world.getBlockAt(bx, by, bz).getType() == Material.NETHER_PORTAL) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isSpeedrunnerPortalBlockOrFrame(Block block) {
        if (block == null) return false;
        BlockPos pos = BlockPos.of(block);
        if (runnerOverworldPortalBlocks.contains(pos) || runnerInitialNetherPortalBlocks.contains(pos)) {
            return true;
        }
        if (block.getType() == Material.OBSIDIAN || block.getType() == Material.NETHER_PORTAL) {
            BlockFace[] faces = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN};
            for (BlockFace face : faces) {
                BlockPos adj = BlockPos.of(block.getRelative(face));
                if (runnerOverworldPortalBlocks.contains(adj) || runnerInitialNetherPortalBlocks.contains(adj)) {
                    return true;
                }
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPortalCreate(PortalCreateEvent event) {
        if (gameState != GameState.IN_GAME) return;
        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;
        Player player = (Player) entity;
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) return;

        World world = event.getWorld();
        Set<BlockPos> targetSet = (world.getEnvironment() == World.Environment.NORMAL)
                ? runnerOverworldPortalBlocks
                : (world.getEnvironment() == World.Environment.NETHER && runnerInitialNetherPortalBlocks.isEmpty()
                ? runnerInitialNetherPortalBlocks
                : null);

        if (targetSet != null) {
            for (BlockState state : event.getBlocks()) {
                Block b = state.getBlock();
                targetSet.add(BlockPos.of(b));
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            Block neighbor = b.getRelative(dx, dy, dz);
                            if (neighbor.getType() == Material.OBSIDIAN || neighbor.getType() == Material.NETHER_PORTAL) {
                                targetSet.add(BlockPos.of(neighbor));
                            }
                        }
                    }
                }
            }
            if (world.getEnvironment() == World.Environment.NORMAL) {
                runnerOverworldPortalCenter = computeCenterFromBlockSet(runnerOverworldPortalBlocks);
            } else if (world.getEnvironment() == World.Environment.NETHER && runnerInitialNetherPortalCenter == null) {
                runnerInitialNetherPortalCenter = computeCenterFromBlockSet(runnerInitialNetherPortalBlocks);
            }
        }
    }

    // =========================================================================
    // СОБЫТИЯ ИГРЫ, СХВАТКИ, ПОРТАЛОВ, ПОВТОРА И ЗАМОРОЗКИ (LISTENERS)
    // =========================================================================

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerArmSwing(PlayerAnimationEvent event) {
        if (gameState == GameState.IN_GAME && !gamePaused && !longTermStopped) {
            swungHandThisTick.add(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldLoad(WorldLoadEvent event) {
        disableWorldBorderRedWarning(event.getWorld());
        if (gameState == GameState.IN_GAME) {
            setLocatorBarInWorld(event.getWorld(), false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        // Оптимизация v1.8.4: игнорируем чистый поворот камеры (yaw/pitch) без смены координат
        boolean movedPos = from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ();
        if (!movedPos) {
            if (gamePaused || longTermStopped) {
                Player player = event.getPlayer();
                player.setFallDistance(0.0f);
                if (!player.getAllowFlight()) {
                    freezePlayerInPlaceSafely(player);
                }
            }
            return;
        }

        Player player = event.getPlayer();

        if (gamePaused || longTermStopped) {
            player.setFallDistance(0.0f);
            if (!player.getAllowFlight()) {
                freezePlayerInPlaceSafely(player);
            }
            event.setTo(from);
            return;
        }

        if (gameState == GameState.PICKING_PLACE
                && speedrunnerUuid != null
                && speedrunnerUuid.equals(player.getUniqueId())
                && selectedDifficulty != null) {
            double halfLimit = selectedDifficulty.getPickPlaceBorderSize() / 2.0 - 0.5;
            if (Math.abs(to.getX()) > halfLimit || Math.abs(to.getZ()) > halfLimit) {
                double clampedX = Math.max(-halfLimit, Math.min(halfLimit, to.getX()));
                double clampedZ = Math.max(-halfLimit, Math.min(halfLimit, to.getZ()));
                Location clamped = new Location(to.getWorld(), clampedX, to.getY(), clampedZ, to.getYaw(), to.getPitch());
                event.setTo(clamped);
                lastPickPlaceRunnerLocation = clamped.clone();

                long now = System.currentTimeMillis();
                if (now - lastBorderWarningMillis > 1500L) {
                    lastBorderWarningMillis = now;
                    player.sendMessage(ChatColor.RED + "Вы не можете вылетать за пределы зоны выбора места для спавна!");
                }
                return;
            }
            lastPickPlaceRunnerLocation = to.clone();
            return;
        }

        // Автовозврат в границы безопасной зоны (WAITING_READY / COUNTDOWN / PRE_HIT_WAIT и коробка ожидания)
        if (isPreGameBorderZoneState()
                || (waitingBoxBuilt && (gameState == GameState.PREPARE || gameState == GameState.DIFFICULTY_SELECTED || gameState == GameState.PICKING_PLACE))) {
            if (returnPlayerInsidePreGameZoneIfOutside(player, to, event)) {
                return;
            }
        }

        if (gameState != GameState.IN_GAME) return;

        if (speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId())) {
            World world = to.getWorld();
            if (world != null) {
                if (world.getEnvironment() == World.Environment.NETHER
                        && !runnerInitialNetherPortalBlocks.isEmpty()
                        && isLocationTouchingNetherPortal(to)
                        && !isLocationInInitialNetherPortal(to)) {
                    event.setTo(from);
                    Vector pushBack = from.toVector().subtract(to.toVector());
                    if (pushBack.lengthSquared() > 0.0001) {
                        pushBack.normalize().multiply(0.35);
                        player.setVelocity(pushBack);
                    }
                    sendWrongPortalWarning(player);
                    return;
                }

                // Обновляем последнюю позицию только при смене блока, без лишней работы на каждом микрошаге
                if (from.getBlockX() != to.getBlockX()
                        || from.getBlockY() != to.getBlockY()
                        || from.getBlockZ() != to.getBlockZ()) {
                    recordRunnerLocation(to);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();
        Location from = event.getFrom();
        World fromWorld = from.getWorld();
        if (fromWorld == null) return;

        boolean isSpeedrunner = speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId());

        // Единственное ограничение на порталы: спидранер обязан вернуться из Незера в тот же портал, через который заходил
        if (isSpeedrunner
                && gameState == GameState.IN_GAME
                && event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL
                && fromWorld.getEnvironment() == World.Environment.NETHER) {
            if (!runnerInitialNetherPortalBlocks.isEmpty() && !isLocationInInitialNetherPortal(from)) {
                event.setCancelled(true);
                sendWrongPortalWarning(player);
                return;
            }
        }

        // Не трогаем ванильную привязку порталов! Подставляем мир только если активен кастомный Overworld (/sp restart)
        // или ванильный event.getTo() не смог определить целевой мир.
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
            if (fromWorld.getEnvironment() == World.Environment.NORMAL) {
                World nether = getNetherWorld();
                if (nether != null && (event.getTo() == null || event.getTo().getWorld() == null)) {
                    double targetY = Math.max(32.0, Math.min(118.0, from.getY()));
                    Location target = new Location(nether, from.getX() / 8.0, targetY, from.getZ() / 8.0, from.getYaw(), from.getPitch());
                    event.setTo(target);
                    event.setCanCreatePortal(true);
                    event.setSearchRadius(128);
                    event.setCreationRadius(16);
                }
            } else if (fromWorld.getEnvironment() == World.Environment.NETHER) {
                World overworld = getMainOverworld();
                if (overworld != null && (event.getTo() == null || event.getTo().getWorld() == null || !overworld.equals(event.getTo().getWorld()))) {
                    double clampedY = Math.max(overworld.getMinHeight() + 8.0, Math.min(overworld.getMaxHeight() - 16.0, from.getY()));
                    Location target = new Location(overworld, from.getX() * 8.0, clampedY, from.getZ() * 8.0, from.getYaw(), from.getPitch());
                    event.setTo(target);
                    event.setCanCreatePortal(true);
                    event.setSearchRadius(128);
                    event.setCreationRadius(16);
                }
            }
        } else if (event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL) {
            if (fromWorld.getEnvironment() == World.Environment.NORMAL) {
                World endWorld = getEndWorld();
                if (endWorld != null && (event.getTo() == null || event.getTo().getWorld() == null)) {
                    event.setTo(endWorld.getSpawnLocation());
                }
            } else if (fromWorld.getEnvironment() == World.Environment.THE_END) {
                World overworld = getMainOverworld();
                if (overworld != null && (event.getTo() == null || event.getTo().getWorld() == null || !overworld.equals(event.getTo().getWorld()))) {
                    Location target = (chosenStartLocation != null && overworld.equals(chosenStartLocation.getWorld()))
                            ? chosenStartLocation.clone()
                            : overworld.getSpawnLocation();
                    event.setTo(target);
                }
            }
        }

        if (!isSpeedrunner) return;

        // Сохраняем точку входа спидранера в портал для компасов охотников и команды /portal
        recordRunnerLocation(from);

        if (gameState == GameState.IN_GAME) {
            if (event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL
                    && fromWorld.getEnvironment() == World.Environment.NORMAL) {
                speedrunnerEnteredEnd = true;
                updateSidebarScoreboard();
            }

            if (fromWorld.getEnvironment() == World.Environment.NORMAL
                    && event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
                speedrunnerEnteredNether = true;
                updateSidebarScoreboard();
                runnerOverworldPortalBlocks.clear();
                collectPortalBlocksAround(from, 5, runnerOverworldPortalBlocks);
                runnerOverworldPortalCenter = from.clone();

                // Сбрасываем предыдущий портал в Незере, чтобы при входе зафиксировался именно тот портал, в который вошёл спидранер
                runnerInitialNetherPortalBlocks.clear();
                runnerInitialNetherPortalCenter = null;
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World currentWorld = player.getWorld();
        World fromWorld = event.getFrom();
        ensureWorldBorderRedWarningDisabled(currentWorld);

        if (gameState == GameState.IN_GAME) {
            setLocatorBarInWorld(currentWorld, false);

            // Проверка входа в Незер и Энд (v1.8.1 / v1.8.8)
            if (currentWorld.getEnvironment() == World.Environment.NETHER) {
                if (speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId()) && !speedrunnerEnteredNether) {
                    speedrunnerEnteredNether = true;
                    updateSidebarScoreboard();
                }
            } else if (currentWorld.getEnvironment() == World.Environment.THE_END) {
                if (speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId())) {
                    speedrunnerEnteredEnd = true;
                    updateSidebarScoreboard();
                } else if (hunterUuids.contains(player.getUniqueId()) && !speedrunnerEnteredEnd) {
                    punishHunterForEarlyEndEntry(player);
                    return;
                }
            }
        }

        if (speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId())) {
            Location current = player.getLocation();
            if (current.getWorld() != null) {
                recordRunnerLocation(current);

                if (gameState == GameState.IN_GAME
                        && fromWorld.getEnvironment() == World.Environment.NORMAL
                        && currentWorld.getEnvironment() == World.Environment.NETHER) {
                    runnerInitialNetherPortalBlocks.clear();
                    runnerInitialNetherPortalCenter = current.clone();
                    collectPortalBlocksAround(runnerInitialNetherPortalCenter, 6, runnerInitialNetherPortalBlocks);

                    final Location arrivalPortalCenter = runnerInitialNetherPortalCenter.clone();
                    Bukkit.getScheduler().runTaskLater(this, () -> {
                        if (gameState == GameState.IN_GAME && arrivalPortalCenter.getWorld() != null) {
                            collectPortalBlocksAround(arrivalPortalCenter, 6, runnerInitialNetherPortalBlocks);
                        }
                    }, 2L);
                }
            }
        }

        // Немедленно обновляем компасы охотников при смене измерения спидранером или охотником
        if (gameState == GameState.IN_GAME) {
            lastHunterCompassTarget.remove(player.getUniqueId());
            Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
            updateAllHunterCompasses(runner, true);
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (gameState == GameState.IN_GAME) {
                    Player r = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
                    updateAllHunterCompasses(r, true);
                }
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        // Запрещаем ломать блоки до начала активной игры (в том числе после телепорта на место старта)
        if (gamePaused
                || longTermStopped
                || gameState == GameState.REPLAYING_DEATH
                || isPreparationStage()
                || gameState == GameState.COUNTDOWN
                || gameState == GameState.PRE_HIT_WAIT) {
            event.setCancelled(true);
            return;
        }

        if (gameState == GameState.IN_GAME) {
            Block block = event.getBlock();
            recordBlockChange(block, block.getBlockData().clone(), Material.AIR.createBlockData());

            Player breaker = event.getPlayer();
            if (hunterUuids.contains(breaker.getUniqueId())) {
                if (isSpeedrunnerPortalBlockOrFrame(block)) {
                    triggerSpeedrunnerWinByPortalBreak(breaker.getName());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockCanBuild(BlockCanBuildEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;
        if (isManhuntUiItem(player.getInventory().getItemInMainHand())
                || isManhuntUiItem(player.getInventory().getItemInOffHand())) {
            event.setBuildable(false);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isManhuntUiItem(event.getItemInHand())) {
            event.setBuild(false);
            event.setCancelled(true);
            return;
        }
        if (event.isCancelled()) {
            return;
        }
        if (gamePaused
                || longTermStopped
                || gameState == GameState.REPLAYING_DEATH
                || isPreparationStage()
                || gameState == GameState.COUNTDOWN
                || gameState == GameState.PRE_HIT_WAIT) {
            event.setBuild(false);
            event.setCancelled(true);
            return;
        }
        if (gameState == GameState.IN_GAME) {
            Block block = event.getBlockPlaced();
            recordBlockChange(block, event.getBlockReplacedState().getBlockData().clone(), block.getBlockData().clone());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (gameState == GameState.IN_GAME && !gamePaused && !longTermStopped) {
            for (Block b : event.blockList()) {
                recordBlockChange(b, b.getBlockData().clone(), Material.AIR.createBlockData());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (gameState == GameState.IN_GAME && !gamePaused && !longTermStopped) {
            for (Block b : event.blockList()) {
                recordBlockChange(b, b.getBlockData().clone(), Material.AIR.createBlockData());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        if (gamePaused
                || longTermStopped
                || gameState == GameState.REPLAYING_DEATH
                || isPreparationStage()
                || gameState == GameState.COUNTDOWN
                || gameState == GameState.PRE_HIT_WAIT) {
            event.setCancelled(true);
            return;
        }

        if (gameState == GameState.IN_GAME) {
            Block targetBlock = event.getBlock();
            Material liquid = event.getBucket() == Material.LAVA_BUCKET ? Material.LAVA : Material.WATER;
            recordBlockChange(targetBlock, targetBlock.getBlockData().clone(), liquid.createBlockData());

            Player player = event.getPlayer();
            if (hunterUuids.contains(player.getUniqueId())) {
                Block clickedBlock = event.getBlockClicked();
                if (isSpeedrunnerPortalBlockOrFrame(targetBlock) || isSpeedrunnerPortalBlockOrFrame(clickedBlock)) {
                    triggerSpeedrunnerWinByPortalBreak(player.getName());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (gamePaused || longTermStopped || gameState == GameState.REPLAYING_DEATH) {
            event.setCancelled(true);
            return;
        }

        if (gameState == GameState.PRE_HIT_WAIT) {
            Player attacker = resolveAttackerPlayer(event.getDamager());
            if (attacker != null && speedrunnerUuid != null && speedrunnerUuid.equals(attacker.getUniqueId())) {
                beginActiveGame();
                return;
            }
            event.setCancelled(true);
            return;
        }

        if (isPreparationStage() || gameState == GameState.COUNTDOWN) {
            if (event.getEntity() instanceof Player) {
                Player attacker = resolveAttackerPlayer(event.getDamager());
                if (attacker != null) {
                    event.setCancelled(true);
                    return;
                }
            }
        }

        if (gameState == GameState.IN_GAME) {
            Entity victimEntity = event.getEntity();
            Entity damagerEntity = event.getDamager();
            boolean victimIsRunner = speedrunnerUuid != null && speedrunnerUuid.equals(victimEntity.getUniqueId());
            Player attacker = resolveAttackerPlayer(damagerEntity);
            boolean attackerIsRunner = attacker != null && speedrunnerUuid != null && speedrunnerUuid.equals(attacker.getUniqueId());

            // Отслеживаем немирных мобов и снаряды, которые взаимодействовали со спидранером, для лёгкого реплея (v1.8.3)
            if (victimIsRunner) {
                markEntityInteractedWithRunner(damagerEntity);
                if (damagerEntity instanceof Projectile) {
                    ProjectileSource src = ((Projectile) damagerEntity).getShooter();
                    if (src instanceof Entity) {
                        markEntityInteractedWithRunner((Entity) src);
                    }
                }
            } else if (attackerIsRunner) {
                markEntityInteractedWithRunner(victimEntity);
                if (damagerEntity instanceof Projectile) {
                    markEntityInteractedWithRunner(damagerEntity);
                }
            }

            if (victimEntity instanceof Player && attacker != null && !attacker.getUniqueId().equals(victimEntity.getUniqueId())) {
                boolean attackerIsHunter = hunterUuids.contains(attacker.getUniqueId());
                boolean victimIsHunter = hunterUuids.contains(victimEntity.getUniqueId());

                if ((attackerIsRunner && victimIsHunter) || (attackerIsHunter && victimIsRunner)) {
                    combatCooldownEndMillis = System.currentTimeMillis() + COMBAT_PAUSE_LOCK_MILLIS;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityTargetLivingEntity(EntityTargetLivingEntityEvent event) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped) return;
        if (speedrunnerUuid == null || event.getTarget() == null) return;
        if (speedrunnerUuid.equals(event.getTarget().getUniqueId())) {
            markEntityInteractedWithRunner(event.getEntity());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped) return;
        if (speedrunnerUuid != null && speedrunnerUuid.equals(event.getPlayer().getUniqueId())) {
            markEntityInteractedWithRunner(event.getRightClicked());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped || speedrunnerUuid == null) return;
        Projectile projectile = event.getEntity();
        Player runner = Bukkit.getPlayer(speedrunnerUuid);
        if (runner == null || !runner.isOnline() || !runner.getWorld().equals(projectile.getWorld())) return;
        if (projectile.getLocation().distanceSquared(runner.getLocation()) > REPLAY_CAPTURE_RADIUS * REPLAY_CAPTURE_RADIUS) {
            return;
        }
        ProjectileSource source = projectile.getShooter();
        if (source instanceof Player) {
            UUID shooterId = ((Player) source).getUniqueId();
            if (speedrunnerUuid.equals(shooterId) || hunterUuids.contains(shooterId)) {
                markEntityInteractedWithRunner(projectile);
            }
        } else if (source instanceof Entity) {
            Entity shooterEnt = (Entity) source;
            if (runnerInteractedEntities.containsKey(shooterEnt.getUniqueId())) {
                markEntityInteractedWithRunner(projectile);
            } else if (shooterEnt instanceof Mob) {
                LivingEntity target = ((Mob) shooterEnt).getTarget();
                if (target != null && speedrunnerUuid.equals(target.getUniqueId())) {
                    markEntityInteractedWithRunner(shooterEnt);
                    markEntityInteractedWithRunner(projectile);
                }
            }
        }
    }

    private Player resolveAttackerPlayer(Entity damager) {
        if (damager instanceof Player) {
            return (Player) damager;
        }
        if (damager instanceof Projectile) {
            ProjectileSource source = ((Projectile) damager).getShooter();
            if (source instanceof Player) {
                return (Player) source;
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (gamePaused || longTermStopped || gameState == GameState.REPLAYING_DEATH) {
            event.setCancelled(true);
            return;
        }
        if (gameState == GameState.PRE_HIT_WAIT && !(event instanceof EntityDamageByEntityEvent)) {
            event.setCancelled(true);
            return;
        }
        if (gameState == GameState.IN_GAME && event.getEntity() instanceof Player) {
            hurtThisTick.add(event.getEntity().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (gamePaused || longTermStopped || gameState == GameState.REPLAYING_DEATH) {
            event.setCancelled(true);
            return;
        }

        Action action = event.getAction();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            ItemStack item = event.getItem();
            String uiTag = getUiItemTag(item);
            if (uiTag != null) {
                // Полностью блокируем установку блока и взаимодействие с блоком (в том числе в Creative/Survival)
                event.setUseInteractedBlock(Event.Result.DENY);
                event.setUseItemInHand(Event.Result.DENY);
                event.setCancelled(true);

                Player player = event.getPlayer();
                if (event.getHand() == EquipmentSlot.HAND) {
                    handleUiItemRightClick(player, uiTag);
                }
                if (action == Action.RIGHT_CLICK_BLOCK) {
                    Bukkit.getScheduler().runTask(this, player::updateInventory);
                }
                return;
            }

            // Не даём охотнику случайно привязать Компас Охотника к блоку Магнетита
            if (action == Action.RIGHT_CLICK_BLOCK
                    && event.getClickedBlock() != null
                    && event.getClickedBlock().getType() == Material.LODESTONE
                    && isHunterCompass(item)) {
                event.setUseInteractedBlock(Event.Result.DENY);
                event.setUseItemInHand(Event.Result.DENY);
                event.setCancelled(true);
                return;
            }
        }

        if (gameState == GameState.IN_GAME && (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK)) {
            swungHandThisTick.add(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (isManhuntUiItem(event.getCurrentItem()) || isManhuntUiItem(event.getCursor())) {
            event.setCancelled(true);
            return;
        }
        if (gameState == GameState.IN_GAME && event.getWhoClicked() instanceof Player) {
            UUID pid = event.getWhoClicked().getUniqueId();
            replayEquipmentDirty.add(pid);
            if (hunterUuids.contains(pid)) {
                lastHunterCompassSlot.remove(pid);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        if (gameState == GameState.IN_GAME) {
            replayEquipmentDirty.add(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (isManhuntUiItem(event.getMainHandItem()) || isManhuntUiItem(event.getOffHandItem())) {
            event.setCancelled(true);
            return;
        }
        if (gameState == GameState.IN_GAME) {
            UUID pid = event.getPlayer().getUniqueId();
            replayEquipmentDirty.add(pid);
            if (hunterUuids.contains(pid)) {
                lastHunterCompassSlot.remove(pid);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (gamePaused || longTermStopped || isPreparationStage() || gameState == GameState.COUNTDOWN || gameState == GameState.PRE_HIT_WAIT) {
            event.setCancelled(true);
            if (event.getEntity() instanceof Player) {
                ((Player) event.getEntity()).setFoodLevel(20);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerKick(PlayerKickEvent event) {
        if (gamePaused || longTermStopped) {
            String reason = event.getReason() != null ? event.getReason().toLowerCase(Locale.ROOT) : "";
            if (reason.contains("flying") || reason.contains("flight")
                    || reason.contains("полет") || reason.contains("полёт")) {
                event.setCancelled(true);
                freezePlayerInPlaceSafely(event.getPlayer());
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        ensureWorldBorderRedWarningDisabled(p.getWorld());

        if (speedrunnerUuid != null && speedrunnerUuid.equals(p.getUniqueId())) {
            cachedRunnerName = p.getName();
            assignPlayerToTeam(p, TEAM_SPEEDRUNNER, ChatColor.RED);
            if (selectedDifficulty != null && (gameState == GameState.IN_GAME || gameState == GameState.WAITING_READY)) {
                setPlayerMaxHealth(p, getSpeedrunnerEffectiveMaxHealth(selectedDifficulty));
            }
        } else if (hunterUuids.contains(p.getUniqueId())) {
            assignPlayerToTeam(p, TEAM_HUNTERS, ChatColor.BLUE);
            if (gameState == GameState.IN_GAME) {
                giveHunterCompass(p);
            }
        }

        if (scoreboardActive && Bukkit.getScoreboardManager() != null) {
            Scoreboard mainBoard = Bukkit.getScoreboardManager().getMainScoreboard();
            if (p.getScoreboard() != mainBoard) {
                p.setScoreboard(mainBoard);
            }
        }
        if (pauseBossBar != null) {
            pauseBossBar.addPlayer(p);
        }
        if (stopBossBar != null) {
            stopBossBar.addPlayer(p);
        }
        if (speedrunnerLockBossBar != null) {
            speedrunnerLockBossBar.addPlayer(p);
        }
        if (pickPlaceBossBar != null) {
            pickPlaceBossBar.addPlayer(p);
        }

        if (gameState == GameState.REPLAYING_DEATH) {
            restorePlayerMovement(p);
            p.setGameMode(GameMode.SPECTATOR);
            if (lastReplaySpectatorLoc != null) {
                p.teleport(lastReplaySpectatorLoc);
            }
            return;
        }

        if (gameState == GameState.IN_GAME) {
            restoreDisconnectedPlayerSnapshotIfReset(p);
        }

        if (longTermStopped) {
            Location savedLoc = frozenLocationsDuringStop.get(p.getUniqueId());
            if (savedLoc != null) {
                p.teleport(savedLoc);
            }
            freezePlayerInPlaceSafely(p);
            return;
        }

        if (!gamePaused) {
            restorePlayerMovement(p);
        } else {
            freezePlayerInPlaceSafely(p);
        }

        if (gameState == GameState.IN_GAME) {
            replayEquipmentDirty.add(p.getUniqueId());
            removeAllUiItems(p);
            if (p.getGameMode() == GameMode.ADVENTURE) {
                p.setGameMode(GameMode.SURVIVAL);
            }
            if (hunterUuids.contains(p.getUniqueId())) {
                lastHunterCompassSlot.remove(p.getUniqueId());
                lastHunterCompassTarget.remove(p.getUniqueId());
                Bukkit.getScheduler().runTaskLater(this, () -> {
                    if (gameState == GameState.IN_GAME && p.isOnline()) {
                        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
                        updateAllHunterCompasses(runner, true);
                    }
                }, 1L);
            }
            return;
        }

        if (isPreparationStage() && chosenStartLocation != null) {
            p.teleport(chosenStartLocation);
            setPlayerRespawnPoint(p, chosenStartLocation);
            if (!(gameState == GameState.PICKING_PLACE && speedrunnerUuid != null && speedrunnerUuid.equals(p.getUniqueId()))) {
                p.setGameMode(GameMode.ADVENTURE);
            }
            PotionEffectType sat = resolvePotionEffect("saturation", "SATURATION");
            if (sat != null) {
                p.addPotionEffect(new PotionEffect(sat, 20 * 60 * 60 * 24, 255, false, false, false));
            }
            if (isRoleSelectionStage()) {
                if (speedrunnerUuid != null && speedrunnerUuid.equals(p.getUniqueId())) {
                    if (gameState == GameState.PREPARE) {
                        giveDifficultySelectionHotbar(p);
                    } else if (gameState == GameState.DIFFICULTY_SELECTED) {
                        givePickPlaceStarHotbar(p);
                    } else {
                        removeAllUiItems(p);
                    }
                } else {
                    giveRoleSelectionHotbar(p);
                }
            } else if (gameState == GameState.WAITING_READY) {
                giveReadyUnreadyHotbar(p);
            }
        } else if (gameState == GameState.COUNTDOWN) {
            p.setGameMode(GameMode.ADVENTURE);
            giveReadyUnreadyHotbar(p);
        } else if (gameState == GameState.PRE_HIT_WAIT) {
            p.setGameMode(GameMode.ADVENTURE);
            removeAllUiItems(p);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPotionEffectChange(EntityPotionEffectEvent event) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) return;

        EntityPotionEffectEvent.Action action = event.getAction();
        if (action == EntityPotionEffectEvent.Action.REMOVED || action == EntityPotionEffectEvent.Action.CLEARED) {
            PotionEffect oldEffect = event.getOldEffect();
            if (oldEffect != null && trackedRunnerEffects.remove(oldEffect.getType())) {
                announceEffectExpired(oldEffect.getType());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if (gameState != GameState.IN_GAME || gamePaused || longTermStopped || startingSpeedRemainingTicks <= 0) {
            return;
        }
        ItemStack consumed = event.getItem();
        if (consumed == null || consumed.getType() != Material.MILK_BUCKET) return;

        Player player = event.getPlayer();
        if (speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId())) {
            startingSpeedRemainingTicks = 0;
            try {
                player.setWalkSpeed(DEFAULT_WALK_SPEED);
            } catch (Throwable ignored) {
            }
            Bukkit.broadcastMessage(ChatColor.GOLD + "[Manhunt] " + ChatColor.YELLOW
                    + "У спидранера закончился эффект: " + ChatColor.RED + "Скорость" + ChatColor.YELLOW + "!");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player deceased = event.getEntity();

        if (wipeDropsOnNextDeath.remove(deceased.getUniqueId())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
            event.setKeepInventory(false);
            return;
        }

        event.getDrops().removeIf(this::isManhuntUiItem);
        if (hunterUuids.contains(deceased.getUniqueId())) {
            event.getDrops().removeIf(this::isHunterCompass);
        }

        if (gameState == GameState.IN_GAME && speedrunnerUuid != null && speedrunnerUuid.equals(deceased.getUniqueId())) {
            speedrunnerDiedThisGame = true;
            gameEndVotes.clear();
            startingSpeedRemainingTicks = 0;
            try {
                deceased.setWalkSpeed(DEFAULT_WALK_SPEED);
            } catch (Throwable ignored) {
            }
            Location deathLoc = deceased.getLocation().clone();
            lastReplaySpectatorLoc = deathLoc.clone().add(0.0, 2.5, 0.0);
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (deceased.isOnline() && deceased.isDead()) {
                    try {
                        deceased.spigot().respawn();
                    } catch (Throwable ignored) {
                    }
                }
            }, 1L);
            Bukkit.getScheduler().runTaskLater(this, () -> startDeathReplayAndThenHuntersWin(deathLoc), 3L);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if ((gameState == GameState.REPLAYING_DEATH || gameState == GameState.ENDED) && lastReplaySpectatorLoc != null) {
            event.setRespawnLocation(lastReplaySpectatorLoc);
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (player.isOnline() && (gameState == GameState.REPLAYING_DEATH || gameState == GameState.ENDED)) {
                    restorePlayerMovement(player);
                    player.setGameMode(GameMode.SPECTATOR);
                    if (lastReplaySpectatorLoc != null) {
                        player.teleport(lastReplaySpectatorLoc);
                    }
                }
            }, 1L);
            return;
        }

        if (speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId())
                && lastReplaySpectatorLoc != null && gameState == GameState.IN_GAME) {
            event.setRespawnLocation(lastReplaySpectatorLoc);
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (player.isOnline() && lastReplaySpectatorLoc != null) {
                    restorePlayerMovement(player);
                    player.setGameMode(GameMode.SPECTATOR);
                    player.teleport(lastReplaySpectatorLoc);
                }
            }, 1L);
            return;
        }

        if (isPreparationStage() && chosenStartLocation != null) {
            event.setRespawnLocation(chosenStartLocation);
        } else if (!event.isBedSpawn() && !event.isAnchorSpawn() && chosenStartLocation != null) {
            event.setRespawnLocation(chosenStartLocation);
        }

        if (hunterUuids.contains(player.getUniqueId()) && gameState == GameState.IN_GAME) {
            lastHunterCompassSlot.remove(player.getUniqueId());
            lastHunterCompassTarget.remove(player.getUniqueId());
            replayEquipmentDirty.add(player.getUniqueId());
            Bukkit.getScheduler().runTaskLater(this, () -> {
                giveHunterCompass(player);
                Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
                updateAllHunterCompasses(runner, true);
            }, 1L);
        } else if (gameState == GameState.IN_GAME) {
            replayEquipmentDirty.add(player.getUniqueId());
        }
        if (isPreparationStage() || gameState == GameState.COUNTDOWN || gameState == GameState.PRE_HIT_WAIT) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!(gameState == GameState.PICKING_PLACE && speedrunnerUuid != null && speedrunnerUuid.equals(player.getUniqueId()))) {
                    player.setGameMode(GameMode.ADVENTURE);
                }
                PotionEffectType sat = resolvePotionEffect("saturation", "SATURATION");
                if (sat != null) {
                    player.addPotionEffect(new PotionEffect(sat, 20 * 60 * 60 * 24, 255, false, false, false));
                }
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemDrop(PlayerDropItemEvent event) {
        if (gamePaused || longTermStopped) {
            event.setCancelled(true);
            return;
        }
        ItemStack dropped = event.getItemDrop().getItemStack();
        if (isManhuntUiItem(dropped)) {
            event.setCancelled(true);
            return;
        }
        if (hunterUuids.contains(event.getPlayer().getUniqueId()) && isHunterCompass(dropped)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "Вы не можете выбросить компас охотника!");
            return;
        }
        if (gameState == GameState.IN_GAME) {
            replayEquipmentDirty.add(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (gameState != GameState.IN_GAME) return;
        Player player = event.getPlayer();
        if (speedrunnerUuid == null || !speedrunnerUuid.equals(player.getUniqueId())) return;

        String key = event.getAdvancement().getKey().toString();
        if (key.equals("minecraft:end/kill_dragon") || key.endsWith(":end/kill_dragon")) {
            triggerSpeedrunnerWin();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDragonDeath(EntityDeathEvent event) {
        if (gameState != GameState.IN_GAME) return;
        if (event.getEntity() instanceof EnderDragon) {
            Player killer = event.getEntity().getKiller();
            if (killer != null && speedrunnerUuid != null && speedrunnerUuid.equals(killer.getUniqueId())) {
                triggerSpeedrunnerWin();
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        ensureBaseWorldDataDirectoriesExist();

        Player p = event.getPlayer();
        UUID uuid = p.getUniqueId();
        try {
            if (gameState == GameState.IN_GAME && !p.isDead()) {
                boolean hadNonPluginItems = !isPlayerInventoryEmptyIgnoringPluginItems(p);
                disconnectedPlayerSnapshots.put(uuid, new DisconnectedPlayerSnapshot(p, hadNonPluginItems));
            }

            lastHunterCompassSlot.remove(uuid);
            lastHunterCompassTarget.remove(uuid);
            lastPreGameZoneReturnNoticeMillis.remove(uuid);
            replayEquipmentCache.remove(uuid);
            replayEquipmentDirty.remove(uuid);
            gameEndVotes.remove(uuid);
            gameRestartVotes.remove(uuid);

            if (gameState == GameState.IN_GAME
                    && !longTermStopped
                    && speedrunnerUuid != null
                    && speedrunnerUuid.equals(uuid)) {
                activateLongTermStop(
                        "Спидранер " + p.getName() + " вышел с сервера — игра автоматически поставлена на /stop!",
                        p
                );
            } else if (longTermStopped) {
                frozenLocationsDuringStop.put(uuid, p.getLocation().clone());
                saveGameStateToDisk();
            }

            if (speedrunnerCandidates.remove(uuid)) {
                checkSpeedrunnerCandidatesAfterRemoval();
            }

            p.setWalkSpeed(0.2f);
            p.setFlySpeed(0.1f);
            PotionEffectType slowType = resolvePotionEffect("slowness", "SLOWNESS", "SLOW");
            if (slowType != null) {
                PotionEffect eff = p.getPotionEffect(slowType);
                if (eff != null && eff.getAmplifier() >= 10) {
                    p.removePotionEffect(slowType);
                }
            }
            Collection<PotionEffect> savedOnQuit = savedEffectsDuringPause.remove(uuid);
            if (savedOnQuit != null) {
                for (PotionEffect eff : savedOnQuit) {
                    p.addPotionEffect(eff);
                }
            }

            if (readyPlayers.remove(uuid) && gameState == GameState.COUNTDOWN) {
                cancelCountdownAndRestoreBorder();
            }
        } catch (Throwable t) {
            getLogger().warning("[Asonsss_manhunt] Ошибка при обработке выхода игрока " + p.getName() + ": " + t.getMessage());
        }
    }

    // =========================================================================
    // ПОБЕДА СТОРОН
    // =========================================================================

    private void announceHuntersWinOnce() {
        if (huntersWinAnnouncedThisGame) return;
        huntersWinAnnouncedThisGame = true;
        longTermStopped = false;
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }
        clearSavedGameStateFile();
        updateSidebarScoreboard();

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.BLUE + "Спидранер погиб! Победа Охотников (Hunters Wins!!)!");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Итоговое время игры: " + ChatColor.GREEN + formatHhMmSs(elapsedGameSeconds));
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Повтор смерти зациклен. Для завершения игры пропишите: /manhunt game end");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setGlowing(false);
            restorePlayerMovement(p);
            p.setGameMode(GameMode.SPECTATOR);
            p.sendTitle(ChatColor.BLUE + "Hunters Wins!!", ChatColor.YELLOW + "Спидранер погиб!", 10, 100, 20);
            playSoundSafe(p, SOUND_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }
    }

    private void triggerHuntersWinFinal() {
        if (gameState == GameState.ENDED) return;
        speedrunnerDiedThisGame = true;
        gameHasEnded = true;
        startingSpeedRemainingTicks = 0;
        stopPauseImmediately(true);
        cleanupPortalHighlight();
        gameState = GameState.ENDED;
        announceHuntersWinOnce();
    }

    private void triggerSpeedrunnerWin() {
        if (gameState == GameState.ENDED) return;
        gameHasEnded = true;
        startingSpeedRemainingTicks = 0;
        longTermStopped = false;
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }
        stopPauseImmediately(true);
        cleanupPortalHighlight();
        clearSavedGameStateFile();
        gameState = GameState.ENDED;
        updateSidebarScoreboard();

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.RED + "Спидранер победил Эндер-дракона и получил достижение «Освободите Энд»!");
        Bukkit.broadcastMessage(ChatColor.GREEN + "Победа Спидранера! Время: " + formatHhMmSs(elapsedGameSeconds));
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Для полного завершения пропишите: /manhunt game end");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setGlowing(false);
            restorePlayerMovement(p);
            p.setGameMode(GameMode.SPECTATOR);
            p.sendTitle(ChatColor.RED + "Speedrunner Wins!!", ChatColor.GOLD + "Освободите Энд!", 10, 100, 20);
            playSoundSafe(p, SOUND_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }
    }

    private void triggerSpeedrunnerWinByPortalBreak(String breakerName) {
        if (gameState == GameState.ENDED) return;
        gameHasEnded = true;
        longTermStopped = false;
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }
        stopPauseImmediately(true);
        cleanupPortalHighlight();
        clearSavedGameStateFile();
        gameState = GameState.ENDED;
        updateSidebarScoreboard();

        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");
        Bukkit.broadcastMessage(ChatColor.RED + "Спидранер выиграл! " + ChatColor.YELLOW + breakerName + " разрушил портал спидранера!");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Для полного завершения пропишите: /manhunt game end");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=============================================");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setGlowing(false);
            restorePlayerMovement(p);
            p.setGameMode(GameMode.SPECTATOR);
            p.sendTitle(
                    ChatColor.GREEN + "Спидранер выиграл!",
                    ChatColor.RED + breakerName + " разрушил портал!",
                    10, 100, 20
            );
            playSoundSafe(p, SOUND_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }
    }

    // =========================================================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ (КОМПАС, КОМАНДЫ, ЗДОРОВЬЕ, СБРОС)
    // =========================================================================

    private ItemStack createHunterCompass() {
        return createHunterCompass(null);
    }

    private ItemStack createHunterCompass(Location blockTarget) {
        ItemStack compass = new ItemStack(Material.COMPASS, 1);
        CompassMeta meta = (CompassMeta) compass.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + "Компас Охотника");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Указывает на спидранера",
                    ChatColor.GRAY + "или последний портал его измерения."
            ));
            if (blockTarget != null && blockTarget.getWorld() != null) {
                meta.setLodestone(blockTarget);
                meta.setLodestoneTracked(false);
            }
            meta.getPersistentDataContainer().set(compassKey, PersistentDataType.BYTE, (byte) 1);
            compass.setItemMeta(meta);
        }
        return compass;
    }

    private boolean isHunterCompass(ItemStack item) {
        if (item == null || item.getType() != Material.COMPASS || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(compassKey, PersistentDataType.BYTE);
    }

    private boolean hasHunterCompass(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isHunterCompass(item)) {
                return true;
            }
        }
        return isHunterCompass(player.getInventory().getItemInOffHand());
    }

    private void giveHunterCompass(Player hunter) {
        if (hasHunterCompass(hunter)) {
            return;
        }
        Player runner = speedrunnerUuid != null ? Bukkit.getPlayer(speedrunnerUuid) : null;
        Location targetLoc = resolveCompassTargetForHunter(hunter, runner);
        Location blockTarget = (targetLoc != null && targetLoc.getWorld() != null && targetLoc.getWorld().getUID().equals(hunter.getWorld().getUID()))
                ? new Location(hunter.getWorld(), targetLoc.getBlockX(), targetLoc.getBlockY(), targetLoc.getBlockZ())
                : null;
        hunter.getInventory().addItem(createHunterCompass(blockTarget));
    }

    private void removeHunterCompass(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isHunterCompass(contents[i])) {
                player.getInventory().setItem(i, null);
            }
        }
        if (isHunterCompass(player.getInventory().getItemInOffHand())) {
            player.getInventory().setItemInOffHand(null);
        }
    }

    private void assignPlayerToTeam(Player player, String teamName, ChatColor color) {
        try {
            Scoreboard board = Bukkit.getScoreboardManager() != null
                    ? Bukkit.getScoreboardManager().getMainScoreboard()
                    : null;
            if (board != null) {
                Team team = board.getTeam(teamName);
                if (team != null) {
                    team.addEntry(player.getName());
                }
            }
        } catch (Throwable ignored) {
        }
        player.setDisplayName(color + player.getName() + ChatColor.RESET);
        player.setPlayerListName(color + player.getName());
    }

    private void removePlayerFromScoreboardTeam(Player player) {
        try {
            Scoreboard board = Bukkit.getScoreboardManager() != null
                    ? Bukkit.getScoreboardManager().getMainScoreboard()
                    : null;
            if (board != null) {
                for (Team team : board.getTeams()) {
                    if (team.hasEntry(player.getName())) {
                        team.removeEntry(player.getName());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());
    }

    @SuppressWarnings("deprecation")
    private void setPlayerMaxHealth(Player player, double maxHealth) {
        try {
            Object attr = null;
            try {
                attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));
            } catch (Throwable ignored) {
            }
            if (attr == null) {
                try {
                    attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft("generic.max_health"));
                } catch (Throwable ignored) {
                }
            }
            if (attr != null) {
                Method getAttr = player.getClass().getMethod("getAttribute", Class.forName("org.bukkit.attribute.Attribute"));
                AttributeInstance instance = (AttributeInstance) getAttr.invoke(player, attr);
                if (instance != null) {
                    instance.setBaseValue(maxHealth);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            player.setMaxHealth(maxHealth);
        } catch (Throwable ignored) {
        }
    }

    private void resetPlayerHealthAndMode(Player player) {
        try {
            player.setGlowing(false);
            player.setWalkSpeed(0.2f);
            player.setFlySpeed(0.1f);
            setPlayerMaxHealth(player, 20.0);
            if (player.getHealth() > 20.0) {
                player.setHealth(20.0);
            }
            player.setGameMode(GameMode.SURVIVAL);
            for (PotionEffect effect : new ArrayList<>(player.getActivePotionEffects())) {
                player.removePotionEffect(effect.getType());
            }
        } catch (Throwable ignored) {
        }
    }

    private void resetAllPlayerStates() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            resetPlayerHealthAndMode(p);
            removeHunterCompass(p);
            removeAllUiItems(p);
            removePlayerFromScoreboardTeam(p);
        }
    }

    @SuppressWarnings("deprecation")
    private void resetInternalState(boolean resetWorldBorders) {
        cancelCountdown();
        cancelSpeedrunnerLockCountdown();
        cancelPickPlaceTimer();
        cleanupPortalHighlight();

        if (replayPlaybackTask != null) {
            replayPlaybackTask.cancel();
            replayPlaybackTask = null;
        }
        cleanupReplayEntities();
        longTermStopped = false;
        if (stopBossBar != null) {
            stopBossBar.removeAll();
            stopBossBar = null;
        }
        stopPauseImmediately(true);
        removeWaitingBox();
        resetAllPlayerStates();

        speedrunnerUuid = null;
        cachedRunnerName = "Не выбран";
        hunterUuids.clear();
        speedrunnerCandidates.clear();
        readyPlayers.clear();
        selectedDifficulty = null;
        chosenStartLocation = null;
        lastPickPlaceRunnerLocation = null;
        spRestartsUsed = 0;
        huntersWinAnnouncedThisGame = false;
        speedrunnerDiedThisGame = false;
        gameHasEnded = false;
        gameEndVotes.clear();
        gameRestartVotes.clear();
        speedrunnerEnteredNether = false;
        speedrunnerEnteredEnd = false;
        wipeDropsOnNextDeath.clear();
        lastRunnerLocations.clear();
        lastRunnerLocationsByWorld.clear();
        lastHunterCompassTarget.clear();
        lastHunterCompassSlot.clear();
        lastPreGameZoneReturnNoticeMillis.clear();
        trackedRunnerEffects.clear();
        startingSpeedRemainingTicks = 0;
        runnerOverworldPortalBlocks.clear();
        runnerOverworldPortalCenter = null;
        runnerInitialNetherPortalBlocks.clear();
        runnerInitialNetherPortalCenter = null;
        replayFrames.clear();
        runnerInteractedEntities.clear();
        cachedPlayerProfiles.clear();
        replayEquipmentCache.clear();
        replayEquipmentDirty.clear();
        pendingBlockChangesThisTick.clear();
        frozenLocationsDuringStop.clear();
        disconnectedPlayerSnapshots.clear();
        elapsedGameSeconds = 0L;
        pauseCooldownEndMillis = 0L;
        combatCooldownEndMillis = 0L;

        if (resetWorldBorders) {
            resetWorldBorder(getMainOverworld());
            for (World w : Bukkit.getWorlds()) {
                try {
                    w.setPVP(true);
                    w.setGameRuleValue("doDaylightCycle", "true");
                    w.setGameRuleValue("do_daylight_cycle", "true");
                } catch (Throwable ignored) {
                }
            }
            setLocatorBarAllWorlds(true);
        }
    }

    private void resetWorldBorder(World world) {
        if (world == null) return;
        try {
            WorldBorder border = world.getWorldBorder();
            border.setCenter(0.0, 0.0);
            border.setSize(DEFAULT_MINECRAFT_BORDER);
            dispatchWorldBorderCommand(world, "center 0 0");
            dispatchWorldBorderCommand(world, "set 30000000");
            disableWorldBorderRedWarning(world);
        } catch (Throwable ignored) {
        }
    }

    private World getMainOverworld() {
        if (activeOverworld != null) {
            return activeOverworld;
        }
        for (World w : Bukkit.getWorlds()) {
            if (w.getEnvironment() == World.Environment.NORMAL) {
                return w;
            }
        }
        return Bukkit.getWorlds().get(0);
    }

    private World getNetherWorld() {
        for (World w : Bukkit.getWorlds()) {
            if (w.getEnvironment() == World.Environment.NETHER) {
                return w;
            }
        }
        return null;
    }

    private World getEndWorld() {
        for (World w : Bukkit.getWorlds()) {
            if (w.getEnvironment() == World.Environment.THE_END) {
                return w;
            }
        }
        return null;
    }

    private void sendDifficultyInfo(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "========== Сложности Asonsss_manhunt (v" + PLUGIN_VERSION + ") ==========");
        sender.sendMessage(ChatColor.GREEN + "1. EASY MODE:");
        sender.sendMessage(ChatColor.GRAY + " • Спидранер имеет 30 HP (+1 HP за каждого охотника), мир 10000x10000, выбор спавна 1000x1000 (5 мин).");
        sender.sendMessage(ChatColor.GRAY + " • Команды: /fortrest, /portal (/pr), /stronghold (/st, в пределах 500 блоков).");
        sender.sendMessage(ChatColor.GRAY + " • Старт (за каждого охотника): Скорость V без FOV (+60 сек), Сила II (+10 мин), Регенерация II (+15 мин).");

        sender.sendMessage(ChatColor.YELLOW + "2. MEDIUM MODE:");
        sender.sendMessage(ChatColor.GRAY + " • Спидранер имеет 30 HP, мир 9000x9000, выбор спавна 1000x1000 (4 мин).");
        sender.sendMessage(ChatColor.GRAY + " • Старт (за каждого охотника): Скорость V без FOV (+30 сек), Сила II (+5 мин), Регенерация II (+5 мин).");

        sender.sendMessage(ChatColor.RED + "3. HARD MODE:");
        sender.sendMessage(ChatColor.GRAY + " • Спидранер имеет 20 HP, мир 8000x8000, выбор спавна 1000x1000 (3 мин).");
        sender.sendMessage(ChatColor.GRAY + " • Старт (за каждого охотника): Скорость V без FOV (+20 сек).");

        sender.sendMessage(ChatColor.DARK_PURPLE + "4. IMPOSSIBLE MODE:");
        sender.sendMessage(ChatColor.GRAY + " • Спидранер имеет 20 HP, выбор спавна 1000x1000 (2 мин), без стартовых бустов.");
        sender.sendMessage(ChatColor.GRAY + " • Охотники выигрывают, если игра длится больше 4 часов.");
        sender.sendMessage(ChatColor.GOLD + "=======================================================");
    }

    private void sendFullModInfo(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "========== Информация о моде Asonsss_manhunt (v" + PLUGIN_VERSION + ") ==========");
        sender.sendMessage(ChatColor.AQUA + "Команды администратора:");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game start_prepare (или start) " + ChatColor.GRAY + "— отфильтровать мир и выдать блоки выбора ролей");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt speedruner add/remove <Игрок> " + ChatColor.GRAY + "— назначить или удалить спидранера");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt hunter add/remove <Игрок> " + ChatColor.GRAY + "— назначить или удалить охотника");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game reset " + ChatColor.GRAY + "— полностью сбросить подготовку, роли и настройки");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game end " + ChatColor.GRAY + "— завершить игру, вернуть всех на спавн и сбросить роли");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game restart " + ChatColor.GRAY + "— полностью удалить папку world (все 3 измерения, достижения и данные игроков) и перезапустить сервер");

        sender.sendMessage(ChatColor.RED + "Команды и инструменты спидранера:");
        sender.sendMessage(ChatColor.YELLOW + " • Цветные блоки сложности / /sp difficulty select <mode> " + ChatColor.GRAY + "— выбрать сложность");
        sender.sendMessage(ChatColor.YELLOW + " • Звезда Незера / /sp pickplace start " + ChatColor.GRAY + "— выбор места старта 1000x1000 (EASY 5м / MEDIUM 4м / HARD 3м / IMPOSSIBLE 2м)");
        sender.sendMessage(ChatColor.YELLOW + " • /sp restart " + ChatColor.GRAY + "— пересоздать мир (макс. 2 раза, +2 мин после перезапуска)");
        sender.sendMessage(ChatColor.YELLOW + " • /sp pickplace end " + ChatColor.GRAY + "— зафиксировать место старта и выдать блоки готовности");
        sender.sendMessage(ChatColor.YELLOW + " • /portal (или /pr) " + ChatColor.GRAY + "— координаты портала и 5-сек. подсветка вблизи (EASY)");
        sender.sendMessage(ChatColor.YELLOW + " • /stronghold (или /st) " + ChatColor.GRAY + "— координаты крепости в Энд в радиусе 500 бл. (EASY)");
        sender.sendMessage(ChatColor.YELLOW + " • /fortrest " + ChatColor.GRAY + "— координаты ближайшей крепости Ада (EASY)");

        sender.sendMessage(ChatColor.BLUE + "Команды и правила охотников:");
        sender.sendMessage(ChatColor.YELLOW + " • /compass (или /c) " + ChatColor.GRAY + "— получить компас охотника во время игры");
        sender.sendMessage(ChatColor.RED + " • Правило Энда: " + ChatColor.GRAY + "вход в Энд раньше спидранера мгновенно убивает охотника с удалением вещей");

        sender.sendMessage(ChatColor.GREEN + "Общие команды для всех игроков:");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game start " + ChatColor.GRAY + "— начать подготовку к игре (доступно всем)");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game end " + ChatColor.GRAY + "— завершить игру (для игроков без прав: после смерти спидранера, когда пропишут все без прав)");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt game restart " + ChatColor.GRAY + "— перезапуск мира (для игроков без прав: после завершения игры, когда пропишут все без прав)");
        sender.sendMessage(ChatColor.YELLOW + " • Блоки готовности / /ready / /unready " + ChatColor.GRAY + "— подтвердить / отменить готовность к старту");
        sender.sendMessage(ChatColor.YELLOW + " • /pause <секунды> (или /p) " + ChatColor.GRAY + "— заморозить игру (до 180 сек, КД 10 мин)");
        sender.sendMessage(ChatColor.YELLOW + " • /stop и /resume " + ChatColor.GRAY + "— длительная остановка с сохранением и возобновление (включается автоматически при выходе спидранера)");
        sender.sendMessage(ChatColor.YELLOW + " • /manhunt difficulty info " + ChatColor.GRAY + "— подробное описание сложностей");
        sender.sendMessage(ChatColor.GOLD + "================================================================");
    }

    private void sendManhuntHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== Команды Asonsss_manhunt (v" + PLUGIN_VERSION + ") ===");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt info " + ChatColor.GRAY + "— полное описание всех команд мода");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt difficulty info " + ChatColor.GRAY + "— информация о сложностях");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt game start_prepare (или start) " + ChatColor.GRAY + "— начать подготовку к игре");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt speedruner add/remove <Игрок> " + ChatColor.GRAY + "— назначить/убрать спидранера");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt hunter add/remove <Игрок> " + ChatColor.GRAY + "— назначить/убрать охотника");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt game reset " + ChatColor.GRAY + "— полный сброс подготовки");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt game end " + ChatColor.GRAY + "— завершить игру и сбросить всё");
        sender.sendMessage(ChatColor.YELLOW + "/manhunt game restart " + ChatColor.GRAY + "— полный сброс папки world (все 3 измерения и данные игроков)");
    }

    // =========================================================================
    // TAB COMPLETER (АВТОДОПОЛНЕНИЕ КОМАНД)
    // =========================================================================

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);

        if (cmd.equals("manhunt")) {
            if (args.length == 1) {
                return filterStartsWith(Arrays.asList("game", "speedruner", "hunter", "difficulty", "info"), args[0]);
            }
            if (args.length == 2) {
                switch (args[0].toLowerCase(Locale.ROOT)) {
                    case "game":
                        return filterStartsWith(Arrays.asList("start_prepare", "start", "reset", "end", "restart"), args[1]);
                    case "speedruner":
                    case "speedrunner":
                    case "hunter":
                        return filterStartsWith(Arrays.asList("add", "remove"), args[1]);
                    case "difficulty":
                        return filterStartsWith(Collections.singletonList("info"), args[1]);
                }
            }
            if (args.length == 3) {
                if (args[0].equalsIgnoreCase("speedruner")
                        || args[0].equalsIgnoreCase("speedrunner")
                        || args[0].equalsIgnoreCase("hunter")) {
                    return null;
                }
            }
        }

        if (cmd.equals("sp")) {
            if (args.length == 1) {
                return filterStartsWith(Arrays.asList("difficulty", "pickplace", "restart"), args[0]);
            }
            if (args.length == 2) {
                if (args[0].equalsIgnoreCase("difficulty")) {
                    return filterStartsWith(Collections.singletonList("select"), args[1]);
                }
                if (args[0].equalsIgnoreCase("pickplace")) {
                    return filterStartsWith(Arrays.asList("start", "end"), args[1]);
                }
            }
            if (args.length == 3 && args[0].equalsIgnoreCase("difficulty") && args[1].equalsIgnoreCase("select")) {
                return filterStartsWith(Arrays.asList("easy", "medium", "hard", "impossible"), args[2]);
            }
        }

        if (cmd.equals("pause")) {
            if (args.length == 1) {
                return filterStartsWith(Arrays.asList("30", "60", "120", "180"), args[0]);
            }
        }

        return Collections.emptyList();
    }

    private List<String> filterStartsWith(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(opt -> opt.toLowerCase(Locale.ROOT).startsWith(lower))
                .collect(Collectors.toList());
    }
}
