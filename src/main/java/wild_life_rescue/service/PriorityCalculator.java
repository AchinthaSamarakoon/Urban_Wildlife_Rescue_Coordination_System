package wild_life_rescue.service;

import java.util.ArrayList;
import wild_life_rescue.model.AnimalCondition;
import wild_life_rescue.model.PriorityLevel;

//Factor	            Points
//Condition	 -          Injured 30, Trapped 25, Abandoned 15, Displaced 10
//Immediate danger -    Yes 30, No 0
//Number of animals	1 animal 5,           2–4 animals 10,                 5 or more 20
//Location risk	High-risk word 20,        medium-risk word 10,            none 0
//
//The maximum score is 100.
//
//Score	Level
//70+  -    Critical
//50–69 - 	High
//30–49	-   Medium
//below 30 -Low



public class PriorityCalculator {

    private ArrayList<String> highRiskPlaces;
    private ArrayList<String> mediumRiskPlaces;

    public PriorityCalculator() {
        highRiskPlaces = new ArrayList<>();
        highRiskPlaces.add("highway");
        highRiskPlaces.add("road");
        highRiskPlaces.add("rooftop");
        highRiskPlaces.add("river");
        highRiskPlaces.add("drain");
        highRiskPlaces.add("railway");
        highRiskPlaces.add("construction");


        mediumRiskPlaces = new ArrayList<>();
        mediumRiskPlaces.add("tree");
        mediumRiskPlaces.add("building");
        mediumRiskPlaces.add("canal");
        mediumRiskPlaces.add("fence");
        mediumRiskPlaces.add("market");
    }
    //animal condition score calculator
    public int conditionScore(AnimalCondition condition) {
        if(condition==AnimalCondition.Injured){
            return 30;
        }
        if(condition==AnimalCondition.Trapped){
            return 25;
        }
        if(condition==AnimalCondition.Abandoned){
            return 15;
        }
        return 10;
    }




    //animal urgency score calculator
    public int dangerScore(boolean imidiateDanger){
        if(imidiateDanger){
            return 30;
        }
        return 0;
    }




    //animal count score calculator
    public int animalCountScore(int numberOfAnimals){
        if(numberOfAnimals>=5){
            return 20;
        }
        if(numberOfAnimals>=2){
            return 10;
        }
        return 5;
    }



    public int locationScore(String location){
        if(location==null){
            return 0;
        }
        location = location.toLowerCase();
        for(int i=0;i<highRiskPlaces.size();i++){
            if(location.contains(highRiskPlaces.get(i))){
                return 20;
            }
        }
        for(int i=0;i<mediumRiskPlaces.size();i++){
            if(location.contains(mediumRiskPlaces.get(i))){
                return 10;
            }
        }
        return 0;
    }


    public PriorityLevel finalPriorityLevel(int score){
        if(score>=70){
            return PriorityLevel.Critical;
        }
        if(score>=50){
            return PriorityLevel.High;
        }
        if(score>=30){
            return PriorityLevel.Medium;
        }
        return PriorityLevel.Low;
    }

    // adds the four criteria to get the total score
    public int calculateScore(AnimalCondition condition, boolean immediateDanger,
                              int numberOfAnimals, String location) {
        int conditionPoints = conditionScore(condition);
        int dangerPoints = dangerScore(immediateDanger);
        int countPoints = animalCountScore(numberOfAnimals);
        int locationPoints = locationScore(location);
        int totalScore = conditionPoints + dangerPoints + countPoints + locationPoints;
        return totalScore;
    }
}
