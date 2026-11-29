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
        return text.trim();
    }


    //validates the user entered location
    public static String locationValidator(String text) throws RescueSystemException{
        if(text==null||text.isBlank()){
            throw new RescueSystemException("location cant be empty");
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















}
