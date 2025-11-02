#Author: 
#
#	Feature: Amazon Login Functionality
  #As a user
  #I want to be able to login to Amazon
  #So that I can access my account and make purchases
#
  #Background:
    #Given I navigate to Amazon homepage
#	
  #Scenario Outline: Successful login with valid credentials
    #When I click on Sign In
    #And I enter email "<email>"
    #And I enter password "<password>"
    #And I click on Sign In button
    #Then I should be successfully logged in
    #And I should see my account name in the header
#
    #Examples:
      #|email|password|
      #|8886841229|8886841229|
#
  #Scenario: Login failure with invalid credentials
    #When I click on Sign In
    #And I enter email "hemanthkumar@gmail.com"
    #And I enter password "wrongpassword"
    #And I click on Sign In button
    #Then I should see an error message
    #And I should remain on the login page
#
  #Scenario: Login with empty email field
    #When I click on Sign In
    #And I leave email field empty
    #And I enter password "password123"
    #And I click on Sign In button
    #Then I should see an email required error message
    #
    #Feature: Product Search and Discovery Functionality
#
#Background:
#Given I navigate to Amazon homepage
#
#Scenario Outline: Search for products with different keywords
#Given I navigate to Amazon homepage
#When I search for "<searchTerm>"
#Then I should see search results
#And the results should contain "<searchTerm>"
#And I should see at least <minResults> products
#
#Examples:
#| searchTerm | minResults |
#| laptop 		 | 50 |
#| smartphone | 100 |
#| books | 200 |
#
#Scenario: Filter search results by brand
#When I search for "laptop"
#And I apply brand filter "Apple"
#Then I should see only Apple laptops in results
#
#Scenario: Sort search results by price
#When I search for "smartphone"
#And I sort results by "Price: Low to High"
#Then the results should be sorted by price in ascending order