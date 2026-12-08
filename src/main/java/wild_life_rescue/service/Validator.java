package wild_life_rescue.service;

import wild_life_rescue.exception.*;
import wild_life_rescue.model.*;
import java.util.ArrayList;

public class Validator {

    //checks what the user enter and check whether its empty or not and return the text without spaces
    public static String textValidator(String text, String fieldName) throws RescueSystemException{
        if(text==null||text.isBlank()){
            throw new RescueSystemException("field cant be empty");
        }
        if(hasFileSeparator(text)){
            throw new RescueSystemException(fieldName + " cant have commas, semicolons or |");
        }
        return text.trim();
    }


    //validates the user entered location
    public static String locationValidator(String text) throws RescueSystemException{
        if(text==null||text.isBlank()){
            throw new RescueSystemException("location cant be empty");
        }
        if(hasFileSeparator(text)){
            throw new RescueSystemException(text + " location cant have commas, semicolons or |");
        }
        return text.trim();
    }

    //validates the integer passed into the method
    public static int intvalidator(String text, String fieldName) throws RescueSystemException{
        if(text==null||text.isBlank()){
            throw new RescueSystemException("field cant be empty");
        }
        int value;
        try{
            value = Integer.parseInt(text.trim());
        }catch(NumberFormatException e){
            throw new RescueSystemException(fieldName +  " must be a whole number");
        }
        if(value<1){
            throw new RescueSystemException(fieldName +  " must be a positive number");
        }
        return value;
    }

    //validates polar question that user inputs yes or no and returns true or false
    public static boolean polarValidator(String text)throws RescueSystemException{
        if(text!=null){
            String answer=text.trim();
            if(answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if(answer.equalsIgnoreCase("no")) {
                return false;
            }
        }
        throw new RescueSystemException("Please answer Yes or No.");
    }

    //validates the user inputs for animal type and if valid return that animal type
    public static AnimalType animalTypeValidator(String text) throws RescueSystemException{
        AnimalType[] allTypesArray=AnimalType.values();//values() gives every value in the enum it makes it into array
        String options="";
        for(int i=0;i<allTypesArray.length;i++){
            if(text!=null && allTypesArray[i].name().equalsIgnoreCase(text.trim())){
                return allTypesArray[i];
            }
            if(i>0){
                options=options + ", ";
            }
            options=options+allTypesArray[i].name();
        }
        throw new RescueSystemException("Invalid animal type Choose one of: " + options);
    }

    public static AnimalCondition animalConditionValidator(String text) throws RescueSystemException{
        AnimalCondition[] allConditionsArray=AnimalCondition.values();
        String options="";
        for(int i=0;i<allConditionsArray.length;i++){
            if(text!=null && allConditionsArray[i].name().equalsIgnoreCase(text.trim())){
                return allConditionsArray[i];
            }
            if(i>0){
                options=options + ", ";
            }
            options=options+allConditionsArray[i].name();
        }
        throw new RescueSystemException("Invalid animal condition Choose one of: " + options);
    }

    //the csv files use , ; and | to split values so the user's text must not contain them
    public static boolean hasFileSeparator(String text){
        if(text.contains(",")||text.contains(";")||text.contains("|")){
            return true;
        }
        return false;
    }



}
