// Student Name : Yasir Hussain
// CMS : 023-25-0127 ( Section D )
// Project Name : Banking System
// Working : Individual

import java.util.Scanner;

//  MAIN CLASS
public class ProjectBank {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.print("To enter IBA Bank please type 'bank': ");
        String command;

        while (true) {
            command = input.nextLine().trim().toLowerCase();
            if (command.equals("bank")) {
                Bank.bank();
                break;
            } else {
                System.out.print("Invalid command. Please type 'bank': ");
            }
        }
    }
}
