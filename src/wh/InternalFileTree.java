package wh;

import arc.files.Fi;
import mindustry.Vars;
import mindustry.mod.Mod;

/** Use for jar internal navigation. */
public class InternalFileTree {
    public final Class<? extends Mod> anchorClass;

    public InternalFileTree(Class<? extends Mod> owner) {
        anchorClass = owner;
    }

    public Fi child(String name) {
        var mod = Vars.mods.getMod(anchorClass);
        if (mod == null) throw new IllegalStateException("Mod not loaded: " + anchorClass.getName());
        Fi out = mod.root;
        for (String s : name.split("/")) {
            if (!"".equals(s))
                out = out.child(s);
        }
        return out;
    }
}
