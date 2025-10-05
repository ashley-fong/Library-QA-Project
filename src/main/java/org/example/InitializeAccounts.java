package org.example;

import java.util.ArrayList;

public class InitializeAccounts {
    ArrayList<Borrower> accounts = new ArrayList<>();

    public InitializeAccounts(){
        accounts.add(new Borrower("ashahlee", "password123"));
        accounts.add(new Borrower("lukescott3", "ravenshoops"));
        accounts.add(new Borrower("rgilmore", "starshallow"));
    }

    public Borrower getBorrower(int index){
        return accounts.get(index);
    }

    public int getAccountSize(){
        return accounts.size();
    }

    public boolean authenticate(String username, String password) {
        return true;
    }

}
