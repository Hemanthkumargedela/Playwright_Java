#Author: your.email@your.domain.com
Feature: Amazon Login Functionality


  Scenario Outline: Successful login with valid credentials
    Given I navigate to Amazon homepage
    When I click on Sign In
    And I enter email "<email>"
    And I enter password "<password>"
    And I click on Sign In button
    Then I should be successfully logged in
    And I should see my account name in the header
#		Examples:
      #|email |password|
      #|8886841229 |8886841229|
      
  #@negative
  #Scenario: Login failure with invalid credentials
    #Given I navigate to Amazon homepage
    #When I click on Sign In
    #And I enter email "8886841229"
    #And I enter password "wrongpassword"
    #And I click on Sign In button
  	#Then I should see an error message
  	#And I should remain on the login page
  
  #@Emptyfield
  #Scenario: Login with empty email field
    #Given I navigate to Amazon homepage
    #When I click on Sign In
    #And I leave email field empty
    #And I enter password "password123"
    #And I click on Sign In button
    #Then I should see an email required error message
