package fr.ph1lou.werewolfplugin.buildings;

import fr.ph1lou.werewolfapi.buildings.BuildingType;
import fr.ph1lou.werewolfapi.buildings.IBuilding;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import org.bukkit.Location;
import org.bukkit.World;

public abstract class Building implements IBuilding {

    private final BuildingType type;
    private final World world;
    private final int baseX;
    private final int baseY;
    private final int baseZ;
    private final Location bannerLocation;
    private int width = 9;
    private int height = 10;
    private int length = 9;

    
    protected Building(BuildingType type, World world, int baseX, int baseY, int baseZ, Location bannerLocation) {
        this.type = type;
        this.world = world;
        this.baseX = baseX;
        this.baseY = baseY;
        this.baseZ = baseZ;
        this.bannerLocation = bannerLocation;
    }

    public BuildingType getType() {
        return type;
    }

    public World getWorld() {
        return world;
    }

    public int getBaseX() {
        return baseX;
    }

    public int getBaseY() {
        return baseY;
    }

    public int getBaseZ() {
        return baseZ;
    }

    void setSize(int width, int height, int length) {
        this.width = width;
        this.height = height;
        this.length = length;
    }

    /**
     * @return vrai si la position se trouve dans l'emprise du bâtiment
     */
    public boolean isInside(Position position) {
        return this.isInside(BukkitAdapter.location(position));
    }

    public Position getMiddlePosition() {
        return BukkitAdapter.position(this.getMiddle());
    }

    public boolean isInside(Location location) {
        return location.getWorld() == world
                && location.getBlockX() >= baseX && location.getBlockX() < baseX + width
                && location.getBlockY() >= baseY && location.getBlockY() < baseY + height
                && location.getBlockZ() >= baseZ && location.getBlockZ() < baseZ + length;
    }

    public Location getMiddle() {
        return new Location(world, baseX + width / 2.0, baseY, baseZ + length / 2.0);
    }

    public Location getBannerLocation() {
        return bannerLocation;
    }
}
