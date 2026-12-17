package com.innspectre.ecology.data;

import com.innspectre.ecology.breeding.PopulationLimits;
import com.innspectre.ecology.food.FoodProfiles;
import com.innspectre.ecology.food.PreyProfiles;
import com.innspectre.ecology.herd.HerdProfiles;
import com.innspectre.ecology.predation.PredatorProfiles;
import com.innspectre.ecology.shelter.ShelterProfiles;

/**
 * Registers the datapack reload listeners for every Ecology profile table.
 * See ProfileTable for the file format.
 */
public final class EcologyData {

    private EcologyData() {
    }

    public static void register() {
        FoodProfiles.registerData();
        HerdProfiles.registerData();
        ShelterProfiles.registerData();
        PreyProfiles.registerData();
        PredatorProfiles.registerData();
        PopulationLimits.registerData();
    }
}
