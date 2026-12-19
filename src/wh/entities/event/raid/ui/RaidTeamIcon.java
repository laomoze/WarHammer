package wh.entities.event.raid.ui;

import arc.Core;
import arc.graphics.g2d.TextureRegion;
import mindustry.game.Team;
import wh.content.WHTeams;

import static mindustry.Vars.state;
import static wh.core.WarHammerMod.name;

public final class RaidTeamIcon {
    private RaidTeamIcon() {
    }

    public static Team displayTeam(Team team) {
        return team == null || team == Team.derelict || team == state.rules.defaultTeam ? Team.crux : team;
    }

    public static TextureRegion region(Team team) {
        team = displayTeam(team);
        String icon = team instanceof WHTeams ? name(team.name) : "team-" + team.name;
        return Core.atlas.find(icon, "team-crux");
    }
}
