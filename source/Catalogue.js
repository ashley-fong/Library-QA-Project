class Catalogue {
    constructor() {
        this.catalogue = []; // array of Book objects
    }

    addBook(book) {
        this.catalogue.push(book);
    }

    getCatalogueSize() {
        return this.catalogue.length;
    }

    findByTitle(title) {
        return this.catalogue.find(
            (b) => b.getTitle().toLowerCase() === title.toLowerCase()
        ) || null;
    }

    getBook(index) {
        return this.catalogue[index];
    }

    getAvailableBooks(borrower) {
        const available = borrower.getBookHolds().filter(
            (b) => b.getStatus() === require('./Book').Status.AVAILABLE
        );

        return available.length > 0 ? available : null;
    }
}

module.exports = Catalogue;
