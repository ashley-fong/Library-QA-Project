const Book = require('./Book');
const Borrower = require('./Borrower');
const Catalogue = require('./Catalogue');

class Initializations {
    constructor() {
        this.catalogue = new Catalogue();
        this.accounts = []; // array of Borrower objects
    }

    initializeLibrary() {
        const books = [
            ["The Great Gatsby", "F. Scott FitzGerald"],
            ["To Kill a Mockingbird", "Harper Lee"],
            ["1984", "George Orwell"],
            ["Pride and Prejudice", "Jane Austen"],
            ["The Hobbit", "J.R.R. Tolkien"],
            ["Harry Potter", "J.K. Rowling"],
            ["The Catcher in the Rye", "J.D. Salinger"],
            ["Animal Farm", "George Orwell"],
            ["Lord of the Flies", "William Golding"],
            ["Jane Eyre", "Charlotte Bronte"],
            ["Wuthering Heights", "Emily Bronte"],
            ["Moby Dick", "Herman Melville"],
            ["The Odyssey", "Homer"],
            ["Hamlet", "William Shakespeare"],
            ["War and Peace", "Leo Tolstoy"],
            ["The Divine Comedy", "Dante Alighieri"],
            ["Crime and Punishment", "Fyodor Dostoevsky"],
            ["Don Quixote", "Miguel de Cervantes"],
            ["The Iliad", "Homer"],
            ["Ulysses", "James Joyce"]
        ];
        
        books.forEach(([title, author]) => {
            this.catalogue.addBook(new Book(title, author));
        });

        return this.catalogue;
    }

    initializeAccounts() {
        const users = [
            ["alice", "pass123"],
            ["bob", "pass456"],
            ["charlie", "pass789"]
        ];

        users.forEach(([username, password]) => {
            this.accounts.push(new Borrower(username, password));
        });

        return this.accounts;
    }

    getAccounts() {
        return this.accounts;
    }

    getBorrower(index) {
        return this.accounts[index];
    }

    getAccountSize() {
        return this.accounts.length;
    }

    getCatalogue() {
        return this.catalogue;
    }

    findByUsername(username) {
        if (!username) return null;
        return this.accounts.find(
            (b) => b.getUsername().toLowerCase() === username.toLowerCase()
        ) || null;
    }
}

module.exports = Initializations;
