#Author: your.email@your.domain.com
Feature: Product Search and Discovery Functionality

  @Orde
  Scenario Outline: Search for products with different keywords
    Given I navigate to Amazon homepage
    When I search product "<searchProduct>"
    Then I should see search results
    And the results should contain "<searchProduct>"
    And I click on the first product link
    And I click In Stock
    And I add the product to cart
    Then I should see added to cart confirmation
    When I proceed to checkout

    #Examples: 
      #| searchProduct | ProductName |
      #| 1234567MacBook pro   | Apple       |
      
  #Scenario: Sort search results by price
    #Given I navigate to Amazon homepage
    #When I search for "smartphone"
    #And I sort results by "Price: Low to High"
    #Then the results should be sorted by price in ascending order
