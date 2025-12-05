describe('Library Book Management', () => {
  beforeEach(() => {
    // Reset items before each test
    cy.request('POST', 'http://localhost:3000/api/reset');
    cy.clearLocalStorage();
    cy.visit('http://localhost:3000/start.html');
  });

  it('should test the basic borrow-return cycle with two users and one book (A1 Scenario)', () => {
    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();
    // check that moving to menu works (check url)
    cy.url().should('include', '/menu.html');
    // check that it is alice's session
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // move to borrowing functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // as no books have been sighed out yet, check that all are shown
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby');
    // selecting The Great Gatsby to borrow
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    // submitting to borrow
    cy.get("#borrowSubmit").click();
    // ensure correct message is shown
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully. Due: ');
    // ensure borrow count and books list updates
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // move to view borrows page 
    cy.get("#viewMyBorrows").click();
    cy.url().should('include', '/viewBorrows.html');
    // check that The Great Gatsby is in borrowed list
    cy.get('label[name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Great Gatsby').should('contain', 'Due Date:');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    // ensure username is cleared
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    // bob cannot see Great Gatsby as it is not available to borrow
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');
    cy.get('#booksContainer').should('contain', 'To Kill a Mockingbird');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // bob can see Great Gatsby in hold list as it is checked out and they do not already have a hold on it
    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    cy.get('#booksHold').should('contain', 'Great Gatsby').should('contain', "CHECKED_OUT");

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");

    // Click the add button
    cy.get('#loginButton').click();
    
    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');

    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');

    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Great Gatsby');

    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');

    // submit form
    cy.get("#returnSubmit").click();
    cy.get('#returnMessage').should('contain', 'Returned "The Great Gatsby" successfully.');
    cy.get("#returnSubmit").should('be.disabled');
    cy.get('#booksReturn').should('contain', 'You have no borrowed books.');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");

    // Click the add button
    cy.get('#loginButton').click();

    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // bob can now see Great Gatsby in the available books since it was returned
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby').should('contain', 'AVAILABLE');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

  });

  it('should test the hold queue system with three users competing for the same book', () => {
    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();
    // change url to menu
    cy.url().should('include', '/menu.html');
    // welcome message has alice's name (ensures it is alice's session)
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // moving to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // available books list has all 20 books
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    // ensuring first book of list is Great Gatsby
    cy.get('#booksContainer').should('contain', 'Great Gatsby');
    // selecting and submitting Great Gatsby
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    // messages for borrowing Great Gatsby appear and borrow count is updated
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();

    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");

    // Click the add button
    cy.get('#loginButton').click();

    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    // Great Gatsby does not show up in borrow list because it is not available
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    cy.get('#booksHold').should('contain', 'Great Gatsby').should('contain', "CHECKED_OUT");

    cy.contains('label', /The Great Gatsby/i)
          .prev('input[type="radio"]')
          .check()
          .should('be.checked');

    // submit form
    cy.get("#holdSubmit").click();
    cy.get('#holdMessage').should('contain', 'Hold on "The Great Gatsby" successful. You are in position 1 in the queue');
    
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // CHARLIE LOGS IN
    cy.get('#usernameInput').type("charlie");
    cy.get('#passwordInput').type("pass789");

    // Click the add button
    cy.get('#loginButton').click();

    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome charlie!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    // Great Gatsby does not show up in borrow list because it is not available
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    cy.get('#booksHold').should('contain', 'Great Gatsby').should('contain', "ON_HOLD");

    cy.contains('label', /The Great Gatsby/i)
          .prev('input[type="radio"]')
          .check()
          .should('be.checked');

    // submit form
    cy.get("#holdSubmit").click();
    cy.get('#holdMessage').should('contain', 'Hold on "The Great Gatsby" successful. You are in position 2 in the queue');
    
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");

    // Click the add button
    cy.get('#loginButton').click();
    
    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');

    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');

    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Great Gatsby');

    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');

    // submit form
    cy.get("#returnSubmit").click();
    cy.get('#returnMessage').should('contain', 'Returned "The Great Gatsby" successfully.');
    cy.get("#returnSubmit").should('be.disabled');
    cy.get('#booksReturn').should('contain', 'You have no borrowed books.');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // CHARLIE LOGS IN
    cy.get('#usernameInput').type("charlie");
    cy.get('#passwordInput').type("pass789");

    // Click the add button
    cy.get('#loginButton').click();

    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome charlie!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    // Great Gatsby does not show up in borrow list because it is not available
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    // Charlie is not allowed to borrow as they were not next in the queue
    // They also already have a hold
    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    cy.get('#booksHold').should('not.contain', 'Great Gatsby');
    cy.get('#booksHold').should('contain', 'No unavailable books to hold.');
    cy.get('#holdSubmit').should('be.disabled');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    // Charlie can see his old in View Holds
    cy.get("#viewHolds").click();
    cy.url().should('include', '/viewHolds.html');

    // Charlie can see his position in the queue
    cy.get('#holdList').should('contain', 'Great Gatsby').should('contain', 'Your Position: 1');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");

    // Click the add button
    cy.get('#loginButton').click();

    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    cy.get('#notifMessage').should('contain', '"The Great Gatsby" by F. Scott FitzGerald is available for you to borrow.');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby').should('contain', 'ON_HOLD');
    cy.get('#countMessage').should('contain', 'Your borrow count is 0.');

    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');

    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');

    cy.get('input[type="radio"][name="book"]').should('have.length', 19);

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    // Since Bob has checked out The Great Gatsby, the notification has cleared
    cy.get('#notifMessage').should('contain', 'No notifications.');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ADD ONE LAST CHARLIE LOG IN ??????
  });

  it('should test the interaction between borrowing limits and holds', () => {
    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");

    // Click the add button
    cy.get('#loginButton').click();
    
    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby');
    cy.get('#booksContainer').should('contain', 'Hamlet');
    cy.get('#booksContainer').should('contain', 'Ulysses');

    // Borrowing Great Gatsby 
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');

    cy.get('input[type="radio"][name="book"]').should('have.length', 19);

    // Borrowing Hamlet
    cy.contains('label', /Hamlet/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "Hamlet" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 2.');

    cy.get('input[type="radio"][name="book"]').should('have.length', 18);

    // Borrowing Ulysses
    cy.contains('label', /Ulysses/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "Ulysses" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');

    cy.get('input[type="radio"][name="book"]').should('have.length', 17);

    // Attempting to borrow Jane Eyre but is unsuccessful
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").should('be.disabled');
    cy.get('#countMessage').should('contain', 'Borrow limit reached');

    // Borrow count and available books list dont change
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 17);

    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    // logging out aas alice
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // change url to the menu
    cy.url().should('include', '/menu.html');
    // welcome message has bob's name
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    cy.get('#countMessage').should('contain', 'Your borrow count is 0.');

    cy.get('input[type="radio"][name="book"]').should('have.length', 17);
    cy.get('#booksContainer').should('contain', 'Jane Eyre');
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "Jane Eyre" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 16);

    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    // logging out as bob
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");

    // Click the add button
    cy.get('#loginButton').click();
    
    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');

    cy.get('#holdButton').click()
    cy.url().should('include', '/hold.html');

    cy.get('#countMessage').should('contain', 'Your hold count is 0.')

    // alice can place a hold despite being at the borrow limit
    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksHold').should('contain', 'Jane Eyre').should('contain', 'CHECKED_OUT');
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#holdSubmit").click();
    cy.get('#holdMessage').should('contain', 'Hold on "Jane Eyre" successful. You are in position 1 in the queue');
    cy.get('#countMessage').should('contain', 'Your hold count is 1.');
    // alice cannot see anymore books in the hold list as she has either a hold or is the current borrower
    cy.get('input[type="radio"][name="book"]').should('have.length', 0);
    
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    // moving to return functionality
    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');

    // check that all alice's books are in her account
    cy.get('input[type="radio"][name="book"]').should('have.length', 3);
    cy.get('#booksReturn').should('contain', 'Great Gatsby').should('contain', 'Due Date:');
    cy.get('#booksReturn').should('contain', 'Hamlet').should('contain', 'Due Date:');
    cy.get('#booksReturn').should('contain', 'Ulysses').should('contain', 'Due Date:');

    cy.contains('label', /Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#returnSubmit").click();
    cy.get('#returnMessage').should('contain', 'Returned "The Great Gatsby" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 2.');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // change url to the menu
    cy.url().should('include', '/menu.html');
    // welcome message has bob's name
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');

    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    
    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Jane Eyre').should('contain', 'Due Date:');

    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#returnSubmit").click();
    cy.get('#returnMessage').should('contain', 'Returned "Jane Eyre" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 0.');
    cy.get('#returnSubmit').should('be.disabled');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");

    // Click the add button
    cy.get('#loginButton').click();
    
    // change urls
    cy.url().should('include', '/menu.html');
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    cy.get('#notifMessage').should('contain', '"Jane Eyre" by Charlotte Bronte is available for you to borrow.');

    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');

    cy.get('input[type="radio"][name="book"]').should('have.length', 18);
    cy.get('#booksContainer').should('contain', 'Jane Eyre').should('contain', 'ON_HOLD');
    cy.get('#countMessage').should('contain', 'Your borrow count is 2.');

    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');

    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "Jane Eyre" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');

    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');

    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

  });

});
