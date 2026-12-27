package com.doodlesplash.kids;

/**
 * Organizes all 18 Coloring Fun pages into kid-friendly themed packs.
 */
public final class ColoringPacks {
    public enum Pack {
        ANIMALS("Animals"),
        SPACE_RIDES("Space & Rides"),
        TREATS("Treats"),
        HOME_FESTIVE("Home & Festive");

        public final String label;
        Pack(String label) { this.label = label; }
    }

    // Indices into SceneTemplates.COLORING_NAMES (18 pages total)
    private static final int[] ANIMALS = {1, 3, 4, 10, 12, 13};      // Dino, Fish, Cat, Teddy, Elephant, Lion
    private static final int[] SPACE_RIDES = {0, 6, 8, 14, 15};      // Rocket, Robot, Sailboat, UFO, Car
    private static final int[] TREATS = {7, 9, 17};                  // Cupcake, Ice Cream, Cake
    private static final int[] HOME_FESTIVE = {2, 5, 11, 16};        // House, Butterfly, Diya, Kite

    private ColoringPacks() {}

    public static int[] getIndices(Pack pack) {
        switch (pack) {
            case SPACE_RIDES: return SPACE_RIDES;
            case TREATS: return TREATS;
            case HOME_FESTIVE: return HOME_FESTIVE;
            default: return ANIMALS;
        }
    }
}
