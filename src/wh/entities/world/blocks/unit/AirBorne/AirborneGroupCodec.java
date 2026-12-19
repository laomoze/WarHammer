package wh.entities.world.blocks.unit.AirBorne;

import arc.struct.IntSeq;
import arc.struct.Seq;
import arc.util.Strings;
import wh.util.struct.IntSeqF;
import wh.util.struct.SeqF;

public final class AirborneGroupCodec{
    private AirborneGroupCodec(){
    }

    public static Seq<IntSeq> parseGroups(String data, int planCount, int groupAmount){
        SeqF<IntSeq> groups = new SeqF<>();
        if(data == null) return groups;

        String text = data.trim();
        if(text.isEmpty()) return groups;

        for(String rawGroup : text.split(";", -1)){
            groups.add(parseGroup(rawGroup, planCount, groupAmount));
        }
        return groups;
    }

    public static void ensureRows(Seq<IntSeq> groups, int rows, int planCount, int groupAmount){
        int rowCount = Math.max(1, rows);
        while(groups.size < rowCount){
            groups.add(new IntSeqF());
        }
        while(groups.size > rowCount){
            groups.remove(groups.size - 1);
        }

        for(IntSeq group : groups){
            normalizeGroup(group, planCount, groupAmount);
        }
    }

    public static void copyGroups(Seq<IntSeq> source, Seq<IntSeq> target){
        target.clear();
        for(IntSeq group : source){
            target.add(copyGroup(group));
        }
    }

    private static IntSeq parseGroup(String rawGroup, int planCount, int groupAmount){
        IntSeqF group = new IntSeqF();
        String text = rawGroup == null ? "" : rawGroup.trim();
        if(text.isEmpty()) return group;

        for(String part : text.split(",")){
            if(group.size >= groupAmount) break;

            int planIndex = Strings.parseInt(part, -1);
            if(isValidPlanIndex(planIndex, planCount)){
                group.add(planIndex);
            }
        }
        return group;
    }

    private static void normalizeGroup(IntSeq group, int planCount, int groupAmount){
        for(int i = group.size - 1; i >= 0; i--){
            if(!isValidPlanIndex(group.get(i), planCount)){
                group.removeIndex(i);
            }
        }

        while(group.size > groupAmount){
            group.removeIndex(group.size - 1);
        }
    }

    private static IntSeq copyGroup(IntSeq source){
        IntSeqF copy = new IntSeqF();
        copy.addAll(source);
        return copy;
    }

    private static boolean isValidPlanIndex(int planIndex, int planCount){
        return planIndex >= 0 && planIndex < planCount;
    }
}
