package wild_life_rescue.ui;

import java.util.ArrayList;
import java.util.Scanner;
import wild_life_rescue.exception.*;
import wild_life_rescue.io.FileManager;
import wild_life_rescue.model.*;
import wild_life_rescue.service.IncidentManager;
import wild_life_rescue.service.Validator;

public class ConsoleUI {
    private IncidentManager manager;
    private FileManager fileManager;
    private Scanner scanner;
    private String indent;

    public ConsoleUI(IncidentManager manager, FileManager fileManager) {
        this.manager = manager;
        this.fileManager = fileManager;
        this.scanner = new Scanner(System.in);
        this.indent = "              ";
    }






}
