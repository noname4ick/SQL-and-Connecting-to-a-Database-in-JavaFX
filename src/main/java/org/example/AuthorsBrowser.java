package org.example;
import java.sql.*;
import java.util.Scanner;

public class AuthorsBrowser {
    public static void main(String[] args) {
        String sql = "SELECT * FROM Authors";
        try (Connection c =
                     DatabaseUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql);
             ) {
            while(rs.next()){
                int id = rs.getInt("AuthorID");
                String fn = rs.getString("FirstName");
                String ln = rs.getString("LastName");
                System.out.println("ID: "+id+"-"+fn+" "+ln);
            }
        } catch (SQLException e) {
            System.out.println(
                    "Database Error: " + e.getMessage());
        }
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter last-name prefix to search: ");
        String prefix = scanner.nextLine();
        String sql2 = "SELECT * FROM Authors WHERE LastName LIKE ?";
        try (Connection c = DatabaseUtil.getConnection();){
            PreparedStatement ps = c.prepareStatement(sql2);
            ps.setString(1,prefix.trim()+"%");
            ResultSet rs = ps.executeQuery();
            if(rs != null){
                while(rs.next()){
                    int id = rs.getInt("AuthorID");
                    String fn = rs.getString("FirstName");
                    String ln = rs.getString("LastName");
                    System.out.println("ID: "+id+"-"+fn+" "+ln);
                }
            }
            else {
                System.out.println("No results found");
            }
        }catch (SQLException e){
            System.out.println("Database Error: "+e.getMessage());
        }
    }
}