package com.pvz2mod.system;

import com.pvz2mod.Pvz2Mod;
import com.pvz2mod.entity.PvzZombieEntity;
import com.pvz2mod.entity.ZombieKind;
import com.pvz2mod.world.NeighborhoodGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import java.util.*;

public class CampaignManager {
    public enum Stage {
        DAY("Día", 1.0),
        NIGHT("Noche", 2.0),
        POOL("Piscina", 2.5),
        FOG("Piscina Noche (Neblina)", 2.75),
        ROOF("Tejado", 3.0),
        DESERT_PVZ2("Desierto PvZ 2", 3.5);

        public final String label;
        public final double baseDifficulty;

        Stage(String label, double baseDifficulty) {
            this.label = label;
            this.baseDifficulty = baseDifficulty;
        }
    }

    private static Stage currentStage = Stage.DAY;
    private static int currentDay = 1;
    private static int currentFlag = 1;
    private static boolean infiniteMode = false;
    private static boolean infiniteUnlocked = false;
    private static boolean campaignStarted = false;
    private static boolean freePlayAfterFlags = false;
    private static double difficultyMultiplier = 1.0;

    private static int prepTicks = 1200;
    private static int tickCounter = 0;
    private static int zombiesRemainingInFlag = 3;
    private static int totalZombiesInFlag = 3;
    private static BlockPos davesDoorPos;
    private static BlockPos davesPorchPos;
    private static BlockPos zombieSpawnEdge;
    private static BlockPos poolSpawnEdge;
    private static BlockPos roofSpawnEdge;

    private static final Map<UUID, Integer> playerLives = new HashMap<>();
    private static final Set<UUID> handledDeaths = new HashSet<>();

    private static final ServerBossEvent WAVE_BAR = new ServerBossEvent(
            Component.literal("⚑ Día 1 — Bandera 1/2"),
            BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarStyle.PROGRESS
    );

    public static void resetForNewWorld() {
        currentStage = Stage.DAY;
        currentDay = 1;
        currentFlag = 1;
        infiniteMode = false;
        infiniteUnlocked = false;
        campaignStarted = false;
        freePlayAfterFlags = false;
        difficultyMultiplier = 1.0;
        prepTicks = 1200;
        tickCounter = 0;
        zombiesRemainingInFlag = 3;
        totalZombiesInFlag = 3;
        playerLives.clear();
        handledDeaths.clear();
        WAVE_BAR.setVisible(false);
    }

    public static void initPlayer(ServerPlayer player) {
        player.setGameMode(GameType.SURVIVAL);
        WAVE_BAR.addPlayer(player);
        if (!playerLives.containsKey(player.getUUID())) {
            playerLives.put(player.getUUID(), 3);
            player.sendSystemMessage(Component.literal("§aModo Supervivencia activado — Tienes §e3 vidas§a."));
        }
    }

    public static void resetAllPlayersForRun(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.setGameMode(GameType.SURVIVAL);
            WAVE_BAR.addPlayer(p);
            playerLives.put(p.getUUID(), 3);
            handledDeaths.remove(p.getUUID());
        }
    }

    public static boolean isInfiniteUnlocked() { return infiniteUnlocked; }
    public static void setDavesDoorPos(BlockPos pos) { davesDoorPos = pos; }
    public static BlockPos getDavesDoorPos() { return davesDoorPos; }
    public static void setDavesPorchPos(BlockPos pos) { davesPorchPos = pos; }
    public static BlockPos getDavesPorchPos() { return davesPorchPos; }
    public static void setZombieSpawnEdge(BlockPos pos) { zombieSpawnEdge = pos; }
    public static void setPoolSpawnEdge(BlockPos pos) { poolSpawnEdge = pos; }
    public static void setRoofSpawnEdge(BlockPos pos) { roofSpawnEdge = pos; }

    public static void startStoryMode(MinecraftServer server) {
        resetAllPlayersForRun(server);
        campaignStarted = true;
        freePlayAfterFlags = false;
        currentStage = Stage.DAY;
        currentDay = 1;
        currentFlag = 1;
        difficultyMultiplier = 1.0;
        zombiesRemainingInFlag = 3;
        totalZombiesInFlag = 3;
        prepTicks = 1200;
        WAVE_BAR.setVisible(true);
        broadcast(server, Component.literal("§a[Mundo 1 - Día 1] §eTienes 3 vidas. Queda 1 minuto para prepararte y proteger el cerebro."));
    }

    public static void startNextLevel(MinecraftServer server) {
        campaignStarted = true;
        freePlayAfterFlags = false;
        currentFlag = 1;
        prepTicks = 1200;
        if (currentDay < 9 && (currentStage == Stage.DAY || currentStage == Stage.NIGHT)) {
            currentDay++;
            difficultyMultiplier = 1.0 + ((currentDay - 1) / 8.0);
            if (currentStage == Stage.NIGHT) difficultyMultiplier += 1.0;
        } else {
            currentDay = 1;
            int nextOrd = Math.min(Stage.values().length - 1, currentStage.ordinal() + 1);
            currentStage = Stage.values()[nextOrd];
            difficultyMultiplier = currentStage.baseDifficulty;

            ServerLevel level = server.overworld();
            if (currentStage == Stage.POOL) {
                infiniteUnlocked = true;
                NeighborhoodGenerator.openStageFences(level, davesPorchPos, true, false);
                broadcast(server, Component.literal("§d¡Has llegado a la Piscina! Se abrieron las vallas de la piscina y se desbloqueó Supervivencia Infinita."));
            } else if (currentStage == Stage.FOG) {
                broadcast(server, Component.literal("§7¡Piscina de Noche con Neblina! Aparece humo denso en el patio."));
            } else if (currentStage == Stage.ROOF) {
                NeighborhoodGenerator.openStageFences(level, davesPorchPos, false, true);
                broadcast(server, Component.literal("§6¡Escenario Tejado! Se abrieron las barandas del tejado junto a la chimenea."));
            }
        }
        zombiesRemainingInFlag = Math.max(3, (int) Math.round((2 + currentDay) * (currentStage == Stage.DAY ? 1.0 : 1.25)));
        totalZombiesInFlag = zombiesRemainingInFlag;
        WAVE_BAR.setVisible(true);
        broadcast(server, Component.literal("§a[" + currentStage.label + " - Nivel " + currentDay + "] §fDificultad: " + String.format("%.2fx", difficultyMultiplier) + " — Queda 1 minuto."));
    }

    public static void startInfiniteMode(MinecraftServer server) {
        if (!infiniteUnlocked) {
            broadcast(server, Component.literal("§c[Bloqueado] §fSupera los niveles de Día y Noche hasta que lleguen zombis a la Piscina para desbloquear Supervivencia Infinita."));
            return;
        }
        resetAllPlayersForRun(server);
        campaignStarted = true;
        infiniteMode = true;
        freePlayAfterFlags = false;
        currentFlag = 1;
        prepTicks = 600;
        difficultyMultiplier = 2.5;
        zombiesRemainingInFlag = 10;
        totalZombiesInFlag = 10;
        WAVE_BAR.setVisible(true);
        broadcast(server, Component.literal("§c[Supervivencia Infinita] §f¡Sobrevive hasta dificultad 10x! Quedan 30 segundos."));
    }

    public static void tickServer(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            if (player.isDeadOrDying()) {
                if (!handledDeaths.contains(id)) {
                    handledDeaths.add(id);
                    int left = Math.max(0, playerLives.getOrDefault(id, 3) - 1);
                    playerLives.put(id, left);
                    if (left > 0) {
                        player.sendSystemMessage(Component.literal("§c¡Perdiste una vida! Te quedan §e" + left + " §cvida(s)."));
                    } else {
                        player.sendSystemMessage(Component.literal("§4¡GAME OVER! Te quedaste sin vidas. Usa /pvz_menu para reiniciar."));
                        player.setGameMode(GameType.SPECTATOR);
                    }
                }
            } else {
                handledDeaths.remove(id);
            }
        }

        if (!campaignStarted || freePlayAfterFlags || zombieSpawnEdge == null) return;

        ServerLevel level = server.overworld();
        tickCounter++;

        // Partículas de fogata (neblina) durante Noche y Piscina Noche (Neblina)
        if ((currentStage == Stage.NIGHT || currentStage == Stage.FOG) && tickCounter % 10 == 0 && davesPorchPos != null) {
            int clouds = (currentStage == Stage.FOG) ? 5 : 2;
            for (int i = 0; i < clouds; i++) {
                double px = davesPorchPos.getX() + level.getRandom().nextInt(36) - 24;
                double py = davesPorchPos.getY() + 0.4;
                double pz = davesPorchPos.getZ() + level.getRandom().nextInt(36) - 24;
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py, pz, 1, 1.2, 0.3, 1.2, 0.01);
            }
        }

        if (prepTicks > 0) {
            prepTicks--;
            WAVE_BAR.setColor(BossEvent.BossBarColor.GREEN);
            WAVE_BAR.setName(Component.literal("⚑ " + currentStage.label + " " + currentDay + " | Bandera " + currentFlag + "/2 — Inicio en " + (prepTicks / 20) + "s"));
            WAVE_BAR.setProgress(Math.max(0.0F, Math.min(1.0F, prepTicks / 1200.0F)));

            if (prepTicks == 600) {
                broadcast(server, Component.literal("§eQuedan 30 segundos para que empiece la oleada..."));
            } else if (prepTicks == 200) {
                broadcast(server, Component.literal("§6¡Quedan 10 segundos!"));
            } else if (prepTicks == 0) {
                announceIncomingDirection(server);
                playHorn(level);
            }
            return;
        }

        int spawnPeriod = Math.max(45, (int) (180 / difficultyMultiplier));

        WAVE_BAR.setColor(BossEvent.BossBarColor.RED);
        WAVE_BAR.setName(Component.literal("⚑ " + currentStage.label + " " + currentDay + " | Bandera " + currentFlag + "/2 — Oleada en curso"));
        WAVE_BAR.setProgress(totalZombiesInFlag > 0 ? Math.max(0.0F, (float) zombiesRemainingInFlag / (float) totalZombiesInFlag) : 0.0F);

        if (tickCounter % spawnPeriod == 0 && zombiesRemainingInFlag > 0) {
            spawnWaveZombie(level);
            zombiesRemainingInFlag--;
        } else if (tickCounter % 40 == 0 && zombiesRemainingInFlag <= 0) {
            checkWaveClear(level);
        }
    }

    private static void announceIncomingDirection(MinecraftServer server) {
        String dirMsg = switch (currentStage) {
            case POOL -> "§c¡Una gran oleada de zombis viene por la §eZONA DE LA PISCINA §cy la entrada delantera!";
            case FOG -> "§c¡Una gran oleada de zombis viene entre la §eNEBLINA DE LA PISCINA §cy el frente!";
            case ROOF -> "§c¡Una gran oleada de zombis viene por el §eTEJADO (junto a la chimenea)§c!";
            case DESERT_PVZ2 -> "§c¡Una gran oleada de momias viene por el §eFRENTE DEL DESIERTO§c!";
            default -> "§c¡Una gran oleada de zombis viene por la §eENTRADA DELANTERA (Oeste)§c!";
        };
        broadcast(server, Component.literal(dirMsg));
    }

    private static void playHorn(ServerLevel level) {
        if (davesPorchPos != null) {
            level.playSound(null, davesPorchPos, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 1.0F);
        }
    }

    private static void spawnWaveZombie(ServerLevel level) {
        ZombieKind kind = ZombieKind.NORMAL;
        if (currentStage == Stage.DESERT_PVZ2) {
            kind = ZombieKind.MUMMY;
        } else if (infiniteMode && difficultyMultiplier >= 6.0 && level.getRandom().nextInt(3) == 0) {
            kind = ZombieKind.GARGANTUAR;
        } else if (difficultyMultiplier >= 2.0 && level.getRandom().nextInt(4) == 0) {
            kind = ZombieKind.BUCKETHEAD;
        } else if (difficultyMultiplier >= 1.4 && level.getRandom().nextInt(3) == 0) {
            kind = ZombieKind.CONEHEAD;
        }

        BlockPos baseSpawn = zombieSpawnEdge;
        if ((currentStage == Stage.POOL || currentStage == Stage.FOG) && poolSpawnEdge != null && level.getRandom().nextBoolean()) {
            baseSpawn = poolSpawnEdge;
        } else if (currentStage == Stage.ROOF && roofSpawnEdge != null) {
            baseSpawn = roofSpawnEdge;
        }

        BlockPos pos = baseSpawn.offset(0, 0, level.getRandom().nextInt(5) - 2);
        PvzZombieEntity zombie = Pvz2Mod.ZOMBIE_ENTITIES.get(kind).create(level, EntitySpawnReason.EVENT);
        if (zombie != null) {
            zombie.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            level.addFreshEntity(zombie);
        }
    }

    public static void onZombieKilled(ServerLevel level) {
        checkWaveClear(level);
    }

    private static void checkWaveClear(ServerLevel level) {
        if (zombiesRemainingInFlag > 0 || freePlayAfterFlags || davesDoorPos == null) return;
        int alive = level.getEntitiesOfClass(PvzZombieEntity.class, new AABB(davesDoorPos).inflate(80.0)).size();
        if (alive > 0) return;

        if (currentFlag == 1 && !infiniteMode) {
            currentFlag = 2;
            zombiesRemainingInFlag = Math.max(4, (int) Math.round((3 + currentDay) * (currentStage == Stage.DAY ? 1.0 : 1.3)));
            totalZombiesInFlag = zombiesRemainingInFlag;
            announceIncomingDirection(level.getServer());
            broadcast(level.getServer(), Component.literal("§e(Bandera 2/2)"));
            playHorn(level);
        } else if (infiniteMode) {
            currentFlag++;
            difficultyMultiplier = Math.min(10.0, difficultyMultiplier + 0.5);
            zombiesRemainingInFlag = (int) Math.round(8 * difficultyMultiplier);
            totalZombiesInFlag = zombiesRemainingInFlag;
            broadcast(level.getServer(), Component.literal("§c[Infinito - Bandera " + currentFlag + "] §fDificultad: " + String.format("%.1fx", difficultyMultiplier)));
            playHorn(level);
        } else {
            freePlayAfterFlags = true;
            WAVE_BAR.setColor(BossEvent.BossBarColor.BLUE);
            WAVE_BAR.setName(Component.literal("⚑ ¡Nivel completado! Usa /pvz_menu o /pvz siguiente"));
            WAVE_BAR.setProgress(1.0F);
            broadcast(level.getServer(), Component.literal("§b¡Nivel completado! Ya puedes plantar libremente. Usa /pvz_menu o /pvz siguiente."));
        }
    }

    private static void broadcast(MinecraftServer server, Component msg) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.sendSystemMessage(msg);
        }
    }
}
