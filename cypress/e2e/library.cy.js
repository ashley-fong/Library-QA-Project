describe('Library Book Management', () => {
  beforeEach(() => {
    // Reset items before each test
    cy.request('POST', 'http://localhost:3000/api/reset');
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
    // as no books have been signed out yet, check that all are shown
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby');
    // selecting The Great Gatsby to borrow
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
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
    // logout as alice and moves to login page
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    // ensure username is cleared
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // change to menu url
    cy.url().should('include', '/menu.html');
    // check that bob's username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    // move to borrow functionality 
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // bob cannot see Great Gatsby as it is not available to borrow
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');
    // returning to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // move to the hold list to see if bob could hold Great Gatsby 
    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    // bob can see Great Gatsby in hold list as it is checked out and they do not already have a hold on it
    cy.get('#booksHold').should('contain', 'Great Gatsby').should('contain', "CHECKED_OUT");
    // returning to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as bob and return to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();    
    // change to menu
    cy.url().should('include', '/menu.html');
    // check that alice's name was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // move to return functionality
    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');
    // shows that Great Gatsby is still with alice and is available to return
    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Great Gatsby');
    // selecting Great Gatsby to return
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#returnSubmit").click();
    // message shows that Great Gatsby return was successful
    cy.get('#returnMessage').should('contain', 'Returned "The Great Gatsby" successfully.');
    // no more books to borrow so button is disabled
    cy.get("#returnSubmit").should('be.disabled');
    cy.get('#booksReturn').should('contain', 'You have no borrowed books.');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice and move to login page
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // move to menu 
    cy.url().should('include', '/menu.html');
    // check that bob's name is saved
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // bob can now see Great Gatsby in the available books since it was returned
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby').should('contain', 'AVAILABLE');
    // move back to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice and move to login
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
    cy.get('#booksContainer').should('contain', 'Great Gatsby');
    // selecting and submitting Great Gatsby
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    // messages for borrowing Great Gatsby appear 
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully.');
    // borrow count is updated
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    // book list is updated 
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    // move to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // Great Gatsby does not show up in borrow list because it is not available
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // move to hold functionality
    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    // hold list contains Great Gatsby
    cy.get('#booksHold').should('contain', 'Great Gatsby').should('contain', "CHECKED_OUT");
    // select Great Gatsby to hold
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#holdSubmit").click();
    // message confirms that hold was successful
    // shows bobs position in the queue
    cy.get('#holdMessage').should('contain', 'Hold on "The Great Gatsby" successful. You are in position 1 in the queue');
    // no other books available to hold so button is disabled
    cy.get("#holdSubmit").should('be.disabled');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as bob and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // CHARLIE LOGS IN
    cy.get('#usernameInput').type("charlie");
    cy.get('#passwordInput').type("pass789");
    cy.get('#loginButton').click();
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that user name was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome charlie!');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // Great Gatsby does not show up in borrow list because it is not available
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // move to hold functionality
    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    // hold list should contain Great Gatsby
    cy.get('#booksHold').should('contain', 'Great Gatsby').should('contain', "ON_HOLD");
    // select Great Gatsby to hold
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#holdSubmit").click();
    // message confirms that hold on Great Gatsby was successful
    // charlie is 2nd in the queue
    cy.get('#holdMessage').should('contain', 'Hold on "The Great Gatsby" successful. You are in position 2 in the queue');
    // hold button is disabled since there are no more books available to hold
    cy.get("#holdSubmit").should('be.disabled');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as charlie
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();    
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that the username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // move to return functionality
    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');
    // alice only has Great Gatsby borrowed so it is the only book that appears
    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Great Gatsby');
    // select Great Gatsby to return
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#returnSubmit").click();
    // message shows that return of Great Gatsby was successful
    cy.get('#returnMessage').should('contain', 'Returned "The Great Gatsby" successfully.');
    // no more books to return so button is disabled
    cy.get("#returnSubmit").should('be.disabled');
    // message displays no borrowed books
    cy.get('#booksReturn').should('contain', 'You have no borrowed books.');
    // move to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // CHARLIE LOGS IN
    cy.get('#usernameInput').type("charlie");
    cy.get('#passwordInput').type("pass789");
    cy.get('#loginButton').click();
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome charlie!');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // Great Gatsby does not show up in borrow list because it is not available
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    cy.get('#booksContainer').should('not.contain', 'Great Gatsby');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // move to hold functionality
    cy.get("#holdButton").click();
    cy.url().should('include', '/hold.html');
    // charlie is not allowed to borrow as they were not next in the queue
    // they also already have a hold
    cy.get('#booksHold').should('not.contain', 'Great Gatsby');
    cy.get('#booksHold').should('contain', 'No unavailable books to hold.');
    cy.get('#holdSubmit').should('be.disabled');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // charlie can see his hold in View Holds
    cy.get("#viewHolds").click();
    cy.url().should('include', '/viewHolds.html');
    // charlie can see his position in the queue
    // they has moved to position 1
    cy.get('#holdList').should('contain', 'Great Gatsby').should('contain', 'Your Position: 1');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as charlie and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    // since bob was first in queue, Great Gatsby is reserved for them
    // bob should see reserved message on login
    cy.get('#notifMessage').should('contain', '"The Great Gatsby" by F. Scott FitzGerald is available for you to borrow.');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // bob can see Great Gatsby since it is reserved for them
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    // Great Gatsby shows as ON_HOLD as bob had a hold (and charlie still has a hold)
    cy.get('#booksContainer').should('contain', 'Great Gatsby').should('contain', 'ON_HOLD');
    // borrow count should be 0
    cy.get('#countMessage').should('contain', 'Your borrow count is 0.');
    // select Great Gatsby to borrow
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    // message shows that Great Gatsby borrow was successful
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully.');
    // borrow count and list has updated
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // since Bob has checked out The Great Gatsby, the notification has cleared
    cy.get('#notifMessage').should('contain', 'No notifications.');
    // logout as bob and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

  });

  it('should test the interaction between borrowing limits and holds', () => {
    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();    
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // all books should be shown 
    cy.get('input[type="radio"][name="book"]').should('have.length', 20);
    cy.get('#booksContainer').should('contain', 'Great Gatsby');
    cy.get('#booksContainer').should('contain', 'Hamlet');
    cy.get('#booksContainer').should('contain', 'Ulysses');
    // borrowing Great Gatsby with success message
    cy.contains('label', /The Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "The Great Gatsby" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 19);
    // borrowing Hamlet with success message
    cy.contains('label', /Hamlet/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "Hamlet" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 2.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 18);
    // borrowing Ulysses with success message
    cy.contains('label', /Ulysses/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    cy.get('#borrowMessage').should('contain', 'Borrowed "Ulysses" successfully.');
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 17);
    // attempting to borrow Jane Eyre but is unsuccessful
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    // borrow button is disabled when borrow limit reached
    cy.get("#borrowSubmit").should('be.disabled');
    cy.get('#countMessage').should('contain', 'Borrow limit reached');
    // borrow count and available books list dont change
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 17);
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logging out as alice and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // move to menu
    cy.url().should('include', '/menu.html');
    // welcome message has bob's name (username saved)
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    // move to borrow functionality
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // no books borrowed
    cy.get('#countMessage').should('contain', 'Your borrow count is 0.');
    // alice has books signed out that doesnt show for bob
    cy.get('input[type="radio"][name="book"]').should('have.length', 17);
    // select Jane Eyre to borrow
    cy.get('#booksContainer').should('contain', 'Jane Eyre');
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    // Jane Eyre borrowed successfully
    cy.get('#borrowMessage').should('contain', 'Borrowed "Jane Eyre" successfully.');
    // borrow list and count updated
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    cy.get('input[type="radio"][name="book"]').should('have.length', 16);
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logging out as bob and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();
    // move to menu
    cy.url().should('include', '/menu.html');
    // check that username was saved
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // move to hold functionality
    cy.get('#holdButton').click()
    cy.url().should('include', '/hold.html');
    // alice has no holds
    cy.get('#countMessage').should('contain', 'Your hold count is 0.')
    // alice can place a hold despite being at the borrow limit
    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#holdSubmit').should('not.be.disabled');
    // Jane Eyre is shown as bob has it checked out
    cy.get('#booksHold').should('contain', 'Jane Eyre').should('contain', 'CHECKED_OUT');
    // selecing Jane Eyre to hold
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#holdSubmit").click();
    // message shows that hold was successful
    cy.get('#holdMessage').should('contain', 'Hold on "Jane Eyre" successful. You are in position 1 in the queue');
    // alice has 1 hold
    cy.get('#countMessage').should('contain', 'Your hold count is 1.');
    // alice cannot see anymore books in the hold list as she has either a hold or is the current borrower
    cy.get('input[type="radio"][name="book"]').should('have.length', 0);
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // moving to return functionality
    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');
    // message shows alice has 3 books borrowed
    cy.get('#countMessage').should('contain', 'Your borrow count is 3.');
    // check that all alice's books are in her account
    cy.get('input[type="radio"][name="book"]').should('have.length', 3);
    cy.get('#booksReturn').should('contain', 'Great Gatsby').should('contain', 'Due Date:');
    cy.get('#booksReturn').should('contain', 'Hamlet').should('contain', 'Due Date:');
    cy.get('#booksReturn').should('contain', 'Ulysses').should('contain', 'Due Date:');
    // selcect Great Gatsby to return
    cy.contains('label', /Great Gatsby/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#returnSubmit").click();
    // message shows Great Gatsby was return successfully
    cy.get('#returnMessage').should('contain', 'Returned "The Great Gatsby" successfully.');
    // borrow count was updated, alice is not below the limit
    cy.get('#countMessage').should('contain', 'Your borrow count is 2.');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // BOB LOGS IN
    cy.get('#usernameInput').type("bob");
    cy.get('#passwordInput').type("pass456");
    cy.get('#loginButton').click();
    // change url to the menu
    cy.url().should('include', '/menu.html');
    // welcome message has bob's name (username saved)
    cy.get('#welcomeMessage').should('contain', 'Welcome bob!');
    // move to return functionality
    cy.get("#returnButton").click();
    cy.url().should('include', '/return.html');
    // show bobs borrow count
    cy.get('#countMessage').should('contain', 'Your borrow count is 1.');
    // bob only has Jane Eyre borrowed 
    cy.get('input[type="radio"][name="book"]').should('have.length', 1);
    cy.get('#booksReturn').should('contain', 'Jane Eyre').should('contain', 'Due Date:');
    // selecting Jane Eyre to return
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#returnSubmit").click();
    // message show Jane Eyre was returned successfully
    cy.get('#returnMessage').should('contain', 'Returned "Jane Eyre" successfully.');
    // bob now has no books borrowed so button is disabled
    cy.get('#countMessage').should('contain', 'Your borrow count is 0.');
    cy.get('#returnSubmit').should('be.disabled');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as bob and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

    // ALICE LOGS IN
    cy.get('#usernameInput').type("alice");
    cy.get('#passwordInput').type("pass123");
    cy.get('#loginButton').click();
    // change url to the menu
    cy.url().should('include', '/menu.html');
    // welcome message has alice's name (username saved)
    cy.get('#welcomeMessage').should('contain', 'Welcome alice!');
    // alice should see reserved message on login
    cy.get('#notifMessage').should('contain', '"Jane Eyre" by Charlotte Bronte is available for you to borrow.');
    // move to borrow so bob can borrow Jane Eyre
    cy.get("#borrowButton").click();
    cy.url().should('include', '/borrow.html');
    // alice still has other books borrowed so list only shows 18 books
    cy.get('input[type="radio"][name="book"]').should('have.length', 18);
    // alice can see Jane Eyre since they are the reserved user
    cy.get('#booksContainer').should('contain', 'Jane Eyre').should('contain', 'ON_HOLD');
    // current borrow count is 2
    cy.get('#countMessage').should('contain', 'Your borrow count is 2.');
    // select Jane Eyre to borrow
    cy.contains('label', /Jane Eyre/i).prev('input[type="radio"]').check().should('be.checked');
    cy.get("#borrowSubmit").click();
    // Jane Eyre borrowed succesully
    cy.get('#borrowMessage').should('contain', 'Borrowed "Jane Eyre" successfully.');
    // borrow count is updated 
    cy.get('#countMessage').should('contain', 'Your borrow count is 3. Borrow limit reached');
    // borrow limit is reached so button is disabled
    cy.get("#borrowSubmit").should('be.disabled');
    // return to menu
    cy.get("#returnMenu").click();
    cy.url().should('include', '/menu.html');
    // logout as alice and move to login
    cy.get("#logoutButton").click();
    cy.url().should('include', '/start.html');
    cy.window().then((win) => { expect(win.localStorage.getItem("username")).to.equal(null); });

  });

});
