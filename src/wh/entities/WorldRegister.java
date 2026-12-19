
package wh.entities;

import arc.Events;
import arc.struct.ObjectIntMap;
import arc.struct.ObjectMap;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.world.Block;
import wh.entities.world.blocks.defense.CommandableBlock.CommandableBlockBuild;
import wh.util.struct.SeqF;

public class WorldRegister {
    public static final SeqF<Runnable> afterLoad = new SeqF<>();
    public static final SeqF<CommandableBlockBuild> commandableBuilds = new SeqF<>();

    private static final ObjectMap<Team, ObjectIntMap<Block>> teamBlockCounts = new ObjectMap<>();
    private static final ObjectIntMap<Block> blockCounts = new ObjectIntMap<>();

    public static boolean worldLoaded = false;

    private WorldRegister() {
    }


    public static void clear() {
        commandableBuilds.clear();
        teamBlockCounts.clear();
        blockCounts.clear();
    }

    public static void registerBuild(Building build){
        if(build == null || build.block == null || build.team == null) return;

        blockCounts.increment(build.block, 1);

        ObjectIntMap<Block> teamMap = teamBlockCounts.get(build.team);
        if(teamMap == null){
            teamMap = new ObjectIntMap<>();
            teamBlockCounts.put(build.team, teamMap);
        }
        teamMap.increment(build.block, 1);
    }

    public static void unregisterBuild(Building build){
        if(build == null || build.block == null || build.team == null) return;

        int total = Math.max(0, blockCounts.get(build.block, 0) - 1);
        if(total <= 0){
            blockCounts.remove(build.block, 0);
        }else{
            blockCounts.put(build.block, total);
        }

        ObjectIntMap<Block> teamMap = teamBlockCounts.get(build.team);
        if(teamMap != null){
            int next = Math.max(0, teamMap.get(build.block, 0) - 1);
            if(next <= 0){
                teamMap.remove(build.block, 0);
            }else{
                teamMap.put(build.block, next);
            }
            if(teamMap.isEmpty()){
                teamBlockCounts.remove(build.team);
            }
        }
    }

    public static int blockCount(Block block){
        return block == null ? 0 : blockCounts.get(block, 0);
    }

    public static int teamBlockCount(Team team, Block block){
        if(team == null || block == null) return 0;
        ObjectIntMap<Block> teamMap = teamBlockCounts.get(team);
        return teamMap == null ? 0 : teamMap.get(block, 0);
    }

    public static void load() {
        Events.on(EventType.ResetEvent.class, (e) -> {
            WorldRegister.clear();
            worldLoaded = true;
        });
    }
}
