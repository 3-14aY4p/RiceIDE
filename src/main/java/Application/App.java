package Application;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.io.File;
import java.io.FileReader;
import java.util.Properties;
import javax.swing.JOptionPane;
import javax.swing.LookAndFeel;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
/**
 *
 * @author tianmei
 */

/*
 * MINIMUM REQUIREMENTS:
 * - menu bar
 * - tool bar
 * - open existing text/code
 * - save code with desired file ext.
 * - multiple tabs feature
 * - line numbering
 * - code/syntax highlighter
 * - code parsing for output
 * +++ print statement
 * +++ variable declaration
 * +++ variable assignment
 * +++ evaluate expressions
 * +++ if-else statement
 * 
 * FEATURE LIST:
 * [x] get session/user's name
 * [x] get OS & determine font
 * [x] get config file properties
 * 
 * TAB HANDLING
 * [x] new tab (on new and open file)
 * [x] close tab (double-click LMB)
 * [x] text handling
 * [x] proper tabulation
 * [x] * mark file with changes
 * [x] undo & redo text
 * [x] syntax highlighter
 * [x] only highlight when custom file ext is used
 * 
 * FILE HANDLING
 * [x] create new file
 * [x] save file
 * [x] save file as
 * [x] open file
 * [x] filepath cache
 * [x] dir navigator
 * [x] open folder/directory
 * [x] display subfolders & files
 * [x] open file on double-click
 * 
 * PARSER
 * [x] print statement
 * [x] variable declaration & assignment
 * [x] parse arithmetic expressions
 * [x] parse relational expressions
 * [?] if-else statement
 *      [ ] FIXME: variable won't get recognized unless 
 *          there is a space in-between declaration and
 *          usage inside condition
 *          
 * RUN CODE
 * [x] display output
 * [x] display status
 */
public class App {

    public static void main(String[] args) {
        // Set FlatLaf look and feel
        File configFile = new File("src/main/resources/config.properties");
        String selectedLafTheme;

        LookAndFeel selectedLAF = new FlatLightLaf(); // defaults to light mode

        try {
            try (FileReader fileReader = new FileReader(configFile)) {
                Properties properties = new Properties();
                properties.load(fileReader);

                selectedLafTheme = properties.getProperty("LookAndFeel");

                if (selectedLafTheme.equals("FlatDarkLaf")) {
                    selectedLAF = new FlatDarkLaf();
                } else {
                    selectedLAF = new FlatLightLaf();
                }
            }
        } catch (Exception ex) {
        }

        try {
            javax.swing.UIManager.setLookAndFeel(selectedLAF);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            JOptionPane.showMessageDialog(null, "Failed to initialize theme.");
        }

        new GUI_Main().setVisible(true);
    }
}
