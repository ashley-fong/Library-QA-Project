Cypress.Commands.add('login', (name, password) => {
  cy.visit('/start.html');
  cy.get('#usernameInput').type(name);
  cy.get('#passwordInput').type(password);
  cy.get('#startButton').click();
});