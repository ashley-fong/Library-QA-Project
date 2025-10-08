package org.example;

import java.util.ArrayList;

public class InitializeAccounts {
    ArrayList<Borrower> accounts = new ArrayList<>();
    Borrower currentBorrower;

    public InitializeAccounts(){
        accounts.add(new Borrower("ashahlee", "password123"));
        accounts.add(new Borrower("lukescott3", "ravenshoops"));
        accounts.add(new Borrower("rgilmore", "starshollow"));
    }

    public Borrower getBorrower(int index){
        return accounts.get(index);
    }

    public int getAccountSize(){
        return accounts.size();
    }

    public boolean authenticate(String username, String password) {
        for (Borrower borrower : accounts) {
            if (borrower.getUsername().equals(username) && borrower.getPassword().equals(password)) {
                currentBorrower = borrower;
                return true;
            }
        }
        return false;
    }

    public Borrower getCurrentBorrower(){
        return currentBorrower;
    }

    public void logout(){
        currentBorrower = null;
    }

    public ArrayList<String> getAvailableOperations() {
        ArrayList<String> operations = new ArrayList<>();
        if (currentBorrower != null) {
            operations.add("Borrow books");
            operations.add("Return books");
            operations.add("Hold books");
            operations.add("Logout");
        }
        return operations;
    }


}
