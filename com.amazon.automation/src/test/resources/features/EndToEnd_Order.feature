Feature: End-to-End order - User Authentication on Amazon E-Commerce Platform

  @Order
  Scenario Outline: validating the user authentication, product search and placing the order
    Given I navigate to Amazon homepage
    When I click on Sign In
    And I enter email "<email>"
    And I enter password "<password>"
    And I click on Sign In button
    When I search product "<searchProduct>"
    Then I should see search results
    And the results should contain "<searchProduct>"
    And I click on the first product link
    And I click In Stock
    And I add the product to cart
    Then I should see added to cart confirmation
    When I proceed to checkout

    #Examples: 
      #| email      | password   | searchProduct      | ProductName |
      #| 8886841229 | 8886841229 | MacBook pro laptop | MacBook Pro |
