import com.mysql.cj.protocol.Resultset;

import java.sql.*;
import java.util.Collection;
import java.util.Scanner;

public class Main {

    private static final String url = "jdbc:mysql://localhost:3306/mydb";

    private static final String username = "root";

    private static final String password = "Aditya@26";
    public static void main(String[] args) {
        Scanner sc= new Scanner(System.in);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            Connection connection= DriverManager.getConnection(url,username,password);
            connection.setAutoCommit(false);
            System.out.println("Do you want to add new accounts? (Y/N)");
            String m=sc.nextLine();
            if(Character.toUpperCase(m.charAt(0))=='Y'){
                String createquery="INSERT INTO account(name,account_number,balance) VALUES (? ,? ,?)";
                PreparedStatement preparedStatement=connection.prepareStatement(createquery);

                while(true) {

                    System.out.println("Enter Name: ");
                    String name = sc.nextLine();
                    preparedStatement.setString(1, name);
                    System.out.println("Enter Account Number: ");
                    int account_number = sc.nextInt();
                    sc.nextLine();
                    preparedStatement.setInt(2, account_number);
                    System.out.println("Enter Balance: ");
                    int balance = sc.nextInt();
                    sc.nextLine();
                    preparedStatement.setInt(3, balance);
                    preparedStatement.addBatch();
                    System.out.println("Do you want to add more accounts? (Y/N)");
                    String s = sc.nextLine();
                    if (Character.toUpperCase(s.charAt(0)) == 'N') {
                        preparedStatement.executeBatch();
                        break;
                    }
                }
            }
            System.out.println("Do you wanna proceed with a transaction? (Y/N)");
            if(Character.toUpperCase(sc.nextLine().charAt(0))=='Y'){
                String debitquery="UPDATE account SET balance = balance - ? WHERE account_number = ?";
                String creditquery="UPDATE account SET balance = balance + ? WHERE account_number = ?";
                PreparedStatement debitStatement= connection.prepareStatement(debitquery);
                PreparedStatement creditStatement = connection.prepareStatement(creditquery);
                System.out.println("Enter account Number: ");
                int debit_account_number=sc.nextInt();
                sc.nextLine();
                System.out.println("Enter the account Number you want the money to be transferred to : ");
                int credit_account_number=sc.nextInt();
                sc.nextLine();
                System.out.println("Enter the amount you want to transfer: ");
                int amount=sc.nextInt();
                sc.nextLine();
                if(correct(connection,credit_account_number)&& correct(connection, debit_account_number)&& checkBalance(connection,debit_account_number,amount)){
                    debitStatement.setInt(1, amount);
                    debitStatement.setInt(2,debit_account_number);
                    creditStatement.setInt(1, amount);
                    creditStatement.setInt(2, credit_account_number);
                    int debit=debitStatement.executeUpdate();
                    int credit=creditStatement.executeUpdate();
                    if (debit == 1 && credit == 1) {
                        connection.commit();
                        System.out.println("Transfer successful");
                    } else {
                        connection.rollback();
                        System.out.println("Transfer failed: account not found / update not applied");
                    }
                }
            }



//            String credit_query=String.format("UPDATE INTO accounts(account_number,balance) VALUES (%d,%d)");

        } catch(Exception e){
            System.out.println(e.getMessage());
        }



    }

    static boolean correct(Connection connection, int accounty){
        try {
            String query = "Select account_number from account WHERE account_number = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, accounty);
            ResultSet resultset = preparedStatement.executeQuery();
            if (resultset.next()) {
                int number = resultset.getInt("account_number");
                if (number == accounty) return true;
            }
            else System.out.println("incorrect account number");

        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        return false;
    }
    static boolean checkBalance(Connection connection, int accounty,int amount){
        try {
            if(amount<0){
                System.out.println("invalid amount entered");
                return false;
            }
            String query = "SELECT balance FROM account WHERE account_number = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, accounty);
            ResultSet resultSet= preparedStatement.executeQuery();
            if(resultSet.next()){
                int balance= resultSet.getInt("balance");
                if(balance>=amount) return true;

            }

        }
        catch (Exception e){
            System.out.println(e.getMessage());
        }
        return false;
    }
}
