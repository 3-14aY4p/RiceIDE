package Application;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.JOptionPane;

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
 * [ ] print statement
 * [ ] variable declaration & assignment
 * [x] parse arithmetic expressions
 * [x] parse relational expressions
 * [ ] if-else statement
 * 
 * RUN CODE
 * [ ] display output
 * [ ] display status
 */
public class App {

    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            JOptionPane.showMessageDialog(null, "Failed to initialize theme.");
        }

        new GUI_Main().setVisible(true);
    }
}
