package com.example.elitedex.pokemon;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PokemonDetailResponse {

    public int id;
    public String name;
    public int height;
    public int weight;
    public Sprites sprites;
    public List<TypeSlot> types;
    public List<StatSlot> stats;
    public List<AbilitySlot> abilities;

    public static class VersionGroupDetail {
    }

    public static class MoveLearnMethod {
        public String name;
    }

    public static class Sprites {
        public String front_default;

        public static class Showdown {
            public String front_default;
        }
    }

    public static class TypeSlot {
        public Type type;
    }

    public static class Type {
        public String name;
    }


    public static class StatSlot {
        @SerializedName(value = "baseStat", alternate = "base_stat")
        public int baseStat;
        public Stat stat;
    }

    public static class AbilitySlot {
        @SerializedName(value = "isHidden", alternate = "is_hidden")
        public boolean isHidden;
        public Ability ability;
    }

    public static class Stat {
        public String name;
    }

    public static class Ability {
        public String name;
    }
}